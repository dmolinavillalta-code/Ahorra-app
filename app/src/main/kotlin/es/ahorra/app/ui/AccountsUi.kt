package es.ahorra.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import es.ahorra.app.R
import es.ahorra.app.ui.theme.LocalBrand
import es.ahorra.core.Account
import es.ahorra.core.AccountSummary
import es.ahorra.core.Accounts
import es.ahorra.core.AppState
import es.ahorra.core.Ledger
import es.ahorra.core.LedgerResult
import es.ahorra.core.MoneyMath
import java.util.UUID

private val presets = listOf(
    Triple(R.string.acc_preset_emergency, "shield", 0),
    Triple(R.string.acc_preset_home, "home", 1),
    Triple(R.string.acc_preset_travel, "plane", 2),
    Triple(R.string.acc_preset_vehicle, "car", 3),
    Triple(R.string.acc_preset_education, "school", 4),
)

@Composable
private fun accountName(s: AccountSummary): String = s.account?.name ?: stringResource(R.string.acc_general)

/** Una fila-tarjeta de espacio: icono, nombre, importe registrado y progreso. Se usa en Inicio y en la pantalla completa. */
@Composable
fun AccountRow(s: AccountSummary, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    GlassCard(modifier.fillMaxWidth(), onClick = onClick) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GlyphBadge(goalGlyph(s.account?.icon ?: "target"), size = 40.dp)
                Column(Modifier.weight(1f)) {
                    Text(accountName(s), style = MaterialTheme.typography.titleMedium, maxLines = 1)
                    Text(
                        stringResource(R.string.acc_goal_count, s.goalIds.size),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(money(s.savedMinor, s.currencyCode), style = MaterialTheme.typography.titleMedium)
            }
            val bp = s.progressBasisPoints
            if (bp != null) {
                ProgressBar(
                    fraction = bp / 10_000f,
                    description = stringResource(R.string.home_progress, bp / 100),
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    barBrush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                        listOf(MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), MaterialTheme.colorScheme.primary),
                    ),
                    thickness = 5.dp,
                )
                Text(
                    stringResource(R.string.acc_of_target, bp / 100, money(s.targetMinor ?: 0, s.currencyCode)),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Sección de Inicio: los espacios más relevantes y acceso al resto. */
@Composable
fun AccountsHomeSection(data: AppState, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val all = remember(data) { Accounts.summaries(data) }
    if (all.isEmpty()) return
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.acc_title), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            TextButton(onClick = onOpen) { Text(stringResource(R.string.acc_see_all)) }
        }
        all.sortedByDescending { it.savedMinor }.take(3).forEach { AccountRow(it, onClick = onOpen) }
        Text(stringResource(R.string.acc_virtual_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun AccountsScreen(data: AppState, vm: AhorraViewModel, onBack: () -> Unit) {
    var openId by rememberSaveable { mutableStateOf<String?>(null) } // "" = Ahorro general (por moneda: "g:EUR")
    var creating by rememberSaveable { mutableStateOf(false) }
    val summaries = remember(data) { Accounts.summaries(data) }
    val view = LocalView.current
    BackHandler(enabled = openId != null) { openId = null }
    val current = openId?.let { id -> summaries.firstOrNull { key(it) == id } }

    ScreenScaffold(title = stringResource(R.string.acc_title), onBack = { if (openId != null) openId = null else onBack() }) { padding ->
        if (current != null) {
            AccountDetail(data, vm, current, Modifier.padding(padding), onDeleted = { openId = null })
        } else {
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item { Text(stringResource(R.string.acc_intro), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                if (summaries.isEmpty()) item { Text(stringResource(R.string.acc_empty), style = MaterialTheme.typography.bodyLarge) }
                items(summaries, key = { key(it) }) { AccountRow(it, onClick = { openId = key(it); Feedback.tick(view) }) }
                item {
                    PremiumButton(text = stringResource(R.string.acc_new), onClick = { creating = true }, glyph = Glyph.Plus, modifier = Modifier.fillMaxWidth())
                }
                item { Text(stringResource(R.string.acc_virtual_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
        }
    }
    if (creating) {
        AccountDialog(
            initial = null,
            currencies = (data.goals.map { it.currencyCode } + "EUR").distinct(),
            onDismiss = { creating = false },
            onSave = { name, icon, currency, target ->
                val id = UUID.randomUUID().toString()
                vm.submit({ Accounts.create(it, Account(id, name, currency, icon, target)) }) { r ->
                    if (r is LedgerResult.Ok) { creating = false; openId = id; Feedback.play(Sfx.SAVE) } else Feedback.error(view)
                }
            },
        )
    }
}

private fun key(s: AccountSummary) = s.account?.id ?: ("g:" + s.currencyCode)

@Composable
private fun AccountDetail(data: AppState, vm: AhorraViewModel, s: AccountSummary, modifier: Modifier, onDeleted: () -> Unit) {
    var editing by rememberSaveable { mutableStateOf(false) }
    var deleting by rememberSaveable { mutableStateOf(false) }
    val view = LocalView.current
    val movements = remember(data, s.goalIds) { Accounts.movements(data, s.goalIds, 30) }
    val free = remember(data, s) { data.goals.filter { it.accountId != s.account?.id && it.currencyCode == s.currencyCode } }
    val mine = remember(data, s) { data.goals.filter { it.id in s.goalIds } }
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 96.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { AccountRow(s) }
        if (s.account != null) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuietButton(stringResource(R.string.acc_edit), onClick = { editing = true })
                    QuietButton(stringResource(R.string.acc_delete), onClick = { deleting = true })
                }
            }
        }
        item { SectionTitle(stringResource(R.string.acc_goals_in)) }
        if (mine.isEmpty()) item { Text(stringResource(R.string.acc_no_goals), color = MaterialTheme.colorScheme.onSurfaceVariant) }
        items(mine, key = { it.id }) { g ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(g.name, style = MaterialTheme.typography.bodyLarge, maxLines = 1)
                    Text(money(Ledger.savedMinor(data, g.id), g.currencyCode), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (s.account != null) TextButton(onClick = { vm.submit({ Accounts.assignGoal(it, g.id, null) }) }) { Text(stringResource(R.string.acc_remove_goal)) }
            }
        }
        if (s.account != null && free.isNotEmpty()) {
            item { SectionTitle(stringResource(R.string.acc_add_goal)) }
            item {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    free.forEach { g ->
                        FilterChip(selected = false, onClick = { vm.submit({ Accounts.assignGoal(it, g.id, s.account!!.id) }) { r -> if (r is LedgerResult.Ok) Feedback.tick(view) } }, label = { Text(g.name) })
                    }
                }
            }
            item { Text(stringResource(R.string.acc_move_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        item { SectionTitle(stringResource(R.string.acc_history)) }
        if (movements.isEmpty()) item { Text(stringResource(R.string.acc_no_movements), color = MaterialTheme.colorScheme.onSurfaceVariant) }
        items(movements, key = { it.contribution.id }) { m -> MovementRow(m.goalName, m.contribution.date.pretty(), money(m.contribution.amountMinor, s.currencyCode), m.contribution.kind == es.ahorra.core.ContributionKind.EXTRA) }
    }
    if (editing && s.account != null) {
        AccountDialog(
            initial = s.account, currencies = listOf(s.account.currencyCode), onDismiss = { editing = false },
            onSave = { name, icon, _, target ->
                vm.submit({ Accounts.update(it, s.account.id, name, icon, target) }) { r -> if (r is LedgerResult.Ok) editing = false else Feedback.error(view) }
            },
        )
    }
    if (deleting && s.account != null) {
        ConfirmDialog(
            title = stringResource(R.string.acc_delete_title, s.account.name),
            text = stringResource(R.string.acc_delete_body),
            confirmLabel = stringResource(R.string.acc_delete),
            onConfirm = { deleting = false; vm.submit({ Accounts.delete(it, s.account.id) }) { onDeleted() } },
            onDismiss = { deleting = false },
        )
    }
}

@Composable
fun MovementRow(title: String, date: String, amount: String, extra: Boolean) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, maxLines = 1)
            Text(
                date + " · " + stringResource(if (extra) R.string.activity_extra else R.string.activity_regular),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text("+" + amount, style = MaterialTheme.typography.titleSmall, color = LocalBrand.current.accentText)
    }
}

@Composable
private fun AccountDialog(
    initial: Account?, currencies: List<String>, onDismiss: () -> Unit,
    onSave: (name: String, icon: String, currency: String, target: Long?) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(initial?.name.orEmpty()) }
    var icon by rememberSaveable { mutableStateOf(initial?.icon ?: "target") }
    var currency by rememberSaveable { mutableStateOf(initial?.currencyCode ?: currencies.first()) }
    var targetText by rememberSaveable { mutableStateOf(initial?.targetMinor?.let { MoneyMath.toPlain(it, initial.currencyCode) }.orEmpty()) }
    val target = if (targetText.isBlank()) null else MoneyMath.parseToMinor(targetText, currency)
    val targetBad = targetText.isNotBlank() && (target == null || target <= 0)
    val valid = name.trim().isNotEmpty() && name.trim().length <= es.ahorra.core.Limits.MAX_NAME && !targetBad
    val presetNames = presets.map { stringResource(it.first) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (initial == null) R.string.acc_new else R.string.acc_edit)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (initial == null) {
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        presets.forEachIndexed { i, p -> FilterChip(selected = false, onClick = { name = presetNames[i]; icon = p.second }, label = { Text(presetNames[i]) }) }
                    }
                }
                OutlinedTextField(name, { name = it.take(es.ahorra.core.Limits.MAX_NAME) }, label = { Text(stringResource(R.string.acc_name)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (initial == null && currencies.size > 1) {
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        currencies.forEach { c -> FilterChip(selected = c == currency, onClick = { currency = c }, label = { Text(c) }) }
                    }
                }
                OutlinedTextField(
                    targetText, { targetText = it.take(14) }, label = { Text(stringResource(R.string.acc_target_optional, currency)) },
                    singleLine = true, isError = targetBad, modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                IconPicker(icon, { icon = it })
            }
        },
        confirmButton = { TextButton(enabled = valid, onClick = { onSave(name, icon, currency, target) }) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
