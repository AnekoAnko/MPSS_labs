package com.example.lab7_autorotatemanager.data.remote

import com.example.lab7_autorotatemanager.data.remote.api.CloudApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import timber.log.Timber
import java.util.concurrent.TimeUnit

/** Builds the Retrofit client. */
object CloudApiFactory {

    const val HTTP_TAG = "CloudSync-HTTP"

    /**
     * Returns null if the database URL is not set in local.properties.
     * HTTP bodies are logged only when [logHttp] is true (debug builds).
     */
    fun createApi(baseUrl: String, logHttp: Boolean = false): CloudApi? {
        if (baseUrl.isBlank()) return null
        val url = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"

        // HTTP logs in debug: method, URL, JSON body, status (Logcat tag CloudSync-HTTP)
        val logging = HttpLoggingInterceptor { message -> Timber.tag(HTTP_TAG).d(message) }.apply {
            level = if (logHttp) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
        }

        val client = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()

        return Retrofit.Builder()
            .baseUrl(url)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CloudApi::class.java)
    }
}
