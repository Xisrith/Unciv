package com.unciv.ui.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Group
import com.unciv.UncivGame
import com.unciv.dev.FontDesktop
import com.unciv.testing.TestGame
import com.unciv.ui.components.fonts.Fonts
import com.unciv.ui.components.input.gamepad.GamepadMenuHandler
import com.unciv.ui.components.input.gamepad.GamepadPrompt
import com.unciv.ui.components.input.gamepad.GamepadState
import com.unciv.ui.images.ImageGetter
import com.unciv.models.tilesets.TileSetCache
import com.unciv.ui.screens.basescreen.BaseScreen
import com.unciv.ui.screens.basescreen.UncivStage
import com.unciv.ui.screens.worldscreen.WorldScreen
import org.mockito.Mockito
import org.mockito.stubbing.Answer
import java.nio.IntBuffer

/**
 * Drives real screens with gamepad input, headless: builds screens on a GL mock that accepts shaders,
 * and sends button presses straight to the screen's gamepad handler (as the Android launcher's key events would).
 */
object GamepadScreenTestSupport {

    /** A fresh [TestGame] with UI support, controller mode on and tutorials off */
    fun setUp(): TestGame {
        val game = TestGame()
        Fonts.fontImplementation = FontDesktop()
        UncivGame.Current.settings.alternativeRendering = true
        UncivGame.Current.settings.showTutorials = false
        installShaderCapableGl()
        if (TileSetCache.isEmpty()) TileSetCache.loadTileSetConfigs()
        ImageGetter.setNewRuleset(game.ruleset)
        BaseScreen.recreateBatch()
        GamepadState.controllerMode = true
        return game
    }

    fun tearDown() {
        GamepadState.controllerMode = false
        GamepadState.leftX = 0f
        GamepadState.leftY = 0f
        setWorldScreen(null)
    }

    /** A stand-in [WorldScreen] for screens that ask whether it is the player's turn */
    fun mockWorldScreen(): WorldScreen {
        val worldScreen = Mockito.mock(WorldScreen::class.java, Mockito.RETURNS_DEEP_STUBS)
        Mockito.`when`(worldScreen.canChangeState).thenReturn(true)
        Mockito.`when`(worldScreen.isPlayersTurn).thenReturn(true)
        setWorldScreen(worldScreen)
        return worldScreen
    }

    /** Set a property with a private setter */
    fun setPrivate(target: Any, field: String, value: Any?) {
        var type: Class<*>? = target.javaClass
        while (type != null) {
            val found = type.declaredFields.firstOrNull { it.name == field }
            if (found != null) {
                found.isAccessible = true
                found.set(target, value)
                return
            }
            type = type.superclass
        }
        error("No field $field in ${target.javaClass}")
    }

    private fun setWorldScreen(worldScreen: WorldScreen?) = setPrivate(UncivGame.Current, "worldScreen", worldScreen)

    fun handler(screen: BaseScreen) = (screen.stage as UncivStage).gamepadHandler!!.invoke() as GamepadMenuHandler

    /** One frame of gamepad processing (auto-focus, prompt bar, stick) */
    fun tick(screen: BaseScreen, frames: Int = 1) {
        repeat(frames) { handler(screen).update(1 / 60f) }
    }

    /** Press and release a gamepad button / D-pad direction */
    fun press(screen: BaseScreen, keyCode: Int) {
        handler(screen).keyDown(keyCode)
        handler(screen).keyUp(keyCode)
        tick(screen)
    }

    fun focused(screen: BaseScreen): Actor? = handler(screen).focusedActor

    fun prompts(screen: BaseScreen): List<GamepadPrompt> = handler(screen).currentPrompts()

    fun promptFor(screen: BaseScreen, button: String): String? = prompts(screen).firstOrNull { it.button == button }?.label

    /** All actors below [root], breadth first */
    fun actors(root: Group): List<Actor> {
        val result = ArrayList<Actor>()
        val pending = ArrayDeque<Actor>()
        pending.add(root)
        while (pending.isNotEmpty()) {
            val actor = pending.removeFirst()
            result.add(actor)
            if (actor is Group) for (child in actor.children) pending.add(child)
        }
        return result
    }

    /** SpriteBatch compiles a shader while the screen's stage is created. The runner's GL mock reports failure. */
    private fun installShaderCapableGl() {
        val gl = Mockito.mock(GL20::class.java)
        Mockito.`when`(gl.glCreateShader(Mockito.anyInt())).thenReturn(1)
        Mockito.`when`(gl.glCreateProgram()).thenReturn(1)
        Mockito.`when`(gl.glGenBuffer()).thenReturn(1)
        Mockito.`when`(gl.glGenTexture()).thenReturn(1)
        Mockito.`when`(gl.glGetShaderInfoLog(Mockito.anyInt())).thenReturn("")
        Mockito.`when`(gl.glGetProgramInfoLog(Mockito.anyInt())).thenReturn("")
        val reportStatus = Answer<Any> { invocation ->
            val pname = invocation.getArgument<Int>(1)
            val params = invocation.getArgument<IntBuffer>(2)
            val value = when (pname) {
                GL20.GL_COMPILE_STATUS, GL20.GL_LINK_STATUS -> GL20.GL_TRUE
                else -> 0
            }
            params.put(0, value)
            null
        }
        Mockito.doAnswer(reportStatus).`when`(gl).glGetShaderiv(Mockito.anyInt(), Mockito.anyInt(), Mockito.any())
        Mockito.doAnswer(reportStatus).`when`(gl).glGetProgramiv(Mockito.anyInt(), Mockito.anyInt(), Mockito.any())
        Gdx.gl = gl
        Gdx.gl20 = gl
    }
}
