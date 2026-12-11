/**
 * Turning the camera with keys, through Fortnite's own look axes.
 *
 * A line-for-line port of `fa11y_settings/client_settings_turning.py`. Fortnite's keyboard menu has
 * no turn keys, but its binding list accepts the engine's look axes: an axis mapping named Turn
 * turns left and right, LookUp looks up and down. A key on Turn with InputScale -1 turns left while
 * held, +1 right; LookUp -1 looks up, +1 down. The game has no such entries by default, so they are
 * added when the first key is given and removed when the last key is taken off.
 */
package com.fortnitecloud.settings

/** One turn row: its key, the axis it uses, the direction and how to say it. */
data class DirectionRow(
    val row: String,
    val axis: String,
    val sign: Double,
    val label: String,
    val description: String,
)

object SettingsTurning {
    const val TURN = "turn"

    val DIRECTIONS: List<DirectionRow> = listOf(
        DirectionRow(
            "left", "Turn", -1.0, "Turn Left",
            "Turns the camera left while you hold the key, as moving the mouse does.",
        ),
        DirectionRow(
            "right", "Turn", 1.0, "Turn Right",
            "Turns the camera right while you hold the key, as moving the mouse does.",
        ),
        DirectionRow(
            "up", "LookUp", -1.0, "Look Up",
            "Tilts the camera up while you hold the key, as moving the mouse does.",
        ),
        DirectionRow(
            "down", "LookUp", 1.0, "Look Down",
            "Tilts the camera down while you hold the key, as moving the mouse does.",
        ),
    )

    val SPEEDS: List<Triple<String, String, String>> = listOf(
        Triple(
            "Turn", "Turn Speed",
            "How fast holding Turn Left or Turn Right turns the camera, in percent. " +
                "X-Axis Sensitivity also changes it. Set a turn key first.",
        ),
        Triple(
            "LookUp", "Look Up and Down Speed",
            "How fast holding Look Up or Look Down tilts the camera, in " +
                "percent. Y-Axis Sensitivity also changes it. Set a key first.",
        ),
    )

    val AXES: Set<String> = DIRECTIONS.map { it.axis }.toSet()
    const val DEFAULT_SPEED = 100.0
    const val SPEED_LOW = 1.0
    const val SPEED_HIGH = 1000.0

    private fun direction(key: String): DirectionRow =
        DIRECTIONS.firstOrNull { it.row == key } ?: throw SettingsValueError("Unknown setting.")

    private fun items(save: Save, axis: String, sign: Double? = null): List<Pair<String, Struct>> {
        val out = mutableListOf<Pair<String, Struct>>()
        for (sub in listOf(SettingsBinds.MENU_LIST, SettingsBinds.SHARED_LIST)) {
            for (item in SettingsBinds.lists(save)[sub] ?: emptyList<Any?>()) {
                val struct = item as Struct
                if (pyStr(SettingsBinds.field(struct, "ActionName").value) != axis) continue
                val scale = SettingsBinds.scaleOf(SettingsBinds.field(struct, "InputScale").value)
                if (sign == null || Math.copySign(1.0, scale) == sign) out.add(sub to struct)
            }
        }
        return out
    }

    fun speed(save: Save, axis: String): Double? {
        val found = items(save, axis)
        if (found.isEmpty()) return null
        val scale = SettingsBinds.scaleOf(SettingsBinds.field(found[0].second, "InputScale").value)
        return pyRound(Math.abs(scale) * 100, 1)
    }

    fun key(save: Save, row: String, slot: Int): String {
        val spec = direction(row)
        val found = items(save, spec.axis, spec.sign)
        return if (found.isEmpty()) SettingsBinds.UNBOUND
        else pyStr(SettingsBinds.field(fieldOf(found[0].second, slot).value, "KeyName").value)
    }

    /** The key property of an item's bind slot: `_key_prop` in the binds module. */
    private fun fieldOf(item: Struct, slot: Int): Prop =
        SettingsBinds.field(SettingsBinds.field(item, "KeyBind$slot").value, "KeyName")

    /**
     * The turn key rows, one key each (a second key would only turn the same way at the same
     * speed), then the two speeds. The Keybinds tab shows them first, under Camera.
     */
    fun rows(save: Save): List<LinkedHashMap<String, Any?>> {
        val out = mutableListOf<LinkedHashMap<String, Any?>>()
        for (spec in DIRECTIONS) {
            val current = key(save, spec.row, 1)
            val row = linkedMapOf<String, Any?>(
                "id" to "$TURN/${spec.row}#1",
                "section" to TURN,
                "key" to "${spec.row}#1",
                "label" to spec.label,
                "description" to spec.description,
                "show_description" to true,
            )
            row.putAll(SettingsBinds.keyFields(current))
            row["default"] = null
            out.add(row)
        }
        for ((axis, label, description) in SPEEDS) {
            val value = speed(save, axis)
            out.add(
                linkedMapOf(
                    "id" to "$TURN/speed:$axis",
                    "section" to TURN,
                    "key" to "speed:$axis",
                    "label" to label,
                    "description" to description,
                    "show_description" to true,
                    "kind" to "text",
                    "value" to (if (value == null) "" else pyG(value)),
                    "default" to null,
                )
            )
        }
        return out
    }

    fun label(key: String): String {
        if (key.startsWith("speed:")) {
            val axis = key.substring("speed:".length)
            return SPEEDS.first { it.first == axis }.second
        }
        return direction(key.substringBefore('#')).label
    }

    /** An existing axis mapping (Move Right, Move Forward) to copy the layout of a new entry from. */
    private fun template(save: Save): Struct {
        for (sub in listOf(SettingsBinds.MENU_LIST, SettingsBinds.SHARED_LIST)) {
            for (item in SettingsBinds.lists(save)[sub] ?: emptyList<Any?>()) {
                val struct = item as Struct
                if (SettingsBinds.field(struct, "bIsAxisMapping").value == true &&
                    pyStr(SettingsBinds.field(struct, "ActionName").value) !in AXES
                ) {
                    return struct
                }
            }
        }
        throw SettingsValueError("Fortnite's bindings aren't in this settings file.")
    }

    private fun setKey(item: Struct, slot: Int, name: String) {
        val prop = fieldOf(item, slot)
        val old = prop.value
        prop.value = FStr(name, (old as? FStr)?.wide, (old as? FStr)?.emptyZero ?: false)
    }

    fun apply(save: Save, key: String, value: Any?): String {
        if (key.startsWith("speed:")) return applySpeed(save, key.substring("speed:".length), value)
        val row = key.substringBefore('#')
        val slot = key.substringAfter('#', "")
        if (slot != "1") throw SettingsValueError("Unknown setting.")
        val spec = direction(row)
        val name = pyStr(value ?: "").trim().ifEmpty { SettingsBinds.UNBOUND }
        if (name !in SettingsBinds.KEY_LABELS) throw SettingsValueError("That isn't one of the keys.")
        var found = items(save, spec.axis, spec.sign)
        if (found.isEmpty() && name != SettingsBinds.UNBOUND) {
            val source = template(save)
            val size = (speed(save, spec.axis) ?: DEFAULT_SPEED) / 100.0
            val lists = SettingsBinds.lists(save)
            for (sub in listOf(SettingsBinds.MENU_LIST, SettingsBinds.SHARED_LIST)) {
                val list = lists[sub] ?: continue
                val entry = deepCopy(source) as Struct
                val action = SettingsBinds.field(entry, "ActionName")
                action.value = FStr(spec.axis, (SettingsBinds.field(source, "ActionName").value as? FStr)?.wide)
                SettingsBinds.field(entry, "InputScale").value = spec.sign * size
                setKey(entry, 1, SettingsBinds.UNBOUND)
                setKey(entry, 2, SettingsBinds.UNBOUND)
                list.add(entry)
            }
            found = items(save, spec.axis, spec.sign)
        }
        // One key per direction: the key replaces any second key an older FA11y gave it.
        for ((_sub, item) in found) {
            setKey(item, 1, name)
            setKey(item, 2, SettingsBinds.UNBOUND)
        }
        // An entry with no keys left is taken out again.
        val lists = SettingsBinds.lists(save)
        for ((sub, item) in found) {
            if (pyStr(fieldOf(item, 1).value) == SettingsBinds.UNBOUND &&
                pyStr(fieldOf(item, 2).value) == SettingsBinds.UNBOUND
            ) {
                lists[sub]?.remove(item)
            }
        }
        return name
    }

    private fun applySpeed(save: Save, axis: String, value: Any?): String {
        if (axis !in AXES) throw SettingsValueError("Unknown setting.")
        val text = pyStr(value ?: "").trim()
        val found = items(save, axis)
        if (found.isEmpty()) {
            if (text.isEmpty()) return ""
            throw SettingsValueError("Give a turn key first, then set its speed.")
        }
        val percent: Double
        if (text.isEmpty()) {
            percent = DEFAULT_SPEED
        } else {
            percent = pyFloat(text)
                ?: throw SettingsValueError("Enter a percent from ${pyG(SPEED_LOW)} to ${pyG(SPEED_HIGH)}.")
            if (!percent.isFinite() || percent < SPEED_LOW || percent > SPEED_HIGH) {
                throw SettingsValueError("Enter a percent from ${pyG(SPEED_LOW)} to ${pyG(SPEED_HIGH)}.")
            }
        }
        for ((_sub, item) in found) {
            val prop = SettingsBinds.field(item, "InputScale")
            prop.value = Math.copySign(percent / 100.0, SettingsBinds.scaleOf(prop.value))
        }
        return pyG(pyRound(percent, 1))
    }

    fun values(save: Save): Map<String, Any?> {
        val out = linkedMapOf<String, Any?>()
        for (e in rows(save)) out[e["key"] as String] = e["value"]
        return out
    }

    /** Other actions in the same section that use the key this turn row now has. */
    fun conflicts(save: Save, key: String): List<String> {
        val row = key.substringBefore('#')
        val slot = key.substringAfter('#', "")
        if (slot != "1") return emptyList()
        val spec = direction(row)
        val found = items(save, spec.axis, spec.sign)
        if (found.isEmpty()) return emptyList()
        val mine = found.firstOrNull { it.first == SettingsBinds.MENU_LIST }?.second ?: found[0].second
        return SettingsBinds.usersOf(
            SettingsBinds.lists(save)[SettingsBinds.MENU_LIST] ?: emptyList<Any?>(),
            mine,
            slot.toInt(),
        )
    }

    /** Python's `copy.deepcopy` for the values a save holds. */
    internal fun deepCopy(value: Any?): Any? = when (value) {
        is FStr -> FStr(value.text, value.wide, value.emptyZero)
        is Struct -> Struct(
            value.name,
            SettingsBinds.props(value).mapTo(mutableListOf()) { copyProp(it) },
        )
        is Prop -> copyProp(value)
        is Raw -> Raw(value.data.copyOf())
        is Array -> Array(
            value.items.mapTo(mutableListOf<Any?>()) { deepCopy(it) },
            value.removed?.map { deepCopy(it) },
        )
        is MapValue -> MapValue(
            value.items.map { (k, v) -> deepCopy(k) to deepCopy(v) },
            value.removed.map { deepCopy(it) },
        )
        is Save -> Save(
            value.header.copyOf(),
            value.props.mapTo(mutableListOf()) { copyProp(it) },
            value.tail.copyOf(),
        )
        else -> value
    }

    private fun copyProp(prop: Prop): Prop = Prop(
        FStr(prop.name.text, prop.name.wide, prop.name.emptyZero),
        prop.type,
        prop.flags,
        deepCopy(prop.value),
        prop.arrayIndex,
        prop.guid.copyOf(),
        prop.ext.copyOf(),
    )
}
