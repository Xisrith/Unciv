package com.unciv.ui.screens.pickerscreens

import com.badlogic.gdx.scenes.scene2d.ui.Button
import com.unciv.logic.civilization.Civilization
import com.unciv.models.ruleset.Belief
import com.unciv.models.ruleset.BeliefType
import com.unciv.models.ruleset.unique.GameContext
import com.unciv.models.ruleset.unique.UniqueType
import com.unciv.models.translations.tr
import com.unciv.ui.components.input.gamepad.GamepadHandler
import com.unciv.ui.components.input.gamepad.GamepadPrompt

class PantheonPickerScreen(
    choosingCiv: Civilization
) : ReligionPickerScreenCommon(choosingCiv) {
    private var selectedPantheon: Belief? = null
    private val selection = Selection()
    private val beliefButtons = ArrayList<Pair<Belief, Button>>()

    init {
        topTable.defaults().pad(10f).fillX()

        for (belief in ruleset.beliefs.values) {
            if (belief.type != BeliefType.Pantheon) continue
            val beliefButton = getBeliefButton(belief, withTypeLabel = false)
            if (choosingCiv.religionManager.getReligionWithBelief(belief) == null && beliefIsAllowed(belief, choosingCiv)) {
                beliefButton.onClickSelect(selection, belief) {
                    selectedPantheon = belief
                    pick("Follow [${belief.name}]".tr())
                }
            } else {
                beliefButton.disable(redDisableColor)
            }
            topTable.add(beliefButton).row()
            beliefButtons += belief to beliefButton
        }

        setOKAction("Choose a pantheon") {
            chooseBeliefs(listOf(selectedPantheon!!), useFreeBeliefs = usingFreeBeliefs())
        }
    }
    fun beliefIsAllowed(belief: Belief, choosingCiv: Civilization): Boolean {
        if (belief.getMatchingUniques(UniqueType.OnlyAvailable, GameContext.IgnoreConditionals)
                .any { !it.conditionalsApply(choosingCiv.state) })
            return false
        if (belief.getMatchingUniques(UniqueType.Unavailable, choosingCiv.state).any())
            return false
        return true
    }

    override fun createGamepadHandler(): GamepadHandler = Gamepad()

    /** Gamepad controls: focusing an available pantheon selects it, A follows it. Taken ones are only described. */
    private inner class Gamepad : ReligionGamepad() {
        override fun entries() = beliefButtons.map { (belief, button) -> Entry(button, 0, belief.name, belief) }

        override fun initialEntry(entries: List<Entry>): Entry? =
            entries.firstOrNull { it.data == selectedPantheon }
                ?: entries.firstOrNull { isSelectable(it.actor as Button) }
                ?: super.initialEntry(entries)

        override fun wrapsVertically(section: Int) = true

        override fun onFocus(entry: Entry) {
            val button = entry.actor as Button
            if (isSelectable(button)) {
                selectWithoutClick(button)
            } else {
                showBeliefDescription(entry.data as Belief)
            }
        }

        private fun isChosen(entry: Entry) = entry.data == selectedPantheon && isSelectable(entry.actor as Button)

        override fun onPrimary(entry: Entry) {
            if (isChosen(entry)) confirm()
        }

        override fun primaryPrompt(entry: Entry): GamepadPrompt? =
            if (isChosen(entry) && canConfirm()) GamepadPrompt(GamepadPrompt.A, confirmLabel()) else null
    }
}
