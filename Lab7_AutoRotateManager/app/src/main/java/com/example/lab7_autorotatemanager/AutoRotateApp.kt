package com.example.lab7_autorotatemanager

import android.app.Application
import com.example.lab7_autorotatemanager.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import timber.log.Timber

/** Application class: sets up logging and starts Koin once per process. */
class AutoRotateApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // Logs (incl. stack traces) go to Logcat only in debug builds; release builds log nothing
        if (BuildConfig.DEBUG) Timber.plant(Timber.DebugTree())
        startKoin {
            androidLogger(if (BuildConfig.DEBUG) Level.INFO else Level.NONE)
            androidContext(this@AutoRotateApp)
            modules(appModules)
        }
    }
}
