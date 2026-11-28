package es.ahorra.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import es.ahorra.app.R
import es.ahorra.app.ui.theme.LocalBrand
import es.ahorra.app.ui.theme.OnBrand
import es.ahorra.core.AppState
import es.ahorra.core.Goal
import es.ahorra.core.Ledger
import es.ahorra.core.Limits
import es.ahorra.core.Pets
import es.ahorra.core.Rarity
import es.ahorra.core.Species

/** Pestaña "Mascotas": tus compañeros, la siguiente especie por desbloquear y el álbum de 45 especies. */
@Composable
fun PetsScreen(data: AppState, vm: AhorraViewModel) {
    val brand = LocalBrand.current
    val found = remember(data) { data.collection.toSet() }
    val total = remember(data) { Pets.totalSavedMajor(data) }
    val next = remember(data) { Pets.nextUnlock(data) }
    val nextFraction = remember(data) { Pets.nextUnlockFraction(data) }
    var renaming by remember { mutableStateOf<Goal?>(null) }
    var inspecting by remember { mutableStateOf<Species?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .clip(RoundedCornerShape(30.dp))
                    .background(brand.gradient)
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(stringResource(R.string.pets_title), color = OnBrand, style = MaterialTheme.typography.headlineMedium)
                Text(
                    stringResource(R.string.pets_collection_count, found.size, Pets.all.size),
                    color = OnBrand.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.titleMedium,
                )
                ProgressBar(
                    fraction = found.size.toFloat() / Pets.all.size,
                    description = stringResource(R.string.pets_collection_count, found.size, Pets.all.size),
                    trackColor = OnBrand.copy(alpha = 0.15f),
                    barBrush = Brush.horizontalGradient(listOf(OnBrand.copy(alpha = 0.6f), OnBrand)),
                )
                Text(stringResource(R.string.pets_intro), color = OnBrand.copy(alpha = 0.85f), style = MaterialTheme.typography.bodyMedium)
                GlassPill(stringResource(R.string.pets_total_saved, majorMoney(total)), glyph = Glyph.Coin)
            }
        }

        if (next != null) {
            item(key = "next") {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    PetAvatar(next, 72.dp, animate = false, discovered = false)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(stringResource(R.string.pets_next_species), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(stringResource(R.string.pets_next_at, majorMoney(next.unlockMajor)), style = MaterialTheme.typography.titleMedium)
                        ProgressBar(
                            fraction = nextFraction,
                            description = stringResource(R.string.pets_next_at, majorMoney(next.unlockMajor)),
                            trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                            barBrush = Brush.horizontalGradient(listOf(next.rarity.color(), next.rarity.color())),
                            thickness = 7.dp,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            RarityChip(next.rarity)
                            ElementChip(next.element)
                        }
                    }
                }
            }
        }

        if (data.goals.isNotEmpty()) {
            item { SectionTitle(stringResource(R.string.pets_companions)) }
            data.goals.forEach { goal ->
                item(key = "c-" + goal.id) { CompanionRow(data, goal) { renaming = goal } }
            }
        }

        Rarity.entries.forEach { rarity ->
            item(key = "h-" + rarity.name) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RarityChip(rarity)
                        Text(
                            Pets.ofRarity(rarity).count { it.id in found }.toString() + "/" + Pets.ofRarity(rarity).size,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                    Text(
                        stringResource(rarity.howRes()),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Pets.ofRarity(rarity).chunked(3).forEach { row ->
                item(key = "r-" + row.first().id) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { sp -> SpeciesCard(sp, sp.id in found, Modifier.weight(1f)) { inspecting = sp } }
                        repeat(3 - row.size) { Column(Modifier.weight(1f)) {} }
                    }
                }
            }
        }
    }

    inspecting?.let { sp -> SpeciesDialog(sp, discovered = sp.id in found) { inspecting = null } }

    renaming?.let { goal ->
        var name by remember(goal.id) { mutableStateOf(goal.petName) }
        AlertDialog(
            onDismissRequest = { renaming = null },
            title = { Text(stringResource(R.string.pet_rename_title)) },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(Limits.MAX_PET_NAME) },
                    label = { Text(stringResource(R.string.field_pet_name)) },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.submit({ Ledger.renamePet(it, goal.id, name) })
                    renaming = null
                }) { Text(stringResource(R.string.action_save)) }
            },
            dismissButton = { TextButton(onClick = { renaming = null }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}

@Composable
private fun CompanionRow(data: AppState, goal: Goal, onRename: () -> Unit) {
    val species = Pets.companionOf(data, goal)
    val stage = Pets.stageOf(data, goal)
    Card(
        onClick = onRename,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            PetAvatar(species, 84.dp, stage = stage)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(goal.petName.ifBlank { species.stageName(stage) }, style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AppIcon(goalGlyph(goal.icon), size = 14.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        goal.name,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RarityChip(species.rarity)
                    ElementChip(species.element)
                }
                Text(
                    stringResource(R.string.pets_stage_line, species.stageName(stage), stringResource(stageLabelRes(stage))),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (stage < Pets.STAGES - 1) {
                    Text(
                        stringResource(R.string.pets_next_stage, species.stageName(stage + 1)),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun SpeciesCard(species: Species, discovered: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (discovered) MaterialTheme.colorScheme.surfaceContainerLowest else MaterialTheme.colorScheme.surfaceContainer,
        ),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            PetAvatar(species, 72.dp, animate = false, discovered = discovered)
            Text(
                if (discovered) species.lineName() else stringResource(R.string.pets_unknown),
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
            if (!discovered) {
                Text(
                    majorMoney(species.unlockMajor),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

/** Ficha de una especie: su línea evolutiva completa, su elemento, su rareza y cuánto ahorro la desbloquea. */
@Composable
private fun SpeciesDialog(species: Species, discovered: Boolean, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (discovered) species.lineName() else stringResource(R.string.pets_unknown))
        },
        text = {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RarityChip(species.rarity)
                    ElementChip(species.element)
                }
                Text(
                    stringResource(
                        if (discovered) R.string.pets_unlocked_at else R.string.pets_unlock_at,
                        majorMoney(species.unlockMajor),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    for (stage in 0 until Pets.STAGES) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            CreatureImage(species, stage, 72.dp, silhouette = !discovered)
                            Text(
                                if (discovered) species.stageName(stage) else stringResource(R.string.pets_unknown),
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                            )
                            Text(
                                stringResource(stageLabelRes(stage)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                Text(
                    stringResource(R.string.pets_line_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_ok)) } },
    )
}
