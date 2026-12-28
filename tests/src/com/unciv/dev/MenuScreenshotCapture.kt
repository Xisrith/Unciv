package com.unciv.dev

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration
import com.badlogic.gdx.files.FileHandle
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.PixmapIO
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.unciv.UncivGame
import com.unciv.logic.GameInfo
import com.unciv.logic.GameStarter
import com.unciv.logic.civilization.AlertType
import com.unciv.logic.civilization.Civilization
import com.unciv.logic.civilization.PlayerType
import com.unciv.logic.civilization.PopupAlert
import com.unciv.logic.civilization.diplomacy.DiplomacyFlags
import com.unciv.logic.map.MapGeneratedMainType
import com.unciv.logic.map.MapSize
import com.unciv.logic.map.MapType
import com.unciv.logic.multiplayer.FriendList
import com.unciv.logic.multiplayer.chat.Chat
import java.util.UUID
import com.unciv.logic.trade.Trade
import com.unciv.logic.trade.TradeOffer
import com.unciv.logic.trade.TradeOfferType
import com.unciv.logic.trade.TradeRequest
import com.unciv.models.Counter
import com.unciv.models.metadata.BaseRuleset
import com.unciv.models.metadata.GameParameters
import com.unciv.models.metadata.GameSettings
import com.unciv.models.metadata.GameSetupInfo
import com.unciv.models.metadata.Player
import com.unciv.models.ruleset.BeliefType
import com.unciv.models.ruleset.RulesetCache
import com.unciv.ui.components.fonts.Fonts
import com.unciv.ui.components.input.gamepad.GamepadState
import com.unciv.ui.crashhandling.CrashScreen
import com.unciv.ui.popups.AskTextPopup
import com.unciv.ui.popups.AuthPopup
import com.unciv.ui.popups.ConfirmPopup
import com.unciv.ui.popups.UnitUpgradeMenu
import com.unciv.ui.popups.closeAllPopups
import com.unciv.ui.popups.options.OptionsPopup
import com.unciv.ui.screens.GameStartScreen
import com.unciv.ui.screens.LanguagePickerScreen
import com.unciv.ui.screens.LoadingScreen
import com.unciv.ui.screens.UniqueBuilderScreen
import com.unciv.ui.screens.basescreen.BaseScreen
import com.unciv.ui.screens.cityscreen.CityScreen
import com.unciv.ui.screens.cityscreen.DetailedStatsPopup
import com.unciv.ui.screens.civilopediascreen.CivilopediaScreen
import com.unciv.ui.screens.devconsole.DevConsolePopup
import com.unciv.ui.screens.diplomacyscreen.DiplomacyScreen
import com.unciv.ui.screens.espionage.EspionageScreen
import com.unciv.ui.screens.mainmenuscreen.MainMenuScreen
import com.unciv.ui.screens.mapeditorscreen.MapEditorScreen
import com.unciv.ui.screens.modmanager.ModManagementScreen
import com.unciv.ui.screens.multiplayerscreens.AddFriendScreen
import com.unciv.ui.screens.multiplayerscreens.AddMultiplayerGameScreen
import com.unciv.ui.screens.multiplayerscreens.EditFriendScreen
import com.unciv.ui.screens.multiplayerscreens.MultiplayerScreen
import com.unciv.ui.screens.multiplayerscreens.ViewFriendsListScreen
import com.unciv.ui.screens.newgamescreen.NewGameScreen
import com.unciv.ui.screens.overviewscreen.EmpireOverviewScreen
import com.unciv.ui.screens.pickerscreens.DiplomaticVotePickerScreen
import com.unciv.ui.screens.pickerscreens.DiplomaticVoteResultScreen
import com.unciv.ui.screens.pickerscreens.GreatPersonPickerScreen
import com.unciv.ui.screens.pickerscreens.ImprovementPickerScreen
import com.unciv.ui.screens.pickerscreens.PantheonPickerScreen
import com.unciv.ui.screens.pickerscreens.PolicyPickerScreen
import com.unciv.ui.screens.pickerscreens.PromotionPickerScreen
import com.unciv.ui.screens.pickerscreens.ReligiousBeliefsPickerScreen
import com.unciv.ui.screens.pickerscreens.TechPickerScreen
import com.unciv.ui.screens.savescreens.LoadGameScreen
import com.unciv.ui.screens.savescreens.SaveGameScreen
import com.unciv.ui.screens.victoryscreen.VictoryScreen
import com.unciv.ui.screens.worldscreen.AlertPopup
import com.unciv.ui.screens.worldscreen.PlayerReadyScreen
import com.unciv.ui.screens.worldscreen.TradePopup
import com.unciv.ui.screens.worldscreen.WorldScreen
import com.unciv.ui.screens.worldscreen.chat.ChatPopup
import com.unciv.ui.screens.worldscreen.mainmenu.WorldScreenMenuPopup
import com.unciv.ui.screens.worldscreen.mainmenu.WorldScreenMusicPopup
import com.unciv.ui.screens.worldscreen.status.MultiplayerStatusPopup
import com.unciv.ui.screens.worldscreen.status.NextTurnMenu
import com.unciv.ui.screens.worldscreen.unit.actions.GamepadUnitActionsPopup
import com.unciv.utils.Concurrency
import com.unciv.utils.Display
import com.unciv.utils.PlatformDisplay
import java.io.File
import java.util.zip.Deflater
import kotlin.system.exitProcess

/**
 * Captures 4:3 (960x720, ScreenSize.Small, GamepadState.controllerMode = true)
 * screenshots of every screen and major popup in Unciv.
 */
object MenuScreenshotCapture {
    private const val WIDTH = 960
    private const val HEIGHT = 720

    @JvmStatic
    fun main(args: Array<String>) {
        val outDir = File(args.firstOrNull { it.startsWith("--out=") }?.removePrefix("--out=")
            ?: "../../docs/ui-catalog/screenshots").absoluteFile
        outDir.mkdirs()

        System.setProperty("org.lwjgl.opengl.Display.allowSoftwareOpenGL", "true")
        System.setProperty("org.lwjgl.system.stackSize", "384")
        Display.platform = object : PlatformDisplay {}

        val config = Lwjgl3ApplicationConfiguration().apply {
            setWindowedMode(WIDTH, HEIGHT)
            setResizable(false)
            setTitle("Unciv UI Catalog Capture (960x720)")
            useVsync(false)
        }

        Lwjgl3Application(CaptureGame(outDir), config)
    }

    private data class CaptureStep(
        val fileName: String,
        val waitFrames: Int = 6,
        val setup: () -> Unit
    )

    private class CaptureGame(private val outDir: File) : UncivGame() {
        private var initialized = false
        private var worldScreenRef: WorldScreen? = null
        private var gameInfoRef: GameInfo? = null
        private var humanCivRef: Civilization? = null
        private var aiCivRef: Civilization? = null
        private var steps: List<CaptureStep> = emptyList()
        private var stepIndex = -1
        private var framesRemaining = 0
        private var waitingForWorld = false
        private var capturedCount = 0
        private var failedCount = 0

        override fun create() {
            Fonts.fontImplementation = FontDesktop()
            super.create()
            settings.language = "English"
            settings.updateLocaleFromLanguage()
            settings.isFreshlyCreated = false
            settings.screenSize = GameSettings.ScreenSize.Small
            settings.continuousRendering = true
            settings.showTutorials = false
            Gdx.graphics.setContinuousRendering(true)
        }

        private fun createSampleGame(): GameInfo {
            val ruleset = RulesetCache[BaseRuleset.Civ_V_GnK.fullName]!!
            val setup = GameSetupInfo().apply {
                gameParameters.apply {
                    baseRuleset = BaseRuleset.Civ_V_GnK.fullName
                    numberOfCityStates = 4
                    espionageEnabled = true
                    players.clear()
                    players.addAll(listOf(
                        Player("Rome", PlayerType.Human),
                        Player("Egypt", PlayerType.AI),
                        Player("Greece", PlayerType.AI),
                        Player("Babylon", PlayerType.AI)
                    ))
                }
                mapParameters.apply {
                    type = MapType.pangaea
                    shape = MapGeneratedMainType.generated
                    mapSize = MapSize.Tiny
                    seed = 42L
                }
            }
            val info = GameStarter.startNewGame(setup)
            val human = info.civilizations.first { it.isHuman() }
            val ais = info.civilizations.filter { it.isMajorCiv && !it.isHuman() }
            val cs = info.civilizations.firstOrNull { it.isCityState }

            // Found capital with the starting settler
            val settler = human.units.getCivUnits().firstOrNull { it.name == "Settler" }
            if (settler != null) {
                human.addCity(settler.currentTile.position)
                settler.destroy()
            }
            // Give human a worker & warrior with XP + techs for rich menus
            val capital = human.cities.first()
            val capitalTile = capital.getCenterTile()
            val neighborTile = capitalTile.neighbors.firstOrNull { !it.isWater && !it.isImpassible() } ?: capitalTile
            human.units.placeUnitNearTile(capitalTile.position, "Worker")
            val warrior = human.units.getCivUnits().firstOrNull { it.isMilitary() }
                ?: human.units.placeUnitNearTile(neighborTile.position, "Warrior")
            warrior?.promotions?.XP = 25

            // Unlock some early techs so upgrades/improvements/buildings appear
            listOf("Agriculture", "Pottery", "Mining", "Bronze Working", "Animal Husbandry", "Archery").forEach { tech ->
                if (ruleset.technologies.containsKey(tech) && !human.tech.isResearched(tech)) {
                    human.tech.addTechnology(tech)
                }
            }
            human.addGold(350)
            human.religionManager.storedFaith = 250
            human.policies.storedCulture = 100

            // Meet AI civs and a city-state
            ais.forEach { ai ->
                if (!human.knows(ai)) human.diplomacyFunctions.makeCivilizationsMeet(ai)
            }
            cs?.let { if (!human.knows(it)) human.diplomacyFunctions.makeCivilizationsMeet(it) }

            // Give AI a city too
            ais.forEach { ai ->
                val aiSettler = ai.units.getCivUnits().firstOrNull { it.name == "Settler" }
                if (aiSettler != null) {
                    ai.addCity(aiSettler.currentTile.position)
                    aiSettler.destroy()
                }
            }

            // Ensure human has a spy for EspionageScreen
            if (human.espionageManager.spyList.isEmpty()) {
                human.espionageManager.addSpy()
            }

            // Add a sample trade request from first AI
            val firstAi = ais.first()
            val trade = Trade().apply {
                theirOffers.add(TradeOffer("Gold", TradeOfferType.Gold, 50, info.speed))
                ourOffers.add(TradeOffer("Open Borders", TradeOfferType.Treaty, 1, info.speed))
            }
            human.tradeRequests.add(TradeRequest(firstAi.civName, trade))

            info.setTransients()
            humanCivRef = human
            aiCivRef = firstAi
            return info
        }

        private fun buildSteps(): List<CaptureStep> {
            val ws = worldScreenRef!!
            val gi = gameInfoRef!!
            val human = humanCivRef!!
            val ai = aiCivRef!!
            val ruleset = gi.ruleset
            val city = human.cities.first()
            val warrior = human.units.getCivUnits().first { it.isMilitary() }
            val worker = human.units.getCivUnits().first { it.name == "Worker" }
            val civView = ws.selectedGameView.civView
            val cityView = civView.cities().first()
            val warriorView = ws.selectedGameView.getMapUnitView(warrior)
            val workerView = ws.selectedGameView.getMapUnitView(worker)
            val workerTileView = ws.selectedGameView.getTile(worker.currentTile)
            val foreignCivView = civView.getKnownCivs().firstOrNull()

            fun showScreen(s: BaseScreen) {
                GamepadState.controllerMode = true
                resetToWorldScreen()
                ws.closeAllPopups()
                pushScreen { s }
            }

            fun showPopupOnWorld(openFn: (WorldScreen) -> Unit) {
                GamepadState.controllerMode = true
                resetToWorldScreen()
                ws.closeAllPopups()
                openFn(ws)
            }

            val list = mutableListOf<CaptureStep>()

            // === CORE GAME ===
            list += CaptureStep("01-main-menu.png", 8) {
                showScreen(MainMenuScreen())
            }
            list += CaptureStep("02-new-game.png", 8) {
                showScreen(NewGameScreen())
            }
            list += CaptureStep("03-nation-picker.png", 8) {
                val ngs = NewGameScreen()
                showScreen(ngs)
                // Open NationPickerPopup directly via reflection on PlayerPickerTable
                val ppt = findFirstActor(ngs.stage.root, com.unciv.ui.screens.newgamescreen.PlayerPickerTable::class.java) { true }
                if (ppt != null) {
                    val cls = Class.forName("com.unciv.ui.screens.newgamescreen.NationPickerPopup")
                    val ctor = cls.getDeclaredConstructors().first()
                    ctor.isAccessible = true
                    val popup = ctor.newInstance(ppt, ngs.gameSetupInfo.gameParameters.players.first(), false) as com.unciv.ui.popups.Popup
                    popup.open(force = true)
                }
            }
            list += CaptureStep("04-load-game.png", 6) {
                showScreen(LoadGameScreen())
            }
            list += CaptureStep("05-save-game.png", 6) {
                showScreen(SaveGameScreen(gi))
            }
            list += CaptureStep("06-world-screen.png", 10) {
                GamepadState.controllerMode = true
                resetToWorldScreen()
                human.popupAlerts.clear()
                human.tradeRequests.clear()
                ws.closeAllPopups()
                ws.mapHolder.setCenterPosition(warrior.currentTile.position, immediately = true, selectUnit = true)
                ws.shouldUpdate = true
                ws.closeAllPopups()
            }
            list += CaptureStep("07-world-screen-menu.png", 6) {
                showPopupOnWorld { WorldScreenMenuPopup(it).open(force = true) }
            }
            list += CaptureStep("08-gamepad-unit-actions.png", 6) {
                showPopupOnWorld { GamepadUnitActionsPopup(it, warriorView).open(force = true) }
            }
            list += CaptureStep("09-city-screen.png", 8) {
                showScreen(CityScreen(cityView))
            }
            list += CaptureStep("10-city-gamepad-actions.png", 8) {
                val cs = CityScreen(cityView)
                showScreen(cs)
                // Press Gamepad X to open GamepadCityActionsPopup
                cs.stage.keyDown(Input.Keys.BUTTON_X)
            }
            list += CaptureStep("11-tech-picker.png", 8) {
                showScreen(TechPickerScreen(human))
            }
            list += CaptureStep("12-policy-picker.png", 8) {
                showScreen(PolicyPickerScreen(human, true))
            }
            list += CaptureStep("13-diplomacy.png", 8) {
                showScreen(DiplomacyScreen(civView, foreignCivView))
            }
            list += CaptureStep("14-empire-overview.png", 8) {
                showScreen(EmpireOverviewScreen(civView))
            }
            list += CaptureStep("15-victory.png", 8) {
                showScreen(VictoryScreen(ws))
            }
            list += CaptureStep("16-civilopedia.png", 8) {
                showScreen(CivilopediaScreen(ruleset))
            }
            list += CaptureStep("17-options.png", 8) {
                showPopupOnWorld { OptionsPopup(it).open(force = true) }
            }
            list += CaptureStep("18-promotion-picker.png", 6) {
                showScreen(PromotionPickerScreen(warriorView))
            }
            list += CaptureStep("19-improvement-picker.png", 6) {
                showScreen(ImprovementPickerScreen(workerTileView, workerView) {})
            }
            list += CaptureStep("20-pantheon-picker.png", 6) {
                showScreen(PantheonPickerScreen(human))
            }
            list += CaptureStep("21-religious-beliefs-picker.png", 6) {
                val counts = Counter<BeliefType>().apply {
                    add(BeliefType.Founder, 1)
                    add(BeliefType.Follower, 1)
                }
                showScreen(ReligiousBeliefsPickerScreen(human, counts, true))
            }
            list += CaptureStep("22-great-person-picker.png", 6) {
                showScreen(GreatPersonPickerScreen(ws, human))
            }
            list += CaptureStep("23-diplomatic-vote-picker.png", 6) {
                showScreen(DiplomaticVotePickerScreen(human))
            }
            list += CaptureStep("24-diplomatic-vote-result.png", 6) {
                val votes = hashMapOf<String, String?>(human.civName to human.civName, ai.civName to ai.civName)
                showScreen(DiplomaticVoteResultScreen(votes, human))
            }
            list += CaptureStep("25-espionage.png", 6) {
                showScreen(EspionageScreen(human, ws))
            }
            list += CaptureStep("26-alert-popup.png", 6) {
                showPopupOnWorld {
                    AlertPopup(it, PopupAlert(AlertType.FirstContact, ai.civName)).open(force = true)
                }
            }
            list += CaptureStep("27-trade-popup.png", 6) {
                showPopupOnWorld {
                    if (human.tradeRequests.isEmpty()) {
                        val trade = Trade().apply {
                            theirOffers.add(TradeOffer("Gold", TradeOfferType.Gold, 50, gi.speed))
                            ourOffers.add(TradeOffer("Open Borders", TradeOfferType.Treaty, 1, gi.speed))
                        }
                        human.tradeRequests.add(TradeRequest(ai.civName, trade))
                    }
                    TradePopup(it).open(force = true)
                }
            }
            list += CaptureStep("28-next-turn-menu.png", 6) {
                showPopupOnWorld {
                    val ntb = findFirstActor(it.stage.root, com.unciv.ui.screens.worldscreen.status.NextTurnButton::class.java) { true }
                    if (ntb != null) NextTurnMenu(it.stage, ntb, it).open(force = true)
                }
            }
            list += CaptureStep("29-confirm-popup.png", 6) {
                showPopupOnWorld {
                    ConfirmPopup(it, "Are you sure you want to declare war on Egypt?", "Declare war") {}.open(force = true)
                }
            }
            list += CaptureStep("30-rename-popup.png", 6) {
                showPopupOnWorld {
                    AskTextPopup(it, label = "Please enter a new name for your city", defaultText = city.name).open(force = true)
                }
            }

            // === SECONDARY UI ===
            list += CaptureStep("31-mod-manager.png", 8) {
                showScreen(ModManagementScreen())
            }
            list += CaptureStep("32-map-editor.png", 8) {
                showScreen(MapEditorScreen(gi.tileMap))
            }
            list += CaptureStep("33-multiplayer-lobby.png", 6) {
                showScreen(MultiplayerScreen())
            }
            list += CaptureStep("34-add-multiplayer-game.png", 6) {
                val mp = MultiplayerScreen()
                showScreen(AddMultiplayerGameScreen(mp))
            }
            list += CaptureStep("35-friends-list.png", 6) {
                showScreen(ViewFriendsListScreen())
            }
            list += CaptureStep("36-add-friend.png", 6) {
                showScreen(AddFriendScreen("Alex", "00000000-0000-0000-0000-000000000001"))
            }
            list += CaptureStep("37-edit-friend.png", 6) {
                showScreen(EditFriendScreen(FriendList.Friend("Alex", "00000000-0000-0000-0000-000000000001")))
            }
            list += CaptureStep("38-multiplayer-status.png", 6) {
                showPopupOnWorld { MultiplayerStatusPopup(it).open(force = true) }
            }
            list += CaptureStep("39-multiplayer-chat.png", 6) {
                showPopupOnWorld {
                    val chat = Chat(UUID.randomUUID()).apply {
                        addMessage("Egypt", "Good luck this game!")
                    }
                    ChatPopup(chat, it).open(force = true)
                }
            }
            list += CaptureStep("40-multiplayer-auth.png", 6) {
                showPopupOnWorld { AuthPopup(it).open(force = true) }
            }
            list += CaptureStep("41-player-ready.png", 6) {
                showScreen(PlayerReadyScreen(ws))
            }
            list += CaptureStep("42-language-picker.png", 6) {
                showScreen(LanguagePickerScreen())
            }
            list += CaptureStep("43-music-player.png", 6) {
                showPopupOnWorld { WorldScreenMusicPopup(it).open(force = true) }
            }
            list += CaptureStep("44-city-detailed-stats.png", 6) {
                val cs = CityScreen(cityView)
                showScreen(cs)
                DetailedStatsPopup(cs).open(force = true)
            }
            list += CaptureStep("45-loading-screen.png", 6) {
                showScreen(LoadingScreen(ws))
            }
            list += CaptureStep("46-dev-console.png", 6) {
                showPopupOnWorld { DevConsolePopup(it).open(force = true) }
            }
            list += CaptureStep("47-unique-builder.png", 6) {
                showScreen(UniqueBuilderScreen(ruleset))
            }
            list += CaptureStep("48-crash-screen.png", 6) {
                showScreen(CrashScreen(RuntimeException("Sample crash for UI catalog")))
            }
            list += CaptureStep("49-game-start-screen.png", 6) {
                showScreen(GameStartScreen())
            }

            return list
        }

        private fun <T : com.badlogic.gdx.scenes.scene2d.Actor> findFirstActor(
            group: com.badlogic.gdx.scenes.scene2d.Group,
            clazz: Class<T>,
            predicate: (T) -> Boolean
        ): T? {
            for (child in group.children) {
                if (clazz.isInstance(child)) {
                    val typed = clazz.cast(child)
                    if (predicate(typed)) return typed
                }
                if (child is com.badlogic.gdx.scenes.scene2d.Group) {
                    val found = findFirstActor(child, clazz, predicate)
                    if (found != null) return found
                }
            }
            return null
        }

        override fun render() {
            if (!isInitialized) {
                Thread.sleep(25)
                return
            }
            super.render()

            if (!initialized) {
                if (screen is LanguagePickerScreen) {
                    settings.language = "English"
                    settings.updateLocaleFromLanguage()
                    settings.isFreshlyCreated = false
                    goToMainMenu()
                    return
                }
                if (screen is MainMenuScreen && !waitingForWorld) {
                    waitingForWorld = true
                    GamepadState.controllerMode = true
                    val info = createSampleGame()
                    gameInfoRef = info
                    Concurrency.run("CatalogLoadGame") { loadGame(info) }
                    return
                }
                if (waitingForWorld && screen is WorldScreen) {
                    worldScreenRef = screen as WorldScreen
                    initialized = true
                    steps = buildSteps()
                    stepIndex = -1
                    nextStep()
                }
                return
            }

            if (stepIndex >= steps.size) return

            if (framesRemaining > 0) {
                framesRemaining--
                return
            }

            // Capture current framebuffer
            val current = steps[stepIndex]
            try {
                val w = Gdx.graphics.backBufferWidth
                val h = Gdx.graphics.backBufferHeight
                val pixmap = Pixmap.createFromFrameBuffer(0, 0, w, h)
                val outFile = File(outDir, current.fileName)
                PixmapIO.writePNG(FileHandle(outFile), pixmap, Deflater.DEFAULT_COMPRESSION, true)
                pixmap.dispose()
                capturedCount++
                println("CAPTURED ${current.fileName} (${w}x${h})")
            } catch (t: Throwable) {
                failedCount++
                System.err.println("CAPTURE_FAILED ${current.fileName}: ${t.message}")
            }

            nextStep()
        }

        private fun nextStep() {
            while (true) {
                stepIndex++
                if (stepIndex >= steps.size) {
                    println("DONE captured=$capturedCount failed=$failedCount out=${outDir.absolutePath}")
                    Gdx.app.exit()
                    exitProcess(0)
                }
                val step = steps[stepIndex]
                try {
                    step.setup()
                    framesRemaining = step.waitFrames
                    return
                } catch (t: Throwable) {
                    failedCount++
                    System.err.println("SETUP_FAILED ${step.fileName}: ${t.javaClass.simpleName}: ${t.message}")
                }
            }
        }
    }
}
