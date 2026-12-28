# Unciv UI Menu Catalog (4:3 Small Screen & Gamepad)

Complete catalog of every screen and major popup in Unciv, captured at **960x720 (4:3)** with `ScreenSize.Small` and `GamepadState.controllerMode = true`.

- **Total menus:** 49 (30 `core-game`, 19 `secondary-ui`)
- **Already worked on (needs review):** 5
- **Regenerate screenshots:** run `com.unciv.dev.MenuScreenshotCapture` from `android/assets`

## Core Game Menus (`core-game` — needed start to finish)

| # | Menu | Class | Status | Issue |
|---|---|---|---|---|
| 01 | [Main Menu](#01-main-menu) | `MainMenuScreen` | Not yet customized | [#26](https://github.com/Xisrith/Unciv/issues/26) |
| 02 | [New Game Setup](#02-new-game-setup) | `NewGameScreen` | Not yet customized | [#27](https://github.com/Xisrith/Unciv/issues/27) |
| 03 | [Nation Picker Popup](#03-nation-picker-popup) | `NationPickerPopup` | Not yet customized | [#28](https://github.com/Xisrith/Unciv/issues/28) |
| 04 | [Load Game](#04-load-game) | `LoadGameScreen` | Not yet customized | [#29](https://github.com/Xisrith/Unciv/issues/29) |
| 05 | [Save Game](#05-save-game) | `SaveGameScreen` | Not yet customized | [#30](https://github.com/Xisrith/Unciv/issues/30) |
| 06 | [World Screen (Map & HUD)](#06-world-screen-map-hud) | `WorldScreen` | Already worked on (review) | [#31](https://github.com/Xisrith/Unciv/issues/31) |
| 07 | [In-Game Pause / Main Menu Popup](#07-in-game-pause-main-menu-popup) | `WorldScreenMenuPopup` | Not yet customized | [#32](https://github.com/Xisrith/Unciv/issues/32) |
| 08 | [Gamepad Unit Actions Popup](#08-gamepad-unit-actions-popup) | `GamepadUnitActionsPopup` | Already worked on (review) | [#33](https://github.com/Xisrith/Unciv/issues/33) |
| 09 | [City Screen](#09-city-screen) | `CityScreen` | Already worked on (review) | [#15](https://github.com/Xisrith/Unciv/issues/15) |
| 10 | [City Gamepad Popups (Actions / Queue / Buy / Construction Picker)](#10-city-gamepad-popups-actions-queue-buy-construction-picker) | `GamepadCityActionsPopup` | Already worked on (review) | [#34](https://github.com/Xisrith/Unciv/issues/34) |
| 11 | [Tech Research Screen (Tech Tree)](#11-tech-research-screen-tech-tree) | `TechPickerScreen` | Already worked on (review) | [#17](https://github.com/Xisrith/Unciv/issues/17) |
| 12 | [Social Policies Screen](#12-social-policies-screen) | `PolicyPickerScreen` | Not yet customized | [#16](https://github.com/Xisrith/Unciv/issues/16) |
| 13 | [Diplomacy Screen](#13-diplomacy-screen) | `DiplomacyScreen` | Not yet customized | [#35](https://github.com/Xisrith/Unciv/issues/35) |
| 14 | [Empire Overview Screen](#14-empire-overview-screen) | `EmpireOverviewScreen` | Not yet customized | [#36](https://github.com/Xisrith/Unciv/issues/36) |
| 15 | [Victory Status Screen](#15-victory-status-screen) | `VictoryScreen` | Not yet customized | [#37](https://github.com/Xisrith/Unciv/issues/37) |
| 16 | [Civilopedia](#16-civilopedia) | `CivilopediaScreen` | Not yet customized | [#38](https://github.com/Xisrith/Unciv/issues/38) |
| 17 | [Options / Settings Popup](#17-options-settings-popup) | `OptionsPopup` | Not yet customized | [#39](https://github.com/Xisrith/Unciv/issues/39) |
| 18 | [Unit Promotion Picker](#18-unit-promotion-picker) | `PromotionPickerScreen` | Not yet customized | [#40](https://github.com/Xisrith/Unciv/issues/40) |
| 19 | [Tile Improvement Picker](#19-tile-improvement-picker) | `ImprovementPickerScreen` | Not yet customized | [#41](https://github.com/Xisrith/Unciv/issues/41) |
| 20 | [Pantheon Picker](#20-pantheon-picker) | `PantheonPickerScreen` | Not yet customized | [#42](https://github.com/Xisrith/Unciv/issues/42) |
| 21 | [Religious Beliefs Picker](#21-religious-beliefs-picker) | `ReligiousBeliefsPickerScreen` | Not yet customized | [#43](https://github.com/Xisrith/Unciv/issues/43) |
| 22 | [Great Person Picker](#22-great-person-picker) | `GreatPersonPickerScreen` | Not yet customized | [#44](https://github.com/Xisrith/Unciv/issues/44) |
| 23 | [Diplomatic Vote Picker](#23-diplomatic-vote-picker) | `DiplomaticVotePickerScreen` | Not yet customized | [#45](https://github.com/Xisrith/Unciv/issues/45) |
| 24 | [Diplomatic Vote Result Screen](#24-diplomatic-vote-result-screen) | `DiplomaticVoteResultScreen` | Not yet customized | [#46](https://github.com/Xisrith/Unciv/issues/46) |
| 25 | [Espionage Screen](#25-espionage-screen) | `EspionageScreen` | Not yet customized | [#47](https://github.com/Xisrith/Unciv/issues/47) |
| 26 | [Alert Popup](#26-alert-popup) | `AlertPopup` | Not yet customized | [#48](https://github.com/Xisrith/Unciv/issues/48) |
| 27 | [Trade Proposal Popup](#27-trade-proposal-popup) | `TradePopup` | Not yet customized | [#49](https://github.com/Xisrith/Unciv/issues/49) |
| 28 | [Next Turn & AutoPlay Context Menu](#28-next-turn-autoplay-context-menu) | `NextTurnMenu` | Not yet customized | [#50](https://github.com/Xisrith/Unciv/issues/50) |
| 29 | [Confirmation Popup](#29-confirmation-popup) | `ConfirmPopup` | Not yet customized | [#51](https://github.com/Xisrith/Unciv/issues/51) |
| 30 | [Text / Number Input & Rename Popups](#30-text-number-input-rename-popups) | `AskTextPopup` | Not yet customized | [#52](https://github.com/Xisrith/Unciv/issues/52) |

## Secondary UI Menus (`secondary-ui` — editor, multiplayer, mods, dev/utility)

| # | Menu | Class | Status | Issue |
|---|---|---|---|---|
| 31 | [Mod Manager](#31-mod-manager) | `ModManagementScreen` | Not yet customized | [#53](https://github.com/Xisrith/Unciv/issues/53) |
| 32 | [Map Editor](#32-map-editor) | `MapEditorScreen` | Not yet customized | [#54](https://github.com/Xisrith/Unciv/issues/54) |
| 33 | [Multiplayer Lobby](#33-multiplayer-lobby) | `MultiplayerScreen` | Not yet customized | [#55](https://github.com/Xisrith/Unciv/issues/55) |
| 34 | [Add Multiplayer Game](#34-add-multiplayer-game) | `AddMultiplayerGameScreen` | Not yet customized | [#56](https://github.com/Xisrith/Unciv/issues/56) |
| 35 | [Friends List](#35-friends-list) | `ViewFriendsListScreen` | Not yet customized | [#57](https://github.com/Xisrith/Unciv/issues/57) |
| 36 | [Add Friend Screen](#36-add-friend-screen) | `AddFriendScreen` | Not yet customized | [#58](https://github.com/Xisrith/Unciv/issues/58) |
| 37 | [Edit Friend Screen](#37-edit-friend-screen) | `EditFriendScreen` | Not yet customized | [#59](https://github.com/Xisrith/Unciv/issues/59) |
| 38 | [Multiplayer Status Popup](#38-multiplayer-status-popup) | `MultiplayerStatusPopup` | Not yet customized | [#60](https://github.com/Xisrith/Unciv/issues/60) |
| 39 | [Multiplayer Chat Popup](#39-multiplayer-chat-popup) | `ChatPopup` | Not yet customized | [#61](https://github.com/Xisrith/Unciv/issues/61) |
| 40 | [Multiplayer Auth Popup](#40-multiplayer-auth-popup) | `AuthPopup` | Not yet customized | [#62](https://github.com/Xisrith/Unciv/issues/62) |
| 41 | [Player Ready Screen (Hotseat)](#41-player-ready-screen-hotseat) | `PlayerReadyScreen` | Not yet customized | [#63](https://github.com/Xisrith/Unciv/issues/63) |
| 42 | [Language Picker Screen](#42-language-picker-screen) | `LanguagePickerScreen` | Not yet customized | [#64](https://github.com/Xisrith/Unciv/issues/64) |
| 43 | [Music Player Popup](#43-music-player-popup) | `WorldScreenMusicPopup` | Not yet customized | [#65](https://github.com/Xisrith/Unciv/issues/65) |
| 44 | [City Detailed Stats & GPP Breakdown Popups](#44-city-detailed-stats-gpp-breakdown-popups) | `DetailedStatsPopup` | Not yet customized | [#66](https://github.com/Xisrith/Unciv/issues/66) |
| 45 | [Loading Screen & Loading Popup](#45-loading-screen-loading-popup) | `LoadingScreen` | Not yet customized | [#67](https://github.com/Xisrith/Unciv/issues/67) |
| 46 | [Dev Console Popup](#46-dev-console-popup) | `DevConsolePopup` | Not yet customized | [#68](https://github.com/Xisrith/Unciv/issues/68) |
| 47 | [Unique Builder Screen](#47-unique-builder-screen) | `UniqueBuilderScreen` | Not yet customized | [#69](https://github.com/Xisrith/Unciv/issues/69) |
| 48 | [Crash Screen](#48-crash-screen) | `CrashScreen` | Not yet customized | [#70](https://github.com/Xisrith/Unciv/issues/70) |
| 49 | [Game Start Splash Screen](#49-game-start-splash-screen) | `GameStartScreen` | Not yet customized | [#71](https://github.com/Xisrith/Unciv/issues/71) |

---

## Detailed Visual Catalog

### 01 Main Menu

- **Issue:** [#26](https://github.com/Xisrith/Unciv/issues/26) (`core-game` · Not yet customized)
- **Class:** `MainMenuScreen` — [`core/src/com/unciv/ui/screens/mainmenuscreen/MainMenuScreen.kt`](../../core/src/com/unciv/ui/screens/mainmenuscreen/MainMenuScreen.kt)
- **When / where it appears:** App launch (after GameStartScreen) and whenever returning to the main menu from a game or sub-screen.
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (D-pad focus, A select, B back, bottom prompt bar from PR #3 / #9). No 4:3 small-screen layout rework yet.

![Main Menu](screenshots/01-main-menu.png)

### 02 New Game Setup

- **Issue:** [#27](https://github.com/Xisrith/Unciv/issues/27) (`core-game` · Not yet customized)
- **Class:** `NewGameScreen` — [`core/src/com/unciv/ui/screens/newgamescreen/NewGameScreen.kt`](../../core/src/com/unciv/ui/screens/newgamescreen/NewGameScreen.kt)
- **When / where it appears:** Main Menu -> "Start new game". Configures game options, map options, and players/civilizations (also hosts `RandomNationPickerPopup` and `AcceptModErrorsPopup`).
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9). On 4:3 `ScreenSize.Small`, the three-column layout visibly clips and overlaps.

![New Game Setup](screenshots/02-new-game.png)

### 03 Nation Picker Popup

- **Issue:** [#28](https://github.com/Xisrith/Unciv/issues/28) (`core-game` · Not yet customized)
- **Class:** `NationPickerPopup` — [`core/src/com/unciv/ui/screens/newgamescreen/NationPickerPopup.kt`](../../core/src/com/unciv/ui/screens/newgamescreen/NationPickerPopup.kt)
- **When / where it appears:** New Game Setup -> clicking any player's civilization icon/name to pick a specific nation, Random, or Spectator.
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Nation Picker Popup](screenshots/03-nation-picker.png)

### 04 Load Game

- **Issue:** [#29](https://github.com/Xisrith/Unciv/issues/29) (`core-game` · Not yet customized)
- **Class:** `LoadGameScreen` — [`core/src/com/unciv/ui/screens/savescreens/LoadGameScreen.kt`](../../core/src/com/unciv/ui/screens/savescreens/LoadGameScreen.kt)
- **When / where it appears:** Main Menu -> "Load game" or In-Game Menu -> "Load game".
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Load Game](screenshots/04-load-game.png)

### 05 Save Game

- **Issue:** [#30](https://github.com/Xisrith/Unciv/issues/30) (`core-game` · Not yet customized)
- **Class:** `SaveGameScreen` — [`core/src/com/unciv/ui/screens/savescreens/SaveGameScreen.kt`](../../core/src/com/unciv/ui/screens/savescreens/SaveGameScreen.kt)
- **When / where it appears:** In-Game Menu (`WorldScreenMenuPopup`) -> "Save game".
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Save Game](screenshots/05-save-game.png)

### 06 World Screen (Map & HUD)

- **Issue:** [#31](https://github.com/Xisrith/Unciv/issues/31) (`core-game` · Already worked on (needs review))
- **Class:** `WorldScreen` — [`core/src/com/unciv/ui/screens/worldscreen/WorldScreen.kt`](../../core/src/com/unciv/ui/screens/worldscreen/WorldScreen.kt)
- **When / where it appears:** Primary gameplay screen whenever a game is loaded or started. Includes top bar (`WorldScreenTopBar`), minimap, tile/unit info (`TileInfoTable`, `UnitTable`, `GamepadUnitHoverCard`), battle preview (`BattleTable`), notifications (`NotificationsScroll`), and next-turn button.
- **Existing 4:3 / gamepad work:** **Already worked on — still review:** Extensive custom gamepad + 4:3 layout work already landed in `WorldScreenGamepad`, `GamepadPathPreview`, `GamepadUnitHoverCard`, `WorldScreenTopBar`, `TileInfoTable`, and `UnitTable` (PRs #4, #5, #6, #7, #19, #20, #21, #24): single-row top bar, map reticle + path preview, D-pad unit cycling with directional unit-name prompts, bumper cycling, trigger zoom, hidden on-screen unit action buttons, and split tile/unit info boxes.

![World Screen (Map & HUD)](screenshots/06-world-screen.png)

### 07 In-Game Pause / Main Menu Popup

- **Issue:** [#32](https://github.com/Xisrith/Unciv/issues/32) (`core-game` · Not yet customized)
- **Class:** `WorldScreenMenuPopup` — [`core/src/com/unciv/ui/screens/worldscreen/mainmenu/WorldScreenMenuPopup.kt`](../../core/src/com/unciv/ui/screens/worldscreen/mainmenu/WorldScreenMenuPopup.kt)
- **When / where it appears:** World Screen -> top-left Menu button or Start/Menu button on controller. Provides access to Save, Load, Options, Civilopedia, Victory Status, Music, and Main Menu.
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![In-Game Pause / Main Menu Popup](screenshots/07-world-screen-menu.png)

### 08 Gamepad Unit Actions Popup

- **Issue:** [#33](https://github.com/Xisrith/Unciv/issues/33) (`core-game` · Already worked on (needs review))
- **Class:** `GamepadUnitActionsPopup` — [`core/src/com/unciv/ui/screens/worldscreen/unit/actions/GamepadUnitActionsPopup.kt`](../../core/src/com/unciv/ui/screens/worldscreen/unit/actions/GamepadUnitActionsPopup.kt)
- **When / where it appears:** World Screen (controller mode) -> pressing X while a unit is selected, replacing the touch-only bottom unit action bar.
- **Existing 4:3 / gamepad work:** **Already worked on — still review:** Built specifically for gamepad in PR #7 (`gp/6-unit-actions`) and paired with hiding the on-screen unit action buttons in PR #21 (`gp/hide-unit-actions`).

![Gamepad Unit Actions Popup](screenshots/08-gamepad-unit-actions.png)

### 09 City Screen

- **Issue:** [#15](https://github.com/Xisrith/Unciv/issues/15) (`core-game` · Already worked on (needs review))
- **Class:** `CityScreen` — [`core/src/com/unciv/ui/screens/cityscreen/CityScreen.kt`](../../core/src/com/unciv/ui/screens/cityscreen/CityScreen.kt)
- **When / where it appears:** World Screen -> selecting/entering a friendly city banner or pressing A on a city tile. Manages production queue, purchasing, buildings, specialists, and tile citizens.
- **Existing 4:3 / gamepad work:** **Already worked on — still review:** Initial controller layout landed in PR #8 (`gp/7-city-screen`: `CityScreenGamepad`, `GamepadProductionPanel`, queue panel, add/buy pickers, X more-actions). However, the city screen is still essentially the desktop layout shrunk down — needs a layout designed specifically for a small 4:3 handheld screen and controller rather than adapting desktop panels one by one, plus controller citizen management (#11).

![City Screen](screenshots/09-city-screen.png)

### 10 City Gamepad Popups (Actions / Queue / Buy / Construction Picker)

- **Issue:** [#34](https://github.com/Xisrith/Unciv/issues/34) (`core-game` · Already worked on (needs review))
- **Class:** `GamepadCityActionsPopup` — [`core/src/com/unciv/ui/screens/cityscreen/GamepadCityPopups.kt`](../../core/src/com/unciv/ui/screens/cityscreen/GamepadCityPopups.kt)
- **When / where it appears:** City Screen (controller mode) -> pressing X (`GamepadCityActionsPopup`), Add to queue (`GamepadConstructionPickerPopup`), Buy (`GamepadBuyPopup`), or selecting a queue item (`GamepadQueueEntryPopup`).
- **Existing 4:3 / gamepad work:** **Already worked on — still review:** Created specifically for gamepad in PR #8 (`gp/7-city-screen`). Needs review alongside the full City Screen rework (#15).

![City Gamepad Popups (Actions / Queue / Buy / Construction Picker)](screenshots/10-city-gamepad-actions.png)

### 11 Tech Research Screen (Tech Tree)

- **Issue:** [#17](https://github.com/Xisrith/Unciv/issues/17) (`core-game` · Already worked on (needs review))
- **Class:** `TechPickerScreen` — [`core/src/com/unciv/ui/screens/pickerscreens/TechPickerScreen.kt`](../../core/src/com/unciv/ui/screens/pickerscreens/TechPickerScreen.kt)
- **When / where it appears:** World Screen -> top-left Tech button, Next Turn "Pick a tech!" prompt, or tech hotkey. Also opens `TechInfoPopup` (More Info) on X.
- **Existing 4:3 / gamepad work:** **Already worked on — still review:** Reworked for gamepad and small screens in PR #23 (`gp/tech-grid`, `TechPickerScreenGamepad.kt`): grid navigation, smooth focus centering, focus previews, A picks, stick support, controller bottom zone with text-only unlocks and tech bonuses, and More Info popup with D-pad scrolling. Review on-device to verify ergonomics and whether any layout polish remains.

![Tech Research Screen (Tech Tree)](screenshots/11-tech-picker.png)

### 12 Social Policies Screen

- **Issue:** [#16](https://github.com/Xisrith/Unciv/issues/16) (`core-game` · Not yet customized)
- **Class:** `PolicyPickerScreen` — [`core/src/com/unciv/ui/screens/pickerscreens/PolicyPickerScreen.kt`](../../core/src/com/unciv/ui/screens/pickerscreens/PolicyPickerScreen.kt)
- **When / where it appears:** World Screen -> top-left Policy button, Next Turn "Adopt a policy" prompt, or policy hotkey.
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9). Needs redesign for the 4:3 handheld screen and controller navigation.

![Social Policies Screen](screenshots/12-policy-picker.png)

### 13 Diplomacy Screen

- **Issue:** [#35](https://github.com/Xisrith/Unciv/issues/35) (`core-game` · Not yet customized)
- **Class:** `DiplomacyScreen` — [`core/src/com/unciv/ui/screens/diplomacyscreen/DiplomacyScreen.kt`](../../core/src/com/unciv/ui/screens/diplomacyscreen/DiplomacyScreen.kt)
- **When / where it appears:** World Screen -> top-left Diplomacy button, clicking a rival civ/city-state banner, or Empire Overview. Includes `MajorCivDiplomacyTable`, `CityStateDiplomacyTable`, and `TradeTable`.
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Diplomacy Screen](screenshots/13-diplomacy.png)

### 14 Empire Overview Screen

- **Issue:** [#36](https://github.com/Xisrith/Unciv/issues/36) (`core-game` · Not yet customized)
- **Class:** `EmpireOverviewScreen` — [`core/src/com/unciv/ui/screens/overviewscreen/EmpireOverviewScreen.kt`](../../core/src/com/unciv/ui/screens/overviewscreen/EmpireOverviewScreen.kt)
- **When / where it appears:** World Screen -> top-bar Overview button or hotkey. Contains 9 tabbed views: Cities, Units, Trades, Resources, Religion, Global Politics (with `DiagramLegendPopup`), Stats, Notifications, and Wonders.
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9). Wide multi-column tables and 9 tabs need careful 4:3 and bumper/tab gamepad navigation.

![Empire Overview Screen](screenshots/14-empire-overview.png)

### 15 Victory Status Screen

- **Issue:** [#37](https://github.com/Xisrith/Unciv/issues/37) (`core-game` · Not yet customized)
- **Class:** `VictoryScreen` — [`core/src/com/unciv/ui/screens/victoryscreen/VictoryScreen.kt`](../../core/src/com/unciv/ui/screens/victoryscreen/VictoryScreen.kt)
- **When / where it appears:** In-Game Menu -> "Victory status", or automatically when winning or losing a game. Tabs: Our Victory, Global Victory, Rankings, Charts, Demographics, Replay.
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Victory Status Screen](screenshots/15-victory.png)

### 16 Civilopedia

- **Issue:** [#38](https://github.com/Xisrith/Unciv/issues/38) (`core-game` · Not yet customized)
- **Class:** `CivilopediaScreen` — [`core/src/com/unciv/ui/screens/civilopediascreen/CivilopediaScreen.kt`](../../core/src/com/unciv/ui/screens/civilopediascreen/CivilopediaScreen.kt)
- **When / where it appears:** Main Menu -> "Civilopedia", In-Game Menu -> "Civilopedia", or clicking info links on any unit, building, tech, policy, terrain, or belief. Includes `CivilopediaSearchPopup` and `CivilopediaHistoryMenu`.
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Civilopedia](screenshots/16-civilopedia.png)

### 17 Options / Settings Popup

- **Issue:** [#39](https://github.com/Xisrith/Unciv/issues/39) (`core-game` · Not yet customized)
- **Class:** `OptionsPopup` — [`core/src/com/unciv/ui/popups/options/OptionsPopup.kt`](../../core/src/com/unciv/ui/popups/options/OptionsPopup.kt)
- **When / where it appears:** Main Menu -> "Options" or In-Game Menu -> "Options". Contains tabs: Display, Gameplay, Automation, Sound, Language, Multiplayer, Key Bindings, Mod Check, Debug, About.
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Options / Settings Popup](screenshots/17-options.png)

### 18 Unit Promotion Picker

- **Issue:** [#40](https://github.com/Xisrith/Unciv/issues/40) (`core-game` · Not yet customized)
- **Class:** `PromotionPickerScreen` — [`core/src/com/unciv/ui/screens/pickerscreens/PromotionPickerScreen.kt`](../../core/src/com/unciv/ui/screens/pickerscreens/PromotionPickerScreen.kt)
- **When / where it appears:** World Screen -> selecting a unit with enough XP -> "Promote" action, or Next Turn "Promote unit" prompt.
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Unit Promotion Picker](screenshots/18-promotion-picker.png)

### 19 Tile Improvement Picker

- **Issue:** [#41](https://github.com/Xisrith/Unciv/issues/41) (`core-game` · Not yet customized)
- **Class:** `ImprovementPickerScreen` — [`core/src/com/unciv/ui/screens/pickerscreens/ImprovementPickerScreen.kt`](../../core/src/com/unciv/ui/screens/pickerscreens/ImprovementPickerScreen.kt)
- **When / where it appears:** World Screen -> selecting a Worker or Great Person on a buildable tile -> "Construct improvement" action.
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Tile Improvement Picker](screenshots/19-improvement-picker.png)

### 20 Pantheon Picker

- **Issue:** [#42](https://github.com/Xisrith/Unciv/issues/42) (`core-game` · Not yet customized)
- **Class:** `PantheonPickerScreen` — [`core/src/com/unciv/ui/screens/pickerscreens/PantheonPickerScreen.kt`](../../core/src/com/unciv/ui/screens/pickerscreens/PantheonPickerScreen.kt)
- **When / where it appears:** World Screen -> Next Turn "Found a Pantheon" prompt once the civ accumulates enough Faith.
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Pantheon Picker](screenshots/20-pantheon-picker.png)

### 21 Religious Beliefs Picker

- **Issue:** [#43](https://github.com/Xisrith/Unciv/issues/43) (`core-game` · Not yet customized)
- **Class:** `ReligiousBeliefsPickerScreen` — [`core/src/com/unciv/ui/screens/pickerscreens/ReligiousBeliefsPickerScreen.kt`](../../core/src/com/unciv/ui/screens/pickerscreens/ReligiousBeliefsPickerScreen.kt)
- **When / where it appears:** World Screen -> using a Great Prophet to Found or Enhance a religion, or adopting a Reformation belief.
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Religious Beliefs Picker](screenshots/21-religious-beliefs-picker.png)

### 22 Great Person Picker

- **Issue:** [#44](https://github.com/Xisrith/Unciv/issues/44) (`core-game` · Not yet customized)
- **Class:** `GreatPersonPickerScreen` — [`core/src/com/unciv/ui/screens/pickerscreens/GreatPersonPickerScreen.kt`](../../core/src/com/unciv/ui/screens/pickerscreens/GreatPersonPickerScreen.kt)
- **When / where it appears:** World Screen -> Next Turn prompt when granted a free Great Person (e.g., Liberty finisher, Leaning Tower of Pisa, Maya Long Count).
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Great Person Picker](screenshots/22-great-person-picker.png)

### 23 Diplomatic Vote Picker

- **Issue:** [#45](https://github.com/Xisrith/Unciv/issues/45) (`core-game` · Not yet customized)
- **Class:** `DiplomaticVotePickerScreen` — [`core/src/com/unciv/ui/screens/pickerscreens/DiplomaticVotePickerScreen.kt`](../../core/src/com/unciv/ui/screens/pickerscreens/DiplomaticVotePickerScreen.kt)
- **When / where it appears:** World Screen -> Next Turn prompt on a United Nations Diplomatic Victory vote turn.
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Diplomatic Vote Picker](screenshots/23-diplomatic-vote-picker.png)

### 24 Diplomatic Vote Result Screen

- **Issue:** [#46](https://github.com/Xisrith/Unciv/issues/46) (`core-game` · Not yet customized)
- **Class:** `DiplomaticVoteResultScreen` — [`core/src/com/unciv/ui/screens/pickerscreens/DiplomaticVoteResultScreen.kt`](../../core/src/com/unciv/ui/screens/pickerscreens/DiplomaticVoteResultScreen.kt)
- **When / where it appears:** World Screen -> immediately after United Nations diplomatic votes are tallied.
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Diplomatic Vote Result Screen](screenshots/24-diplomatic-vote-result.png)

### 25 Espionage Screen

- **Issue:** [#47](https://github.com/Xisrith/Unciv/issues/47) (`core-game` · Not yet customized)
- **Class:** `EspionageScreen` — [`core/src/com/unciv/ui/screens/espionage/EspionageScreen.kt`](../../core/src/com/unciv/ui/screens/espionage/EspionageScreen.kt)
- **When / where it appears:** World Screen -> top-left Spy icon (once Renaissance Era / spies are unlocked with espionage enabled).
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Espionage Screen](screenshots/25-espionage.png)

### 26 Alert Popup

- **Issue:** [#48](https://github.com/Xisrith/Unciv/issues/48) (`core-game` · Not yet customized)
- **Class:** `AlertPopup` — [`core/src/com/unciv/ui/screens/worldscreen/AlertPopup.kt`](../../core/src/com/unciv/ui/screens/worldscreen/AlertPopup.kt)
- **When / where it appears:** World Screen -> turn start or mid-turn for major events (First Contact, War Declaration, City Conquered, Wonder Built, Tech Stolen, Ruin Reward, Demand, Border Incursion, Golden Age, etc.).
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Alert Popup](screenshots/26-alert-popup.png)

### 27 Trade Proposal Popup

- **Issue:** [#49](https://github.com/Xisrith/Unciv/issues/49) (`core-game` · Not yet customized)
- **Class:** `TradePopup` — [`core/src/com/unciv/ui/screens/worldscreen/TradePopup.kt`](../../core/src/com/unciv/ui/screens/worldscreen/TradePopup.kt)
- **When / where it appears:** World Screen -> turn start when an AI or human player sends a trade offer (also includes `TradeThanksPopup` after acceptance).
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Trade Proposal Popup](screenshots/27-trade-popup.png)

### 28 Next Turn & AutoPlay Context Menu

- **Issue:** [#50](https://github.com/Xisrith/Unciv/issues/50) (`core-game` · Not yet customized)
- **Class:** `NextTurnMenu` — [`core/src/com/unciv/ui/screens/worldscreen/status/NextTurnMenu.kt`](../../core/src/com/unciv/ui/screens/worldscreen/status/NextTurnMenu.kt)
- **When / where it appears:** World Screen -> long-pressing / right-clicking the Next Turn button (and `AutoPlayMenu` when AutoPlay is enabled).
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9); currently triggered by touch long-press / right-click with no dedicated controller shortcut.

![Next Turn & AutoPlay Context Menu](screenshots/28-next-turn-menu.png)

### 29 Confirmation Popup

- **Issue:** [#51](https://github.com/Xisrith/Unciv/issues/51) (`core-game` · Not yet customized)
- **Class:** `ConfirmPopup` — [`core/src/com/unciv/ui/popups/ConfirmPopup.kt`](../../core/src/com/unciv/ui/popups/ConfirmPopup.kt)
- **When / where it appears:** Across the game whenever confirming destructive or irreversible actions (declare war, raze city, delete unit, overwrite save, exit without saving, `ConfirmBuyPopup`).
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Confirmation Popup](screenshots/29-confirm-popup.png)

### 30 Text / Number Input & Rename Popups

- **Issue:** [#52](https://github.com/Xisrith/Unciv/issues/52) (`core-game` · Not yet customized)
- **Class:** `AskTextPopup` — [`core/src/com/unciv/ui/popups/AskTextPopup.kt`](../../core/src/com/unciv/ui/popups/AskTextPopup.kt)
- **When / where it appears:** Renaming a city (`CityRenamePopup`), renaming a unit (`UnitRenamePopup`), naming a religion, entering save/map names, or entering numeric amounts (`AskNumberPopup`, `TextfieldPopup`).
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9). Needs smooth handheld on-screen keyboard / confirm flow on Android controllers.

![Text / Number Input & Rename Popups](screenshots/30-rename-popup.png)

### 31 Mod Manager

- **Issue:** [#53](https://github.com/Xisrith/Unciv/issues/53) (`secondary-ui` · Not yet customized)
- **Class:** `ModManagementScreen` — [`core/src/com/unciv/ui/screens/modmanager/ModManagementScreen.kt`](../../core/src/com/unciv/ui/screens/modmanager/ModManagementScreen.kt)
- **When / where it appears:** Main Menu -> "Mods". Lists installed mods, downloadable online mods, and mod info/actions.
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Mod Manager](screenshots/31-mod-manager.png)

### 32 Map Editor

- **Issue:** [#54](https://github.com/Xisrith/Unciv/issues/54) (`secondary-ui` · Not yet customized)
- **Class:** `MapEditorScreen` — [`core/src/com/unciv/ui/screens/mapeditorscreen/MapEditorScreen.kt`](../../core/src/com/unciv/ui/screens/mapeditorscreen/MapEditorScreen.kt)
- **When / where it appears:** Main Menu -> "Map editor". Full map editing workspace with tabs (`MapEditorMainTabs`: Edit, Generate, Load, Save, Mods, Options, View) and tools drawer.
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Map Editor](screenshots/32-map-editor.png)

### 33 Multiplayer Lobby

- **Issue:** [#55](https://github.com/Xisrith/Unciv/issues/55) (`secondary-ui` · Not yet customized)
- **Class:** `MultiplayerScreen` — [`core/src/com/unciv/ui/screens/multiplayerscreens/MultiplayerScreen.kt`](../../core/src/com/unciv/ui/screens/multiplayerscreens/MultiplayerScreen.kt)
- **When / where it appears:** Main Menu -> "Multiplayer". Lists active online multiplayer games, join/copy ID, resign, and friends list.
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Multiplayer Lobby](screenshots/33-multiplayer-lobby.png)

### 34 Add Multiplayer Game

- **Issue:** [#56](https://github.com/Xisrith/Unciv/issues/56) (`secondary-ui` · Not yet customized)
- **Class:** `AddMultiplayerGameScreen` — [`core/src/com/unciv/ui/screens/multiplayerscreens/AddMultiplayerGameScreen.kt`](../../core/src/com/unciv/ui/screens/multiplayerscreens/AddMultiplayerGameScreen.kt)
- **When / where it appears:** Multiplayer Lobby -> "Add multiplayer game".
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Add Multiplayer Game](screenshots/34-add-multiplayer-game.png)

### 35 Friends List

- **Issue:** [#57](https://github.com/Xisrith/Unciv/issues/57) (`secondary-ui` · Not yet customized)
- **Class:** `ViewFriendsListScreen` — [`core/src/com/unciv/ui/screens/multiplayerscreens/ViewFriendsListScreen.kt`](../../core/src/com/unciv/ui/screens/multiplayerscreens/ViewFriendsListScreen.kt)
- **When / where it appears:** Multiplayer Lobby -> "View friends list".
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Friends List](screenshots/35-friends-list.png)

### 36 Add Friend Screen

- **Issue:** [#58](https://github.com/Xisrith/Unciv/issues/58) (`secondary-ui` · Not yet customized)
- **Class:** `AddFriendScreen` — [`core/src/com/unciv/ui/screens/multiplayerscreens/AddFriendScreen.kt`](../../core/src/com/unciv/ui/screens/multiplayerscreens/AddFriendScreen.kt)
- **When / where it appears:** Friends List -> "Add friend".
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Add Friend Screen](screenshots/36-add-friend.png)

### 37 Edit Friend Screen

- **Issue:** [#59](https://github.com/Xisrith/Unciv/issues/59) (`secondary-ui` · Not yet customized)
- **Class:** `EditFriendScreen` — [`core/src/com/unciv/ui/screens/multiplayerscreens/EditFriendScreen.kt`](../../core/src/com/unciv/ui/screens/multiplayerscreens/EditFriendScreen.kt)
- **When / where it appears:** Friends List -> selecting an existing friend to edit or remove.
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Edit Friend Screen](screenshots/37-edit-friend.png)

### 38 Multiplayer Status Popup

- **Issue:** [#60](https://github.com/Xisrith/Unciv/issues/60) (`secondary-ui` · Not yet customized)
- **Class:** `MultiplayerStatusPopup` — [`core/src/com/unciv/ui/screens/worldscreen/status/MultiplayerStatusPopup.kt`](../../core/src/com/unciv/ui/screens/worldscreen/status/MultiplayerStatusPopup.kt)
- **When / where it appears:** World Screen / Main Menu -> clicking the multiplayer turn-status indicator button.
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Multiplayer Status Popup](screenshots/38-multiplayer-status.png)

### 39 Multiplayer Chat Popup

- **Issue:** [#61](https://github.com/Xisrith/Unciv/issues/61) (`secondary-ui` · Not yet customized)
- **Class:** `ChatPopup` — [`core/src/com/unciv/ui/screens/worldscreen/chat/ChatPopup.kt`](../../core/src/com/unciv/ui/screens/worldscreen/chat/ChatPopup.kt)
- **When / where it appears:** World Screen (multiplayer games) -> clicking the Chat button.
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Multiplayer Chat Popup](screenshots/39-multiplayer-chat.png)

### 40 Multiplayer Auth Popup

- **Issue:** [#62](https://github.com/Xisrith/Unciv/issues/62) (`secondary-ui` · Not yet customized)
- **Class:** `AuthPopup` — [`core/src/com/unciv/ui/popups/AuthPopup.kt`](../../core/src/com/unciv/ui/popups/AuthPopup.kt)
- **When / where it appears:** Multiplayer Lobby / Options -> when authenticating with a multiplayer server requiring a password.
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Multiplayer Auth Popup](screenshots/40-multiplayer-auth.png)

### 41 Player Ready Screen (Hotseat)

- **Issue:** [#63](https://github.com/Xisrith/Unciv/issues/63) (`secondary-ui` · Not yet customized)
- **Class:** `PlayerReadyScreen` — [`core/src/com/unciv/ui/screens/worldscreen/PlayerReadyScreen.kt`](../../core/src/com/unciv/ui/screens/worldscreen/PlayerReadyScreen.kt)
- **When / where it appears:** Between turns in local hotseat multiplayer games ("<Civ>'s turn — Ready").
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Player Ready Screen (Hotseat)](screenshots/41-player-ready.png)

### 42 Language Picker Screen

- **Issue:** [#64](https://github.com/Xisrith/Unciv/issues/64) (`secondary-ui` · Not yet customized)
- **Class:** `LanguagePickerScreen` — [`core/src/com/unciv/ui/screens/LanguagePickerScreen.kt`](../../core/src/com/unciv/ui/screens/LanguagePickerScreen.kt)
- **When / where it appears:** First-ever launch of Unciv when no language is saved in settings.
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Language Picker Screen](screenshots/42-language-picker.png)

### 43 Music Player Popup

- **Issue:** [#65](https://github.com/Xisrith/Unciv/issues/65) (`secondary-ui` · Not yet customized)
- **Class:** `WorldScreenMusicPopup` — [`core/src/com/unciv/ui/screens/worldscreen/mainmenu/WorldScreenMusicPopup.kt`](../../core/src/com/unciv/ui/screens/worldscreen/mainmenu/WorldScreenMusicPopup.kt)
- **When / where it appears:** In-Game Menu (`WorldScreenMenuPopup`) -> "Music".
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Music Player Popup](screenshots/43-music-player.png)

### 44 City Detailed Stats & GPP Breakdown Popups

- **Issue:** [#66](https://github.com/Xisrith/Unciv/issues/66) (`secondary-ui` · Not yet customized)
- **Class:** `DetailedStatsPopup` — [`core/src/com/unciv/ui/screens/cityscreen/DetailedStatsPopup.kt`](../../core/src/com/unciv/ui/screens/cityscreen/DetailedStatsPopup.kt)
- **When / where it appears:** City Screen -> clicking the "Stats" button (`DetailedStatsPopup`) or a Great Person progress bar (`GreatPersonPointsBreakdownPopup`, plus `StatBreakdownPopup` / `CityScreenConstructionMenu` / `TileBuyMenu`).
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![City Detailed Stats & GPP Breakdown Popups](screenshots/44-city-detailed-stats.png)

### 45 Loading Screen & Loading Popup

- **Issue:** [#67](https://github.com/Xisrith/Unciv/issues/67) (`secondary-ui` · Not yet customized)
- **Class:** `LoadingScreen` — [`core/src/com/unciv/ui/screens/LoadingScreen.kt`](../../core/src/com/unciv/ui/screens/LoadingScreen.kt)
- **When / where it appears:** During map generation, save loading, or async operations (`LoadingPopup`).
- **Existing 4:3 / gamepad work:** Not yet customized. Non-interactive transition screen; verify prompt bar is hidden and layout scales cleanly at 4:3.

![Loading Screen & Loading Popup](screenshots/45-loading-screen.png)

### 46 Dev Console Popup

- **Issue:** [#68](https://github.com/Xisrith/Unciv/issues/68) (`secondary-ui` · Not yet customized)
- **Class:** `DevConsolePopup` — [`core/src/com/unciv/ui/screens/devconsole/DevConsolePopup.kt`](../../core/src/com/unciv/ui/screens/devconsole/DevConsolePopup.kt)
- **When / where it appears:** World Screen -> pressing tilde (`~`) / debug shortcut when dev console is enabled.
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Dev Console Popup](screenshots/46-dev-console.png)

### 47 Unique Builder Screen

- **Issue:** [#69](https://github.com/Xisrith/Unciv/issues/69) (`secondary-ui` · Not yet customized)
- **Class:** `UniqueBuilderScreen` — [`core/src/com/unciv/ui/screens/UniqueBuilderScreen.kt`](../../core/src/com/unciv/ui/screens/UniqueBuilderScreen.kt)
- **When / where it appears:** Options -> Mod Check / modding tools (interactive helper for building Unciv Unique strings).
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Unique Builder Screen](screenshots/47-unique-builder.png)

### 48 Crash Screen

- **Issue:** [#70](https://github.com/Xisrith/Unciv/issues/70) (`secondary-ui` · Not yet customized)
- **Class:** `CrashScreen` — [`core/src/com/unciv/ui/crashhandling/CrashScreen.kt`](../../core/src/com/unciv/ui/crashhandling/CrashScreen.kt)
- **When / where it appears:** Automatically when an unhandled exception occurs anywhere in the game.
- **Existing 4:3 / gamepad work:** Not yet customized. Uses only the global `GamepadMenuHandler` fallback (PR #3 / #9).

![Crash Screen](screenshots/48-crash-screen.png)

### 49 Game Start Splash Screen

- **Issue:** [#71](https://github.com/Xisrith/Unciv/issues/71) (`secondary-ui` · Not yet customized)
- **Class:** `GameStartScreen` — [`core/src/com/unciv/ui/screens/GameStartScreen.kt`](../../core/src/com/unciv/ui/screens/GameStartScreen.kt)
- **When / where it appears:** Brief startup splash screen while Unciv loads texture atlases, rulesets, and audio on launch.
- **Existing 4:3 / gamepad work:** Not yet customized. Note: `UncivStage.act()` calls `gamepadHandler` lazy init (`ImageGetter.getWhiteDotDrawable()`) before atlases finish loading if rendered early, which can NPE on `GameStartScreen`; splash screen should skip gamepad handler / prompt bar.

![Game Start Splash Screen](screenshots/49-game-start-screen.png)

