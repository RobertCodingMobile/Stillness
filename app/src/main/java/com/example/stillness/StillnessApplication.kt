package com.example.stillness

import android.app.Application
import com.example.stillness.stillness.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class StillnessApplication: Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            modules(appModule)
            androidLogger(Level.INFO)
            androidContext(this@StillnessApplication)
        }
    }
}