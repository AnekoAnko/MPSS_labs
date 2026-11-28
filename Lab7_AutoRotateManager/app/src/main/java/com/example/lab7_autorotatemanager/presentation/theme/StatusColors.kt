package com.example.lab7_autorotatemanager.presentation.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Semantic colors for system state, independent of the Material color roles. */
@Immutable
data class StatusColors(
    /** Connected, synced, normal. */
    val ok: Color,
    /** Pending, connecting, attention needed. */
    val warning: Color,
    /** Alarm, error, anomaly. */
    val critical: Color,
    /** Off, idle, unknown. */
    val idle: Color,
    /** Background of the critical banner and the text on it. */
    val criticalContainer: Color,
    val onCriticalContainer: Color,
    /** Background of the warning banner and the text on it. */
    val warningContainer: Color,
    val onWarningContainer: Color,
    /** Terminal (BLE log) background. */
    val terminal: Color
)

internal val LightStatusColors = StatusColors(
    ok = OkLight,
    warning = WarnLight,
    critical = CriticalLight,
    idle = IdleLight,
    criticalContainer = CriticalLight,
    onCriticalContainer = Color.White,
    warningContainer = Color(0xFFFFE8A3),
    onWarningContainer = Color(0xFF3D2E00),
    terminal = Color(0xFF1B1F24)
)

internal val DarkStatusColors = StatusColors(
    ok = OkDark,
    warning = WarnDark,
    critical = CriticalDark,
    idle = IdleDark,
    criticalContainer = Color(0xFF8C1D18),
    onCriticalContainer = Color(0xFFFFEDEA),
    warningContainer = Color(0xFF5A4300),
    onWarningContainer = Color(0xFFFFE8A3),
    terminal = Color(0xFF0B0E12)
)

val LocalStatusColors = staticCompositionLocalOf { LightStatusColors }
