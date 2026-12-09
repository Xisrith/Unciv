package com.unciv.ui.screens

import com.badlogic.gdx.Input
import com.badlogic.gdx.scenes.scene2d.Actor
import com.unciv.UncivGame
import com.unciv.logic.civilization.Civilization
import com.unciv.logic.civilization.managers.ReligionState
import com.unciv.models.Counter
import com.unciv.models.ruleset.BeliefType
import com.unciv.models.translations.tr
import com.unciv.testing.GdxTestRunner
import com.unciv.testing.TestGame
import com.unciv.ui.audio.MusicController
import com.unciv.ui.components.input.gamepad.GamepadPrompt
import com.unciv.ui.screens.basescreen.BaseScreen
import com.unciv.ui.screens.GamepadScreenTestSupport.focused
import com.unciv.ui.screens.GamepadScreenTestSupport.handler
import com.unciv.ui.screens.GamepadScreenTestSupport.press
import com.unciv.ui.screens.GamepadScreenTestSupport.promptFor
import com.unciv.ui.screens.GamepadScreenTestSupport.tick
import com.unciv.ui.screens.civilopediascreen.CivilopediaScreen
import com.unciv.ui.screens.diplomacyscreen.DiplomacyScreen
import com.unciv.ui.screens.pickerscreens.GreatPersonPickerScreen
import com.unciv.ui.screens.pickerscreens.ImprovementPickerScreen
import com.unciv.ui.screens.pickerscreens.PantheonPickerScreen
import com.unciv.ui.screens.pickerscreens.PolicyPickerScreen
import com.unciv.ui.screens.pickerscreens.PromotionPickerScreen
import com.unciv.ui.screens.pickerscreens.ReligiousBeliefsPickerScreen
import com.unciv.view.GameView
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito

/**
 * Drives the real screens that have dedicated gamepad controls, headless, with gamepad button presses.
 * Confirming actions often end with the screen popping itself, which needs a full game - those presses
 * are checked by their effect on the game state, before the pop.
 */
@RunWith(GdxTestRunner::class)
class GamepadScreensTests {
    private lateinit var testGame: TestGame
    private lateinit var civ: Civilization

    @Before
    fun setUp() {
        testGame = GamepadScreenTestSupport.setUp()
        civ = testGame.addCiv(isPlayer = true)
        testGame.gameInfo.currentPlayerCiv = civ
    }

    @After
    fun tearDown() = GamepadScreenTestSupport.tearDown()

    /** Press a button whose action may end by leaving the screen (which a headless test can't do) */
    private fun pressLeaving(screen: BaseScreen, keyCode: Int) {
        try {
            handler(screen).keyDown(keyCode)
        } catch (e: Throwable) {
            println("pressLeaving: $e")
            // popScreen / replaceCurrentScreen without a running game
        }
    }

    // region Social policies

    private fun PolicyPickerScreen.describedPolicy() =
        testGame.ruleset.policies.values.firstOrNull { it.getDescription() == descriptionLabel.text.toString() }?.name

    @Test
    fun policiesFocusPreviewsAndAAdopts() {
        testGame.addCity(civ, testGame.getTile(0, 0)) // a civ without cities is defeated
        civ.policies.freePolicies = 2
        civ.policies.adopt(testGame.ruleset.policyBranches["Tradition"]!!)
        val screen = PolicyPickerScreen(civ, canChangeState = true)
        tick(screen)

        // Starts on a policy that can be adopted, already selected
        val first = screen.describedPolicy()
        assertNotNull("focus should preview a policy", first)
        assertEquals("Tradition", testGame.ruleset.policies[first]!!.branch.name)
        assertEquals("Adopt [$first]".tr(), promptFor(screen, GamepadPrompt.A))

        // Moving previews the neighbour
        press(screen, Input.Keys.DPAD_RIGHT)
        val second = screen.describedPolicy()
        assertNotNull(second)
        second!!
        assertNotEquals(first, second)

        // Bumpers jump to another branch; its Adopt button shows the branch description
        press(screen, Input.Keys.BUTTON_R1)
        assertTrue(screen.descriptionLabel.text.toString(), screen.descriptionLabel.text.startsWith("On adoption".tr()))
        assertEquals("Switch branch", promptFor(screen, GamepadPrompt.BUMPERS))
        press(screen, Input.Keys.BUTTON_L1)
        assertEquals(second, screen.describedPolicy()) // remembered

        // A adopts (asynchronously, like the touch button)
        assertEquals("Adopt [$second]".tr(), promptFor(screen, GamepadPrompt.A))
        run {
            handler(screen).keyDown(Input.Keys.BUTTON_A)
            val deadline = System.currentTimeMillis() + 5000
            while (!civ.policies.isAdopted(second) && System.currentTimeMillis() < deadline) Thread.sleep(20)
            assertTrue("A should adopt $second", civ.policies.isAdopted(second))
        }
    }

    // endregion

    // region Promotions

    @Test
    fun promotionsFocusSelectsAndAPromotes() {
        GamepadScreenTestSupport.mockWorldScreen()
        val unit = testGame.addUnit("Warrior", civ, testGame.getTile(0, 0))
        unit.promotions.XP = 30
        unit.currentMovement = 2f
        val view = GameView(testGame.gameInfo, civ).getMapUnitView(unit)
        val screen = PromotionPickerScreen(view)
        tick(screen)

        val aPrompt = promptFor(screen, GamepadPrompt.A)
        assertNotNull("A should offer a promotion", aPrompt)
        val promotion = screen.rightSideButton.text.toString()
        assertTrue(aPrompt!!.contains(promotion))
        assertTrue(screen.descriptionLabel.text.contains(promotion))
        assertEquals("Rename", promptFor(screen, GamepadPrompt.Y))

        press(screen, Input.Keys.DPAD_DOWN)
        assertNotEquals(promotion, screen.rightSideButton.text.toString())
        press(screen, Input.Keys.DPAD_UP)
        assertEquals(promotion, screen.rightSideButton.text.toString())

        val before = unit.promotions.numberOfPromotions
        pressLeaving(screen, Input.Keys.BUTTON_A)
        assertTrue("A should promote ($promotion)", unit.promotions.numberOfPromotions > before || unit.promotions.XP < 30)
    }

    // endregion

    // region Great person

    @Test
    fun greatPersonFocusSelects() {
        GamepadScreenTestSupport.mockWorldScreen()
        civ.greatPeople.freeGreatPeople = 1
        testGame.addCity(civ, testGame.getTile(0, 0))
        val screen = GreatPersonPickerScreen(UncivGame.Current.worldScreen!!, civ)
        tick(screen)

        val first = screen.rightSideButton.text.toString()
        assertTrue(first, first.startsWith("Get".tr()))
        assertEquals(first, promptFor(screen, GamepadPrompt.A))
        assertNull("no way back from a free great person", promptFor(screen, GamepadPrompt.B))
        press(screen, Input.Keys.DPAD_DOWN)
        assertNotEquals(first, screen.rightSideButton.text.toString())
        assertNotNull(promptFor(screen, GamepadPrompt.X)) // description popup
        press(screen, Input.Keys.BUTTON_X)
        assertNotNull(screen.stage.actors.firstOrNull { it.javaClass.simpleName == "GamepadInfoPopup" })
    }

    // endregion

    // region Improvements

    @Test
    fun improvementsFocusSelectsAndAPicks() {
        GamepadScreenTestSupport.mockWorldScreen()
        testGame.makeHexagonalMap(2)
        val tile = testGame.setTileTerrain(testGame.getTile(0, 0).position, "Grassland")
        testGame.addCity(civ, testGame.getTile(1, 0))
        tile.setOwningCity(civ.cities.first())
        for (tech in testGame.ruleset.technologies.keys) civ.tech.addTechnology(tech)
        val worker = testGame.addUnit("Worker", civ, tile)
        worker.currentMovement = 2f
        val gameView = GameView(testGame.gameInfo, civ)
        var accepted = false
        val screen = ImprovementPickerScreen(gameView.getTile(tile), gameView.getMapUnitView(worker)) { accepted = true }
        tick(screen)

        val first = screen.rightSideButton.text.toString()
        assertEquals("Pick improvement", promptFor(screen, GamepadPrompt.A))
        assertTrue(screen.descriptionLabel.text.isNotEmpty())
        press(screen, Input.Keys.DPAD_DOWN)
        val second = screen.rightSideButton.text.toString()
        assertNotEquals(first, second)

        pressLeaving(screen, Input.Keys.BUTTON_A)
        assertTrue(accepted)
        assertEquals(second, tile.improvementInProgress?.tr())
    }

    // endregion

    // region Religion

    @Test
    fun pantheonFocusSelectsAndAFollows() {
        GamepadScreenTestSupport.mockWorldScreen()
        civ.religionManager.storedFaith = 1000
        val screen = PantheonPickerScreen(civ)
        tick(screen)

        val prompt = promptFor(screen, GamepadPrompt.A)
        assertNotNull(prompt)
        assertTrue(prompt!!, prompt.startsWith("Follow".tr()))
        assertEquals("Civilopedia", promptFor(screen, GamepadPrompt.X))
        press(screen, Input.Keys.DPAD_DOWN)
        val chosen = promptFor(screen, GamepadPrompt.A)
        assertNotEquals(prompt, chosen)

        pressLeaving(screen, Input.Keys.BUTTON_A)
        assertEquals(ReligionState.Pantheon, civ.religionManager.religionState)
    }

    @Test
    fun foundingAReligionWithTheGamepad() {
        GamepadScreenTestSupport.mockWorldScreen()
        val holyCity = testGame.addCity(civ, testGame.getTile(0, 0))
        GamepadScreenTestSupport.setPrivate(civ.religionManager, "religionState", ReligionState.FoundingReligion)
        GamepadScreenTestSupport.setPrivate(civ.religionManager, "foundingCityId", holyCity.id)
        val beliefs = Counter<BeliefType>().apply {
            add(BeliefType.Founder, 1)
            add(BeliefType.Follower, 1)
        }
        val screen = ReligiousBeliefsPickerScreen(civ, beliefs, pickIconAndName = true)
        tick(screen)

        // Starts on the religion icons
        assertEquals("Choose icon", promptFor(screen, GamepadPrompt.A))
        press(screen, Input.Keys.BUTTON_A) // pick the icon: moves on to the first belief slot
        assertEquals("Choose a belief", promptFor(screen, GamepadPrompt.A))
        press(screen, Input.Keys.BUTTON_A) // into the slot's choices
        val firstChoice = promptFor(screen, GamepadPrompt.A)
        assertTrue(firstChoice ?: "no prompt", firstChoice?.startsWith("Choose".tr()) == true)
        press(screen, Input.Keys.BUTTON_A) // take it: on to the next empty slot
        assertEquals("Choose a belief", promptFor(screen, GamepadPrompt.A))
        assertNull("not complete yet", promptFor(screen, GamepadPrompt.START))
        press(screen, Input.Keys.BUTTON_A)
        press(screen, Input.Keys.DPAD_DOWN) // any other follower belief
        press(screen, Input.Keys.BUTTON_A)
        val found = promptFor(screen, GamepadPrompt.START)
        assertNotNull("Start should found the religion", found)

        pressLeaving(screen, Input.Keys.BUTTON_START)
        val religion = civ.religionManager.religion
        assertNotNull(religion)
        assertEquals(2, religion!!.getAllBeliefsOrdered().count())
    }

    // endregion

    // region Civilopedia

    @Test
    fun civilopediaDpadBrowsesAndALeadsIntoLinks() {
        val screen = CivilopediaScreen(testGame.ruleset, link = "Unit/Warrior")
        tick(screen)
        assertEquals("Warrior", focused(screen)?.name)

        press(screen, Input.Keys.DPAD_DOWN)
        val next = focused(screen)?.name
        assertNotEquals("Warrior", next)
        press(screen, Input.Keys.DPAD_UP)
        assertEquals("Warrior", focused(screen)?.name)

        press(screen, Input.Keys.BUTTON_R1)
        assertNull("another category", testGame.ruleset.units[focused(screen)?.name])

        press(screen, Input.Keys.BUTTON_L1)
        assertEquals("Warrior", focused(screen)?.name) // categories remember their entry
        assertEquals("Links", promptFor(screen, GamepadPrompt.A))
        val listButton = focused(screen)
        press(screen, Input.Keys.BUTTON_A)
        assertNotSame(listButton, focused(screen))
        assertEquals("Open link", promptFor(screen, GamepadPrompt.A))
        press(screen, Input.Keys.BUTTON_B)
        assertEquals("Warrior", focused(screen)?.name)
    }

    // endregion

    // region Diplomacy

    @Test
    fun diplomacyCivListPreviewsAndBumpersSwitchCivs() {
        UncivGame.Current.musicController = Mockito.mock(MusicController::class.java)
        GamepadScreenTestSupport.mockWorldScreen()
        testGame.makeHexagonalMap(4)
        val others = (1..2).map { testGame.addCiv() }
        for ((i, other) in others.withIndex()) testGame.addCity(other, testGame.getTile(i * 3 - 3, 0)) // alive
        testGame.gameInfo.currentPlayerCiv = Civilization() // meeting as the current player would save settings
        for (other in others) civ.diplomacyFunctions.makeCivilizationsMeet(other)
        testGame.gameInfo.currentPlayerCiv = civ
        val screen = DiplomacyScreen(GameView(testGame.gameInfo, civ).civView)
        tick(screen)

        val firstCivButton = focused(screen)
        assertNotNull(firstCivButton)
        assertEquals("Options", promptFor(screen, GamepadPrompt.A))
        press(screen, Input.Keys.DPAD_DOWN) // selects the second civ: its options appear on the right
        val secondCivButton = focused(screen)
        assertNotSame(firstCivButton, secondCivButton)
        val civButtons = setOf(firstCivButton, secondCivButton)
        fun inOptions() = focused(screen).let { it != null && it !in civButtons && stageX(it) > stageX(secondCivButton!!) }

        press(screen, Input.Keys.BUTTON_A) // into the options shown on the right
        assertTrue(inOptions())
        assertEquals("Select", promptFor(screen, GamepadPrompt.A))
        press(screen, Input.Keys.BUTTON_R1) // next civ (wraps to the first), staying in the options
        assertTrue(inOptions())
        for (i in 0..5) if (inOptions()) press(screen, Input.Keys.DPAD_LEFT) // back to the list, on the selected civ
        assertSame(firstCivButton, focused(screen))
    }

    // endregion


    private fun stageX(actor: Actor) = actor.localToStageCoordinates(com.badlogic.gdx.math.Vector2(0f, 0f)).x
}
