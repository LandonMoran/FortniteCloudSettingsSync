package com.fortnitecloudsync.progress

import com.fortnitecloudsync.eosparties.EpicUserAgent
import com.fortnitecloudsync.eosparties.Json
import com.fortnitecloudsync.eosparties.PartyRequest
import com.fortnitecloudsync.eosparties.PartyTransport
import java.util.Locale

// One reward in a season pass, as the payload sends it: an offer with its
// price, and the item it gives.
data class PassReward(
    val offerId: String,
    val currency: String,
    val cost: Int,
    val isFree: Boolean,
    val itemName: String,
    val itemDescription: String,
    val templateId: String,
    val setName: String,
    /** True when the profile's purchased_offers holds this offer id. */
    val claimed: Boolean
)

// One group of rewards. The payload numbers the pages itself; there is no tier
// number anywhere public, so none is invented.
data class PassPage(val number: Int, val rewards: List<PassReward>)

data class SeasonPass(
    val seasonName: String,
    val seasonNumber: Int?,
    val maxLevel: Int?,
    val pages: List<PassPage>
) {
    val rewardCount: Int get() = pages.sumOf { it.rewards.size }

    /** The page list with the profile's claimed offers marked. */
    fun withClaimed(offerIds: Set<String>): SeasonPass = copy(
        pages = pages.map { page ->
            page.copy(rewards = page.rewards.map { reward ->
                reward.copy(claimed = offerIds.contains(reward.offerId))
            })
        }
    )
}

// Another pass he owns, such as the LEGO Pass or the Music Pass.
data class OwnedPass(
    val id: String,
    val name: String,
    val level: Int?,
    val maxLevel: Int?
)

/** The words the Passes screen says. */
object PassesText {
    fun page(number: Int, of: Int): String = "page $number of $of"

    fun battleStars(count: Int): String = "$count Battle Stars"

    fun level(value: Int): String = "Level $value"

    /** `LEGO Pass, level 20 of 29`. */
    fun ownedPass(name: String, level: Int, maxLevel: Int): String =
        "$name, level $level of $maxLevel"

    /** A reward's price: free, or its cost in the offer's own currency. */
    fun price(cost: Int, currency: String, isFree: Boolean): String {
        if (isFree || cost <= 0) return "free"
        val unit = when (currency) {
            "AthenaBattleStar" -> "Battle Stars"
            "" -> "units"
            else -> currency
        }
        return String.format(Locale.US, "%,d %s", cost, unit)
    }
}

/**
 * The season pass payload.
 *
 *   GET https://fnapi.osirion.gg/v1/season-passes/battle-pass?lang=en
 *
 * Each entry is an offer with one or more rewards. The claimed flag comes from
 * the athena profile, never from this payload.
 *
 * This module holds no claim call. A claim spends a Battle Star for good and
 * the route is not proven on season 44.
 */
class SeasonPassPayload(
    private val transport: PartyTransport,
    private val baseUrl: String = DEFAULT_BASE_URL,
    private val userAgent: String = EpicUserAgent.VALUE
) {

    fun battlePassUrl(): String = baseUrl.trimEnd('/') + "/v1/season-passes/battle-pass?lang=en"

    fun listUrl(): String = baseUrl.trimEnd('/') + "/v1/season-passes?lang=en"

    fun battlePass(): SeasonPass? = get(battlePassUrl())?.let { SeasonPasses.parseBattlePass(it) }

    fun passes(): List<OwnedSummary> = get(listUrl())?.let { SeasonPasses.parsePassList(it) }.orEmpty()

    private fun get(url: String): String? {
        val response = try {
            transport.send(
                PartyRequest(
                    method = "GET",
                    url = url,
                    headers = mapOf(
                        "Accept" to "application/json",
                        "User-Agent" to userAgent
                    ),
                    body = null
                )
            )
        } catch (e: Exception) {
            return null
        }
        return if (response.isSuccess) response.body else null
    }

    companion object {
        const val DEFAULT_BASE_URL = "https://fnapi.osirion.gg"
    }
}

// One pass in the passes list.
data class OwnedSummary(
    val id: String,
    val name: String,
    val maxLevel: Int?,
    val seasonNumber: Int?
)

object SeasonPasses {

    /** Read the battle pass payload. The pages keep the payload's own order. */
    fun parseBattlePass(body: String): SeasonPass? {
        val root = runCatching { Json.mapOrNull(Json.parse(body)) }.getOrNull() ?: return null
        val seasonName = Json.text(root["seasonName"]).orEmpty()
        val pagesRaw = Json.listOrNull(root["pages"]) ?: Json.listOrNull(root["rewards"])
        val pages = pagesRaw.orEmpty().mapIndexedNotNull { index, raw ->
            val page = Json.mapOrNull(raw) ?: return@mapIndexedNotNull null
            val entries = Json.listOrNull(page["rewards"])
                ?: Json.listOrNull(page["entries"])
                ?: listOf(raw)
            val rewards = entries.mapNotNull { entry -> reward(entry) }
            val number = Numbers.int(page["page"]) ?: Numbers.int(page["number"]) ?: (index + 1)
            PassPage(number, rewards)
        }
        if (pages.isEmpty()) return null
        return SeasonPass(
            seasonName = seasonName,
            seasonNumber = Numbers.int(root["seasonNumber"]),
            maxLevel = Numbers.int(root["maxLevel"]),
            pages = pages
        )
    }

    private fun reward(raw: Any?): PassReward? {
        val entry = Json.mapOrNull(raw) ?: return null
        val offer = Json.mapOrNull(entry["offer"]).orEmpty()
        val offerId = Json.text(offer["id"]).orEmpty()
        if (offerId.isBlank()) return null
        val items = Json.listOrNull(entry["rewards"]).orEmpty().mapNotNull { Json.mapOrNull(it) }
        val item = items.mapNotNull { Json.mapOrNull(it["item"]) }.firstOrNull()
            ?: Json.mapOrNull(entry["item"])
            ?: emptyMap()
        val type = Json.mapOrNull(item["type"]).orEmpty()
        val set = Json.mapOrNull(item["set"]).orEmpty()
        return PassReward(
            offerId = offerId,
            currency = Json.text(offer["currency"]).orEmpty(),
            cost = Numbers.int(offer["cost"]) ?: 0,
            isFree = offer["isFreeReward"] == true,
            itemName = Json.text(item["name"]).orEmpty(),
            itemDescription = Json.text(item["description"]).orEmpty(),
            templateId = Json.text(type["template"]).orEmpty(),
            setName = Json.text(set["name"]).orEmpty(),
            claimed = false
        )
    }

    /** Read the passes list. Entries without an id and a name are skipped. */
    fun parsePassList(body: String): List<OwnedSummary> {
        val root = runCatching { Json.parse(body) }.getOrNull()
        val entries = Json.listOrNull(root)
            ?: Json.mapOrNull(root)?.let { Json.listOrNull(it["passes"]) ?: Json.listOrNull(it["items"]) }
        return entries.orEmpty().mapNotNull { raw ->
            val entry = Json.mapOrNull(raw) ?: return@mapNotNull null
            val id = Json.text(entry["id"]) ?: Json.text(entry["passType"]) ?: Json.text(entry["type"])
            val name = Json.text(entry["name"]) ?: Json.text(entry["title"]) ?: Json.text(entry["seasonName"])
            if (id.isNullOrBlank() || name.isNullOrBlank()) return@mapNotNull null
            OwnedSummary(
                id = id,
                name = name,
                maxLevel = Numbers.int(entry["maxLevel"]) ?: Numbers.int(entry["max_level"]),
                seasonNumber = Numbers.int(entry["seasonNumber"]) ?: Numbers.int(entry["number"])
            )
        }
    }

    /**
     * A pass he owns an item for. The athena item names the pass and its own
     * season: `AthenaSeason:junoseason08pass_seasonasset` is juno, season 8.
     */
    fun ownedPasses(
        summaries: List<OwnedSummary>,
        seasonItems: List<SeasonItem>
    ): List<OwnedPass> = summaries.mapNotNull { summary ->
        if (summary.id.equals("br", ignoreCase = true)) return@mapNotNull null
        val season = summary.seasonNumber ?: return@mapNotNull null
        val marker = String.format(Locale.US, "%02d", season)
        val item = seasonItems.firstOrNull { item ->
            item.templateId.lowercase(Locale.US).contains(summary.id.lowercase(Locale.US)) &&
                item.templateId.contains(marker)
        } ?: return@mapNotNull null
        val level = item.level ?: return@mapNotNull null
        OwnedPass(
            id = summary.id,
            name = summary.name,
            level = level,
            maxLevel = summary.maxLevel
        )
    }
}
