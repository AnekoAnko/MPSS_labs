package com.example.lab7_autorotatemanager.presentation.common

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * App-wide snackbar host, provided by MainActivity. Screens show one-off messages
 * (events from ViewModels) through it. The default instance keeps previews working.
 */
val LocalSnackbarHostState = staticCompositionLocalOf { SnackbarHostState() }
