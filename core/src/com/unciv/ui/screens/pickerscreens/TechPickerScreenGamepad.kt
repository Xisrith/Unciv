package com.unciv.ui.screens.pickerscreens

import com.badlogic.gdx.Input
import com.unciv.models.ruleset.tech.Technology
import com.unciv.ui.components.input.gamepad.GamepadMenuHandler
import com.unciv.ui.components.input.gamepad.GamepadPrompt
import com.unciv.ui.components.input.gamepad.GamepadState
import com.unciv.ui.popups.activePopup
import kotlin.math.abs

/**
 * Gamepad controls for the [TechPickerScreen] - the tech tree is navigated as a grid:
 * - D-pad up / down: previous / next tech in the same column, wrapping around within the column
 * - D-pad left / right: previous / next column, staying in the same row, wrapping around within the row
 *   (columns without a tech in that row land on the nearest one, the row is remembered for further moves)
 * - Moving the focus selects the tech like a click does: its description shows and its research path is previewed
 * - A: pick the focused tech and leave
 * - B: back without changes
 */
class TechPickerScreenGamepad(private val techScreen: TechPickerScreen) : GamepadMenuHandler(techScreen) {
    class Cell(val tech: Technology, val row: Int, val button: TechButton)

    /** Lazily built - the buttons exist for the screen's lifetime */
    private val columns by lazy { techScreen.gamepadColumns().filter { it.isNotEmpty() } }

    /** Row that left / right moves aim for, so passing through a sparse column does not lose it */
    private var targetRow = 0

    private fun focusedCell(): Pair<Int, Int>? {
        val focused = navigator.focused as? TechButton ?: return null
        for ((columnIndex, column) in columns.withIndex()) {
            val rowIndex = column.indexOfFirst { it.button === focused }
            if (rowIndex >= 0) return columnIndex to rowIndex
        }
        return null
    }

    private fun focus(cell: Cell, preview: Boolean) {
        if (preview) techScreen.gamepadPreview(cell.tech)
        else techScreen.gamepadShowDescription(cell.tech)
        navigator.setFocus(cell.button)
        // Replaces the navigator's minimal "scroll into view" target with a centered one, animated by the scroll pane
        techScreen.gamepadCenterOn(cell.button)
    }

    private fun focusInitial() {
        val tech = techScreen.gamepadInitialTech()
        val cell = columns.asSequence().flatten().firstOrNull { it.tech == tech }
            ?: columns.firstOrNull()?.firstOrNull()
            ?: return
        targetRow = cell.row
        focus(cell, preview = false)
    }

    private fun moveVertical(dir: Int) {
        val (columnIndex, rowIndex) = focusedCell() ?: return focusInitial()
        val column = columns[columnIndex]
        val cell = column[Math.floorMod(rowIndex + dir, column.size)]
        targetRow = cell.row
        focus(cell, preview = true)
    }

    private fun moveHorizontal(dir: Int) {
        val (columnIndex, _) = focusedCell() ?: return focusInitial()
        val column = columns[Math.floorMod(columnIndex + dir, columns.size)]
        val cell = column.minWith(compareBy<Cell> { abs(it.row - targetRow) }.thenBy { it.row })
        focus(cell, preview = true)
    }

    override fun keyDown(keyCode: Int): Boolean {
        if (techScreen.activePopup != null || columns.isEmpty()) return super.keyDown(keyCode)
        if (!GamepadState.isGamepadKey(keyCode) && !GamepadState.isDpadKey(keyCode)) return false
        refreshPrompts()
        when (keyCode) {
            Input.Keys.DPAD_UP -> moveVertical(-1) // rows are numbered top to bottom
            Input.Keys.DPAD_DOWN -> moveVertical(1)
            Input.Keys.DPAD_LEFT -> moveHorizontal(-1)
            Input.Keys.DPAD_RIGHT -> moveHorizontal(1)
            Input.Keys.BUTTON_A -> {
                val (columnIndex, rowIndex) = focusedCell() ?: return focusInitial().let { true }
                techScreen.gamepadConfirm(columns[columnIndex][rowIndex].tech)
            }
            else -> return super.keyDown(keyCode) // B = back, other buttons swallowed
        }
        return true
    }

    override fun prompts(): List<GamepadPrompt> {
        if (techScreen.activePopup != null) return super.prompts()
        return listOf(
            GamepadPrompt(GamepadPrompt.A, "Pick"),
            GamepadPrompt(GamepadPrompt.B, "Back"),
        )
    }

    override fun update(delta: Float) {
        // Keep the focus on the tech grid; the generic auto-focus would otherwise pick any button
        if (GamepadState.controllerMode && techScreen.activePopup == null && focusedCell() == null)
            focusInitial()
        super.update(delta)
    }
}
