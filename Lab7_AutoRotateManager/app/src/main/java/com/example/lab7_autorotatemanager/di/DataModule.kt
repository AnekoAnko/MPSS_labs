package com.example.lab7_autorotatemanager.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.example.lab7_autorotatemanager.BuildConfig
import com.example.lab7_autorotatemanager.data.device.actuator.SmartActuator
import com.example.lab7_autorotatemanager.data.device.ble.BluetoothEnvironment
import com.example.lab7_autorotatemanager.data.device.deviceIdOf
import com.example.lab7_autorotatemanager.data.device.ml.ActivityClassifier
import com.example.lab7_autorotatemanager.data.device.network.ConnectivityMonitor
import com.example.lab7_autorotatemanager.data.device.sensor.SensorReader
import com.example.lab7_autorotatemanager.data.local.AppDatabase
import com.example.lab7_autorotatemanager.data.local.prefs.SettingsRepositoryImpl
import com.example.lab7_autorotatemanager.data.remote.CloudApiFactory
import com.example.lab7_autorotatemanager.data.repository.ScenarioRepositoryImpl
import com.example.lab7_autorotatemanager.data.repository.SensorRepositoryImpl
import com.example.lab7_autorotatemanager.data.repository.SystemStateRepositoryImpl
import com.example.lab7_autorotatemanager.domain.device.IActivityClassifier
import com.example.lab7_autorotatemanager.domain.device.IActuator
import com.example.lab7_autorotatemanager.domain.device.IBluetoothEnvironment
import com.example.lab7_autorotatemanager.domain.device.INetworkMonitor
import com.example.lab7_autorotatemanager.domain.device.ISensorReader
import com.example.lab7_autorotatemanager.domain.logic.SensorHub
import com.example.lab7_autorotatemanager.domain.repository.ScenarioRepository
import com.example.lab7_autorotatemanager.domain.repository.SensorRepository
import com.example.lab7_autorotatemanager.domain.repository.SettingsRepository
import com.example.lab7_autorotatemanager.domain.repository.SystemStateRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module

/** Qualifier for the device id string ("AR-XXXXXXXX"). */
val DEVICE_ID = named("deviceId")

/**
 * Data layer: database, repositories and Android device adapters.
 * single = one instance per process; factory = a new instance for every ViewModel
 * (each ViewModel releases its own sensor listener, actuator, network callback in onCleared()).
 */
val dataModule = module {
    single(DEVICE_ID) { deviceIdOf(androidContext()) }

    single { AppDatabase.getInstance(androidContext()) }
    single { get<AppDatabase>().sensorDao() }
    single { get<AppDatabase>().scenarioDao() }

    single<SensorRepository> {
        SensorRepositoryImpl(
            api = CloudApiFactory.createApi(BuildConfig.FIREBASE_DB_URL, logHttp = BuildConfig.DEBUG),
            authToken = BuildConfig.FIREBASE_AUTH.ifBlank { null },
            deviceId = get(DEVICE_ID),
            dao = get()
        )
    }
    single<ScenarioRepository> { ScenarioRepositoryImpl(get()) }
    single<SystemStateRepository> { SystemStateRepositoryImpl() }

    // One DataStore per file per process, otherwise DataStore throws
    single<DataStore<Preferences>> {
        PreferenceDataStoreFactory.create(produceFile = { androidContext().preferencesDataStoreFile("settings") })
    }
    single<SettingsRepository> { SettingsRepositoryImpl(get()) }
    single { SensorHub() }

    factory<ISensorReader> { SensorReader(androidContext()) }
    factory<IActuator> { SmartActuator(androidContext()) }
    factory<INetworkMonitor> { ConnectivityMonitor(androidContext()) }
    factory<IBluetoothEnvironment> { BluetoothEnvironment(androidContext()) }
    factory<IActivityClassifier> { ActivityClassifier(androidContext()) }
}
