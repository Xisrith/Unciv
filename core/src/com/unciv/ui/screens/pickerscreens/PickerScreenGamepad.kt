package com.unciv.ui.screens.pickerscreens

import com.badlogic.gdx.Input
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.unciv.ui.screens.basescreen.BaseScreen
import com.unciv.ui.components.input.activate
import com.unciv.ui.components.input.gamepad.EntryGamepadHandler
import com.unciv.ui.components.input.gamepad.GamepadPrompt
import com.unciv.ui.components.input.gamepad.GamepadState
import com.unciv.ui.popups.Popup
import com.unciv.ui.popups.activePopup

/**
 * Gamepad controls shared by the [PickerScreen]s, following the tech tree's model:
 * moving the focus previews an option (like tapping it), A confirms with the [right side button][PickerScreen.rightSideButton]
 * in one press, X shows the full description in a popup, B backs out.
 */
abstract class PickerScreenGamepad(protected val picker: PickerScreen) : EntryGamepadHandler(picker) {

    /** The right side button is visible and enabled, so A would confirm */
    protected fun canConfirm(): Boolean {
        val button = picker.rightSideButton
        return button.isVisible && !button.isDisabled && picker.rightSideGroup.isVisible
    }

    /** Press the right side button, exactly like a tap. @return `false` if it is hidden or disabled */
    protected fun confirm(): Boolean = canConfirm() && picker.rightSideButton.activate()

    /** What the right side button says, on one line */
    protected fun confirmLabel(): String =
        picker.rightSideButton.text.toString().replace('\n', ' ').trim()

    /** Text for the X popup. Default: the bottom description */
    protected open fun infoText(entry: Entry): String = picker.descriptionLabel.text.toString()

    override fun onPrimary(entry: Entry) {
        confirm()
    }

    override fun onInfo(entry: Entry): Boolean {
        val text = infoText(entry)
        if (text.isBlank()) return false
        GamepadInfoPopup(picker, text)
        return true
    }

    /** The A prompt, or `null` when A does nothing for [entry] */
    protected open fun primaryPrompt(entry: Entry): GamepadPrompt? =
        if (canConfirm()) GamepadPrompt(GamepadPrompt.A, confirmLabel()) else null

    override fun entryPrompts(entry: Entry?): List<GamepadPrompt> {
        val result = ArrayList<GamepadPrompt>()
        if (entry != null) {
            primaryPrompt(entry)?.let { result += it }
            infoPrompt(entry)?.let { result += it }
        }
        result += extraPrompts(entry)
        if (hasSeveralSections()) result += GamepadPrompt(GamepadPrompt.BUMPERS, sectionsLabel)
        if (picker.closeButton.isVisible) result += GamepadPrompt(GamepadPrompt.B, "Back")
        return result
    }

    /** The X prompt, or `null` when X does nothing for [entry] */
    protected open fun infoPrompt(entry: Entry): GamepadPrompt? =
        if (infoText(entry).isNotBlank()) GamepadPrompt(GamepadPrompt.X, "More Info") else null

    /** Prompts for Y / Start, if the screen uses them */
    protected open fun extraPrompts(entry: Entry?): List<GamepadPrompt> = emptyList()

    /** Bumper prompt text when there are several sections */
    protected open val sectionsLabel = "Switch panel"

    override fun keyDown(keyCode: Int): Boolean {
        val popup = picker.activePopup
        if (popup is GamepadInfoPopup && (keyCode == Input.Keys.DPAD_UP || keyCode == Input.Keys.DPAD_DOWN)) {
            popup.scrollBy(if (keyCode == Input.Keys.DPAD_DOWN) 80f else -80f)
            return true
        }
        return super.keyDown(keyCode)
    }

    override fun update(delta: Float) {
        picker.pickerPane.setGamepadLayout(GamepadState.controllerMode)
        super.update(delta)
    }

}

/** Full description text for gamepad X, scrolled with the D-pad */
internal class GamepadInfoPopup(picker: PickerScreen, text: String) : Popup(picker, Scrollability.WithoutButtons) {
    init {
        val label = Label(text, BaseScreen.skin) // already translated
        label.wrap = true
        add(label).width(picker.stage.width * 0.6f).row()
        addCloseButton("Back")
        open()
    }

    fun scrollBy(amount: Float) {
        val pane = getScrollPane() ?: return
        pane.scrollY += amount
    }
}
