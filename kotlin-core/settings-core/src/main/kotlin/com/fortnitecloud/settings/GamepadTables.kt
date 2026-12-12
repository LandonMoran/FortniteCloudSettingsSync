/**
 * The data tables the controller editor reads: look options, button names, presets.
 *
 * These are values only, moved here so `Gamepad.kt` holds the logic and can be read in one
 * sitting. Every table is still reachable through `SettingsGamepad`, which points at these.
 */
package com.fortnitecloud.settings

/** One look option: which struct holds it, the field, how to say it, and its kind. */
data class LookOption(
    val part: String,
    val name: String,
    val label: String,
    val kind: String,
    val description: String,
)

internal object GamepadTables {
    const val LOOK = "look"
    const val PAD_BIND = "padbind"
    const val PAD_PRESET = "padpreset"
    const val USER_OPTIONS = "GamepadUserOptions"
    const val LOCAL_OPTIONS = "LocalGamepadUserOptions"
    const val PAD_BINDINGS = "CustomGamepadActionBindings"
    const val PRESET = "InputPresetNameForAthena"
    const val CUSTOM_PRESET = "ConfigCustom_Athena"
    const val FG = "/Script/FortniteGame"
    const val DEFAULT = "default"

    const val SENSITIVITY_ENUM = "EFortGamepadSensitivity"

    val SENSITIVITY_PRESETS: List<String> = listOf(
        "Slow", "SlowPlus", "SlowPlusPlus", "Normal", "NormalPlus", "NormalPlusPlus", "Fast",
        "FastPlus", "FastPlusPlus", "Insane",
    )

    const val CURVE_ENUM = "EFortGamepadLookInputCurve"

    /** The menu stops at 100 (or less); larger values are accepted for testing. */
    const val UINT_HIGH = 10000L

    /** struct, field, label, kind, description. Kind: 'bool', 'uint', 'float', or an enum name. */
    val LOOK_OPTIONS: List<LookOption> = listOf(
        LookOption(
            "Basic", "LookSensitivityPreset", "Look Sensitivity", SENSITIVITY_ENUM,
            "How fast the right stick turns the camera, from Slow to Insane.",
        ),
        LookOption(
            "Basic", "LookSensitivityPresetAds", "Aim Sensitivity (ADS)", SENSITIVITY_ENUM,
            "How fast the right stick turns the camera while aiming down sights.",
        ),
        LookOption(
            "Basic", "LookBuildModeMultiplier", "Build Mode Sensitivity Multiplier", "float",
            "Turning speed in build mode, as a multiplier of the normal speed.",
        ),
        LookOption(
            "Basic", "LookEditModeMultiplier", "Edit Mode Sensitivity Multiplier", "float",
            "Turning speed in edit mode, as a multiplier of the normal speed.",
        ),
        LookOption(
            "Basic", "bUseAdvancedOptions", "Use Advanced Options", "bool",
            "Use the speeds below instead of the Look Sensitivity presets. Needed for any of them to count.",
        ),
        LookOption(
            "Advanced", "LookHorizontalSpeed", "Look Horizontal Speed", "uint",
            "Turning speed left and right, in percent. Can go past 100.",
        ),
        LookOption(
            "Advanced", "LookVerticalSpeed", "Look Vertical Speed", "uint",
            "Turning speed up and down, in percent.",
        ),
        LookOption(
            "Advanced", "LookHorizontalSpeedAds", "ADS Look Horizontal Speed", "uint",
            "Turning speed left and right while aiming down sights, in percent.",
        ),
        LookOption(
            "Advanced", "LookVerticalSpeedAds", "ADS Look Vertical Speed", "uint",
            "Turning speed up and down while aiming down sights, in percent.",
        ),
        LookOption(
            "Advanced", "LookHorizontalBoostSpeed", "Turning Horizontal Boost", "uint",
            "Extra speed left and right when the stick is pushed all the way, in percent. Can go past 100.",
        ),
        LookOption(
            "Advanced", "LookVerticalBoostSpeed", "Turning Vertical Boost", "uint",
            "Extra speed up and down when the stick is pushed all the way, in percent.",
        ),
        LookOption(
            "Advanced", "LookHorizontalBoostSpeedAds", "ADS Turning Horizontal Boost", "uint",
            "Extra speed left and right while aiming, with the stick all the way, in percent.",
        ),
        LookOption(
            "Advanced", "LookVerticalBoostSpeedAds", "ADS Turning Vertical Boost", "uint",
            "Extra speed up and down while aiming, with the stick all the way, in percent.",
        ),
        LookOption(
            "Advanced", "LookBoostAccelerationTime", "Turning Boost Ramp Time", "float",
            "How long, in seconds, the boost takes to reach full speed. 0 is instant.",
        ),
        LookOption(
            "Advanced", "LookBoostAccelerationTimeAds", "ADS Turning Boost Ramp Time", "float",
            "How long, in seconds, the boost takes to reach full speed while aiming.",
        ),
        LookOption(
            "Advanced", "bInstantBoostWhenBuilding", "Instant Boost When Building", "bool",
            "The boost starts at full speed in build mode.",
        ),
        LookOption(
            "Advanced", "LookEaseTime", "Look Dampening Time", "float",
            "How long, in seconds, turning takes to speed up when you push the stick.",
        ),
        LookOption(
            "Advanced", "LookInputCurve", "Look Input Curve", CURVE_ENUM,
            "Linear turns at a speed in step with the stick; Exponential is slow near the middle.",
        ),
        LookOption(
            "Advanced", "ScopedSensitivityMultiplier", "Scoped Speed Multiplier", "float",
            "Turning speed through a scope, as a multiplier.",
        ),
    )

    // Aim assist strength (AimAssistStrength, AimAssistSlowStrength, AimAssistPullStrength) is left
    // out on purpose: raising it past the menu's 100 percent did nothing in game.
    val ENUM_CHOICES: Map<String, List<String>> = linkedMapOf(
        SENSITIVITY_ENUM to SENSITIVITY_PRESETS,
        CURVE_ENUM to listOf("Linear", "Exponential"),
    )

    /** Gamepad key names and how to say them (Xbox name, then PlayStation). */
    val PAD_KEYS: List<Pair<String, String>> = listOf(
        "Gamepad_FaceButton_Bottom" to "A (Cross)", "Gamepad_FaceButton_Right" to "B (Circle)",
        "Gamepad_FaceButton_Left" to "X (Square)", "Gamepad_FaceButton_Top" to "Y (Triangle)",
        "Gamepad_LeftShoulder" to "Left Bumper (L1)", "Gamepad_RightShoulder" to "Right Bumper (R1)",
        "Gamepad_LeftTrigger" to "Left Trigger (L2)", "Gamepad_RightTrigger" to "Right Trigger (R2)",
        "Gamepad_LeftThumbstick" to "Left Stick Click (L3)", "Gamepad_RightThumbstick" to "Right Stick Click (R3)",
        "Gamepad_DPad_Up" to "D-pad Up", "Gamepad_DPad_Down" to "D-pad Down",
        "Gamepad_DPad_Left" to "D-pad Left", "Gamepad_DPad_Right" to "D-pad Right",
        "Gamepad_Special_Left" to "View (Share / Touchpad)", "Gamepad_Special_Right" to "Menu (Options)",
    )

    val PAD_KEY_LABELS: Map<String, String> = buildMap {
        put(SettingsBinds.UNBOUND, "Not bound")
        put("Virtual_Accept", "Accept button")
        put("Virtual_Back", "Back button")
        putAll(PAD_KEYS)
    }

    val PAD_LABELS: Map<String, String> = linkedMapOf(
        "GamepadJump" to "Jump", "Fire" to "Fire", "Target" to "Aim", "UseOrReload" to "Reload / Interact",
        "GamepadSprint" to "Sprint", "CrouchOrRepair" to "Crouch / Repair", "GamepadResetCamera" to "Reset Camera",
        "GamepadSelectNextWeapon" to "Next Weapon", "GamepadSelectPreviousWeapon" to "Previous Weapon",
        "GamepadSwitchModeOrEditBuilding" to "Switch Mode / Edit",
        "GamepadToggleHarvestWeaponOrAltInteract" to "Harvesting Tool / Alternate Interact",
        "GamepadToggleFullScreenMap" to "Map",
        "GamepadToggleInventory" to "Inventory",
        "GamepadEmotePickerOrReplayLastEmoteHold" to "Emote (Tap) / Repeat (Hold)",
        "GamepadSquadQuickChatPicker" to "Squad Comms", "PlaceMapMarkerInWorld" to "Place Marker",
        "PushToTalk" to "Push to Talk", "ToggleMapCursor_Gamepad" to "Map Cursor",
        "MapZoomIn_Gamepad" to "Map Zoom In",
        "MapZoomOut_Gamepad" to "Map Zoom Out",
    )

    val PAD_NOTES: Map<String, String> = linkedMapOf(
        "GamepadResetCamera" to "Levels the camera with the horizon. With Reset Camera Axes on the Controller tab set to Yaw " +
            "or Both, it also turns the camera the way the left stick points: pull the stick back " +
            "and press it to look behind you.",
    )

    /** The menu's five presets in its order (ConfigF_Athena shows as Combat Pro in 42.40). */
    val PRESETS: List<Pair<String, String>> = listOf(
        "ConfigD_Athena" to "Old School", "ConfigE_Athena" to "Quick Builder", "ConfigF_Athena" to "Combat Pro",
        "ConfigG_Athena" to "Builder Pro", CUSTOM_PRESET to "Custom",
    )
}