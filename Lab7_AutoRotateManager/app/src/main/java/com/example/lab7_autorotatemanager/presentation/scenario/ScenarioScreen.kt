package com.example.lab7_autorotatemanager.presentation.scenario

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lab7_autorotatemanager.domain.model.ScenarioRule
import com.example.lab7_autorotatemanager.presentation.common.LocalSnackbarHostState
import com.example.lab7_autorotatemanager.presentation.common.components.LogLines
import com.example.lab7_autorotatemanager.presentation.common.components.SectionCard
import com.example.lab7_autorotatemanager.presentation.scenario.components.NewRuleCard
import com.example.lab7_autorotatemanager.presentation.scenario.components.RuleCard
import com.example.lab7_autorotatemanager.presentation.scenario.components.ScenarioHeaderCard
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface
import kotlinx.coroutines.launch

/** Scenarios tab: renders state, sends actions, shows events. */
@Composable
fun ScenarioScreen(vm: ScenarioViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = LocalSnackbarHostState.current
    LaunchedEffect(Unit) {
        vm.events.collect { e ->
            when (e) {
                is ScenarioEvent.ShowMessage -> launch { snackbar.showSnackbar(e.text) }
            }
        }
    }
    ScenarioContent(state, vm::onAction)
}

@Composable
fun ScenarioContent(s: ScenarioState, onAction: (ScenarioAction) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ScenarioHeaderCard(s, onAction)

        Text("Правила", style = MaterialTheme.typography.titleMedium)
        if (s.rules.isEmpty()) Text("Правил ще немає", style = MaterialTheme.typography.bodySmall)
        s.rules.forEach { item ->
            RuleCard(
                item = item,
                onToggle = { onAction(ScenarioAction.ToggleRule(item.rule.id, it)) },
                onDelete = { onAction(ScenarioAction.DeleteRule(item.rule.id)) }
            )
        }

        NewRuleCard(s.draft, s.draftError, ScenarioViewModel.MAX_HOLD_MS, onAction)

        SectionCard(title = "Журнал") {
            LogLines(s.log.asReversed())
        }
    }
}

@PreviewLightDark
@Composable
private fun ScenarioContentPreview() = PreviewSurface {
    ScenarioContent(
        ScenarioState(
            rules = ScenarioRule.DEFAULTS.mapIndexed { i, r -> RuleItem(r.copy(id = i + 1L), active = i == 0) },
            log = listOf("12:00:01  СПРАЦЮВАЛО: Якщо X > 10.0 м/с² → Вібрація")
        ),
        onAction = {}
    )
}
