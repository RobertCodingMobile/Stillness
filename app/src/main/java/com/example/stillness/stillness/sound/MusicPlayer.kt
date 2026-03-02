package com.example.stillness.stillness.sound

import android.content.Context
import android.media.MediaPlayer
import android.util.Log

class MusicPlayer(private val context: Context) : AudioPlayer {
    private var mediaPlayer: MediaPlayer? = null

    // Store the resource ID
    private var mediaContentResId: Int? = null

    override val isPlaying: Boolean
        get() = mediaPlayer?.isPlaying == true

    override fun setMediaContent(resId: Int) {
        // If we are changing the song, release the old player first
        if (mediaContentResId != resId) {
            release()
            mediaContentResId = resId
        }
    }

    override fun play() {
        val resId = mediaContentResId
            ?: throw IllegalStateException("Media content not set. Call setMediaContent() first.")

        try {
            if (mediaPlayer == null) {
                // Initialize MediaPlayer
                // Note: MediaPlayer.create calls prepare() synchronously.
                // For large files, consider using setDataSource + prepareAsync
                mediaPlayer = MediaPlayer.create(context, resId)?.apply {
                    isLooping = true

                    setOnErrorListener { _, what, extra ->
                        Log.e("MusicPlayer", "Error occurred: What: $what, Extra: $extra")
                        release() // Release on critical error
                        true // Indicate error was handled
                    }
                }
                    ?: throw IllegalStateException("Failed to create MediaPlayer for resource ID: $resId")
            }

            // Start if not already playing
            mediaPlayer?.let { player ->
                if (!player.isPlaying) {
                    player.start()
                }
            }

        } catch (e: Exception) {
            Log.e("MusicPlayer", "Failed to play media", e)
            release()
        }
    }

    override fun pause() {
        if (isPlaying) {
            mediaPlayer?.pause()
        }
    }

    override fun stop() {
        mediaPlayer?.stop()
        mediaPlayer?.seekTo(0)
    }

    /**
     * completely destroys the MediaPlayer to free up system resources.
     * Should be called in onDestroy() of the Activity/Fragment.
     */
    override fun release() {
        mediaPlayer?.release()
        mediaPlayer = null
    }
}
