package com.unciv.ui.screens.pickerscreens

import com.badlogic.gdx.scenes.scene2d.ui.Button
import com.unciv.UncivGame
import com.unciv.logic.civilization.Civilization
import com.unciv.models.UncivSound
import com.unciv.models.ruleset.unit.BaseUnit
import com.unciv.models.translations.tr
import com.unciv.ui.images.ImageGetter
import com.unciv.ui.components.extensions.isEnabled
import com.unciv.ui.components.input.KeyboardBinding
import com.unciv.ui.components.input.gamepad.GamepadHandler
import com.unciv.ui.components.input.keyShortcuts
import com.unciv.ui.components.input.onActivation
import com.unciv.ui.components.input.onClick
import com.unciv.ui.components.input.onDoubleClick
import com.unciv.ui.screens.worldscreen.WorldScreen

class GreatPersonPickerScreen(val worldScreen: WorldScreen, val civInfo: Civilization) : PickerScreen() {
    private var theChosenOne: BaseUnit? = null
    private val unitButtons = ArrayList<Pair<BaseUnit, Button>>()

    init {
        worldScreen.autoPlay.stopAutoPlay()
        closeButton.isVisible = false
        rightSideButton.setText("Choose a free great person".tr())

        val greatPersonUnits = civInfo.greatPeople.getGreatPeople()
        val availableGreatPeople = civInfo.greatPeople.getFreeGreatPersonOptions()
        if (availableGreatPeople.isEmpty()) {
            descriptionLabel.setText("Unavailable".tr())
            allowClose()
        }

        for (unit in greatPersonUnits) {
            val button =
                PickerPane.getPickerOptionButton(ImageGetter.getUnitIcon(unit), unit.name)
            button.pack()
            button.isEnabled = unit in availableGreatPeople
            if (button.isEnabled) {
                button.onClick { select(unit) }

                button.onDoubleClick(UncivSound.Choir) { confirmAction() }
            }
            topTable.add(button).pad(10f).row()
            unitButtons += unit to button
        }

        rightSideButton.onClick(UncivSound.Choir) {
            confirmAction()
        }

        descriptionLabel.onActivation {
            openCivilopedia(theChosenOne?.makeLink().orEmpty())
        }
        descriptionLabel.keyShortcuts.add(KeyboardBinding.Civilopedia)
    }

    private fun select(unit: BaseUnit) {
        theChosenOne = unit
        pick("Get [${unit.name}]".tr())
        descriptionLabel.setText(unit.getShortDescription())
    }

    private fun confirmAction() {
        val chosenUnit = theChosenOne ?: return
        val currentOptions = civInfo.greatPeople.getFreeGreatPersonOptions()
        if (currentOptions.none { it.name == chosenUnit.name }) {
            descriptionLabel.setText("Unavailable".tr())
            if (currentOptions.isEmpty()) {
                worldScreen.deferFreeGreatPersonPicker = worldScreen.hasPendingFreeGreatPerson()
                UncivGame.Current.popScreen()
            } else {
                theChosenOne = null
                setRightSideButtonEnabled(false)
                // Reopening rebuilds buttons if the set of available choices changed.
                allowClose()
            }
            return
        }
        if (civInfo.greatPeople.chooseFreeGreatPerson(chosenUnit.name) == null) {
            descriptionLabel.setText("No space to place this unit".tr())
            allowClose()
            return
        }
        worldScreen.deferFreeGreatPersonPicker = false
        UncivGame.Current.popScreen()
    }

    private fun allowClose() {
        if (closeButton.isVisible) return
        worldScreen.deferFreeGreatPersonPicker = true
        closeButton.isVisible = true
        setDefaultCloseAction()
    }

    override fun createGamepadHandler(): GamepadHandler = Gamepad()

    /** Gamepad controls: focusing a great person selects it, A gets it. Unavailable ones only show their description. */
    private inner class Gamepad : PickerScreenGamepad(this@GreatPersonPickerScreen) {
        override fun entries() = unitButtons.map { (unit, button) -> Entry(button, 0, unit.name, unit) }

        override fun initialEntry(entries: List<Entry>): Entry? =
            entries.firstOrNull { (it.actor as Button).isEnabled } ?: super.initialEntry(entries)

        override fun wrapsVertically(section: Int) = true

        override fun onFocus(entry: Entry) {
            val unit = entry.data as BaseUnit
            if ((entry.actor as Button).isEnabled) return select(unit)
            theChosenOne = null
            setRightSideButtonEnabled(false)
            descriptionLabel.setText("{Unavailable}\n".tr() + unit.getShortDescription())
        }
    }
}
