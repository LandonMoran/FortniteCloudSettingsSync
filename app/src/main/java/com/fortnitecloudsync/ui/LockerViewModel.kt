package com.fortnitecloudsync.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fortnitecloud.epic.EPIC_CLIENT_ID
import com.fortnitecloud.epic.EPIC_CLIENT_SECRET
import com.fortnitecloudsync.data.LockerItemLine
import com.fortnitecloudsync.data.LockerPresetLine
import com.fortnitecloudsync.data.LockerSlotLine
import com.fortnitecloudsync.data.LockerStyleChoice
import com.fortnitecloudsync.data.LockerUiState
import com.fortnitecloudsync.data.Session
import com.fortnitecloudsync.eosparties.UrlConnectionTransport
import com.fortnitecloudsync.locker.AthenaProfile
import com.fortnitecloudsync.locker.ConnectToken
import com.fortnitecloudsync.locker.CosmeticItem
import com.fortnitecloudsync.locker.LockerApi
import com.fortnitecloudsync.locker.LockerCatalog
import com.fortnitecloudsync.locker.LockerException
import com.fortnitecloudsync.locker.LockerGroup
import com.fortnitecloudsync.locker.LockerName
import com.fortnitecloudsync.locker.LockerPreset
import com.fortnitecloudsync.locker.LockerService
import com.fortnitecloudsync.locker.LockerSlotKind
import com.fortnitecloudsync.locker.LockerSlots
import com.fortnitecloudsync.locker.LockerVariant
import com.fortnitecloudsync.locker.ProfileItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * The Locker tab.
 *
 * The loadout group and the presets are read when the tab opens. The owned
 * cosmetics and the athena profile are read the first time a slot opens,
 * because they are 34 pages and a full profile. All of it is kept for the
 * session; Refresh reads it again. Nothing polls.
 */
class LockerViewModel(application: Application) : AndroidViewModel(application) {

    private val _state = MutableStateFlow(LockerUiState())
    val state: StateFlow<LockerUiState> = _state.asStateFlow()

    private val transport = UrlConnectionTransport()
    private val connect = ConnectToken(
        transport = transport,
        clientId = EPIC_CLIENT_ID,
        clientSecret = EPIC_CLIENT_SECRET
    )

    private var group: LockerGroup = LockerGroup.EMPTY
    private var presets: List<LockerPreset> = emptyList()
    private var cosmetics: List<CosmeticItem>? = null
    private var profile: MutableMap<String, ProfileItem>? = null
    private var noticeSeq = 0L

    /** Say one sentence once. The screen says it as soon as [LockerUiState.noticeId] changes. */
    private fun speak(sentence: String) {
        noticeSeq += 1
        _state.value = _state.value.copy(notice = sentence, noticeId = noticeSeq)
    }

    private fun accountId(): String? = Session.accountId()

    /** A fresh locker token for this call. Null means nothing can be sent. */
    private fun token(): String? {
        val epic = Session.epicToken()
        if (epic.isNullOrBlank()) {
            speak(Session.lastFailureSentence() ?: "Please sign in again.")
            return null
        }
        return try {
            connect.validToken(epic)
        } catch (e: LockerException) {
            speak(e.speakable)
            null
        }
    }

    private fun api(account: String, bearer: String): LockerApi =
        LockerApi(transport, { bearer }, account)

    // Reading -----------------------------------------------------------------

    fun load() {
        if (_state.value.loaded || _state.value.busy) return
        refresh()
    }

    /** Read the group and the presets again. The item list follows on its own. */
    fun refresh() {
        val account = accountId() ?: run {
            speak("Please sign in again.")
            return
        }
        _state.value = _state.value.copy(busy = true)
        viewModelScope.launch {
            val bearer = withContext(Dispatchers.IO) { token() }
            if (bearer == null) {
                _state.value = _state.value.copy(busy = false)
                return@launch
            }
            val service = LockerService(api(account, bearer))
            try {
                val fresh = withContext(Dispatchers.IO) {
                    service.group() to service.presets()
                }
                group = fresh.first
                presets = fresh.second
                cosmetics = null
                profile = null
                _state.value = _state.value.copy(
                    loaded = true,
                    busy = false,
                    slots = slotLines(),
                    presets = presets.map { LockerPresetLine(it.presetIndex, it.shownName) }
                )
                val open = _state.value.openKey
                if (open != null) ensureSlotItems(LockerSlots.byKey(open))
            } catch (e: LockerException) {
                _state.value = _state.value.copy(busy = false)
                speak(e.speakable)
            } catch (e: Exception) {
                _state.value = _state.value.copy(busy = false)
                speak("I could not read your locker. Check your connection.")
            }
        }
    }

    private fun slotLines(): List<LockerSlotLine> = LockerSlots.all.map { kind ->
        // A slot row says what it holds. Emotes and wraps show the first row;
        // their six or seven rows are on the slot screen.
        val id = group.equipped(kind, 0)
        LockerSlotLine(kind.key, kind.label, if (id.isBlank()) "nothing" else LockerName.tidy(id))
    }

    // One slot ----------------------------------------------------------------

    fun openSlot(key: String) {
        val kind = LockerSlots.byKey(key) ?: return
        _state.value = _state.value.copy(
            openKey = kind.key,
            openLabel = kind.label,
            openEquipped = equippedName(kind, 0),
            row = 0,
            rows = if (kind.rows > 1) kind.slots.indices.map { LockerName.slotLabel(kind.slotTemplate(it)) } else emptyList(),
            query = "",
            stylesFor = null,
            styles = emptyList()
        )
        ensureSlotItems(kind)
    }

    fun closeSlot() {
        _state.value = _state.value.copy(
            openKey = null,
            openLabel = "",
            openEquipped = "",
            rows = emptyList(),
            items = emptyList(),
            stylesFor = null,
            styles = emptyList()
        )
    }

    fun pickRow(row: Int) {
        val kind = openKind() ?: return
        val chosen = row.coerceIn(0, kind.rows - 1)
        _state.value = _state.value.copy(row = chosen, openEquipped = equippedName(kind, chosen))
        rebuildItems()
    }

    fun query(text: String) {
        _state.value = _state.value.copy(query = text)
        rebuildItems()
    }

    private fun openKind(): LockerSlotKind? = _state.value.openKey?.let { LockerSlots.byKey(it) }

    private fun equippedName(kind: LockerSlotKind, row: Int): String {
        val id = group.equipped(kind, row)
        return if (id.isBlank()) "nothing" else LockerName.tidy(id)
    }

    /** Read the owned items and the profile once, then show this slot's list. */
    private fun ensureSlotItems(kind: LockerSlotKind?) {
        if (kind == null) return
        if (cosmetics != null && profile != null) {
            rebuildItems()
            return
        }
        val account = accountId() ?: return
        _state.value = _state.value.copy(itemsBusy = true)
        viewModelScope.launch {
            val bearer = withContext(Dispatchers.IO) { token() }
            if (bearer == null) {
                _state.value = _state.value.copy(itemsBusy = false)
                return@launch
            }
            try {
                val loaded = withContext(Dispatchers.IO) {
                    val items = LockerCatalog(api(account, bearer)).all()
                    val itemsProfile = AthenaProfile(transport, { bearer }, account).items()
                    items to itemsProfile
                }
                cosmetics = loaded.first
                profile = loaded.second.toMutableMap()
                rebuildItems()
            } catch (e: LockerException) {
                _state.value = _state.value.copy(itemsBusy = false)
                speak(e.speakable)
            } catch (e: Exception) {
                _state.value = _state.value.copy(itemsBusy = false)
                speak("I could not read what you own. Check your connection.")
            }
        }
    }

    private fun rebuildItems() {
        val kind = openKind() ?: return
        val owned = cosmetics ?: return
        val q = _state.value.query.trim()
        val items = owned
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
        _state.value = _state.value.copy(
            items = items,
            itemsBusy = false,
            archivedCount = profile?.values?.count { it.archived } ?: 0
        )
    }

    // Writing -----------------------------------------------------------------

    /** One tap equips the item. A cosmetic is not destructive, so it asks nothing. */
    fun equip(templateId: String) {
        val kind = openKind() ?: return
        val row = _state.value.row
        val account = accountId() ?: return
        val name = LockerName.tidy(templateId)
        viewModelScope.launch {
            val bearer = withContext(Dispatchers.IO) { token() } ?: return@launch
            try {
                val updated = withContext(Dispatchers.IO) {
                    LockerService(api(account, bearer)).equip(kind, row, templateId)
                }
                group = updated
                _state.value = _state.value.copy(
                    slots = slotLines(),
                    openEquipped = equippedName(kind, row)
                )
                speak("Equipped $name.")
            } catch (e: LockerException) {
                speak(e.speakable)
            } catch (e: Exception) {
                speak("I could not equip that. Check your connection.")
            }
        }
    }

    fun openStyles(templateId: String) {
        val kind = openKind() ?: return
        val record = profile?.get(templateId)
        val choices = record?.variants.orEmpty().flatMap { variant ->
            variant.owned.map { tag ->
                LockerStyleChoice(
                    channel = variant.channel,
                    tag = tag,
                    selected = currentStyle(kind, templateId, variant.channel) == tag
                )
            }
        }
        if (choices.isEmpty()) {
            speak("That item has no styles.")
            return
        }
        _state.value = _state.value.copy(
            stylesFor = templateId,
            stylesForName = LockerName.tidy(templateId),
            styles = choices
        )
    }

    fun closeStyles() {
        _state.value = _state.value.copy(stylesFor = null, styles = emptyList())
    }

    /** Pick one style tag. The other channels on the item are kept. */
    fun chooseStyle(channel: String, tag: String) {
        val kind = openKind() ?: return
        val templateId = _state.value.stylesFor ?: return
        val account = accountId() ?: return
        val row = _state.value.row
        val kept = group.slotsFor(kind)
            .firstOrNull { it.slotTemplate == kind.slotTemplate(row) }
            ?.customizations.orEmpty()
            .filter { it.channelTag != channel }
        val variants = kept + LockerVariant(channel, tag)
        val name = LockerName.tidy(templateId)
        viewModelScope.launch {
            val bearer = withContext(Dispatchers.IO) { token() } ?: return@launch
            try {
                val updated = withContext(Dispatchers.IO) {
                    LockerService(api(account, bearer)).equipWithStyles(kind, row, templateId, variants)
                }
                group = updated
                _state.value = _state.value.copy(
                    slots = slotLines(),
                    openEquipped = equippedName(kind, row),
                    styles = _state.value.styles.map { choice ->
                        choice.copy(selected = choice.tag == tag)
                    }
                )
                speak("Style $tag is on $name.")
            } catch (e: LockerException) {
                speak(e.speakable)
            } catch (e: Exception) {
                speak("I could not set that style. Check your connection.")
            }
        }
    }

    private fun currentStyle(kind: LockerSlotKind, templateId: String, channel: String): String? {
        val slot = group.slotsFor(kind).firstOrNull { it.slotTemplate == kind.slotTemplate(_state.value.row) }
        if (slot == null || !slot.equippedItemId.equals(templateId, ignoreCase = true)) return null
        return slot.customizations.firstOrNull { it.channelTag == channel }?.variantTag
    }

    /** Put one saved preset's whole slot list back. */
    fun usePreset(index: Int) {
        val preset = presets.getOrNull(index) ?: return
        val account = accountId() ?: return
        val name = preset.shownName
        viewModelScope.launch {
            val bearer = withContext(Dispatchers.IO) { token() } ?: return@launch
            try {
                val updated = withContext(Dispatchers.IO) {
                    LockerService(api(account, bearer)).applyPreset(preset)
                }
                group = updated
                _state.value = _state.value.copy(slots = slotLines())
                val kind = openKind()
                if (kind != null) _state.value = _state.value.copy(openEquipped = equippedName(kind, _state.value.row))
                speak("Preset $name is equipped.")
            } catch (e: LockerException) {
                speak(e.speakable)
            } catch (e: Exception) {
                speak("I could not equip that preset. Check your connection.")
            }
        }
    }

    // Archived -----------------------------------------------------------------

    /** Unarchive one item with the batch call, for one id. */
    fun unarchive(templateId: String) {
        val record = profile?.get(templateId) ?: return
        val name = LockerName.tidy(templateId)
        unarchiveIds(listOf(record.itemId), if (record.itemId.isBlank()) "That item has no id to unarchive." else null) {
            speak("Unarchived $name.")
        }
    }

    /** Unarchive every archived item in one batch call. */
    fun unarchiveAll() {
        val ids = profile?.values.orEmpty().filter { it.archived }.map { it.itemId }.filter { it.isNotBlank() }
        if (ids.isEmpty()) {
            speak("You have no archived items.")
            return
        }
        val count = ids.size
        unarchiveIds(ids, null) {
            speak(if (count == 1) "Unarchived one item." else "Unarchived $count items.")
        }
    }

    private fun unarchiveIds(ids: List<String>, refusal: String?, done: () -> Unit) {
        val account = accountId() ?: return
        if (ids.isEmpty()) {
            refusal?.let { speak(it) }
            return
        }
        val chosen = ids.toSet()
        viewModelScope.launch {
            val bearer = withContext(Dispatchers.IO) { token() } ?: return@launch
            try {
                withContext(Dispatchers.IO) {
                    AthenaProfile(transport, { bearer }, account).unarchive(ids)
                }
                profile = profile?.mapValues { (_, item) ->
                    if (item.itemId in chosen) item.copy(archived = false) else item
                }?.toMutableMap()
                rebuildItems()
                done()
            } catch (e: LockerException) {
                speak(e.speakable)
            } catch (e: Exception) {
                speak("I could not unarchive that. Check your connection.")
            }
        }
    }
}
