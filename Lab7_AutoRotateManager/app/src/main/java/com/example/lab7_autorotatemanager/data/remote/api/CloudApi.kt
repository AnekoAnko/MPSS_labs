package com.example.lab7_autorotatemanager.data.remote.api

import com.example.lab7_autorotatemanager.data.remote.dto.ActuatorReportDto
import com.example.lab7_autorotatemanager.data.remote.dto.PushResponse
import com.example.lab7_autorotatemanager.data.remote.dto.SensorPayload
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Firebase Realtime Database REST API (Retrofit). */
interface CloudApi {

    /** POST adds a child with a generated key and returns {"name": "<key>"}. */
    @POST("sensor_data/{deviceId}.json")
    suspend fun push(
        @Path("deviceId") deviceId: String,
        @Body data: SensorPayload,
        @Query("auth") auth: String? = null   // null → parameter is omitted
    ): Response<PushResponse>

    /** PUT replaces status/{deviceId} with the actual actuator state. */
    @PUT("status/{deviceId}.json")
    suspend fun putStatus(
        @Path("deviceId") deviceId: String,
        @Body report: ActuatorReportDto,
        @Query("auth") auth: String? = null
    ): Response<ActuatorReportDto>
}

