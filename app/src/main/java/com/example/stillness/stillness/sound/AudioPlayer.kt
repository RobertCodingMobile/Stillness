package com.example.stillness.stillness.sound

interface AudioPlayer {
    val isPlaying: Boolean

    fun setMediaContent(resId: Int)
    fun play()
    fun pause()
    fun stop()
    fun release()
}