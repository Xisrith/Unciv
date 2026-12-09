package com.unciv.ui.screens.pickerscreens

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.ui.Button
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.utils.Align
import com.unciv.Constants
import com.unciv.logic.civilization.Civilization
import com.unciv.logic.civilization.managers.ReligionState
import com.unciv.models.Counter
import com.unciv.models.Religion
import com.unciv.models.ruleset.Belief
import com.unciv.models.ruleset.BeliefType
import com.unciv.models.ruleset.unique.GameContext
import com.unciv.models.ruleset.unique.UniqueType
import com.unciv.models.translations.tr
import com.unciv.ui.components.widgets.AutoScrollPane
import com.unciv.ui.components.extensions.addSeparator
import com.unciv.ui.components.extensions.addSeparatorVertical
import com.unciv.ui.components.extensions.disable
import com.unciv.ui.components.extensions.enable
import com.unciv.ui.components.input.onClick
import com.unciv.ui.components.input.activate
import com.unciv.ui.components.input.gamepad.GamepadHandler
import com.unciv.ui.components.input.gamepad.GamepadPrompt
import com.unciv.ui.components.extensions.packIfNeeded
import com.unciv.ui.components.extensions.surroundWithCircle
import com.unciv.ui.images.ImageGetter
import com.unciv.ui.popups.AskTextPopup

class ReligiousBeliefsPickerScreen (
    choosingCiv: Civilization,
    numberOfBeliefsCanChoose: Counter<BeliefType>,
    pickIconAndName: Boolean
): ReligionPickerScreenCommon(choosingCiv, disableScroll = true) {
    // Roughly follows the layout of the original (although I am not very good at UI designing, so please improve this)

    private val topReligionIcons = Table() // Top of the layout, contains icons for religions
    private val leftChosenBeliefs = Table() // Left middle part, contains buttons to select the types of beliefs to choose
    private val leftScrollPane = AutoScrollPane(leftChosenBeliefs)
    private val rightBeliefsToChoose = Table() // Right middle part, contains the beliefs to choose
    private val rightScrollPane = AutoScrollPane(rightBeliefsToChoose)

    private val middlePanes = Table()

    private var iconSelection = Selection()
    private var displayName: String? = null
    private var religionName: String? = null

    // One entry per new Belief to choose - the left side will offer these below the choices from earlier in the game
    class BeliefToChoose(val type: BeliefType, var belief: Belief? = null)
    private val beliefsToChoose: Array<BeliefToChoose> =
        numberOfBeliefsCanChoose.flatMap { entry -> (0 until entry.value).map { BeliefToChoose(entry.key) } }.toTypedArray()

    private var leftSelection = Selection()
    private var leftSelectedIndex = -1
    private var rightSelection = Selection()

    // Buttons by panel, for gamepad navigation - rebuilt with their tables
    private val iconButtons = ArrayList<Pair<String, Button>>()
    private var renameButton: Button? = null
    /** Left side: (button, index into [beliefsToChoose] or -1 for beliefs adopted earlier, belief shown) */
    private val leftButtons = ArrayList<Triple<Button, Int, Belief?>>()
    private val rightButtons = ArrayList<Pair<Belief, Button>>()
    private val choosingIcon = pickIconAndName

    private val currentReligion = choosingCiv.religionManager.religion
        ?: Religion("None", gameInfo, choosingCiv, gameInfo.turns)

    init {
        leftChosenBeliefs.defaults().right().pad(10f).fillX()
        rightBeliefsToChoose.defaults().left().pad(10f).fillX()

        if (pickIconAndName) setupChoosableReligionIcons()
        else setupVisibleReligionIcons()

        updateLeftTable()

        middlePanes.add(leftScrollPane)
        middlePanes.addSeparatorVertical()
        middlePanes.add(rightScrollPane)

        topTable.add(topReligionIcons).minHeight(topReligionIcons.prefHeight).row()
        topTable.addSeparator()
        topTable.add(middlePanes)

        setOKAction(
            if (pickIconAndName) "Choose a Religion"
            else "Enhance [${currentReligion.getReligionDisplayName()}]"
        ) {
            if (civInfo.religionManager.religionState == ReligionState.FoundingReligion)
                civInfo.religionManager.foundReligion(displayName!!, religionName!!)
            chooseBeliefs(beliefsToChoose.map { it.belief!! }, usingFreeBeliefs())
        }
    }

    private fun checkAndEnableRightSideButton() {
        if (religionName == null || displayName == null) return
        if (beliefsToChoose.any { it.belief == null }) return
        rightSideButton.enable()
    }

    private fun setupChoosableReligionIcons() {
        val descriptionLabel = "Choose an Icon and name for your Religion".toLabel()

        fun changeDisplayedReligionName(newReligionName: String) {
            displayName = newReligionName
            rightSideButton.label = "Found [$newReligionName]".toLabel()
            descriptionLabel.setText(newReligionName.tr())
        }

        val changeReligionNameButton = Button(
            ImageGetter.getImage("OtherIcons/Pencil").apply { this.color = ImageGetter.CHARCOAL }.surroundWithCircle(30f),
            skin
        )

        addIconsScroll { button, religionName ->
            button.onClickSelect(iconSelection, null) {
                changeDisplayedReligionName(religionName)
                this.religionName = religionName
                changeReligionNameButton.enable()

                checkAndEnableRightSideButton()
            }
        }

        val labelTable = Table()
        labelTable.add(descriptionLabel).pad(5f)
        labelTable.add(changeReligionNameButton).pad(5f).row()
        topReligionIcons.add(labelTable).center().pad(5f).row()

        changeReligionNameButton.onClick {
            AskTextPopup(
                this,
                label = "Choose a name for your religion",
                icon = ImageGetter.getReligionPortrait(religionName!!, 80f),
                defaultText = religionName!!,
                validate = { religionName ->
                    religionName != Constants.noReligionName
                    && ruleset.religions.none { it == religionName }
                    && gameInfo.religions.none { it.value.name == religionName }
                    && religionName != ""
                },
                actionOnOk = { changeDisplayedReligionName(it) }
            ).open()
        }
        changeReligionNameButton.disable()
        renameButton = changeReligionNameButton
    }

    private fun setupVisibleReligionIcons() {
        topReligionIcons.clear()
        religionName = currentReligion.name
        displayName = currentReligion.getReligionDisplayName()
        val descriptionLabel = displayName!!.toLabel()
        addIconsScroll { button, _ ->
            button.disable()
        }
        topReligionIcons.add(descriptionLabel).center().padBottom(15f)
    }

    private fun addIconsScroll(buttonSetup: (Button, String)->Unit) {
        var scrollTo = 0f
        val iconsTable = Table()
        iconsTable.align(Align.center)

        for (religionName in ruleset.religions) {
            if (religionName == this.religionName)
                scrollTo = iconsTable.packIfNeeded().prefWidth
            val button = Button(ImageGetter.getReligionPortrait(religionName, 60f), skin)
            buttonSetup(button, religionName)
            iconButtons += religionName to button
            if (religionName == this.religionName) button.disable(Color(greenDisableColor))
            else if (gameInfo.religions.keys.any { it == religionName }) button.disable(
                redDisableColor
            )
            iconsTable.add(button).pad(5f)
        }
        iconsTable.row()

        AutoScrollPane(iconsTable, skin).apply {
            setScrollingDisabled(false, true)
            setupFadeScrollBars(0f, 0f)  // only way to "remove" scrollbar
            setScrollbarsOnTop(true) // don't waste space on scrollbar
            topReligionIcons.add(this).padBottom(10f).row()
            layout()
            scrollX = scrollTo - (width - 70f) / 2  // 70 = button width incl pad
        }
    }

    private fun updateLeftTable() {
        leftChosenBeliefs.clear()
        leftButtons.clear()
        leftSelection.clear()

        for (belief in currentReligion.getAllBeliefsOrdered()) {
            val beliefButton = getBeliefButton(belief)
            leftChosenBeliefs.add(beliefButton).row()
            leftButtons += Triple(beliefButton, -1, belief)
            beliefButton.disable(Color.GREEN)
        }

        for ((index, entry) in beliefsToChoose.withIndex()) {
            addChoosableBeliefButton(entry.belief, entry.type, index)
        }

        equalizeAllButtons(leftChosenBeliefs)
    }

    private fun loadRightTable(beliefType: BeliefType, leftButtonIndex: Int) {
        var selectedButtonY = 0f
        var selectedButtonHeight = 0f
        rightBeliefsToChoose.clear()
        rightButtons.clear()
        rightSelection.clear()
        val availableBeliefs = ruleset.beliefs.values
            .filter { it.type == beliefType || beliefType == BeliefType.Any }

        val civReligionManager = currentReligion.foundingCiv.religionManager

        for (belief in availableBeliefs) {
            val beliefButton = getBeliefButton(belief)
            when {
                beliefsToChoose[leftButtonIndex].belief == belief -> {
                    selectedButtonY = rightBeliefsToChoose.packIfNeeded().prefHeight
                    selectedButtonHeight = beliefButton.packIfNeeded().prefHeight + 20f
                    rightSelection.switch(beliefButton)
                }
                beliefsToChoose.any { it.belief == belief } ||
                        currentReligion.hasBelief(belief.name) -> {
                    // The Belief button should be disabled because you already have it selected
                    beliefButton.disable(greenDisableColor)
                }
                civReligionManager.getReligionWithBelief(belief) != null
                        && civReligionManager.getReligionWithBelief(belief) != currentReligion -> {
                    // The Belief is not available because someone already has it
                    beliefButton.disable(redDisableColor)
                }
                belief.getMatchingUniques(UniqueType.OnlyAvailable, GameContext.IgnoreConditionals)
                    .any { !it.conditionalsApply(choosingCiv.state) } ->
                    // The Belief is blocked
                    beliefButton.disable(redDisableColor)
                belief.getMatchingUniques(UniqueType.Unavailable, choosingCiv.state).any() ->
                    // The Belief is blocked
                    beliefButton.disable(redDisableColor)

                else ->
                    beliefButton.onClickSelect(rightSelection, belief) {
                        beliefsToChoose[leftButtonIndex].belief = belief
                        updateLeftTable()
                        checkAndEnableRightSideButton()
                    }
            }
            rightBeliefsToChoose.add(beliefButton).row()
            rightButtons += belief to beliefButton
        }
        equalizeAllButtons(rightBeliefsToChoose)

        if (rightSelection.isEmpty()) return
        rightScrollPane.layout()
        rightScrollPane.scrollY = selectedButtonY - (rightScrollPane.height - selectedButtonHeight) / 2
    }

    private fun equalizeAllButtons(table: Table) {
        val minWidth = table.cells.maxOfOrNull { it.prefWidth }
            ?: return

        for (buttonCell in table.cells) {
            if (buttonCell.actor is Button)
                buttonCell.minWidth(minWidth)
        }
    }

    private fun addChoosableBeliefButton(belief: Belief?, beliefType: BeliefType, index: Int) {
        val newBeliefButton = getBeliefButton(belief, beliefType)

        if (index == leftSelectedIndex) {
            leftSelection.switch(newBeliefButton)
            leftScrollPane.scrollY = leftChosenBeliefs.packIfNeeded().prefHeight -
                    (leftScrollPane.height - (newBeliefButton.prefHeight + 20f)) / 2
            leftScrollPane.updateVisualScroll()
        }
        leftChosenBeliefs.add(newBeliefButton).row()
        leftButtons += Triple(newBeliefButton, index, belief)

        newBeliefButton.onClickSelect(leftSelection, belief) {
            leftSelectedIndex = index
            loadRightTable(beliefType, index)
        }
    }

    // region Gamepad

    private class IconChoice(val name: String)
    private class SlotChoice(val index: Int)
    private object RenameChoice

    override fun createGamepadHandler(): GamepadHandler = Gamepad()

    /**
     * Gamepad controls over three panels - religion icons (when founding), the belief slots on the left,
     * the beliefs available for the selected slot on the right:
     * - Focusing a slot shows its choices on the right, focusing a belief describes it
     * - A on an icon picks it, A on a slot moves into its choices, A on a belief puts it in the slot
     *   and moves on to the next empty slot
     * - Start founds / enhances the religion once everything is chosen
     */
    private inner class Gamepad : ReligionGamepad() {
        override val sectionsLabel = "Switch panel"

        override fun entries(): List<Entry> {
            val result = ArrayList<Entry>()
            if (choosingIcon) {
                for ((name, button) in iconButtons) result += Entry(button, 0, "icon:$name", IconChoice(name))
                renameButton?.let { result += Entry(it, 0, "rename", RenameChoice) }
            }
            for ((button, index, belief) in leftButtons)
                result += if (index >= 0) Entry(button, 1, "slot:$index", SlotChoice(index))
                    else Entry(button, 1, "has:${belief?.name}", belief)
            for ((belief, button) in rightButtons) result += Entry(button, 2, "belief:${belief.name}", belief)
            return result
        }

        private fun slotEntries(entries: List<Entry>) = entries.filter { it.data is SlotChoice }

        private fun firstEmptySlot(entries: List<Entry>): Entry? =
            slotEntries(entries).firstOrNull { beliefsToChoose[(it.data as SlotChoice).index].belief == null }

        override fun initialEntry(entries: List<Entry>): Entry? {
            if (choosingIcon && religionName == null)
                entries.firstOrNull { it.data is IconChoice && canSelect(it.actor as Button) }
                    ?.let { return it }
            return firstEmptySlot(entries) ?: slotEntries(entries).firstOrNull() ?: super.initialEntry(entries)
        }

        override fun entryWhenEntering(section: Int, entries: List<Entry>): Entry? = when (section) {
            1 -> slotEntries(entries).firstOrNull { (it.data as SlotChoice).index == leftSelectedIndex }
                ?: firstEmptySlot(entries)
            2 -> entries.firstOrNull { it.section == 2 && it.actor === rightSelection.button }
            else -> null
        }

        override fun onFocus(entry: Entry) {
            when (val data = entry.data) {
                is SlotChoice -> selectWithoutClick(entry.actor as Button)
                is Belief -> showBeliefDescription(data)
            }
        }

        override fun onPrimary(entry: Entry) {
            val button = entry.actor as Button
            when (entry.data) {
                is IconChoice -> if (selectWithoutClick(button)) {
                    val entries = visibleEntries()
                    (firstEmptySlot(entries) ?: slotEntries(entries).firstOrNull())?.let { focus(it) }
                }
                RenameChoice -> button.activate()
                is SlotChoice -> {
                    val entries = visibleEntries()
                    val target = entryWhenEntering(2, entries)
                        ?: entries.firstOrNull { it.section == 2 && canSelect(it.actor as Button) }
                    target?.let { focus(it) }
                }
                is Belief -> if (entry.section == 2 && selectWithoutClick(button)) {
                    firstEmptySlot(visibleEntries())?.let { focus(it) }
                }
            }
        }

        override fun onStart(): Boolean = confirm()

        override fun primaryPrompt(entry: Entry): GamepadPrompt? {
            val button = entry.actor as Button
            return when (val data = entry.data) {
                is IconChoice -> if (canSelect(button)) GamepadPrompt(GamepadPrompt.A, "Choose icon") else null
                RenameChoice -> if (!button.isDisabled) GamepadPrompt(GamepadPrompt.A, "Rename") else null
                is SlotChoice -> GamepadPrompt(GamepadPrompt.A, "Choose a belief")
                is Belief -> if (entry.section == 2 && canSelect(button))
                    GamepadPrompt(GamepadPrompt.A, "Choose [${data.name}]".tr()) else null
                else -> null
            }
        }

        override fun extraPrompts(entry: Entry?): List<GamepadPrompt> =
            if (canConfirm()) listOf(GamepadPrompt(GamepadPrompt.START, confirmLabel())) else emptyList()
    }

    // endregion
}
