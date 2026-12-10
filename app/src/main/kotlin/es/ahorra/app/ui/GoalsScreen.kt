package es.ahorra.app.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import es.ahorra.app.R
import es.ahorra.core.AppState
import es.ahorra.core.Goal
import es.ahorra.core.GoalCategory
import es.ahorra.core.GoalPriority
import es.ahorra.core.GoalStatus
import es.ahorra.core.Ledger
import es.ahorra.core.Limits
import es.ahorra.core.Milestones
import es.ahorra.core.Pets
import java.time.LocalDate

private enum class GoalFilter { ACTIVE, COMPLETED, PAUSED, ARCHIVED }
private enum class GoalSort { PRIORITY, PROGRESS, NAME }

/** Pestaña "Objetivos": filtros por estado y categoría, ordenación y detalles/archivado sin tocar el historial. */
@Composable
fun GoalsScreen(
    data: AppState,
    vm: AhorraViewModel,
    onOpenGoal: (String) -> Unit,
    onNewGoal: () -> Unit,
) {
    val today = remember { LocalDate.now() }
    var filterIndex by rememberSaveable { mutableIntStateOf(0) }
    var categoryIndex by rememberSaveable { mutableIntStateOf(-1) }
    var sortIndex by rememberSaveable { mutableIntStateOf(0) }
    var editing by remember { mutableStateOf<Goal?>(null) }

    val filter = GoalFilter.entries[filterIndex]
    val sort = GoalSort.entries[sortIndex]
    val category = GoalCategory.entries.getOrNull(categoryIndex)

    val visible = data.goals
        .filter { g ->
            when (filter) {
                GoalFilter.ACTIVE -> !g.archived && g.status == GoalStatus.ACTIVE
                GoalFilter.COMPLETED -> !g.archived && g.status == GoalStatus.COMPLETED
                GoalFilter.PAUSED -> !g.archived && g.status == GoalStatus.PAUSED
                GoalFilter.ARCHIVED -> g.archived
            }
        }
        .filter { category == null || it.category == category }
        .let { list ->
            when (sort) {
                GoalSort.PRIORITY -> list.sortedByDescending { it.priority.ordinal }
                GoalSort.PROGRESS -> list.sortedByDescending { Milestones.progressBps(data, it) }
                GoalSort.NAME -> list.sortedBy { it.name.lowercase() }
            }
        }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            PremiumButton(
                text = stringResource(R.string.home_new_goal),
                onClick = onNewGoal,
                glyph = Glyph.Plus,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .width(220.dp),
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { Text(stringResource(R.string.goals_title), style = MaterialTheme.typography.headlineMedium) }
            item {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GoalFilter.entries.forEachIndexed { i, f ->
                        FilterChip(
                            selected = i == filterIndex,
                            onClick = { filterIndex = i },
                            label = { Text(stringResource(filterLabel(f))) },
                        )
                    }
                }
            }
            item {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = categoryIndex == -1,
                        onClick = { categoryIndex = -1 },
                        label = { Text(stringResource(R.string.goals_filter_all_categories)) },
                    )
                    GoalCategory.entries.forEachIndexed { i, c ->
                        FilterChip(
                            selected = i == categoryIndex,
                            onClick = { categoryIndex = i },
                            label = { Text(stringResource(c.labelRes())) },
                        )
                    }
                }
            }
            item {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GoalSort.entries.forEachIndexed { i, s ->
                        FilterChip(
                            selected = i == sortIndex,
                            onClick = { sortIndex = i },
                            label = { Text(stringResource(sortLabel(s))) },
                        )
                    }
                }
            }
            if (visible.isEmpty()) {
                item { Text(stringResource(R.string.goals_empty), color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            items(visible, key = { it.id }) { goal ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    GoalCard(
                        goal,
                        Ledger.savedMinor(data, goal.id),
                        Pets.companionOf(data, goal),
                        Pets.stageOf(data, goal),
                        today,
                    ) { onOpenGoal(goal.id) }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { editing = goal }) { Text(stringResource(R.string.goal_edit_details)) }
                        TextButton(onClick = { vm.submit({ Ledger.setArchived(it, goal.id, !goal.archived) }) }) {
                            Text(stringResource(if (goal.archived) R.string.goal_unarchive else R.string.goal_archive))
                        }
                    }
                }
            }
        }
    }

    editing?.let { goal ->
        GoalDetailsDialog(
            goal = goal,
            onDismiss = { editing = null },
            onSave = { cat, prio, desc, notes ->
                vm.submit({ Ledger.updateDetails(it, goal.id, cat, prio, desc, notes, goal.milestonesBps) })
                editing = null
            },
        )
    }
}

private fun filterLabel(f: GoalFilter): Int = when (f) {
    GoalFilter.ACTIVE -> R.string.goals_filter_active
    GoalFilter.COMPLETED -> R.string.goals_filter_completed
    GoalFilter.PAUSED -> R.string.goals_filter_paused
    GoalFilter.ARCHIVED -> R.string.goals_filter_archived
}

private fun sortLabel(s: GoalSort): Int = when (s) {
    GoalSort.PRIORITY -> R.string.goals_sort_priority
    GoalSort.PROGRESS -> R.string.goals_sort_progress
    GoalSort.NAME -> R.string.goals_sort_name
}

/** Edita categoría, prioridad, descripción y notas. No cambia importes, fechas, plan ni aportaciones. */
@Composable
private fun GoalDetailsDialog(
    goal: Goal,
    onDismiss: () -> Unit,
    onSave: (GoalCategory, GoalPriority, String, String) -> Unit,
) {
    var category by remember { mutableStateOf(goal.category) }
    var priority by remember { mutableStateOf(goal.priority) }
    var description by remember { mutableStateOf(goal.description) }
    var notes by remember { mutableStateOf(goal.notes) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.goal_details_title)) },
        text = {
            Column(Modifier.horizontalScrollSafe(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.goal_details_category), style = MaterialTheme.typography.labelLarge)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GoalCategory.entries.forEach { c ->
                        FilterChip(selected = c == category, onClick = { category = c }, label = { Text(stringResource(c.labelRes())) })
                    }
                }
                Text(stringResource(R.string.goal_details_priority), style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GoalPriority.entries.forEach { p ->
                        FilterChip(selected = p == priority, onClick = { priority = p }, label = { Text(stringResource(p.labelRes())) })
                    }
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { if (it.length <= Limits.MAX_DESCRIPTION) description = it },
                    label = { Text(stringResource(R.string.goal_details_description)) },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { if (it.length <= Limits.MAX_GOAL_NOTES) notes = it },
                    label = { Text(stringResource(R.string.goal_details_notes)) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(category, priority, description, notes) }) { Text(stringResource(R.string.goal_details_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

private fun Modifier.horizontalScrollSafe(): Modifier = this.fillMaxWidth()
