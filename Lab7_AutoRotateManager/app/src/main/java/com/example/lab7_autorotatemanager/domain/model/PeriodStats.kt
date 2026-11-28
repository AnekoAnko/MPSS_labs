package com.example.lab7_autorotatemanager.domain.model

/** Result of statsSince (field names match the SQL aliases). */
data class PeriodStats(
    val count: Int,
    val minValue: Float?,
    val maxValue: Float?,
    val avgValue: Float?,
    val triggers: Int?
)
