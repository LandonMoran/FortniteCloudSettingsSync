/**
 * The data tables the bindings editor reads: key names, menu labels, section headings.
 *
 * These are values only, moved here so `Binds.kt` holds the logic and can be read in one
 * sitting. Every table is still reachable through `SettingsBinds`, which points at these.
 */
package com.fortnitecloud.settings

/** One sensitivity row: its key, label, the settings it is stored in, and the menu's range. */
data class SensSpec(
    val key: String,
    val label: String,
    val props: List<String>,
    val factor: Double,
    val low: Double,
    val high: Double,
)

internal object BindsTables {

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
        put("None", "Not bound")
        put("Escape", "Escape")
    }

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

    val labelGrid: Map<Pair<String, Double>, String> = buildMap {
        for ((k, v) in LABELS) if (k is Pair<*, *>) put(k as Pair<String, Double>, v)
    }

    val labelSingle: Map<String, String> = buildMap {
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
}