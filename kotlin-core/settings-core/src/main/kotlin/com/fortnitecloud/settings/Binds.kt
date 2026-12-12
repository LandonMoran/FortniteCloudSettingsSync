/**
 * Keyboard and mouse bindings and mouse sensitivity, as the settings editor shows them.
 *
 * A line-for-line port of `fa11y_settings/client_settings_binds.py`. Bindings live in
 * UserBindingsPerSubGame, a map from game mode to a list of FortActionKeyMapping. An action with an
 * axis appears once per direction, told apart by InputScale, and "None" means no key. The game also
 * keeps actions its keyboard menu never shows, such as Reset Camera, which is listed first under
 * Camera; the gyro actions come last.
 */
package com.fortnitecloud.settings

import java.math.BigDecimal
import java.math.RoundingMode

/** One sensitivity row: its key, label, the settings it is stored in, and the menu's range. */
data class SensSpec(
    val key: String,
    val label: String,
    val props: List<String>,
    val factor: Double,
    val low: Double,
    val high: Double,
)

object SettingsBinds {
    const val BIND = "bind"
    const val SENS = "sens"
    const val BINDINGS = "UserBindingsPerSubGame"
    const val MENU_LIST = "ESubGame::Athena"
    const val SHARED_LIST = "ESubGame::Invalid"
    const val UNBOUND = "None"

    /** key, label, stored properties, menu percent per stored unit, lowest, highest. */
    val SENSITIVITY: List<SensSpec> = listOf(
        SensSpec("x", "X-Axis Sensitivity", listOf("MouseSensitivityX", "UpgradedMouseSensitivityX"), 400.0, 0.01, 1000.0),
        SensSpec("y", "Y-Axis Sensitivity", listOf("MouseSensitivityY", "UpgradedMouseSensitivityY"), 400.0, 0.01, 1000.0),
        SensSpec("targeting", "Targeting Sensitivity", listOf("TargetingSlow"), 100.0, 0.01, 1000.0),
        SensSpec("scope", "Scope Sensitivity", listOf("ScopedSlow"), 100.0, 0.01, 1000.0),
    )

    val SENS_DESCRIPTIONS: Map<String, String> = linkedMapOf(
        "x" to "Mouse sensitivity left and right, in percent, from 0.01 to 1000. Low values suit high-DPI mice.",
        "y" to "Mouse sensitivity up and down, in percent, from 0.01 to 1000. Low values suit high-DPI mice.",
        "targeting" to "Mouse sensitivity while aiming down sights, as a percent of the normal sensitivity.",
        "scope" to "Mouse sensitivity while looking through a scope, as a percent of the normal sensitivity.",
    )

    /**
     * Key names Fortnite stores (Unreal's FKey names) and how to say them. Escape is left out: the
     * game uses it to leave menus.
     */
    val KEYS: List<Pair<String, String>> = buildList {
        for (c in 'A'..'Z') add(c.toString() to c.toString())
        val numberWords = listOf("Zero", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine")
        numberWords.forEachIndexed { i, w -> add(w to i.toString()) }
        for (i in 1..12) add("F$i" to "F$i")
        addAll(
            listOf(
                "SpaceBar" to "Space", "Enter" to "Enter", "Tab" to "Tab", "BackSpace" to "Backspace",
                "CapsLock" to "Caps Lock", "LeftShift" to "Left Shift", "RightShift" to "Right Shift",
                "LeftControl" to "Left Control", "RightControl" to "Right Control", "LeftAlt" to "Left Alt",
                "RightAlt" to "Right Alt", "Tilde" to "Grave accent", "Hyphen" to "Minus", "Equals" to "Equals",
                "LeftBracket" to "Left bracket", "RightBracket" to "Right bracket", "Backslash" to "Backslash",
                "Semicolon" to "Semicolon", "Apostrophe" to "Apostrophe", "Comma" to "Comma", "Period" to "Period",
                "Slash" to "Slash", "Insert" to "Insert", "Delete" to "Delete", "Home" to "Home", "End" to "End",
                "PageUp" to "Page Up", "PageDown" to "Page Down", "Up" to "Up Arrow", "Down" to "Down Arrow",
                "Left" to "Left Arrow", "Right" to "Right Arrow",
            )
        )
        numberWords.forEachIndexed { i, w -> add("NumPad$w" to "Numpad $i") }
        addAll(
            listOf(
                "Multiply" to "Numpad Multiply", "Add" to "Numpad Plus", "Subtract" to "Numpad Minus",
                "Decimal" to "Numpad Decimal", "Divide" to "Numpad Divide", "NumLock" to "Num Lock",
                "ScrollLock" to "Scroll Lock", "Pause" to "Pause",
                "LeftMouseButton" to "Left Mouse Button", "RightMouseButton" to "Right Mouse Button",
                "MiddleMouseButton" to "Middle Mouse Button", "ThumbMouseButton" to "Mouse Button 4",
                "ThumbMouseButton2" to "Mouse Button 5", "MouseScrollUp" to "Mouse Wheel Up",
                "MouseScrollDown" to "Mouse Wheel Down",
            )
        )
    }

    val KEY_LABELS: Map<String, String> = buildMap {
        putAll(KEYS)
        put(UNBOUND, "Not bound")
        put("Escape", "Escape")
    }

    /**
     * Actions Fortnite's Keyboard Controls menu leaves out (checked against 42.40's menu): Reset
     * Camera goes first under Camera, the gyro actions last.
     */
    const val CAMERA_HEADING = "Camera"
    const val GYRO_HEADING = "Gyro Aiming"

    val CAMERA: Map<String, String> = linkedMapOf("GamepadResetCamera" to "Reset Camera")

    val GYRO: Map<String, String> = linkedMapOf(
        "GamepadGyroModifier" to "Gyro Modifier",
        "GamepadResetCameraGyroModifier" to "Gyro Modifier: Reset Camera",
        "GamepadToggleHarvestGyroModifier" to "Gyro Modifier: Toggle Harvesting Tool",
        "GamepadToggleCrouchGyroModifier" to "Gyro Modifier: Toggle Crouch",
    )

    /**
     * Actions left off this list: forced walking and jogging speeds, and the look axes, which have
     * their own Turning rows.
     */
    val LEFT_OUT: Set<String> = setOf(
        "ForceJogToggle", "ForceJogHold", "ForceWalkToggle", "ForceWalkHold", "Turn", "LookUp",
    )

    val NOTES: Map<String, String> = linkedMapOf(
        "GamepadResetCamera" to "Levels the camera with the horizon. With Reset Camera Axes on the Controller tab set to Yaw " +
            "or Both, it also turns the camera the way you are moving: hold Move Backward and press " +
            "it to look behind you.",
    )

    const val GYRO_NOTE = "Used with motion aiming, on controllers that have it."

    /** Menu names for actions, keyed by (ActionName, InputScale) where an axis has two directions. */
    val LABELS: List<Pair<Any, String>> = buildList {
        add(("MoveForward" to 1.0) to "Move Forward")
        add(("MoveForward" to -1.0) to "Move Backward")
        add(("MoveRight" to -1.0) to "Move Left")
        add(("MoveRight" to 1.0) to "Move Right")
        addAll(
            listOf(
                "Jump" to "Jump", "Sprint" to "Sprint", "AutoRun" to "Auto Run", "Crouch" to "Crouch",
                "Fire" to "Weapon Primary (Fire)", "Target" to "Weapon Secondary (Aim)", "Reload" to "Reload",
                "Use" to "Interact",
                "HotbarKey1" to "Pickaxe (Press) / Gizmos (Hold)", "HotbarKey2" to "Weapon Slot 1",
                "HotbarKey3" to "Weapon Slot 2",
                "HotbarKey4" to "Weapon Slot 3", "HotbarKey5" to "Weapon Slot 4", "HotbarKey6" to "Weapon Slot 5",
                "HotbarKeyPocket" to "Pocket Slot", "CrouchWhileBuilding" to "Crouch While Building (Tap) / Slide (Hold)",
                "HotbarKeyF1" to "Wall", "HotbarKeyF2" to "Floor", "HotbarKeyF3" to "Stairs", "HotbarKeyF4" to "Roof",
                "HotbarKeyF5" to "Trap", "BuildConfirm" to "Place Building",
                "PerformBuildingImprovementInteraction" to "Repair / Upgrade",
                "RotatePrimitiveClockwise" to "Rotate Building",
                "ChangeMaterial" to "Change Building Material", "PerformBuildingEditInteraction" to "Building Edit",
                "CrouchWhileEditing" to "Crouch While Editing (Tap) / Slide (Hold)",
                "EditSelect" to "Select Building Edit",
                "BuildingEditReset" to "Reset Building Edit", "PerformBuildingResetInteraction" to "Reset Building",
                "HotbarKeySimpleBuild1" to "Simple Build Primary (Traversal)",
                "HotbarKeySimpleBuild2" to "Simple Build Secondary (Wall)",
                "ChangeMaterialSimpleBuild" to "Simple Build Change Material",
                "PlaceMapMarkerInWorld" to "Place Marker (Tap) / Squad Comms (Hold)",
                "PlaceEnemyMarkerInWorld" to "Place Enemy Marker",
                "PushToTalk" to "Push to Talk", "SquadQuickChatPicker" to "Squad Requests",
                "chat" to "Toggle Text Chat",
                "EmotePicker" to "Emote", "ReplayLastEmote" to "Repeat Last Emote",
                "TogglePickAxe" to "Toggle Pickaxe (Press) / Gizmos (Hold)", "TrapPicker" to "Trap Equip / Picker",
                "SwitchQuickbar" to "Switch Mode", "SlotUp" to "Slot Up", "SlotDown" to "Slot Down",
                "PickerPreviousWheel" to "Previous Picker Wheel", "PickerNextWheel" to "Next Picker Wheel",
                "ToggleCursorMode" to "Cursor Mode", "ToggleFullscreenMap" to "Toggle Map",
                "ToggleInventory" to "Toggle Inventory",
                "OpenQuests" to "Open Quests", "ToggleQuestVOMute" to "Toggle Quest VO Mute",
                "DBNOCarryHoist" to "DBNO Carry", "DBNOCarryDrop" to "DBNO Place",
                "AlternateInteractCarry" to "Reboot Teammate / Object Carry / Sidegrade",
                "AlternateInteractPlace" to "Object Place",
                "OpenAugmentSelection" to "Open Augment Select", "AugmentReroll" to "Augment Reroll",
                "AugmentSelectionViewSwap" to "Augment View Swap",
            )
        )
        for (i in 1..8) add("LockerEmote$i" to "Locker Emote Slot $i")
        addAll(CAMERA.entries.map { it.key to it.value })
        addAll(GYRO.entries.map { it.key to it.value })
    }

    private val labelGrid: Map<Pair<String, Double>, String> = buildMap {
        for ((k, v) in LABELS) if (k is Pair<*, *>) put(k as Pair<String, Double>, v)
    }

    private val labelSingle: Map<String, String> = buildMap {
        for ((k, v) in LABELS) if (k is String) put(k, v)
    }

    /** Fortnite's internal group names and code names, as the menu's section headings. */
    val GROUPS: List<Pair<String, String>> = listOf(
        "Movement" to "Movement", "AllModes" to "Movement and General", "Combat" to "Combat",
        "CombatAndBuilding" to "Combat", "CombatAndAthenaLTMAbilities" to "Combat",
        "CombatBuildingAndAthenaLTMAbilities" to "Combat and Building", "Building" to "Building",
        "Edit" to "Editing",
        "SimpleBuild" to "Simple Build", "Picker" to "Picker Wheels", "Other" to "Communication, Emotes and Menus",
        "DBNOCarry" to "Carrying Players", "InteractionStart" to "Carrying Objects",
        "InteractionStop" to "Carrying Objects",
        "PlayerAugments" to "Augments", "RemoteControl" to "Falcon Scout", "Riding" to "Riding",
        "Dagwood" to "Vehicles - Cars", "Dirtbike" to "Vehicles - Dirt Bike", "Sportbike" to "Vehicles - Sport Bike",
        "Nevada" to "Vehicles - UFO", "Tank" to "Vehicles - Tank", "Rock" to "Vehicles - Rocket Racing",
        "Biplane" to "Vehicles - X-4 Stormwing", "Ostrich" to "Vehicles - B.R.U.T.E.",
        "Meatball" to "Vehicles - Motorboat",
        "Hoagie" to "Vehicles - Choppa", "ShoppingCart" to "Vehicles - Shopping Cart",
        "Cannon" to "Vehicles - Pirate Cannon",
        "GolfCart" to "Vehicles - ATK", "QuadCrasher" to "Vehicles - Quadcrasher",
        "Hamsterball" to "Vehicles - Baller",
        "Jackal" to "Vehicles - Hoverboard", "Tether" to "Tether", "AthenaLTMAbilities" to "Limited Time Modes",
        "Creative" to "Creative",
    )

    val SENS_PROPERTIES: Set<String> = SENSITIVITY.flatMap { it.props }.toSet()

    // Shared field helpers ---------------------------------------------------------------------

    /** The property with this name, or a NoSuchElementException as Python's `next()` raises. */
    internal fun field(struct: Any?, name: String): Prop {
        val props = (struct as Struct).props as? List<*> ?: throw ClassCastException("struct has no property list")
        return props.filterIsInstance<Prop>().first { it.name.text == name }
    }

    /** The struct properties, as the mutable list the Python module edits in place. */
    @Suppress("UNCHECKED_CAST")
    internal fun props(struct: Struct): MutableList<Prop> =
        struct.props as? MutableList<Prop> ?: throw ClassCastException("struct has no property list")

    internal fun scaleOf(value: Any?): Double =
        if (value is Int || value is Long || value is Double || value is Float) pyStr(value).toDouble() else 1.0

    /** The bind lists by game mode. */
    internal fun lists(save: Save): MutableMap<String, MutableList<Any?>> {
        val prop = save.get(BINDINGS)
        val map = prop?.value as? MapValue ?: return mutableMapOf()
        val out = mutableMapOf<String, MutableList<Any?>>()
        for ((sub, value) in map.items) {
            if (value is Struct) {
                val items = (value.props as? List<*>)?.filterIsInstance<Prop>()?.firstOrNull()?.value as? Array
                // The parsed items are a mutable list, so the turning rows can add and remove entries
                // in place, as the Python module does.
                @Suppress("UNCHECKED_CAST")
                val list = items?.items as? MutableList<Any?>
                // An existing but empty list stays in the map, as it does in Python: the turn
                // rows add their entry to it.
                if (list != null) out[pyStr(sub)] = list
            }
        }
        return out
    }

    fun bindId(action: String, scale: Double, slot: Int): String = "$action@${pyG(scale)}#$slot"

    fun parseBindId(key: String): Triple<String, Double, Int> {
        val match = Regex("(.+)@(-?[0-9.]+)#([12])").matchEntire(key)
            ?: throw SettingsValueError("Unknown setting.")
        return Triple(match.groupValues[1], match.groupValues[2].toDouble(), match.groupValues[3].toInt())
    }

    private fun matching(save: Save, action: String, scale: Double): List<Struct> {
        val lists = lists(save)
        val out = mutableListOf<Struct>()
        for (sub in listOf(MENU_LIST, SHARED_LIST)) {
            for (item in lists[sub] ?: continue) {
                if (pyStr(field(item, "ActionName").value) == action &&
                    scaleOf(field(item, "InputScale").value) == scale
                ) {
                    out.add(item as Struct)
                }
            }
        }
        return out
    }

    private fun keyProp(item: Struct, slot: Int): Prop =
        field(field(item, "KeyBind$slot").value, "KeyName")

    fun currentKey(save: Save, action: String, scale: Double, slot: Int): String? {
        for (item in matching(save, action, scale)) return pyStr(keyProp(item, slot).value)
        return null
    }

    fun actionLabel(action: String, scale: Double): String {
        for (row in SettingsTurning.DIRECTIONS) {
            if (action == row.axis && Math.copySign(1.0, scale) == row.sign) return row.label
        }
        val label = labelGrid[action to scale] ?: labelSingle[action]
        if (label != null && label.isNotEmpty()) return label
        val words = SettingsCatalog.splitWords(action.replace('.', ' '))
        return words + if (scale < 0) " (reverse)" else ""
    }

    /** The section the game's own grouping puts an action in. Keys only clash within one. */
    private fun headingOf(item: Struct): String =
        groupHeading(pyStr(field(item, "ActionGroup").value).split("::").last())

    /**
     * Actions in mine's section that also use the key in mine's slot: other actions in either
     * slot, and mine in its other slot.
     */
    fun usersOf(
        items: List<Any?>,
        mine: Struct,
        slot: Int,
        label: ((Any?) -> String)? = null,
    ): List<String> {
        val nameOf = label ?: { i: Any? ->
            actionLabel(pyStr(field(i, "ActionName").value), scaleOf(field(i, "InputScale").value))
        }
        val key = pyStr(keyProp(mine, slot).value)
        if (key.isEmpty() || key == UNBOUND) return emptyList()

        fun ident(item: Any?): Pair<String, Double> =
            pyStr(field(item, "ActionName").value) to Math.copySign(1.0, scaleOf(field(item, "InputScale").value))

        val out = mutableListOf<String>()
        for (item in items) {
            if (ident(item).first in LEFT_OUT - setOf("Turn", "LookUp") || headingOf(item as Struct) != headingOf(mine)) {
                continue
            }
            val slots = if (ident(item) == ident(mine)) listOf(3 - slot) else listOf(1, 2)
            if (slots.any { pyStr(keyProp(item, it).value) == key } && nameOf(item) !in out) {
                out.add(nameOf(item))
            }
        }
        return out
    }

    fun groupHeading(group: String): String {
        for ((prefix, heading) in GROUPS) if (group == prefix) return heading
        for ((prefix, heading) in GROUPS) if (group.startsWith(prefix)) return heading
        return SettingsCatalog.splitWords(group)
    }

    /** Python's `KEY_LABELS.get(name or UNBOUND, name or '')`: an empty name means not bound. */
    fun keyLabel(name: String?): String {
        val chosen = if (name.isNullOrEmpty()) UNBOUND else name
        return KEY_LABELS[chosen] ?: chosen
    }

    /**
     * A key row's control: a button that waits for a key or mouse button and shows the key's name.
     * The window sends back the Fortnite name of what was pressed.
     */
    fun keyFields(current: String?): Map<String, Any?> = linkedMapOf(
        "kind" to "keybind",
        "capture" to "key",
        // Python's `current or UNBOUND`: an empty key name counts as no key.
        "value" to (if (current.isNullOrEmpty()) UNBOUND else current),
        "display" to keyLabel(current),
    )

    /**
     * The menu list's actions, two key rows each, grouped under the menu's headings: Camera first,
     * Gyro Aiming last.
     */
    fun bindGroups(save: Save): List<Pair<String, List<LinkedHashMap<String, Any?>>>> {
        val groups = linkedMapOf<String, MutableList<LinkedHashMap<String, Any?>>>()
        val seen = mutableSetOf<Pair<String, Double>>()
        for (item in lists(save)[MENU_LIST] ?: emptyList<Any?>()) {
            val struct = item as Struct
            val action = pyStr(field(struct, "ActionName").value)
            val scale = scaleOf(field(struct, "InputScale").value)
            if (action to scale in seen || action in LEFT_OUT) continue
            seen.add(action to scale)
            val heading = when {
                action in CAMERA -> CAMERA_HEADING
                action in GYRO -> GYRO_HEADING
                else -> groupHeading(pyStr(field(struct, "ActionGroup").value).split("::").last())
            }
            val label = actionLabel(action, scale)
            val note = if (action in GYRO) GYRO_NOTE else NOTES[action] ?: ""
            for (slot in listOf(1, 2)) {
                val key = pyStr(keyProp(struct, slot).value)
                val row = linkedMapOf<String, Any?>(
                    "id" to "$BIND/${bindId(action, scale, slot)}",
                    "section" to BIND,
                    "key" to bindId(action, scale, slot),
                    "label" to if (slot == 1) label else "$label, second key",
                    "description" to if (slot == 1) note else "",
                    "show_description" to (note.isNotEmpty() && slot == 1),
                )
                row.putAll(keyFields(key))
                row["default"] = null
                groups.getOrPut(heading) { mutableListOf() }.add(row)
            }
        }
        val camera = groups.remove(CAMERA_HEADING)
        val gyro = groups.remove(GYRO_HEADING)
        return (if (camera != null) listOf(CAMERA_HEADING to camera) else emptyList()) +
            groups.entries.map { it.key to it.value.toList() } +
            (if (gyro != null) listOf(GYRO_HEADING to gyro) else emptyList())
    }

    fun bindLabel(key: String): String {
        val (action, scale, slot) = parseBindId(key)
        val label = actionLabel(action, scale)
        return if (slot == 1) label else "$label, second key"
    }

    fun applyBind(save: Save, key: String, value: Any?): String {
        val (action, scale, slot) = parseBindId(key)
        val name = pyStr(value ?: "").trim().ifEmpty { UNBOUND }
        val items = matching(save, action, scale)
        if (items.isEmpty()) throw SettingsValueError("Unknown setting.")
        val allowed = KEY_LABELS.keys + items.map { pyStr(keyProp(it, slot).value) }
        if (name !in allowed) throw SettingsValueError("That isn't one of the keys.")
        for (item in items) {
            val prop = keyProp(item, slot)
            val old = prop.value
            prop.value = FStr(name, (old as? FStr)?.wide, (old as? FStr)?.emptyZero ?: false)
        }
        return name
    }

    fun bindValues(save: Save): Map<String, Any?> {
        val out = linkedMapOf<String, Any?>()
        for ((_heading, entries) in bindGroups(save)) {
            for (e in entries) out[e["key"] as String] = e["value"]
        }
        return out
    }

    /** Other actions in the same section that use the key this row now has. */
    fun conflicts(save: Save, key: String): List<String> {
        val (action, scale, slot) = parseBindId(key)
        val mine = matching(save, action, scale).firstOrNull() ?: return emptyList()
        return usersOf(lists(save)[MENU_LIST] ?: emptyList<Any?>(), mine, slot)
    }

    // Sensitivity ------------------------------------------------------------------------------

    private fun sensSpec(key: String): SensSpec =
        SENSITIVITY.firstOrNull { it.key == key } ?: throw SettingsValueError("Unknown setting.")

    fun sensValue(save: Save, key: String): Double? {
        val spec = sensSpec(key)
        val prop = save.get(spec.props[0])
        val value = prop?.value
        if (value !is Double || value < 0) return null
        return pyRound(value * spec.factor, 3)
    }

    fun sensEntries(save: Save): List<LinkedHashMap<String, Any?>> {
        val entries = mutableListOf<LinkedHashMap<String, Any?>>()
        for (spec in SENSITIVITY) {
            val value = sensValue(save, spec.key) ?: continue
            entries.add(
                linkedMapOf(
                    "id" to "$SENS/${spec.key}",
                    "section" to SENS,
                    "key" to spec.key,
                    "label" to spec.label,
                    "description" to SENS_DESCRIPTIONS.getValue(spec.key),
                    "show_description" to true,
                    "kind" to "number",
                    "value" to value,
                    "min" to spec.low,
                    "max" to spec.high,
                    "step" to 0.1,
                    "decimals" to 2,
                    "default" to null,
                )
            )
        }
        return entries
    }

    fun sensLabel(key: String): String = sensSpec(key).label

    fun applySens(save: Save, key: String, value: Any?): Double {
        val spec = sensSpec(key)
        val text = if (value is String) value.trim() else pyStr(value)
        val percent = pyFloat(text)
            ?: throw SettingsValueError("Enter a percent from ${pyG(spec.low)} to ${pyG(spec.high)}.")
        if (!percent.isFinite() || percent < spec.low || percent > spec.high) {
            throw SettingsValueError("Enter a percent from ${pyG(spec.low)} to ${pyG(spec.high)}.")
        }
        val stored = percent / spec.factor
        for (name in spec.props) {
            val prop = save.get(name)
            if (prop != null) prop.value = stored
        }
        return pyRound(percent, 3)
    }

    /** Python's `round(percent, 3)` keeps the stored value a clean float. */
    internal fun round3(value: Double): Double = BigDecimal(value).setScale(3, RoundingMode.HALF_EVEN).toDouble()
}
