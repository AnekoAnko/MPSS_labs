package com.example.lab7_autorotatemanager.di

import android.app.Application
import com.example.lab7_autorotatemanager.BuildConfig
import com.example.lab7_autorotatemanager.data.device.actuator.SmartActuator
import com.example.lab7_autorotatemanager.data.device.ble.BluetoothEnvironment
import com.example.lab7_autorotatemanager.data.device.deviceIdOf
import com.example.lab7_autorotatemanager.data.device.ml.ActivityClassifier
import com.example.lab7_autorotatemanager.data.device.network.ConnectivityMonitor
import com.example.lab7_autorotatemanager.data.device.sensor.SensorReader
import com.example.lab7_autorotatemanager.data.local.AppDatabase
import com.example.lab7_autorotatemanager.data.remote.CloudApiFactory
import com.example.lab7_autorotatemanager.data.remote.command.RemoteSourceFactory
import com.example.lab7_autorotatemanager.data.repository.ScenarioRepositoryImpl
import com.example.lab7_autorotatemanager.data.repository.SensorRepositoryImpl
import com.example.lab7_autorotatemanager.data.repository.SystemStateRepositoryImpl
import com.example.lab7_autorotatemanager.domain.device.IActivityClassifier
import com.example.lab7_autorotatemanager.domain.device.IActuator
import com.example.lab7_autorotatemanager.domain.device.IBluetoothEnvironment
import com.example.lab7_autorotatemanager.domain.device.INetworkMonitor
import com.example.lab7_autorotatemanager.domain.device.ISensorReader
import com.example.lab7_autorotatemanager.domain.device.RemoteCommandSource
import com.example.lab7_autorotatemanager.domain.logic.SensorHub
import com.example.lab7_autorotatemanager.domain.repository.ScenarioRepository
import com.example.lab7_autorotatemanager.domain.repository.SensorRepository
import com.example.lab7_autorotatemanager.domain.repository.SystemStateRepository

/**
 * Manual dependency injection: the single place where dependencies are created.
 * Singletons: SensorHub, SystemStateRepository, database, repositories.
 * Factories (one per ViewModel): sensor reader, actuator, connectivity monitor… released in onCleared().
 */
interface AppContainer {
    val deviceId: String
    val sensorHub: SensorHub
    val systemState: SystemStateRepository
    val sensorRepository: SensorRepository
    val scenarioRepository: ScenarioRepository

    fun sensorReader(): ISensorReader
    fun actuator(): IActuator
    fun remoteCommandSource(): RemoteCommandSource?
    fun networkMonitor(): INetworkMonitor
    fun bluetoothEnvironment(): IBluetoothEnvironment
    fun activityClassifier(): IActivityClassifier
}

/** Production implementations. Holds only the Application, never an Activity. */
class DefaultAppContainer(private val app: Application) : AppContainer {

    override val deviceId: String by lazy { deviceIdOf(app) }

    override val sensorHub: SensorHub by lazy { SensorHub() }

    override val systemState: SystemStateRepository by lazy { SystemStateRepositoryImpl() }

    private val database: AppDatabase by lazy { AppDatabase.getInstance(app) }

    override val sensorRepository: SensorRepository by lazy {
        SensorRepositoryImpl(
            api = CloudApiFactory.createApi(BuildConfig.FIREBASE_DB_URL),
            authToken = BuildConfig.FIREBASE_AUTH.ifBlank { null },
            deviceId = deviceId,
            dao = database.sensorDao()
        )
    }

    override val scenarioRepository: ScenarioRepository by lazy { ScenarioRepositoryImpl(database.scenarioDao()) }

    override fun sensorReader(): ISensorReader = SensorReader(app)
    override fun actuator(): IActuator = SmartActuator(app)
    override fun remoteCommandSource(): RemoteCommandSource? = RemoteSourceFactory.create(app)
    override fun networkMonitor(): INetworkMonitor = ConnectivityMonitor(app)
    override fun bluetoothEnvironment(): IBluetoothEnvironment = BluetoothEnvironment(app)
    override fun activityClassifier(): IActivityClassifier = ActivityClassifier(app)
}
