package com.unciv.ui.screens.pickerscreens

import com.badlogic.gdx.Input
import com.badlogic.gdx.graphics.Color
import com.unciv.models.ruleset.tech.Technology
import com.unciv.models.translations.tr
import com.unciv.ui.components.extensions.disable
import com.unciv.ui.components.extensions.toLabel
import com.unciv.ui.components.fonts.Fonts
import com.unciv.ui.components.input.gamepad.GamepadMenuHandler
import com.unciv.ui.components.input.gamepad.GamepadPrompt
import com.unciv.ui.components.input.gamepad.GamepadState
import com.unciv.ui.popups.Popup
import com.unciv.ui.popups.activePopup
import kotlin.math.abs

/**
 * Gamepad controls for the [TechPickerScreen] - the tech tree is navigated as a grid:
 * - D-pad / left stick up & down: previous / next tech in the same column, wrapping around within the column
 * - D-pad / left stick left & right: previous / next column, staying in the same row, wrapping around within the row
 *   (columns without a tech in that row land on the nearest one, the row is remembered for further moves)
 * - Right stick: scroll the tree
 * - Focusing a tech shows its name and unlocks in the bottom zone
 * - A: research the focused tech and leave
 * - X: more info popup (research / add to queue / back)
 * - B: back
 */
class TechPickerScreenGamepad(private val techScreen: TechPickerScreen) : GamepadMenuHandler(techScreen) {
    class Cell(val tech: Technology, val row: Int, val button: TechButton)

    /** Lazily built - the buttons exist for the screen's lifetime */
    private val columns by lazy { techScreen.gamepadColumns().filter { it.isNotEmpty() } }

    /** Row that left / right moves aim for, so passing through a sparse column does not lose it */
    private var targetRow = 0

    init {
        navigator.scrollWithRightStick = true
    }

    private fun focusedCell(): Cell? {
        val focused = navigator.focused as? TechButton ?: return null
        return columns.asSequence().flatten().firstOrNull { it.button === focused }
    }

    private fun focusedPosition(): Pair<Int, Int>? {
        val cell = focusedCell() ?: return null
        val columnIndex = columns.indexOfFirst { cell in it }
        return columnIndex to columns[columnIndex].indexOf(cell)
    }

    private fun focus(cell: Cell) {
        techScreen.gamepadShowSummary(cell.tech)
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
        focus(cell)
    }

    private fun moveVertical(dir: Int) {
        val (columnIndex, rowIndex) = focusedPosition() ?: return focusInitial()
        val column = columns[columnIndex]
        val cell = column[Math.floorMod(rowIndex + dir, column.size)]
        targetRow = cell.row
        focus(cell)
    }

    private fun moveHorizontal(dir: Int) {
        val (columnIndex, _) = focusedPosition() ?: return focusInitial()
        val column = columns[Math.floorMod(columnIndex + dir, columns.size)]
        val cell = column.minWith(compareBy<Cell> { abs(it.row - targetRow) }.thenBy { it.row })
        focus(cell)
    }

    override fun keyDown(keyCode: Int): Boolean {
        val popup = techScreen.activePopup
        if (popup is TechInfoPopup && (keyCode == Input.Keys.DPAD_UP || keyCode == Input.Keys.DPAD_DOWN)) {
            // Up / down scroll the info text; left / right still move between the buttons
            popup.getScrollPane()?.let { it.scrollY += if (keyCode == Input.Keys.DPAD_DOWN) 80f else -80f }
            return true
        }
        if (popup != null || columns.isEmpty()) return super.keyDown(keyCode)
        if (!GamepadState.isGamepadKey(keyCode) && !GamepadState.isDpadKey(keyCode)) return false
        refreshPrompts()
        when (keyCode) {
            Input.Keys.DPAD_UP -> moveVertical(-1) // rows are numbered top to bottom
            Input.Keys.DPAD_DOWN -> moveVertical(1)
            Input.Keys.DPAD_LEFT -> moveHorizontal(-1)
            Input.Keys.DPAD_RIGHT -> moveHorizontal(1)
            Input.Keys.BUTTON_A -> {
                val cell = focusedCell() ?: return focusInitial().let { true }
                techScreen.gamepadResearch(cell.tech)
            }
            Input.Keys.BUTTON_X -> {
                val cell = focusedCell() ?: return focusInitial().let { true }
                TechInfoPopup(techScreen, cell.tech)
            }
            else -> return super.keyDown(keyCode) // B = back, other buttons swallowed
        }
        return true
    }

    override fun prompts(): List<GamepadPrompt> {
        if (techScreen.activePopup != null) return super.prompts()
        val tech = focusedCell()?.tech
        val result = ArrayList<GamepadPrompt>()
        if (tech != null && techScreen.gamepadResearchBlocker(tech) == null)
            result += GamepadPrompt(GamepadPrompt.A, "Research [${tech.name}]".tr())
        if (tech != null) result += GamepadPrompt(GamepadPrompt.X, "More Info")
        result += GamepadPrompt(GamepadPrompt.B, "Back")
        return result
    }

    // region Left stick: moves the focus like the D-pad, with key-repeat while held

    private var stickKey = 0
    private var stickRepeat = 0f

    private fun stickDirection(): Int {
        val x = GamepadState.leftX
        val y = GamepadState.leftY // positive = down
        if (maxOf(abs(x), abs(y)) < 0.5f) return 0
        return if (abs(x) > abs(y)) {
            if (x > 0) Input.Keys.DPAD_RIGHT else Input.Keys.DPAD_LEFT
        } else {
            if (y > 0) Input.Keys.DPAD_DOWN else Input.Keys.DPAD_UP
        }
    }

    private fun updateStick(delta: Float) {
        val key = stickDirection()
        if (key == 0) {
            stickKey = 0
            return
        }
        if (key != stickKey) {
            stickKey = key
            stickRepeat = 0.35f
            keyDown(key)
            return
        }
        stickRepeat -= delta
        if (stickRepeat <= 0f) {
            stickRepeat = 0.12f
            keyDown(key)
        }
    }

    // endregion

    override fun update(delta: Float) {
        techScreen.gamepadSetLayout(GamepadState.controllerMode)
        updateStick(delta)
        // Keep the focus on the tech grid; the generic auto-focus would otherwise pick any button
        if (GamepadState.controllerMode && techScreen.activePopup == null && focusedCell() == null)
            focusInitial()
        super.update(delta)
    }
}

/** Gamepad X on a tech: name, cost, unlocks and description, with Research / Add to queue / Back */
internal class TechInfoPopup(
    private val techScreen: TechPickerScreen,
    private val tech: Technology
) : Popup(techScreen, Scrollability.WithoutButtons) {
    init {
        add(tech.name.toLabel(fontSize = 26)).padBottom(8f).row()

        val cost = techScreen.gamepadCost(tech)
        val progress = techScreen.gamepadProgress(tech)
        val costText = when {
            techScreen.gamepadIsResearched(tech) -> "Researched".tr()
            progress > 0 -> "{Cost}: $progress/$cost${Fonts.science}".tr()
            else -> "{Cost}: $cost${Fonts.science}".tr()
        }
        val details = ArrayList<String>()
        details += costText
        if (!techScreen.gamepadIsResearched(tech))
            techScreen.gamepadTurns(tech)?.let { details += "$it${Fonts.turn}" }
        techScreen.gamepadQueuePosition(tech)?.let { details += "{Queue}: #$it".tr() }
        add(details.joinToString("   ").toLabel()).padBottom(6f).row()

        if (tech.prerequisites.isNotEmpty())
            add("{Requires}: ${tech.prerequisites.joinToString { it.tr() }}".tr().toLabel(Color.LIGHT_GRAY))
                .padBottom(10f).row()

        val unlocks = techScreen.gamepadUnlocks(tech)
        if (unlocks.isNotEmpty()) {
            add("Unlocks:".toLabel(fontSize = 20)).left().padBottom(4f).row()
            val list = com.badlogic.gdx.scenes.scene2d.ui.Table()
            for (name in unlocks) {
                val label = "• ${name.tr()}".toLabel().apply { wrap = true }
                list.add(label).width(techScreen.stage.width * 0.55f).left().padBottom(4f).row()
            }
            add(list).left().padLeft(10f).padBottom(10f).row()
        }

        val description = techScreen.gamepadDescription(tech)
        if (description.isNotBlank()) {
            val label = description.toLabel(fontSize = 16)
            label.wrap = true
            add(label).width(techScreen.stage.width * 0.6f).padBottom(6f).row()
        }

        val blocker = techScreen.gamepadResearchBlocker(tech)
        addButton(if (blocker == null) "Research" else blocker) {
            close()
            techScreen.gamepadResearch(tech)
        }.apply { if (blocker != null) actor.disable() }
        if (!techScreen.gamepadIsFreeTechPick)
            addButton("Add to queue") {
                close()
                techScreen.gamepadAddToQueue(tech)
            }.apply { if (!techScreen.gamepadCanQueue(tech)) actor.disable() }
        addCloseButton("Back")
        open()
    }
}
