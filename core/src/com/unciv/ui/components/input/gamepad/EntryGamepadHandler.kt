package com.unciv.ui.components.input.gamepad

import com.badlogic.gdx.Input
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane
import com.unciv.ui.components.widgets.ZoomableScrollPane
import com.unciv.ui.popups.activePopup
import com.unciv.ui.screens.basescreen.BaseScreen
import kotlin.math.abs

/**
 * Gamepad controls for screens whose content is a set of entries - picker options, tree nodes, list rows.
 * Unlike the generic [GamepadMenuHandler], focus only ever lands on those entries (disabled ones included, so they
 * can still be inspected), and moving the focus *previews* the entry: what a tap would show, without committing.
 *
 * - D-pad / left stick (with repeat): move between entries spatially; lists can wrap around
 * - L1 / R1: previous / next section (e.g. policy branch, religion panel)
 * - A: the entry's main action, X: more info, Y: secondary action, Start: confirm the whole screen
 * - Right stick: scroll
 * - B: back
 *
 * While a popup is open, the generic popup navigation of [GamepadMenuHandler] takes over.
 */
abstract class EntryGamepadHandler(screen: BaseScreen) : GamepadMenuHandler(screen) {
    /**
     * One focusable entry.
     * @param section Entries are grouped into sections for the bumpers, in ascending order
     * @param key Identifies the entry across UI rebuilds, so the focus survives a refresh of the actors
     */
    class Entry(val actor: Actor, val section: Int = 0, val key: Any? = null, val data: Any? = null)

    /** All entries, in no particular order. Called often - should be cheap. */
    protected abstract fun entries(): List<Entry>

    /** The player moved the focus onto [entry] - show what it is */
    protected open fun onFocus(entry: Entry) {}
    /** A on [entry] */
    protected open fun onPrimary(entry: Entry) {}
    /** X on [entry]. @return `false` if there's nothing to show */
    protected open fun onInfo(entry: Entry): Boolean = false
    /** Y, with [entry] focused. @return `false` if Y does nothing here */
    protected open fun onSecondary(entry: Entry?): Boolean = false
    /** Start. @return `false` if Start does nothing here */
    protected open fun onStart(): Boolean = false
    /** L1 / R1. Default: previous / next section */
    protected open fun onBumper(direction: Int) = switchSection(direction)

    /** Prompts while no popup is open */
    protected open fun entryPrompts(entry: Entry?): List<GamepadPrompt> {
        val result = ArrayList<GamepadPrompt>()
        if (entry != null) result += GamepadPrompt(GamepadPrompt.A, "Select")
        if (hasSeveralSections()) result += GamepadPrompt(GamepadPrompt.BUMPERS, "Switch panel")
        result += GamepadPrompt(GamepadPrompt.B, "Back")
        return result
    }

    /** Where the focus starts. Default: top-left-most entry */
    protected open fun initialEntry(entries: List<Entry>): Entry? = topLeft(entries)
    /** Show the preview of the initially focused entry */
    protected open val previewInitial = true
    /** Up from the top / down from the bottom of [section] wraps around */
    protected open fun wrapsVertically(section: Int) = false
    /** When the D-pad leaves another section for [section], land here instead of on the nearest entry */
    protected open fun entryWhenEntering(section: Int, entries: List<Entry>): Entry? = null
    /** Scroll the focused entry to the center of its scroll pane (instead of just into view) */
    protected open val centerOnFocus = true
    /** Entry handling is suspended (e.g. while a popup is open) when this is `false` */
    protected open fun isEntryMode() = screen.activePopup == null

    // region State

    /** Last focused key per section, so switching back to a section returns to where the player was */
    private val sectionMemory = HashMap<Int, Any>()
    private var lastKey: Any? = null
    private val stick = StickRepeat { keyDown(it) }

    init {
        navigator.scrollWithRightStick = true
    }

    /** Entries currently on the stage and not inside a hidden parent */
    protected fun visibleEntries(): List<Entry> =
        entries().filter { it.actor.stage != null && it.actor.ascendantsVisible() }

    fun focusedEntry(): Entry? = focusedEntry(visibleEntries())
    private fun focusedEntry(entries: List<Entry>): Entry? {
        val focused = navigator.focused ?: return null
        return entries.firstOrNull { it.actor === focused }
    }

    protected fun hasSeveralSections() = visibleEntries().distinctBy { it.section }.size > 1

    // endregion

    // region Focus

    /** Put the focus on [entry]. [preview]: also call [onFocus] */
    protected fun focus(entry: Entry, preview: Boolean = true) {
        navigator.setFocus(entry.actor)
        if (centerOnFocus) centerInScrollPane(entry.actor)
        lastKey = entry.key
        entry.key?.let { sectionMemory[entry.section] = it }
        if (preview) onFocus(entry)
        refreshPrompts()
    }

    protected fun focusInitial(entries: List<Entry> = visibleEntries()) {
        val entry = initialEntry(entries) ?: entries.firstOrNull() ?: return
        focus(entry, preview = previewInitial)
    }

    /** Smoothly scroll so [actor] sits as close to the center of its scroll pane as the content's edges allow */
    protected fun centerInScrollPane(actor: Actor) {
        val pane = actor.firstAscendant(ScrollPane::class.java) ?: return
        if (pane is ZoomableScrollPane) return
        val content = pane.actor ?: return
        val pos = actor.localToActorCoordinates(content, Vector2(0f, 0f))
        pane.scrollTo(pos.x, pos.y, actor.width, actor.height, true, true)
    }

    protected fun center(actor: Actor): Vector2 =
        actor.localToStageCoordinates(Vector2(actor.width / 2f, actor.height / 2f))

    protected fun topLeft(entries: List<Entry>): Entry? =
        entries.minWithOrNull(compareBy<Entry> { -center(it.actor).y.toInt() / 10 }.thenBy { center(it.actor).x })

    /** Move the focus in a direction. [dirX]: -1 left / +1 right, [dirY]: +1 up / -1 down (stage coordinates) */
    protected fun move(dirX: Int, dirY: Int) {
        val entries = visibleEntries()
        val current = focusedEntry(entries) ?: return focusInitial(entries)
        val from = center(current.actor)
        var best: Entry? = null
        var bestScore = Float.MAX_VALUE
        for (candidate in entries) {
            if (candidate === current) continue
            val to = center(candidate.actor)
            val primary = if (dirX != 0) (to.x - from.x) * dirX else (to.y - from.y) * dirY
            if (primary <= 2f) continue
            val secondary = abs(if (dirX != 0) to.y - from.y else to.x - from.x)
            val score = primary + secondary * 2.5f
            if (score < bestScore) {
                bestScore = score
                best = candidate
            }
        }
        if (best == null && dirY != 0 && wrapsVertically(current.section)) {
            // Wrap: the entry of this section furthest in the opposite direction, preferring the same column
            best = entries.filter { it.section == current.section && it !== current }.minWithOrNull(
                compareBy<Entry> { ((center(it.actor).y - from.y) * dirY).toInt() / 10 }
                    .thenBy { abs(center(it.actor).x - from.x) }
            )
        }
        val found = best ?: return
        val target = if (found.section == current.section) found
            else entryWhenEntering(found.section, entries) ?: found
        focus(target)
    }

    /** Jump to the previous / next section, returning to where the focus last was in there */
    protected fun switchSection(direction: Int) {
        val entries = visibleEntries()
        val sections = entries.map { it.section }.distinct().sorted()
        if (sections.size < 2) return
        val current = focusedEntry(entries)?.section ?: sections.first()
        val index = sections.indexOf(current).coerceAtLeast(0)
        val target = sections[Math.floorMod(index + direction, sections.size)]
        val inTarget = entries.filter { it.section == target }
        val remembered = sectionMemory[target]?.let { key -> inTarget.firstOrNull { it.key == key } }
        val entry = remembered ?: entryWhenEntering(target, entries) ?: topLeft(inTarget) ?: return
        focus(entry)
    }

    /** Make sure the focus is on an entry, re-finding it by key after the screen rebuilt its actors */
    private fun ensureEntryFocus() {
        val entries = visibleEntries()
        if (entries.isEmpty() || focusedEntry(entries) != null) return
        val key = lastKey
        val same = if (key == null) null else entries.firstOrNull { it.key == key }
        if (same != null) focus(same, preview = false)
        else focusInitial(entries)
    }

    // endregion

    override fun keyDown(keyCode: Int): Boolean {
        if (!isEntryMode()) return super.keyDown(keyCode)
        if (!GamepadState.isGamepadKey(keyCode) && !GamepadState.isDpadKey(keyCode)) return false
        refreshPrompts()
        val entries = visibleEntries()
        val entry = focusedEntry(entries)
        when (keyCode) {
            Input.Keys.DPAD_UP -> move(0, 1)
            Input.Keys.DPAD_DOWN -> move(0, -1)
            Input.Keys.DPAD_LEFT -> move(-1, 0)
            Input.Keys.DPAD_RIGHT -> move(1, 0)
            Input.Keys.BUTTON_A -> if (entry == null) focusInitial(entries) else onPrimary(entry)
            Input.Keys.BUTTON_X -> if (entry != null) onInfo(entry)
            Input.Keys.BUTTON_Y -> onSecondary(entry)
            Input.Keys.BUTTON_START -> onStart()
            Input.Keys.BUTTON_L1 -> onBumper(-1)
            Input.Keys.BUTTON_R1 -> onBumper(1)
            else -> return super.keyDown(keyCode) // B = back, other buttons swallowed
        }
        return true
    }

    override fun prompts(): List<GamepadPrompt> =
        if (isEntryMode()) entryPrompts(focusedEntry()) else super.prompts()

    override fun update(delta: Float) {
        stick.update(delta)
        if (!isEntryMode()) return super.update(delta)
        updatePromptBar(delta)
        if (GamepadState.controllerMode) ensureEntryFocus()
        navigator.update(screen.stage.root, delta)
    }
}
