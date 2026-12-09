package com.unciv.ui.screens

import com.badlogic.gdx.Input
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.unciv.testing.GdxTestRunner
import com.unciv.ui.components.input.gamepad.EntryGamepadHandler
import com.unciv.ui.components.input.gamepad.GamepadHandler
import com.unciv.ui.components.input.gamepad.GamepadPrompt
import com.unciv.ui.components.input.gamepad.GamepadState
import com.unciv.ui.components.widgets.TabbedPager
import com.unciv.ui.screens.GamepadScreenTestSupport.focused
import com.unciv.ui.screens.GamepadScreenTestSupport.press
import com.unciv.ui.screens.GamepadScreenTestSupport.promptFor
import com.unciv.ui.screens.GamepadScreenTestSupport.tick
import com.unciv.ui.screens.basescreen.BaseScreen
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** The shared gamepad building blocks, on small synthetic screens */
@RunWith(GdxTestRunner::class)
class GamepadNavigationTests {
    @Before
    fun setUp() {
        GamepadScreenTestSupport.setUp()
    }

    @After
    fun tearDown() = GamepadScreenTestSupport.tearDown()

    /** Two columns: a 3-entry list (section 0) and a 2-entry list (section 1) */
    private class ListsScreen : BaseScreen() {
        val leftButtons = (0..2).map { TextButton("L$it", skin) }
        val rightButtons = (0..1).map { TextButton("R$it", skin) }
        val previewed = ArrayList<String>()
        val activated = ArrayList<String>()

        init {
            val table = Table()
            val leftColumn = Table().apply { for (b in leftButtons) add(b).pad(10f).row() }
            val rightColumn = Table().apply { for (b in rightButtons) add(b).pad(10f).row() }
            table.add(leftColumn).padRight(100f)
            table.add(rightColumn)
            table.setFillParent(true)
            stage.addActor(table)
            table.validate()
        }

        override fun createGamepadHandler(): GamepadHandler = object : EntryGamepadHandler(this) {
            override fun entries() =
                leftButtons.map { Entry(it, 0, it.text.toString()) } + rightButtons.map { Entry(it, 1, it.text.toString()) }
            override fun onFocus(entry: Entry) { previewed += (entry.actor as TextButton).text.toString() }
            override fun onPrimary(entry: Entry) { activated += (entry.actor as TextButton).text.toString() }
            override fun wrapsVertically(section: Int) = section == 0
        }
    }

    @Test
    fun focusStartsTopLeftAndPreviews() {
        val screen = ListsScreen()
        tick(screen)
        assertSame(screen.leftButtons[0], focused(screen))
        assertEquals(listOf("L0"), screen.previewed)
    }

    @Test
    fun dpadMovesSpatiallyAndWrapsLists() {
        val screen = ListsScreen()
        tick(screen)
        press(screen, Input.Keys.DPAD_DOWN)
        assertSame(screen.leftButtons[1], focused(screen))
        press(screen, Input.Keys.DPAD_DOWN)
        press(screen, Input.Keys.DPAD_DOWN) // wraps
        assertSame(screen.leftButtons[0], focused(screen))
        press(screen, Input.Keys.DPAD_UP) // wraps back
        assertSame(screen.leftButtons[2], focused(screen))
        press(screen, Input.Keys.DPAD_RIGHT)
        assertSame(screen.rightButtons[1], focused(screen)) // nearest in that direction
        assertEquals(listOf("L0", "L1", "L2", "L0", "L2", "R1"), screen.previewed)
    }

    @Test
    fun bumpersSwitchSectionsAndRememberThePlace() {
        val screen = ListsScreen()
        tick(screen)
        press(screen, Input.Keys.DPAD_DOWN)
        press(screen, Input.Keys.BUTTON_R1)
        assertSame(screen.rightButtons[0], focused(screen))
        press(screen, Input.Keys.DPAD_DOWN)
        press(screen, Input.Keys.BUTTON_L1)
        assertSame(screen.leftButtons[1], focused(screen))
        press(screen, Input.Keys.BUTTON_R1)
        assertSame(screen.rightButtons[1], focused(screen))
        assertEquals("Switch panel", promptFor(screen, GamepadPrompt.BUMPERS))
    }

    @Test
    fun aActivatesTheFocusedEntry() {
        val screen = ListsScreen()
        tick(screen)
        press(screen, Input.Keys.DPAD_DOWN)
        press(screen, Input.Keys.BUTTON_A)
        assertEquals(listOf("L1"), screen.activated)
    }

    @Test
    fun leftStickRepeatsLikeTheDpad() {
        val screen = ListsScreen()
        tick(screen)
        GamepadState.leftY = 1f // down
        tick(screen) // first press
        assertSame(screen.leftButtons[1], focused(screen))
        tick(screen, 10) // ~0.17 s: still within the initial delay
        assertSame(screen.leftButtons[1], focused(screen))
        tick(screen, 20) // past the delay: repeats
        assertSame(screen.leftButtons[0], focused(screen)) // repeated twice: L2, then wrapped around to L0
        GamepadState.leftY = 0f
    }

    /** A pager with three pages, the middle one disabled, each holding a button */
    private class TabsScreen : BaseScreen() {
        val pager = TabbedPager(minimumWidth = 400f, minimumHeight = 300f)
        val pageButtons = (0..2).map { TextButton("Content $it", skin) }

        init {
            for ((index, button) in pageButtons.withIndex())
                pager.addPage("Page $index", Table().apply { add(button) }, disabled = index == 1)
            pager.selectPage(0)
            pager.setFillParent(true)
            stage.addActor(pager)
            pager.validate()
        }
    }

    @Test
    fun bumpersSwitchTabsSkippingDisabledOnes() {
        val screen = TabsScreen()
        tick(screen)
        assertEquals("Tabs", promptFor(screen, GamepadPrompt.BUMPERS))
        press(screen, Input.Keys.BUTTON_R1)
        assertEquals(2, screen.pager.activePage)
        assertSame(screen.pageButtons[2], focused(screen))
        press(screen, Input.Keys.BUTTON_R1) // wraps
        assertEquals(0, screen.pager.activePage)
        assertSame(screen.pageButtons[0], focused(screen))
        press(screen, Input.Keys.BUTTON_L1)
        assertEquals(2, screen.pager.activePage)
    }
}
