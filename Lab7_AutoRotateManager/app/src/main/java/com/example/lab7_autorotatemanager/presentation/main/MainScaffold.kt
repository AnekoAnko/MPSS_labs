package com.example.lab7_autorotatemanager.presentation.main

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.lab7_autorotatemanager.presentation.common.LocalSnackbarHostState
import com.example.lab7_autorotatemanager.presentation.theme.AppTheme
import com.example.lab7_autorotatemanager.presentation.theme.AutoRotateTheme

/**
 * App shell: top bar (turns red in the critical state), scrollable tabs, shared snackbar host.
 * [content] draws the selected tab.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(
    critical: Boolean,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    content: @Composable (AppTab) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var tab by rememberSaveable { mutableStateOf(AppTab.DASHBOARD) }   // selected tab is UI state
    val status = AppTheme.status

    CompositionLocalProvider(LocalSnackbarHostState provides snackbarHostState) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = { Text(if (critical) "Auto-Rotate · ТРИВОГА" else "Auto-Rotate Manager") },
                    actions = {
                        // Quick light/dark switch; the full choice is on the Settings tab
                        TextButton(
                            onClick = onToggleTheme,
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = if (critical) status.onCriticalContainer else MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Text(if (darkTheme) "☀" else "☾", style = MaterialTheme.typography.titleLarge)
                        }
                    },
                    colors = if (critical) {
                        TopAppBarDefaults.topAppBarColors(
                            containerColor = status.criticalContainer,
                            titleContentColor = status.onCriticalContainer
                        )
                    } else {
                        TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            titleContentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) }   // one-off messages from all screens
        ) { padding ->
            Column(Modifier.padding(padding).consumeWindowInsets(padding)) {
                PrimaryScrollableTabRow(selectedTabIndex = tab.ordinal, edgePadding = 8.dp) {
                    AppTab.entries.forEach { t ->
                        Tab(selected = tab == t, onClick = { tab = t }, text = { Text(t.title) })
                    }
                }
                content(tab)
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun MainScaffoldPreview() = AutoRotateTheme {
    MainScaffold(critical = false, darkTheme = isSystemInDarkTheme(), onToggleTheme = {}) { tab ->
        Text("Вкладка: ${tab.title}", modifier = Modifier.padding(16.dp))
    }
}
