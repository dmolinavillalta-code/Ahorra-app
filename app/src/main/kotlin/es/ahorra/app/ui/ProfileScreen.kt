package es.ahorra.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import es.ahorra.app.R
import es.ahorra.app.ui.theme.TabularNumbers
import es.ahorra.core.AchievementCatalog
import es.ahorra.core.AppState
import es.ahorra.core.ProgressCenter
import es.ahorra.core.Trophies
import es.ahorra.core.TrophyCategory
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import java.time.LocalDate

/**
 * Pestaña "Perfil": Centro de progreso (4 dimensiones) y acceso a trofeos, nivel y retos, amigos y ajustes.
 */
@Composable
fun ProfileScreen(
    data: AppState,
    vm: AhorraViewModel,
    onPinMode: (PinMode) -> Unit,
    onWiped: () -> Unit,
    onOpenAccounts: () -> Unit = {},
    onOpenImpact: () -> Unit = {},
) {
    var page by rememberSaveable { mutableStateOf("") }
    BackHandler(enabled = page.isNotEmpty()) { page = "" }
    if (page.isEmpty()) {
        ProfileHome(data, onOpen = { page = it }, onOpenAccounts = onOpenAccounts, onOpenImpact = onOpenImpact)
        return
    }
    val title = when (page) {
        "achievements" -> R.string.profile_link_achievements
        "levels" -> R.string.profile_link_levels
        "friends" -> R.string.profile_link_friends
        else -> R.string.profile_link_settings
    }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            BackButton(onBack = { page = "" })
            Text(stringResource(title), style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(start = 12.dp))
        }
        Box(Modifier.fillMaxSize()) {
            when (page) {
                "achievements" -> AchievementCatalogScreen(data)
                "levels" -> AchievementsScreen(data, vm)
                "friends" -> FriendsScreen(data, vm)
                else -> SettingsScreen(data, vm, onPinMode, onWiped)
            }
        }
    }
}

@Composable
private fun ProfileHome(data: AppState, onOpen: (String) -> Unit, onOpenAccounts: () -> Unit, onOpenImpact: () -> Unit) {
    val today = remember { LocalDate.now() }
    val pc = remember(data) { ProgressCenter.of(data, today) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        data.settings.displayName.ifBlank { stringResource(R.string.profile_title) },
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Text(
                        "${pc.level.number} · " + stringResource(levelNameRes(pc.level.number)),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                GomvSymbol(size = 40.dp, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f))
            }
        }
        item { Text(stringResource(R.string.profile_progress_center), style = MaterialTheme.typography.titleLarge) }
        item {
            DimensionCard(R.string.profile_financial) {
                pc.financial.byCurrency.forEach {
                    Text("${money(it.savedMinor, it.currencyCode)} / ${money(it.targetMinor, it.currencyCode)}", style = TabularNumbers)
                }
                Text(stringResource(R.string.profile_completed_goals, pc.financial.completedGoals))
                Text(stringResource(R.string.profile_milestones, pc.financial.milestonesReached))
                Note(R.string.profile_registered_note)
            }
        }
        item {
            DimensionCard(R.string.profile_consistency) {
                Text(stringResource(R.string.profile_active_days, pc.consistency.activeDays))
                Text(stringResource(R.string.profile_weeks, pc.consistency.weeksTracked))
                Text(stringResource(R.string.profile_months, pc.consistency.monthsTracked))
                Text(stringResource(R.string.profile_streak, pc.consistency.currentStreak, pc.consistency.bestStreak))
                Text(stringResource(R.string.profile_challenges, pc.consistency.challengesCompleted))
            }
        }
        item {
            DimensionCard(R.string.profile_personal) {
                Text(stringResource(R.string.profile_completed_goals, pc.personal.goalsFinished))
                Text(stringResource(R.string.profile_categories, pc.personal.categoriesExplored))
                Text(stringResource(R.string.profile_achievements, pc.personal.achievementsUnlocked, pc.personal.achievementsTotal))
            }
        }
        item {
            DimensionCard(R.string.profile_collection) {
                Text(stringResource(R.string.profile_trophies, pc.trophies.unlocked, pc.trophies.total))
                Text(stringResource(R.string.profile_flagships, pc.trophies.flagshipsUnlocked, pc.trophies.flagshipsTotal))
            }
        }
        item {
            Card(Modifier.fillMaxWidth().clickable { onOpenAccounts() }) {
                Text(stringResource(R.string.acc_title), modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium)
            }
        }
        item { OfficialInstagramCard() }
        item {
            Card(Modifier.fillMaxWidth().clickable { onOpenImpact() }) {
                Text(stringResource(R.string.impact_title), modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium)
            }
        }
        listOf(
            "achievements" to R.string.profile_link_achievements,
            "levels" to R.string.profile_link_levels,
            "friends" to R.string.profile_link_friends,
            "settings" to R.string.profile_link_settings,
        ).forEach { (key, label) ->
            item {
                Card(Modifier.fillMaxWidth().clickable { onOpen(key) }) {
                    Text(stringResource(label), modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun DimensionCard(title: Int, content: @Composable () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Composable
private fun Note(res: Int) {
    Text(stringResource(res), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/** Catálogo completo de logros por categoría. Los secretos no revelan nada hasta desbloquearse. */
@Composable
private fun AchievementCatalogScreen(data: AppState) {
    val unlocked = remember(data) { data.rewards.achievements.associate { it.id to it.date } }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text(
                stringResource(R.string.catalog_count, unlocked.size, AchievementCatalog.all.size),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        TrophyCategory.entries.forEach { cat ->
            val defs = Trophies.inCategory(cat)
            item {
                Text(
                    stringResource(cat.labelRes()) + "  ·  " + defs.count { unlocked.containsKey(it.id) } + "/" + defs.size,
                    style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp),
                )
            }
            items(defs, key = { it.id }) { def ->
                val date = unlocked[def.id]
                val hidden = def.secret && date == null
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        TrophyImage(def.id, unlocked = date != null, secret = hidden, modifier = Modifier.size(64.dp))
                        Column(Modifier.padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                if (hidden) stringResource(R.string.catalog_secret) else stringResource(achievementTitleRes(def.id)),
                                style = MaterialTheme.typography.titleSmall,
                            )
                            if (!hidden) Text(stringResource(achievementDescRes(def.id)), style = MaterialTheme.typography.bodyMedium)
                            Text(
                                stringResource(Trophies.metal(def).labelRes()) + " · " +
                                    if (date != null) stringResource(R.string.catalog_unlocked_on, date.pretty()) else stringResource(R.string.catalog_locked),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}
