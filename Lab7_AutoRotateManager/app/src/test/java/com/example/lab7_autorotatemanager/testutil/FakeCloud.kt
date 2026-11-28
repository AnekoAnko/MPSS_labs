package com.example.lab7_autorotatemanager.testutil

import com.example.lab7_autorotatemanager.data.remote.api.CloudApi
import com.example.lab7_autorotatemanager.data.remote.dto.ActuatorReportDto
import com.example.lab7_autorotatemanager.data.remote.dto.PushResponse
import com.example.lab7_autorotatemanager.data.remote.dto.SensorPayload
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response
import java.io.IOException

/** Firebase REST stand-in: records requests and answers OK, with an HTTP error or with an exception. */
class FakeCloudApi : CloudApi {
    val pushed = mutableListOf<SensorPayload>()
    val statuses = mutableListOf<ActuatorReportDto>()

    /** HTTP code to return; 200 = success. */
    var httpCode = 200
    /** Throw IOException (no network) instead of answering. */
    var offline = false
    /** Throw after this many successful pushes (null = never). */
    var failAfter: Int? = null

    override suspend fun push(deviceId: String, data: SensorPayload, auth: String?): Response<PushResponse> {
        if (offline || failAfter?.let { pushed.size >= it } == true) throw IOException("no network")
        if (httpCode != 200) return Response.error(httpCode, "{\"error\":\"denied\"}".toResponseBody(null))
        pushed += data
        return Response.success(PushResponse("-key${pushed.size}"))
    }

    override suspend fun putStatus(deviceId: String, report: ActuatorReportDto, auth: String?): Response<ActuatorReportDto> {
        if (offline) throw IOException("no network")
        if (httpCode != 200) return Response.error(httpCode, "denied".toResponseBody(null))
        statuses += report
        return Response.success(report)
    }
}
