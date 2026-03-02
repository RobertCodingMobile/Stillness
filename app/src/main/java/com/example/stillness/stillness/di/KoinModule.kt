package com.example.stillness.stillness.di

import com.example.stillness.stillness.sound.AudioPlayer
import com.example.stillness.stillness.sound.MusicPlayer
import com.example.stillness.stillness.viewModel.StillnessPlayerViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {

    single<AudioPlayer> { MusicPlayer(androidContext()) }

    viewModel { params ->
        StillnessPlayerViewModel(get(), params.get())
    }
}