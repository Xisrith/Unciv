package com.unciv.ui.components.input.gamepad

import com.badlogic.gdx.Input
import kotlin.math.abs

/**
 * Turns the left stick into D-pad presses: one press when it is pushed past halfway,
 * then repeated presses while it is held, like a held keyboard key.
 */
class StickRepeat(
    private val firstDelay: Float = 0.35f,
    private val repeatDelay: Float = 0.12f,
    private val press: (keyCode: Int) -> Unit
) {
    private var heldKey = 0
    private var countdown = 0f

    /** The D-pad key the stick points to, or 0 when it is near the center */
    private fun direction(): Int {
        val x = GamepadState.leftX
        val y = GamepadState.leftY // positive = down
        if (maxOf(abs(x), abs(y)) < 0.5f) return 0
        return if (abs(x) > abs(y)) {
            if (x > 0) Input.Keys.DPAD_RIGHT else Input.Keys.DPAD_LEFT
        } else {
            if (y > 0) Input.Keys.DPAD_DOWN else Input.Keys.DPAD_UP
        }
    }

    /** Call once per frame */
    fun update(delta: Float) {
        val key = direction()
        if (key == 0) {
            heldKey = 0
            return
        }
        if (key != heldKey) {
            heldKey = key
            countdown = firstDelay
            press(key)
            return
        }
        countdown -= delta
        if (countdown <= 0f) {
            countdown = repeatDelay
            press(key)
        }
    }
}
