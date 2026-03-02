package com.example.stillness

import app.cash.turbine.test
import com.example.stillness.stillness.model.SoundItem
import com.example.stillness.stillness.sound.AudioPlayer
import com.example.stillness.stillness.viewModel.StillnessPlayerSideEffect
import com.example.stillness.stillness.viewModel.StillnessPlayerViewModel
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StillnessPlayerViewModelShould {

    // 1. Set up the Main Dispatcher Rule to handle coroutines
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    // 2. Mocks
    private lateinit var musicPlayer: AudioPlayer
    private lateinit var viewModel: StillnessPlayerViewModel

    @Before
    fun setup() {
        // "relaxed = true" allows calling methods without mocking them individually (returns defaults)
        musicPlayer = mockk(relaxed = true)
        viewModel = StillnessPlayerViewModel(musicPlayer)
    }

    @Test
    fun `setSound updates title and resets player`() = runTest {
        val sound = SoundItem("Rain Sounds", mediaContent = 1)

        viewModel.setSound(sound)

        viewModel.playerState.test {
            val state = awaitItem()
            assertEquals("Rain Sounds", state.soundTitle)
            assertEquals("5:00", state.time) // Checks default time
        }

        verify { musicPlayer.setMediaContent(1) }
    }

    @Test
    fun `onSetTime updates state and formatting`() = runTest {
        viewModel.onSetTime(10) // 10 minutes

        val state = viewModel.playerState.value
        assertEquals(10, state.selectedTime)
        assertEquals("10:00", state.time)
        assertEquals(0f, state.progress)

        verify { musicPlayer.release() }
    }

    @Test
    fun `onPlayPauseClick toggles playing state`() = runTest {
        // Initial state is paused
        assertFalse(viewModel.playerState.value.isPlaying)

        // Click to Play
        viewModel.onPlayPauseClick()
        assertTrue(viewModel.playerState.value.isPlaying)
        verify { musicPlayer.play() }

        // Click to Pause
        viewModel.onPlayPauseClick()
        assertFalse(viewModel.playerState.value.isPlaying)
        verify { musicPlayer.pause() }
    }

    @Test
    fun `timer starts and emits SessionStarted side effect`() = runTest {
        viewModel.sideEffect.test {
            viewModel.onPlayPauseClick()

            // Verify Side Effect
            val effect = awaitItem()
            assertEquals(StillnessPlayerSideEffect.SessionStarted, effect)
        }
    }

    @Test
    fun `timer updates time and progress over time`() = runTest {
        // Set to 1 minute
        viewModel.onSetTime(1)

        viewModel.playerState.test {
            // Initial State (1:00)
            assertEquals("1:00", awaitItem().time)

            // Start Playing
            viewModel.onPlayPauseClick()
            // Skip the immediate state update from isPlaying toggle
            awaitItem()

            // Fast-forward 1 second
            advanceTimeBy(1001)

            skipItems(1)

            // Check update (0:59)
            val updatedState = awaitItem()
            assertEquals("0:59", updatedState.time)
            assertTrue(updatedState.progress > 0f)
        }
    }

    @Test
    fun `timer finishes, emits completion effect and resets`() = runTest {
        // Setup: 1 Minute Timer
        val soundTitle = "Forest"
        viewModel.setSound(SoundItem(soundTitle, mediaContent = 1))
        viewModel.onSetTime(1)

        viewModel.sideEffect.test {
            // Start
            viewModel.onPlayPauseClick()
            assertEquals(StillnessPlayerSideEffect.SessionStarted, awaitItem())

            // Fast Forward past the 1-minute mark (60s * 1000ms + buffer)
            advanceTimeBy(61_000)

            // Verify Completion Side Effect
            val completionEffect = awaitItem()
            assertTrue(completionEffect is StillnessPlayerSideEffect.SessionCompleted)
            assertEquals(
                soundTitle,
                (completionEffect as StillnessPlayerSideEffect.SessionCompleted).soundTitle
            )

            // Verify State Reset
            val finalState = viewModel.playerState.value
            assertFalse(finalState.isPlaying)
            assertEquals("1:00", finalState.time) // Should reset to original time
            assertEquals(0f, finalState.progress)

            verify { musicPlayer.stop() }
        }
    }

    @Test
    fun `changing time while playing stops current timer`() = runTest {
        viewModel.onSetTime(5)
        viewModel.onPlayPauseClick()

        // Let it run for 2 seconds
        advanceTimeBy(2000)

        // While playing, user changes time to 20 minutes
        viewModel.onSetTime(20) // The method has a guard `if (isPlaying) return`

        // Assert: It should NOT change because isPlaying is true
        assertEquals(5, viewModel.playerState.value.selectedTime)

        // Pause first
        viewModel.onPlayPauseClick()

        // Now change time
        viewModel.onSetTime(20)
        assertEquals(20, viewModel.playerState.value.selectedTime)
        assertEquals("20:00", viewModel.playerState.value.time)
    }

    @Test
    fun `onCleared releases player`() {
        // Invoke onCleared (it's protected, so we access via reflection or just trust the framework calls it)
        // Alternatively, since we can't call protected onCleared directly in unit tests easily without
        // a helper, we rely on checking if logic inside works.
        // However, usually we test logic that *calls* cleanup.

        // If you specifically want to test onCleared, you usually need to expose it or test the consequence.
        // Since we can't call protected methods easily, we assume ViewModel does its job.

        // But if you made onCleared public for testing or used a testing library that handles lifecycle:
        val method = StillnessPlayerViewModel::class.java.getDeclaredMethod("onCleared")
        method.isAccessible = true
        method.invoke(viewModel)

        verify { musicPlayer.release() }
    }
}