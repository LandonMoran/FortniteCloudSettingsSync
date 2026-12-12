package com.fortnitecloudsync.progress

import com.fortnitecloudsync.eosparties.EpicUserAgent
import com.fortnitecloudsync.eosparties.Json
import com.fortnitecloudsync.eosparties.PartyRequest
import com.fortnitecloudsync.eosparties.PartyTransport

// One objective in a quest.
data class QuestObjective(val id: String, val description: String, val count: Int)

// The words of one quest. Epic's own profile carries no name or description,
// so these come from fn-api.cc.
data class QuestText(
    val name: String,
    val description: String,
    val objectives: Map<String, QuestObjective>,
    val tags: List<String>,
    val subtype: String
)

/**
 * The quest text service.
 *
 *   GET https://prod.fn-api.cc/v1/quests/{templateId}?lang=en
 *
 * There are several hundred quests, so a page is read only when a row needs it
 * and the answer is kept for the session. A failed read answers null, and the
 * screen then says the quest id instead of a made-up name.
 *
 * The answer is data. Nothing in it is ever run or followed.
 */
class QuestTextApi(
    private val transport: PartyTransport,
    private val baseUrl: String = DEFAULT_BASE_URL,
    private val userAgent: String = EpicUserAgent.VALUE
) {

    private val cache = HashMap<String, QuestText>()
    private val failed = HashSet<String>()

    fun url(templateId: String): String = baseUrl.trimEnd('/') + "/v1/quests/" + templateId + "?lang=en"

    /** The text already read, without a call. */
    fun cached(templateId: String): QuestText? = cache[templateId]

    /** The text, or null when the read failed or the quest has none. */
    fun fetch(templateId: String): QuestText? {
        cache[templateId]?.let { return it }
        if (templateId in failed) return null
        val response = try {
            transport.send(
                PartyRequest(
                    method = "GET",
                    url = url(templateId),
                    headers = mapOf(
                        "Accept" to "application/json",
                        "User-Agent" to userAgent
                    ),
                    body = null
                )
            )
        } catch (e: Exception) {
            failed.add(templateId)
            return null
        }
        if (!response.isSuccess) {
            failed.add(templateId)
            return null
        }
        val text = parse(response.body) ?: run {
            failed.add(templateId)
            return null
        }
        cache[templateId] = text
        return text
    }

    companion object {
        const val DEFAULT_BASE_URL = "https://prod.fn-api.cc"

        /**
         * Read one answer: name, description, objectives {<objectiveId>:
         * {description, count}}, tags and subtype.
         */
        fun parse(body: String): QuestText? {
            val root = runCatching { Json.mapOrNull(Json.parse(body)) }.getOrNull() ?: return null
            val name = Json.text(root["name"]).orEmpty()
            val description = Json.text(root["description"]).orEmpty()
            if (name.isBlank() && description.isBlank()) return null
            val objectives = LinkedHashMap<String, QuestObjective>()
            for ((id, raw) in Json.mapOrNull(root["objectives"]).orEmpty()) {
                val objective = Json.mapOrNull(raw) ?: continue
                objectives[id] = QuestObjective(
                    id = id,
                    description = Json.text(objective["description"]).orEmpty(),
                    count = Numbers.int(objective["count"]) ?: 1
                )
            }
            return QuestText(
                name = name,
                description = description,
                objectives = objectives,
                tags = Json.listOrNull(root["tags"]).orEmpty().mapNotNull { Json.text(it) },
                subtype = Json.text(root["subtype"]).orEmpty()
            )
        }
    }
}

/**
 * How many steps this quest has, from the objectives its completion keys name.
 * With no text, one step is said, so the row still reads `3 of 1`.
 */
fun QuestProgress.objectiveCount(text: QuestText?): Int {
    if (text == null) return 1
    val named = completions.keys.mapNotNull { id -> text.objectives[id]?.count }
    if (named.isNotEmpty()) return named.sum()
    val all = text.objectives.values.sumOf { it.count }
    return if (all > 0) all else 1
}
