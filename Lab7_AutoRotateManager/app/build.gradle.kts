import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // KSP generates Room DAO/database code at compile time
    alias(libs.plugins.ksp)
    // Unit-test coverage report (task jacocoUnitTestReport)
    jacoco
}

// Secrets come from local.properties (not committed to Git)
val localProps = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

// Release signing key: keystore.properties + .jks file, both git-ignored.
// Without them the release build is produced unsigned.
val keystoreProps = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}
val hasReleaseKey = keystoreProps.getProperty("storeFile")?.let { rootProject.file(it).exists() } == true

android {
    namespace = "com.example.lab7_autorotatemanager"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.lab7_autorotatemanager"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "FIREBASE_DB_URL", "\"${localProps.getProperty("FIREBASE_DB_URL", "")}\"")
        buildConfigField("String", "FIREBASE_AUTH", "\"${localProps.getProperty("FIREBASE_AUTH", "")}\"")
        // Firebase SDK options (if empty, REST streaming is used)
        buildConfigField("String", "FIREBASE_APP_ID", "\"${localProps.getProperty("FIREBASE_APP_ID", "")}\"")
        buildConfigField("String", "FIREBASE_API_KEY", "\"${localProps.getProperty("FIREBASE_API_KEY", "")}\"")
    }

    signingConfigs {
        if (hasReleaseKey) {
            create("release") {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            // Logs (Timber, OkHttp bodies) are enabled only here via BuildConfig.DEBUG
            versionNameSuffix = "-debug"
            // Coverage data for jacocoUnitTestReport
            enableUnitTestCoverage = true
        }
        release {
            // R8: shrink and obfuscate; keep rules are in src/main/keepRules
            optimization {
                enable = true
            }
            if (hasReleaseKey) signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    testOptions {
        // android.* stubs return defaults instead of throwing (e.g. SQLiteFullException in repository tests)
        unitTests.isReturnDefaultValues = true
    }
    // Keep .tflite uncompressed so it can be memory-mapped
    androidResources {
        noCompress += "tflite"
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    // collectAsStateWithLifecycle()
    implementation(libs.androidx.lifecycle.runtime.compose)

    // REST client, JSON, HTTP logging
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Firebase Realtime Database SDK
    implementation("com.google.firebase:firebase-database:22.0.2")

    // Room (SQLite) + KSP code generation
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // DataStore (Preferences) for user settings
    implementation(libs.androidx.datastore.preferences)

    // Charts (MPAndroidChart via JitPack)
    implementation(libs.mpandroidchart)

    // TensorFlow Lite on-device inference
    implementation(libs.tensorflow.lite)

    // Koin: dependency injection (modules in di/)
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)

    // Timber: logging; a tree is planted only in debug builds
    implementation(libs.timber)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

// Coverage of the logic that unit tests can reach: domain, repositories, mappers, ViewModels.
// Compose UI, theme, DI and Android hardware adapters are excluded (checked by previews and on the device).
val coverageExcludes = listOf(
    "**/R.class", "**/R$*.class", "**/BuildConfig.*", "**/Manifest*.*",
    "**/*_Impl*",                                   // Room generated code
    "**/MainActivity*", "**/AutoRotateApp*", "**/di/**",
    "**/presentation/**/components/**", "**/presentation/theme/**", "**/presentation/main/**",
    "**/presentation/**/*Screen*", "**/presentation/common/Snackbar*", "**/presentation/monitor/OrientationMapping*",
    "**/ComposableSingletons*",
    "**/data/local/AppDatabase*",
    "**/data/device/actuator/**", "**/data/device/ml/**", "**/data/device/network/**", "**/data/device/sensor/**",
    "**/data/device/DeviceId*", "**/data/device/ble/BluetoothEnvironment*",
    "**/data/remote/CloudApiFactory*", "**/data/remote/command/FirebaseCommandSource*",
    "**/data/remote/command/RestStreamCommandSource*", "**/data/remote/command/RemoteSourceFactory*"
)

val coverageClasses = files(
    fileTree(layout.buildDirectory.dir("intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes")) { exclude(coverageExcludes) },
    fileTree(layout.buildDirectory.dir("tmp/kotlin-classes/debug")) { exclude(coverageExcludes) }
)
val coverageData = fileTree(layout.buildDirectory) {
    include("outputs/unit_test_code_coverage/debugUnitTest/*.exec", "jacoco/testDebugUnitTest.exec")
}

tasks.register<JacocoReport>("jacocoUnitTestReport") {
    group = "verification"
    description = "Runs debug unit tests and builds the coverage report (app/build/reports/jacoco)."
    dependsOn("testDebugUnitTest")
    classDirectories.setFrom(coverageClasses)
    sourceDirectories.setFrom(files("src/main/java"))
    executionData.setFrom(coverageData)
    reports {
        html.required.set(true)
        xml.required.set(true)
        csv.required.set(true)
    }
}

tasks.register<JacocoCoverageVerification>("jacocoCoverageCheck") {
    group = "verification"
    description = "Fails if unit-test line coverage is below 80 %."
    dependsOn("jacocoUnitTestReport")
    classDirectories.setFrom(coverageClasses)
    executionData.setFrom(coverageData)
    violationRules {
        rule {
            limit {
                counter = "LINE"
                minimum = "0.80".toBigDecimal()
            }
        }
    }
}
