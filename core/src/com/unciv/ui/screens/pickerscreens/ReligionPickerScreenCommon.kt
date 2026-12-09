package com.unciv.ui.screens.pickerscreens

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.ui.Button
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.unciv.Constants
import com.unciv.UncivGame
import com.unciv.logic.civilization.Civilization
import com.unciv.logic.civilization.managers.ReligionManager
import com.unciv.models.UncivSound
import com.unciv.models.ruleset.Belief
import com.unciv.models.ruleset.BeliefType
import com.unciv.models.translations.tr
import com.unciv.ui.components.extensions.darken
import com.unciv.ui.components.extensions.disable
import com.unciv.ui.components.extensions.enable
import com.unciv.ui.components.extensions.toLabel
import com.unciv.ui.components.input.KeyboardBinding
import com.unciv.ui.components.input.onClick
import com.unciv.ui.components.input.gamepad.GamepadPrompt
import com.unciv.ui.components.widgets.WrappableLabel
import com.unciv.ui.screens.civilopediascreen.MarkupRenderer
import yairm210.purity.annotations.Readonly
import java.util.WeakHashMap

abstract class ReligionPickerScreenCommon(
    protected val choosingCiv: Civilization,
    disableScroll: Boolean = false
) : PickerScreen(disableScroll) {
    protected val gameInfo = choosingCiv.gameInfo
    protected val ruleset = gameInfo.ruleset

    private val descriptionTable = Table(skin)
    private var civilopediaLink = defaultLink

    protected class Selection {
        var button: Button? = null
            private set
        fun switch(newButton: Button) {
            button?.enable()
            button = newButton
            newButton.disable()
        }
        fun clear() { button = null }
        @Readonly fun isEmpty() = button == null
    }

    init {
        // Replace the PickerScreen's descriptionLabel
        descriptionTable.defaults().top().left().pad(10f)
        descriptionLabel.remove()
        descriptionScroll.apply {
            setScrollingDisabled(true, false)
            setupFadeScrollBars(0f, 0f)
            setScrollbarsOnTop(true)
            actor = descriptionTable
        }

        closeButton.isVisible = true
        setDefaultCloseAction()

        globalShortcuts.add(KeyboardBinding.Civilopedia) { openCivilopedia(civilopediaLink) }
    }

    override fun getCivilopediaRuleset() = ruleset

    protected fun setOKAction(buttonText: String, action: ReligionManager.() -> Unit) {
        rightSideButton.setText(buttonText.tr())
        rightSideButton.onClick(UncivSound.Choir) {
            choosingCiv.religionManager.action()
            UncivGame.Current.popScreen()
        }
    }

    protected fun getBeliefButton(
        belief: Belief? = null,
        beliefType: BeliefType? = null,
        withTypeLabel: Boolean = true
    ): Button {
        val labelWidth = stage.width * 0.5f - 52f  // 32f empirically measured padding inside button, 20f outside padding
        return Button(skin).apply {
            when {
                belief != null -> {
                    if (withTypeLabel)
                        add(belief.type.name.toLabel(fontColor = Color.valueOf(belief.type.color))).row()
                    val nameLabel = WrappableLabel(belief.name, labelWidth, fontSize = Constants.headingFontSize)
                    add(nameLabel.apply { wrap = true }).row()
                    val effectLabel = WrappableLabel(belief.uniqueObjects.filter { !it.isHiddenToUsers() }.map { it.getDisplayText() }
                        .joinToString("\n") { it.tr() }, labelWidth)
                    add(effectLabel.apply { wrap = true })
                }
                beliefType == BeliefType.Any ->
                    add("Choose any belief!".toLabel())
                beliefType != null ->
                    add("Choose a [$beliefType] belief!".toLabel())
                else -> throw(IllegalArgumentException("getBeliefButton must have one non-null parameter"))
            }
        }
    }

    protected fun Button.onClickSelect(selection: Selection, belief: Belief?, function: () -> Unit) {
        val button = this
        val select = {
            selection.switch(button)
            function()
            showBeliefDescription(belief)
        }
        onClick(select)
        selectActions[button] = select
    }

    /** What a tap on each selectable button does - for gamepad navigation, which selects without the click sound */
    private val selectActions = WeakHashMap<Button, () -> Unit>()

    /** Run [button]'s select action like a tap would. @return `false` if it has none or is the current selection */
    protected fun selectWithoutClick(button: Button): Boolean {
        if (!canSelect(button)) return false
        val action = selectActions[button] ?: return false
        action()
        return true
    }

    /** @return `true` if [button] can be selected now: it has a select action, is not the current selection and not blocked */
    protected fun canSelect(button: Button) =
        button in selectActions && !button.isDisabled && button.touchable == Touchable.enabled

    /** @return `true` if [button] has a select action (selected or not) */
    protected fun isSelectable(button: Button) = button in selectActions

    /** Show [belief]'s Civilopedia text in the bottom description, and make it the Civilopedia target */
    protected fun showBeliefDescription(belief: Belief?) {
        descriptionTable.clear()
        civilopediaLink = belief?.makeLink() ?: defaultLink
        if (belief == null) return
        descriptionScroll.scrollY = 0f
        descriptionScroll.updateVisualScroll()
        val labelWidth = if (descriptionScroll.width < 700f) descriptionScroll.width - 40f else 0f
        descriptionTable.apply {
            add(
                MarkupRenderer.render(
                    belief.getCivilopediaTextLines(withHeader = true), labelWidth
                ) { openCivilopedia(it) }
            )
            // Icon should it be needed:  CivilopediaImageGetters.belief(belief.getIconName(), 50f)
        }
    }

    /** Open the Civilopedia on the belief currently described */
    protected fun openDescribedInCivilopedia() = openCivilopedia(civilopediaLink)

    /** Disable a [Button] by setting its [touchable][Button.touchable] and the given [color] */
    protected fun Button.disable(color: Color) {
        touchable = Touchable.disabled
        this.color = color
    }

    // This forces this label to use an own clone of the default style. If not, hovering over the button will gray
    // out all the default-styled Labels on the screen - exact cause and why this does not affect other buttons unknown.
    // Note - only used for "Choose a [$beliefType] belief!"," "Choose an Icon and name..", "Found [$newReligionName]"
    // and displayName, and those are the labels _not_ affected by the quirk!
    protected fun String.toLabel() = Label(this.tr(), LabelStyle(skin[LabelStyle::class.java]))

    /** Gamepad controls shared by the religion pickers: X opens the Civilopedia on the described belief */
    protected abstract inner class ReligionGamepad : PickerScreenGamepad(this@ReligionPickerScreenCommon) {
        override fun infoText(entry: Entry) = ""
        override fun onInfo(entry: Entry): Boolean {
            openDescribedInCivilopedia()
            return true
        }
        override fun infoPrompt(entry: Entry): GamepadPrompt? =
            if (entry.data is Belief) GamepadPrompt(GamepadPrompt.X, "Civilopedia") else null
    }

    protected companion object {
        val redDisableColor = Color.RED.darken(0.25f)
        val greenDisableColor = Color.GREEN.darken(0.25f)
        const val defaultLink = "Tutorial/Religion"
    }
}
