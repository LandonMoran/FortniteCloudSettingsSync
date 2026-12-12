package com.fortnitecloudsync.ui

import com.fortnitecloudsync.data.LockerItemLine
import com.fortnitecloudsync.data.LockerSlotLine
import com.fortnitecloudsync.data.LockerStyleChoice
import com.fortnitecloudsync.locker.CosmeticItem
import com.fortnitecloudsync.locker.LockerGroup
import com.fortnitecloudsync.locker.LockerName
import com.fortnitecloudsync.locker.LockerSlotKind
import com.fortnitecloudsync.locker.LockerSlots
import com.fortnitecloudsync.locker.LockerVariant
import com.fortnitecloudsync.locker.ProfileItem

/** One row per slot group, in the game's own order. */
internal fun lockerSlotLines(group: LockerGroup): List<LockerSlotLine> =
    LockerSlots.all.map { kind ->
        // A slot row says what it holds. Emotes and wraps show the first row;
        // their six or seven rows are on the slot screen.
        val id = group.equipped(kind, 0)
        LockerSlotLine(
            kind.key,
            kind.label,
            if (id.isBlank()) "nothing equipped" else LockerName.tidy(id)
        )
    }

/** The equipped name of one row of one slot. */
internal fun lockerEquippedName(group: LockerGroup, kind: LockerSlotKind, row: Int): String {
    val id = group.equipped(kind, row)
    return if (id.isBlank()) "nothing equipped" else LockerName.tidy(id)
}

/** The row labels of a slot that holds more than one row. */
internal fun lockerRowLabels(kind: LockerSlotKind): List<String> =
    if (kind.rows > 1) {
        kind.slots.indices.map { LockerName.slotLabel(kind.slotTemplate(it)) }
    } else {
        emptyList()
    }

/** The owned items of one slot, filtered by the search words, sorted by name. */
internal fun lockerItemLines(
    kind: LockerSlotKind,
    owned: List<CosmeticItem>,
    profile: Map<String, ProfileItem>?,
    query: String
): List<LockerItemLine> {
    val q = query.trim()
    return owned
        .filter { kind.fits(it.templateId) }
        .filter { q.isBlank() || LockerName.tidy(it.templateId).contains(q, ignoreCase = true) }
        .map { item ->
            val record = profile?.get(item.templateId)
            LockerItemLine(
                templateId = item.templateId,
                name = LockerName.tidy(item.templateId),
                archived = record?.archived == true,
                hasStyles = record != null && record.variants.any { it.owned.size > 1 }
            )
        }
        .sortedBy { it.name }
}

/** How many items the profile marks archived. */
internal fun lockerArchivedCount(profile: Map<String, ProfileItem>?): Int =
    profile?.values?.count { it.archived } ?: 0

/** Every owned style tag of one item, with the tag now on marked. */
internal fun lockerStyleChoices(
    record: ProfileItem?,
    current: (String) -> String?
): List<LockerStyleChoice> =
    record?.variants.orEmpty().flatMap { variant ->
        variant.owned.map { tag ->
            LockerStyleChoice(
                channel = variant.channel,
                tag = tag,
                selected = current(variant.channel) == tag
            )
        }
    }

/** The customizations on the other channels, which a style change keeps. */
internal fun lockerKeptVariants(
    group: LockerGroup,
    kind: LockerSlotKind,
    row: Int,
    channel: String
): List<LockerVariant> =
    group.slotsFor(kind)
        .firstOrNull { it.slotTemplate == kind.slotTemplate(row) }
        ?.customizations.orEmpty()
        .filter { it.channelTag != channel }

/** The style tag now on one channel of the equipped item, or null. */
internal fun lockerCurrentStyle(
    group: LockerGroup,
    kind: LockerSlotKind,
    templateId: String,
    row: Int,
    channel: String
): String? {
    val slot = group.slotsFor(kind).firstOrNull { it.slotTemplate == kind.slotTemplate(row) }
    if (slot == null || !slot.equippedItemId.equals(templateId, ignoreCase = true)) return null
    return slot.customizations.firstOrNull { it.channelTag == channel }?.variantTag
}

/** What the tab says after a batch unarchive. */
internal fun lockerUnarchivedSentence(count: Int): String =
    if (count == 1) "One item is unarchived." else "$count items are unarchived."
