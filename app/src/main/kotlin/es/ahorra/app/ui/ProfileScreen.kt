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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import es.ahorra.core.AchievementCategory
import es.ahorra.core.AppState
import es.ahorra.core.ProgressCenter
import es.ahorra.core.RewardCatalog
import es.ahorra.core.RewardSlot
import es.ahorra.core.Rewards
import java.time.LocalDate
import java.util.UUID

/**
 * Pestaña "Perfil": Centro de progreso (4 dimensiones) y acceso a logros, nivel y retos, tienda, amigos y ajustes.
 * Los puntos virtuales se muestran siempre aparte de los importes registrados.
 */
@Composable
fun ProfileScreen(
    data: AppState,
    vm: AhorraViewModel,
    onPinMode: (PinMode) -> Unit,
    onWiped: () -> Unit,
) {
    var page by rememberSaveable { mutableStateOf("") }
    BackHandler(enabled = page.isNotEmpty()) { page = "" }
    if (page.isEmpty()) {
        ProfileHome(data, onOpen = { page = it })
        return
    }
    val title = when (page) {
        "achievements" -> R.string.profile_link_achievements
        "levels" -> R.string.profile_link_levels
        "rewards" -> R.string.profile_link_rewards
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
                "rewards" -> RewardsScreen(data, vm)
                "friends" -> FriendsScreen(data, vm)
                else -> SettingsScreen(data, vm, onPinMode, onWiped)
            }
        }
    }
}

@Composable
private fun ProfileHome(data: AppState, onOpen: (String) -> Unit) {
    val today = remember { LocalDate.now() }
    val pc = remember(data) { ProgressCenter.of(data, today) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    data.settings.displayName.ifBlank { stringResource(R.string.profile_title) },
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    "${pc.level.number} · " + stringResource(levelNameRes(pc.level.number)),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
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
                Text(stringResource(R.string.profile_forms, pc.collection.discoveredForms, pc.collection.totalForms))
                Text(stringResource(R.string.profile_families, pc.collection.completeFamilies, pc.collection.totalFamilies))
                Text(stringResource(R.string.profile_evolved, pc.collection.evolvedForms))
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.profile_virtual_points, pc.virtualPoints.toInt()), style = MaterialTheme.typography.titleMedium)
                Note(R.string.profile_virtual_note)
            }
        }
        listOf(
            "achievements" to R.string.profile_link_achievements,
            "levels" to R.string.profile_link_levels,
            "rewards" to R.string.profile_link_rewards,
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
        AchievementCategory.entries.forEach { cat ->
            item { Text(stringResource(cat.labelRes()), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp)) }
            items(AchievementCatalog.all.filter { it.category == cat }, key = { it.id }) { def ->
                val date = unlocked[def.id]
                val hidden = def.secret && date == null
                Card(Modifier.fillMaxWidth().alpha(if (date == null) 0.6f else 1f)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            if (hidden) stringResource(R.string.catalog_secret) else stringResource(achievementTitleRes(def.id)),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        if (!hidden) Text(stringResource(achievementDescRes(def.id)), style = MaterialTheme.typography.bodyMedium)
                        Text(
                            stringResource(def.rarity.labelRes()) + " · " +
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

/** Tienda cosmética. Cada canje lleva un id de transacción generado al abrir la confirmación: un doble toque no cobra dos veces. */
@Composable
private fun RewardsScreen(data: AppState, vm: AhorraViewModel) {
    val balance = Rewards.balance(data)
    var pending by remember { mutableStateOf<Pair<String, String>?>(null) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.rewards_balance, balance.toInt()), style = MaterialTheme.typography.titleLarge)
                Note(R.string.rewards_note)
            }
        }
        RewardSlot.entries.forEach { slot ->
            item { Text(stringResource(slot.labelRes()), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp)) }
            items(RewardCatalog.items.filter { it.slot == slot }, key = { it.id }) { item ->
                val owned = Rewards.owns(data, item.id)
                val equipped = item.id in data.rewards.equipped
                Card(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.padding(14.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(rewardNameRes(item.id)), style = MaterialTheme.typography.titleSmall)
                            Text(
                                if (owned) stringResource(if (equipped) R.string.rewards_equipped else R.string.rewards_owned)
                                else stringResource(R.string.rewards_cost, item.cost),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (owned) {
                            OutlinedButton(onClick = {
                                vm.submit({ if (equipped) Rewards.unequip(it, item.id) else Rewards.equip(it, item.id) })
                            }) { Text(stringResource(if (equipped) R.string.rewards_unequip else R.string.rewards_equip)) }
                        } else {
                            Button(
                                enabled = balance >= item.cost,
                                onClick = { pending = item.id to UUID.randomUUID().toString() },
                            ) { Text(stringResource(R.string.rewards_buy)) }
                        }
                    }
                }
            }
        }
        item { Text(stringResource(R.string.rewards_history), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp)) }
        if (data.rewards.purchases.isEmpty()) {
            item { Note(R.string.rewards_history_empty) }
        }
        items(data.rewards.purchases.reversed(), key = { it.transactionId }) { p ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(rewardNameRes(p.itemId)))
                Text("${stringResource(R.string.rewards_cost, p.cost)} · ${p.date.pretty()}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
    pending?.let { (itemId, txId) ->
        val cost = RewardCatalog.item(itemId)?.cost ?: 0
        ConfirmDialog(
            title = stringResource(R.string.rewards_confirm_title),
            text = stringResource(R.string.rewards_confirm_body, cost),
            confirmLabel = stringResource(R.string.rewards_buy),
            onDismiss = { pending = null },
            onConfirm = {
                pending = null
                vm.submit({ Rewards.redeem(it, itemId, txId, LocalDate.now()) })
            },
        )
    }
}
