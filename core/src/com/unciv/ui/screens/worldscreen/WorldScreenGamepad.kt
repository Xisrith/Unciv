package com.unciv.ui.screens.worldscreen

import com.badlogic.gdx.Input
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.unciv.ui.components.input.activate
import com.unciv.ui.components.extensions.isEnabled
import com.unciv.ui.components.input.gamepad.GamepadMenuHandler
import com.unciv.ui.components.input.gamepad.GamepadPrompt
import com.unciv.ui.components.input.gamepad.GamepadState
import com.unciv.ui.images.ImageGetter
import com.unciv.ui.popups.activePopup
import com.unciv.ui.screens.worldscreen.mainmenu.WorldScreenMenuPopup
import com.unciv.ui.screens.worldscreen.unit.actions.GamepadUnitActionsPopup
import com.unciv.ui.screens.worldscreen.worldmap.GamepadPathPreview
import com.unciv.models.ruleset.unique.UniqueType
import com.unciv.view.CityView
import com.unciv.view.MapUnitView
import com.unciv.view.TileView
import com.unciv.view.isAirUnit
import com.unciv.view.isCivilian
import com.unciv.view.isMilitary
import com.unciv.view.shortDisplayName

/**
 * Gamepad controls for the [WorldScreen].
 *
 * Map mode (no popup open):
 * - Left stick: pan the map, the reticle in the screen center marks the "hovered" tile
 * - D-pad up / down: switch unit type (cities, land military / workers / other civilians, the same for
 *   naval units, air units), selecting the one of that type closest to the reticle
 * - D-pad left / right: previous / next of the selected type, in an order that keeps units close to
 *   each other together (see [ProximityTour])
 * - A: select the unit/city on the reticle tile, or move/attack there with the selected unit
 * - B: deselect
 * - X: list of the selected unit's actions
 * - L1 / R1: previous / next of the same kind as the selection (cities, land military, civilians,
 *   naval, air units), or the previous / next idle unit when nothing is selected
 * - With a unit selected, the route to the reticle tile is previewed (numbers = end of each turn)
 * - L2 / R2: zoom out / in
 * - Start: game menu, Select: Empire overview
 * - Y: the "do next thing" button (next unit / pick tech / next turn ...)
 * - Other on-screen buttons stay touch-only for now
 *
 * With a popup open the normal menu navigation of [GamepadMenuHandler] applies.
 */
class WorldScreenGamepad(private val worldScreen: WorldScreen) : GamepadMenuHandler(worldScreen) {
    private val mapHolder get() = worldScreen.mapHolder

    private val pathPreview by lazy { GamepadPathPreview(mapHolder) }

    private val reticleDot = ImageGetter.getCircle(Color.WHITE, 10f).apply {
        touchable = Touchable.disabled
        isVisible = false
    }
    private val reticleRing = ImageGetter.getCircle(Color(0f, 0f, 0f, 0.6f), 14f).apply {
        touchable = Touchable.disabled
        isVisible = false
    }

    override fun navigationRoot(): Group? = worldScreen.activePopup

    private fun isMapMode() = worldScreen.activePopup == null

    override fun keyDown(keyCode: Int): Boolean {
        val isDpad = GamepadState.isDpadKey(keyCode)
        if (!isDpad && !GamepadState.isGamepadKey(keyCode)) return false
        refreshPrompts()

        if (!isMapMode()) {
            val popup = worldScreen.activePopup
            if (keyCode == Input.Keys.BUTTON_START && popup is WorldScreenMenuPopup) {
                popup.close()
                return true
            }
            return super.keyDown(keyCode)
        }

        // Map mode
        when (keyCode) {
            Input.Keys.BUTTON_A -> mapHolder.gamepadReticleTile?.let {
                mapHolder.gamepadConfirm(it)
                pathPreview.invalidate()
            }
            Input.Keys.BUTTON_B -> deselect()
            Input.Keys.BUTTON_X -> worldScreen.bottomUnitTable.selectedUnit?.let {
                if (worldScreen.canChangeState) GamepadUnitActionsPopup(worldScreen, it)
            }
            Input.Keys.BUTTON_Y -> worldScreen.nextTurnButton.activate() // disabled while waiting / not our turn
            Input.Keys.BUTTON_L1 -> cycleSelection(previous = true)
            Input.Keys.BUTTON_R1 -> cycleSelection(previous = false)
            Input.Keys.BUTTON_START -> WorldScreenMenuPopup(worldScreen)
            Input.Keys.BUTTON_SELECT -> worldScreen.openEmpireOverview()
            // The D-pad sends arrow keys, so without a controller they keep panning the map
            Input.Keys.DPAD_UP -> if (GamepadState.controllerMode) dpadCycleType(-1) else return false
            Input.Keys.DPAD_DOWN -> if (GamepadState.controllerMode) dpadCycleType(1) else return false
            Input.Keys.DPAD_LEFT -> if (GamepadState.controllerMode) dpadCycleWithinType(-1) else return false
            Input.Keys.DPAD_RIGHT -> if (GamepadState.controllerMode) dpadCycleWithinType(1) else return false
        }
        return true
    }

    // region Button prompts

    private var attackKey: Triple<MapUnitView?, TileView?, TileView?>? = null
    private var attackable = false

    /** Cached: getAttackableEnemies isn't free and the prompts are polled several times per second */
    private fun canAttack(unit: MapUnitView, tile: TileView): Boolean {
        val key = Triple(unit, unit.getTile(), tile)
        if (key != attackKey) {
            attackKey = key
            attackable = unit.canAttack() && unit.getAttackableEnemies().any { it.getTileToAttack() == tile }
        }
        return attackable
    }

    /** What A would do on the reticle tile (mirrors [WorldMapHolder.gamepadConfirm]) */
    private fun getALabel(unit: MapUnitView?, tile: TileView?): String? {
        if (tile == null) return null
        if (unit != null && unit.getTile() != tile && worldScreen.canChangeState) {
            if (canAttack(unit, tile)) return "Attack"
            // Long routes come from the path preview's off-thread pathfinding
            if (unit.canReachInCurrentTurn(tile) || pathPreview.routeTarget == tile) return "Move"
        }
        if (tile.getVisibleUnits().any()) return "Select"
        if (mapHolder.tileGroups[tile]?.layerCityButton?.hasButton() == true) return "Open city"
        return null
    }

    override fun prompts(): List<GamepadPrompt> {
        if (!isMapMode()) return super.prompts()
        val unitTable = worldScreen.bottomUnitTable
        val unit = unitTable.selectedUnit
        val city = unitTable.selectedCity
        val result = ArrayList<GamepadPrompt>(dpadPrompts())
        getALabel(unit, mapHolder.gamepadReticleTile)?.let { result += GamepadPrompt(GamepadPrompt.A, it) }
        if (unit != null || city != null || unitTable.selectedSpy != null)
            result += GamepadPrompt(GamepadPrompt.B, "Deselect")
        if (unit != null && worldScreen.canChangeState)
            result += GamepadPrompt(GamepadPrompt.X, "Actions")
        val nextTurnText = worldScreen.nextTurnButton.label.text.toString()
        if (worldScreen.nextTurnButton.isEnabled && nextTurnText.isNotBlank())
            result += GamepadPrompt(GamepadPrompt.Y, nextTurnText)
        val cycling = when {
            city != null -> "Cities"
            unit == null -> "Idle units"
            else -> when (categoryOf(unit)) {
                CycleCategory.Air -> "Air units"
                CycleCategory.Civilians -> "Civilians"
                CycleCategory.Naval -> "Naval units"
                else -> "Land units"
            }
        }
        result += GamepadPrompt(GamepadPrompt.BUMPERS, cycling)
        return result
    }

    // endregion

    // region Bumper cycling

    private enum class CycleCategory { Cities, LandMilitary, Civilians, Naval, Air }

    private fun categoryOf(unit: MapUnitView) = when {
        unit.isAirUnit() -> CycleCategory.Air
        unit.isCivilian() -> CycleCategory.Civilians
        unit.getBaseUnit().isWaterUnit -> CycleCategory.Naval
        else -> CycleCategory.LandMilitary
    }

    private fun nextIndex(current: Int, size: Int, previous: Boolean) =
        if (current < 0) 0 else (current + (if (previous) -1 else 1) + size) % size

    /** L1/R1: cycle through things of the same kind as the current selection, idle units when nothing is selected */
    private fun cycleSelection(previous: Boolean) {
        val unitTable = worldScreen.bottomUnitTable
        val selectedUnit = unitTable.selectedUnit
        when {
            unitTable.selectedCity != null -> cycleCities(previous)
            selectedUnit != null -> cycleUnits(categoryOf(selectedUnit), selectedUnit, previous)
            else -> unitTable.cycleIdleUnit(previous)
        }
    }

    private fun cycleUnits(category: CycleCategory, current: MapUnitView, previous: Boolean) {
        val units = worldScreen.selectedGameView.civView.getUnits().filter { categoryOf(it) == category }
        if (units.isEmpty()) return
        selectUnit(units[nextIndex(units.indexOf(current), units.size, previous)])
    }

    private fun cycleCities(previous: Boolean) {
        val unitTable = worldScreen.bottomUnitTable
        val cities = worldScreen.selectedGameView.civView.cities()
        if (cities.isEmpty()) return
        val currentTile = unitTable.selectedCity?.getCenterTile()
        val currentIndex = cities.indexOfFirst { it.getCenterTile().position() == currentTile?.position() }
        selectCity(cities[nextIndex(currentIndex, cities.size, previous)])
    }

    private fun selectUnit(next: MapUnitView) {
        worldScreen.bottomUnitTable.selectedCity?.let { mapHolder.tileGroups[it.getCenterTile()]?.layerCityButton?.moveUp() }
        mapHolder.setCenterPosition(next.getTile().position(), selectUnit = false)
        worldScreen.bottomUnitTable.selectUnit(next)
        worldScreen.shouldUpdate = true
    }

    private fun selectCity(next: CityView) {
        val unitTable = worldScreen.bottomUnitTable
        val currentTile = unitTable.selectedCity?.getCenterTile()
        val nextTile = next.getCenterTile()
        if (currentTile != null && currentTile.position() != nextTile.position())
            mapHolder.tileGroups[currentTile]?.layerCityButton?.moveUp()
        mapHolder.setCenterPosition(nextTile.position(), selectUnit = false)
        unitTable.citySelected(next)
        mapHolder.tileGroups[nextTile]?.layerCityButton?.moveDown()
        worldScreen.shouldUpdate = true
    }

    // endregion

    // region D-pad cycling

    /** The unit types D-pad up / down steps through, in order. Empty types are skipped. */
    private enum class DpadType {
        Cities,
        LandMilitary,
        LandWorkers,
        LandSpecial,
        NavalMilitary,
        NavalWorkers,
        NavalSpecial,
        Air,
    }

    /** Something D-pad cycling can select: one of our cities or units */
    private class DpadTarget(val tile: TileView, val unit: MapUnitView?, val city: CityView?) {
        /** For the prompt bar, translated there */
        fun displayName(): String = unit?.shortDisplayName() ?: city?.name ?: ""
        /** Identifies the target and where it is - a tour stays valid while these don't change */
        fun cacheKey(): Any = Pair(unit?.id ?: city?.name, tile.position())
    }

    /** Last [ProximityTour] per type with the [DpadTarget.cacheKey]s it was built from - prompts ask several times a second */
    private val dpadTourCache = HashMap<DpadType, Pair<List<Any>, List<DpadTarget>>>()

    /** Total order on targets, keeps [ProximityTour] and "closest" picks deterministic */
    private val dpadTargetOrder = compareBy<DpadTarget>({ it.tile.position().x }, { it.tile.position().y }, { it.unit?.id ?: -1 })

    /** Type of the last D-pad selection, so left / right continue with it after a deselect */
    private var lastDpadType: DpadType? = null

    private fun dpadTypeOf(unit: MapUnitView): DpadType {
        if (unit.isAirUnit()) return DpadType.Air
        val naval = unit.getBaseUnit().isWaterUnit
        return when {
            unit.isMilitary() -> if (naval) DpadType.NavalMilitary else DpadType.LandMilitary
            unit.hasUnique(UniqueType.BuildImprovements) || unit.hasUnique(UniqueType.CreateWaterImprovements) ->
                if (naval) DpadType.NavalWorkers else DpadType.LandWorkers
            else -> if (naval) DpadType.NavalSpecial else DpadType.LandSpecial
        }
    }

    private fun currentDpadType(): DpadType? {
        val unitTable = worldScreen.bottomUnitTable
        if (unitTable.selectedCity != null) return DpadType.Cities
        return unitTable.selectedUnit?.let { dpadTypeOf(it) }
    }

    /** Everything of [type], unordered */
    private fun dpadTargets(type: DpadType): List<DpadTarget> {
        val civ = worldScreen.selectedGameView.civView
        return if (type == DpadType.Cities)
            civ.cities().map { DpadTarget(it.getCenterTile(), null, it) }
        else
            civ.getUnits().filter { dpadTypeOf(it) == type }.map { DpadTarget(it.getTile(), it, null) }
    }

    /** Everything of [type], in [ProximityTour] order */
    private fun dpadTour(type: DpadType): List<DpadTarget> {
        val targets = dpadTargets(type)
        val key = targets.map { it.cacheKey() }
        dpadTourCache[type]?.let { (cachedKey, tour) -> if (cachedKey == key) return tour }
        val tour = ProximityTour.order(targets, dpadTargetOrder) { a, b -> a.tile.aerialDistanceTo(b.tile) }
        dpadTourCache[type] = key to tour
        return tour
    }

    private fun selectDpadTarget(type: DpadType, target: DpadTarget) {
        lastDpadType = type
        if (target.city != null) selectCity(target.city)
        else if (target.unit != null) selectUnit(target.unit)
    }

    /** The target closest to the reticle, so switching type stays where you're looking */
    private fun closestToReticle(targets: List<DpadTarget>): DpadTarget? {
        val reticle = mapHolder.gamepadReticleTile ?: return targets.firstOrNull()
        return targets.minWithOrNull(compareBy<DpadTarget> { it.tile.aerialDistanceTo(reticle) }.then(dpadTargetOrder))
    }

    /** What D-pad up / down would select: the next non-empty type in [direction], its member closest to the reticle */
    private fun dpadTypeTarget(direction: Int): Pair<DpadType, DpadTarget>? {
        val types = DpadType.entries
        val current = currentDpadType()
        // Nothing selected: down starts at the first type, up at the last
        val start = current?.ordinal ?: if (direction > 0) -1 else types.size
        for (step in 1..types.size) {
            val type = types[Math.floorMod(start + step * direction, types.size)]
            if (type == current) return null // wrapped around: no other type has anything
            val target = closestToReticle(dpadTargets(type)) ?: continue
            return type to target
        }
        return null
    }

    /** What D-pad left / right would select: previous / next of the current type along its [ProximityTour] */
    private fun dpadWithinTypeTarget(direction: Int): Pair<DpadType, DpadTarget>? {
        val unitTable = worldScreen.bottomUnitTable
        val type = currentDpadType() ?: lastDpadType
            ?: DpadType.entries.firstOrNull { dpadTargets(it).isNotEmpty() } ?: return null
        val targets = dpadTour(type)
        if (targets.isEmpty()) return null
        val selectedCityTile = unitTable.selectedCity?.getCenterTile()
        val selectedUnit = unitTable.selectedUnit
        val index = targets.indexOfFirst {
            (it.city != null && it.tile == selectedCityTile) || (it.unit != null && it.unit == selectedUnit)
        }
        // Nothing of this type selected (e.g. after a deselect): start with what's under the reticle
        val next = if (index < 0) closestToReticle(targets) ?: return null
            else targets[Math.floorMod(index + direction, targets.size)]
        if (index >= 0 && next === targets[index]) return null // the only one of its type
        return type to next
    }

    private fun dpadCycleType(direction: Int) {
        dpadTypeTarget(direction)?.let { (type, target) -> selectDpadTarget(type, target) }
    }

    private fun dpadCycleWithinType(direction: Int) {
        dpadWithinTypeTarget(direction)?.let { (type, target) -> selectDpadTarget(type, target) }
    }

    /** "Up (Warrior)", "Right (Rome)" ... for every D-pad direction that would select something */
    private fun dpadPrompts(): List<GamepadPrompt> = listOfNotNull(
        dpadTypeTarget(-1)?.let { GamepadPrompt(GamepadPrompt.DPAD_UP, it.second.displayName()) },
        dpadTypeTarget(1)?.let { GamepadPrompt(GamepadPrompt.DPAD_DOWN, it.second.displayName()) },
        dpadWithinTypeTarget(-1)?.let { GamepadPrompt(GamepadPrompt.DPAD_LEFT, it.second.displayName()) },
        dpadWithinTypeTarget(1)?.let { GamepadPrompt(GamepadPrompt.DPAD_RIGHT, it.second.displayName()) },
    )

    // endregion

    private fun deselect() {
        val unitTable = worldScreen.bottomUnitTable
        if (mapHolder.unitActionOverlays.isNotEmpty()) mapHolder.removeUnitActionOverlay()
        if (unitTable.selectedUnit != null || unitTable.selectedCity != null || unitTable.selectedSpy != null)
            injectBack() // WorldScreen's Escape handler deselects
    }

    override fun update(delta: Float) {
        super.update(delta)
        updateReticle()

        val previewUnit = if (GamepadState.controllerMode && isMapMode()) worldScreen.bottomUnitTable.selectedUnit else null
        pathPreview.update(previewUnit, mapHolder.gamepadReticleTile, delta)

        if (!isMapMode()) return

        // Analog panning, same speed as the arrow keys at full tilt
        val x = GamepadState.deadzone(GamepadState.leftX)
        val y = GamepadState.deadzone(GamepadState.leftY)
        if (x != 0f || y != 0f) {
            val ticks = delta * 100f // KeyboardPanningListener moves one step every 10ms
            mapHolder.doKeyOrMousePanning(-x * ticks, y * ticks)
        }

        // Trigger zoom: R2 in, L2 out
        val zoom = GamepadState.effectiveRightTrigger() - GamepadState.effectiveLeftTrigger()
        if (zoom > 0.1f || zoom < -0.1f)
            mapHolder.zoom(mapHolder.scaleX * (1f + zoom * 1.5f * delta))
    }

    private fun updateReticle() {
        val show = GamepadState.controllerMode
        reticleDot.isVisible = show
        reticleRing.isVisible = show
        if (show) {
            val stage = worldScreen.stage
            if (reticleDot.stage == null) {
                // Just above the map, below all HUD elements
                stage.addActor(reticleRing)
                stage.addActor(reticleDot)
                reticleRing.zIndex = mapHolder.zIndex + 1
                reticleDot.zIndex = mapHolder.zIndex + 2
            }
            reticleRing.setPosition((stage.width - reticleRing.width) / 2f, (stage.height - reticleRing.height) / 2f)
            reticleDot.setPosition((stage.width - reticleDot.width) / 2f, (stage.height - reticleDot.height) / 2f)
        }
        if (mapHolder.updateGamepadReticle(show))
            worldScreen.updateGamepadTileInfo()
    }
}
