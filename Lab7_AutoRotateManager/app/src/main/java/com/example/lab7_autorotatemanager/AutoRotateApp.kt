package com.example.lab7_autorotatemanager

import android.app.Application
import com.example.lab7_autorotatemanager.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

/** Application class: starts Koin once per process. */
class AutoRotateApp : Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger(if (BuildConfig.DEBUG) Level.INFO else Level.NONE)
            androidContext(this@AutoRotateApp)
            modules(appModules)
        }
    }
}
