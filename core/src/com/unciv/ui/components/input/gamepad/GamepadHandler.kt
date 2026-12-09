package com.unciv.ui.components.input.gamepad

import com.badlogic.gdx.Input
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.ui.TextField
import com.unciv.ui.components.tilegroups.TileGroupMap
import com.unciv.ui.components.widgets.TabbedPager
import com.unciv.ui.popups.activePopup
import com.unciv.ui.screens.basescreen.BaseScreen
import com.unciv.ui.screens.basescreen.UncivStage

/** Receives gamepad input for one screen. Wired up through [UncivStage], one instance per [BaseScreen]. */
interface GamepadHandler {
    /** @return `true` if the key was consumed and must not reach the normal keyboard handling */
    fun keyDown(keyCode: Int): Boolean
    fun keyUp(keyCode: Int): Boolean
    /** Called once per frame from the stage's act() */
    fun update(delta: Float)
}

/**
 * Default handler for every screen: menu navigation.
 * - D-pad: move the highlighted selection (left/right also change sliders and drop-downs)
 * - A: activate the highlighted widget
 * - B: back (same as Escape / Android back)
 * - L1 / R1: previous / next tab, on screens and popups built on a [TabbedPager]
 * - Left stick: scroll
 */
open class GamepadMenuHandler(protected val screen: BaseScreen) : GamepadHandler {
    protected val navigator = GamepadNavigator(screen.stage) { it is TileGroupMap<*> }

    /** The widget the gamepad highlight is on, if any */
    val focusedActor: Actor? get() = navigator.focused

    /** The group menu navigation works in, or `null` when menu navigation is inactive */
    protected open fun navigationRoot(): Group? = screen.activePopup ?: screen.stage.root

    protected fun injectBack() {
        val stage = screen.stage as? UncivStage ?: return
        stage.injectKey(Input.Keys.ESCAPE)
    }

    // region Button prompts

    private val promptBar = GamepadPromptBar()
    private var promptRefresh = 0f
    private var cachedPrompts: List<GamepadPrompt> = emptyList()

    /** Contextual button prompts for the bottom bar. Polled a few times per second and after every button press. */
    protected open fun prompts(): List<GamepadPrompt> {
        val root = navigationRoot() ?: return emptyList()
        val result = arrayListOf(GamepadPrompt(GamepadPrompt.A, "Select"))
        if (findTabbedPager(root) != null) result += GamepadPrompt(GamepadPrompt.BUMPERS, "Tabs")
        result += GamepadPrompt(GamepadPrompt.B, "Back")
        return result
    }

    /** The prompts currently shown (or about to be shown) in the prompt bar */
    fun currentPrompts(): List<GamepadPrompt> = prompts()

    protected fun updatePromptBar(delta: Float) {
        if (!GamepadState.controllerMode) {
            promptBar.remove()
            return
        }
        promptRefresh -= delta
        if (promptRefresh <= 0f) {
            promptRefresh = 0.15f
            cachedPrompts = prompts()
        }
        val stage = screen.stage
        if (promptBar.stage == null) stage.addActor(promptBar)
        promptBar.toFront()
        promptBar.show(cachedPrompts, stage)
    }

    /** Recompute the prompts on the next frame (the context probably changed) */
    protected fun refreshPrompts() {
        promptRefresh = 0f
    }

    // endregion

    // region Tabs

    /** The [TabbedPager] the bumpers switch: the innermost one around the focus, else the largest visible one */
    protected fun findTabbedPager(root: Group): TabbedPager? {
        var around: Actor? = navigator.focused
        while (around != null && around !== root) {
            if (around is TabbedPager && around.isVisible) return around
            around = around.parent
        }
        var best: TabbedPager? = null
        fun visit(actor: Actor) {
            if (!actor.isVisible) return
            if (actor is TabbedPager && actor.pageCount() > 1 &&
                (best == null || actor.width * actor.height > best!!.width * best!!.height))
                best = actor
            if (actor is Group && actor !is TileGroupMap<*>) for (child in actor.children) visit(child)
        }
        visit(root)
        return best
    }

    /** Switch to the previous / next tab and put the focus on the new page's first widget. @return `true` if handled */
    protected fun switchTab(root: Group, direction: Int): Boolean {
        val pager = findTabbedPager(root) ?: return false
        if (!pager.selectAdjacentPage(direction)) return true
        pager.validate()
        val header = if (pager.pageCount() > 0) pager.getPageButton(0).parent else null
        val candidates = navigator.collect(pager).filter { header == null || !it.isDescendantOf(header) }
        val first = candidates.minWithOrNull(
            compareBy<Actor> { -stageCenter(it).y.toInt() / 10 }.thenBy { stageCenter(it).x }
        ) ?: pager.getPageButton(pager.activePage)
        navigator.setFocus(first)
        return true
    }

    private fun stageCenter(actor: Actor) = actor.localToStageCoordinates(Vector2(actor.width / 2f, actor.height / 2f))

    // endregion

    override fun keyDown(keyCode: Int): Boolean {
        val isDpad = GamepadState.isDpadKey(keyCode)
        if (GamepadState.isGamepadKey(keyCode)) refreshPrompts()
        if (!isDpad && !GamepadState.isGamepadKey(keyCode)) return false
        // Let a focused text field keep its cursor keys
        if (isDpad && screen.stage.keyboardFocus is TextField) return false
        val root = navigationRoot() ?: return false
        return when (keyCode) {
            Input.Keys.DPAD_UP -> { navigator.move(root, 0, 1); true }
            Input.Keys.DPAD_DOWN -> { navigator.move(root, 0, -1); true }
            Input.Keys.DPAD_LEFT -> { navigator.adjust(-1) || navigator.move(root, -1, 0) || onNothingInDirection(-1); true }
            Input.Keys.DPAD_RIGHT -> { navigator.adjust(1) || navigator.move(root, 1, 0) || onNothingInDirection(1); true }
            Input.Keys.BUTTON_A -> {
                navigator.ensureFocus(root)
                navigator.activate()
                true
            }
            Input.Keys.BUTTON_B -> {
                if (screen.stage.keyboardFocus is TextField) screen.stage.keyboardFocus = null
                injectBack()
                true
            }
            Input.Keys.BUTTON_L1 -> { switchTab(root, -1); true }
            Input.Keys.BUTTON_R1 -> { switchTab(root, 1); true }
            else -> true // swallow other gamepad buttons so they can't trigger Android fallbacks
        }
    }

    /** Hook for left/right presses with nothing further in that direction ([dirX] -1 / +1). @return `true` if handled */
    protected open fun onNothingInDirection(dirX: Int): Boolean = false

    override fun keyUp(keyCode: Int): Boolean = GamepadState.isGamepadKey(keyCode)

    /** Throttles the auto-focus search on screens that currently have nothing focusable */
    private var autoFocusCooldown = 0f

    override fun update(delta: Float) {
        updatePromptBar(delta)
        val root = navigationRoot()
        if (root == null) {
            if (navigator.focused != null) navigator.clear()
            return
        }
        autoFocusCooldown -= delta
        if (GamepadState.controllerMode && autoFocusCooldown <= 0f) {
            navigator.ensureFocus(root)
            if (navigator.focused == null) autoFocusCooldown = 0.25f
        }
        navigator.update(root, delta)
    }
}
