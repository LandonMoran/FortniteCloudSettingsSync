package com.fortnitecloudsync.locker

import com.fortnitecloudsync.eosparties.Json

// One saved preset from GET /items. `loadoutType` names the schema it belongs
// to, so "Use this preset" knows where its slot list goes.
data class LockerPreset(
    val loadoutType: String,
    val presetIndex: Int,
    val displayName: String,
    val slots: List<LockerSlot>
) {
    val shownName: String get() = displayName.ifBlank { "Preset ${presetIndex + 1}" }
}

/**
 * The Locker service calls the Locker tab makes.
 *
 * Every write follows one rule from the live tests: the service replaces a whole
 * schema, so the group is read first and every other slot goes back unchanged.
 * Only the slot he picked changes.
 */
class LockerService(private val api: LockerApi) {

    /** The active loadout group, one slot list per schema. */
    fun group(): LockerGroup {
        val response = api.request("GET", LockerApi.ACTIVE_LOADOUT_GROUP, null, "reading your locker")
        return LockerGroup.parse(response.body)
    }

    /** His saved presets, from GET /items. */
    fun presets(): List<LockerPreset> {
        val response = api.request("GET", LockerApi.ITEMS, null, "reading your presets")
        val root = runCatching { Json.mapOrNull(Json.parse(response.body)) }.getOrNull() ?: return emptyList()
        return Json.listOrNull(root["loadoutPresets"]).orEmpty().mapNotNull { entry ->
            val preset = Json.mapOrNull(entry) ?: return@mapNotNull null
            val type = Json.text(preset["loadoutType"]).orEmpty()
            if (type.isBlank()) return@mapNotNull null
            val slots = Json.listOrNull(preset["loadoutSlots"]).orEmpty().mapNotNull { item ->
                val slot = Json.mapOrNull(item) ?: return@mapNotNull null
                val template = Json.text(slot["slotTemplate"]).orEmpty()
                if (template.isBlank()) return@mapNotNull null
                LockerSlot(
                    slotTemplate = template,
                    equippedItemId = Json.text(slot["equippedItemId"]).orEmpty(),
                    customizations = Json.listOrNull(slot["itemCustomizations"]).orEmpty().mapNotNull { variant ->
                        val customization = Json.mapOrNull(variant) ?: return@mapNotNull null
                        val channel = Json.text(customization["channelTag"]).orEmpty()
                        if (channel.isBlank()) return@mapNotNull null
                        LockerVariant(channel, Json.text(customization["variantTag"]).orEmpty())
                    }
                )
            }
            LockerPreset(
                loadoutType = type,
                presetIndex = (Json.text(preset["presetIndex"]) ?: "0").toIntOrNull() ?: 0,
                displayName = Json.text(preset["displayName"]).orEmpty(),
                slots = slots
            )
        }
    }

    /**
     * Equip one item into one row. The group is read first, so every other slot
     * in that schema goes back as it was.
     */
    fun equip(kind: LockerSlotKind, row: Int, templateId: String): LockerGroup =
        equipWithStyles(kind, row, templateId, emptyList())

    /** Equip one item and set its styles in the same write. */
    fun equipWithStyles(
        kind: LockerSlotKind,
        row: Int,
        templateId: String,
        variants: List<LockerVariant>
    ): LockerGroup {
        val current = group()
        LockerBackup.save(current)
        val slots = current.changing(kind, row, templateId, variants)
        writeSchema(kind.schema, slots)
        return current.withSchema(kind, slots)
    }

    /** Put one preset's slot list into its schema, whole. */
    fun applyPreset(preset: LockerPreset): LockerGroup {
        LockerBackup.save(group())
        writeSchema(preset.loadoutType, preset.slots)
        return group()
    }

    private fun writeSchema(schema: String, slots: List<LockerSlot>) {
        api.request(
            method = "PUT",
            path = LockerApi.ACTIVE_LOADOUT_GROUP,
            body = LockerGroup.writeBody(schema, slots),
            operation = "saving your locker"
        )
    }
}
