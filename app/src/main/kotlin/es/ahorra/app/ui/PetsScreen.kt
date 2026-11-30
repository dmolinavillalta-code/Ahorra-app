package es.ahorra.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.runtime.saveable.rememberSaveable
import es.ahorra.core.Element
import es.ahorra.core.Form
import es.ahorra.core.PlanCalculator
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
    val familiesDone = remember(data) { Pets.all.count { sp -> sp.forms.all { it.id in found } } }
    val total = remember(data) { Pets.totalSavedMajor(data) }
    val next = remember(data) { Pets.nextUnlock(data) }
    val nextFraction = remember(data) { Pets.nextUnlockFraction(data) }
    var renaming by remember { mutableStateOf<Goal?>(null) }
    var inspecting by remember { mutableStateOf<Pair<Species, Int>?>(null) }
    var affinity by rememberSaveable { mutableStateOf<String?>(null) }
    var rarityFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var stageFilter by rememberSaveable { mutableStateOf(-1) }
    var familyFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var sort by rememberSaveable { mutableStateOf(0) }
    var onlyFound by rememberSaveable { mutableStateOf(false) }
    val visible = remember(found, affinity, rarityFilter, stageFilter, familyFilter, sort, onlyFound) {
        val list = Pets.all.flatMap { sp -> sp.forms.mapIndexed { stage, form -> Triple(sp, stage, form) } }.filter { (sp, stage, form) ->
            (affinity == null || sp.element.name == affinity) &&
                (rarityFilter == null || form.rarity.name == rarityFilter) &&
                (stageFilter < 0 || stage == stageFilter) &&
                (familyFilter == null || sp.id == familyFilter) &&
                (!onlyFound || form.id in found)
        }
        when (sort) {
            1 -> list.sortedBy { it.third.name }
            2 -> list.sortedByDescending { it.third.rarity.ordinal }
            else -> list
        }
    }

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
                    .clip(RoundedCornerShape(24.dp))
                    .background(brand.gradient)
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(stringResource(R.string.pets_title), color = OnBrand, style = MaterialTheme.typography.headlineMedium)
                Text(
                    stringResource(R.string.pets_collection_count, found.size, Pets.allForms.size),
                    color = OnBrand.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.titleMedium,
                )
                ProgressBar(
                    fraction = found.size.toFloat() / Pets.allForms.size,
                    description = stringResource(R.string.pets_collection_count, found.size, Pets.allForms.size),
                    trackColor = OnBrand.copy(alpha = 0.15f),
                    barBrush = Brush.horizontalGradient(listOf(OnBrand.copy(alpha = 0.6f), OnBrand)),
                )
                Text(stringResource(R.string.pets_intro), color = OnBrand.copy(alpha = 0.85f), style = MaterialTheme.typography.bodyMedium)
                Text(
                    stringResource(R.string.pets_families_done, familiesDone, Pets.all.size),
                    color = OnBrand.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.bodyMedium,
                )
                GlassPill(stringResource(R.string.pets_total_saved, majorMoney(total)), glyph = Glyph.Coin)
            }
        }

        if (next != null) {
            item(key = "next") {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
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

        item(key = "filters") {
            CollectionFilters(
                affinity = affinity, onAffinity = { affinity = it },
                rarity = rarityFilter, onRarity = { rarityFilter = it },
                stage = stageFilter, onStage = { stageFilter = it },
                family = familyFilter, onFamily = { familyFilter = it },
                sort = sort, onSort = { sort = it },
                onlyFound = onlyFound, onOnlyFound = { onlyFound = it },
            )
        }
        if (visible.isEmpty()) {
            item(key = "empty") {
                Text(
                    stringResource(R.string.pets_empty_filter),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp),
                )
            }
        }
        visible.chunked(3).forEach { row ->
            item(key = "r-" + row.first().third.id) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { (sp, stage, form) ->
                        FormCard(sp, stage, form, form.id in found, Modifier.weight(1f)) { inspecting = sp to stage }
                    }
                    repeat(3 - row.size) { Column(Modifier.weight(1f)) {} }
                }
            }
        }
        item(key = "art-note") {
            Text(
                stringResource(R.string.pets_art_note),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }

    inspecting?.let { (sp, stage) -> SpeciesDialog(sp, stage, found) { inspecting = null } }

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
                    val needed = if (stage == 0) Pets.STAGE_2_BPS else Pets.STAGE_3_BPS
                    val bps = PlanCalculator.progressBasisPoints(Ledger.savedMinor(data, goal.id), goal.targetMinor)
                    val label = stringResource(R.string.pets_next_evolution, needed / 100)
                    Text(
                        label + " · " + species.stageName(stage + 1),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    ProgressBar(
                        fraction = (bps.toFloat() / needed).coerceIn(0f, 1f),
                        description = label,
                        trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                        barBrush = Brush.horizontalGradient(listOf(species.rarity.color(), species.rarity.color())),
                        thickness = 5.dp,
                    )
                } else {
                    Text(
                        stringResource(R.string.pets_evolution_final),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun FormCard(species: Species, stage: Int, form: Form, discovered: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        border = androidx.compose.foundation.BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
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
            PetAvatar(species, 72.dp, animate = false, discovered = discovered, stage = stage)
            Text(
                form.displayName(discovered, stringResource(R.string.pets_unknown)),
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
            Text(
                stringResource(stageLabelRes(stage)),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun CollectionFilters(
    affinity: String?, onAffinity: (String?) -> Unit,
    rarity: String?, onRarity: (String?) -> Unit,
    stage: Int, onStage: (Int) -> Unit,
    family: String?, onFamily: (String?) -> Unit,
    sort: Int, onSort: (Int) -> Unit,
    onlyFound: Boolean, onOnlyFound: (Boolean) -> Unit,
) {
    val all = stringResource(R.string.pets_filter_all)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterRow(stringResource(R.string.pets_filter_affinity)) {
            FilterChip(selected = affinity == null, onClick = { onAffinity(null) }, label = { Text(all) })
            Pets.all.map { it.element }.distinct().forEach { e ->
                FilterChip(selected = affinity == e.name, onClick = { onAffinity(e.name) }, label = { Text(stringResource(e.labelRes())) })
            }
        }
        FilterRow(stringResource(R.string.pets_filter_rarity)) {
            FilterChip(selected = rarity == null, onClick = { onRarity(null) }, label = { Text(all) })
            Rarity.entries.forEach { r ->
                FilterChip(selected = rarity == r.name, onClick = { onRarity(r.name) }, label = { Text(stringResource(r.labelRes())) })
            }
        }
        FilterRow(stringResource(R.string.pets_filter_stage)) {
            FilterChip(selected = stage < 0, onClick = { onStage(-1) }, label = { Text(all) })
            for (i in 0 until Pets.STAGES) {
                FilterChip(selected = stage == i, onClick = { onStage(i) }, label = { Text(stringResource(stageLabelRes(i))) })
            }
        }
        FilterRow(stringResource(R.string.pets_filter_family)) {
            var open by remember { mutableStateOf(false) }
            Box {
                FilterChip(
                    selected = family != null,
                    onClick = { open = true },
                    label = { Text(Pets.species(family ?: "")?.familyName ?: all) },
                )
                DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                    DropdownMenuItem(text = { Text(all) }, onClick = { onFamily(null); open = false })
                    Pets.all.forEach { sp ->
                        DropdownMenuItem(text = { Text(sp.familyName) }, onClick = { onFamily(sp.id); open = false })
                    }
                }
            }
            FilterChip(selected = onlyFound, onClick = { onOnlyFound(!onlyFound) }, label = { Text(stringResource(R.string.pets_discovered_only)) })
        }
        FilterRow(stringResource(R.string.pets_sort)) {
            listOf(R.string.pets_sort_catalog, R.string.pets_sort_name, R.string.pets_sort_rarity).forEachIndexed { i, res ->
                FilterChip(selected = sort == i, onClick = { onSort(i) }, label = { Text(stringResource(res)) })
            }
        }
    }
}

@Composable
private fun FilterRow(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) { content() }
    }
}

/** Ficha de una criatura: su línea evolutiva completa, su afinidad, su rareza y cómo se descubre. */
@Composable
private fun SpeciesDialog(species: Species, stage: Int, found: Set<String>, onDismiss: () -> Unit) {
    val form = species.forms[stage]
    val discovered = form.id in found
    val spanish = LocalConfiguration.current.locales[0].language == "es"
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (discovered) form.name else stringResource(R.string.pets_unknown)) },
        text = {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RarityChip(form.rarity)
                    ElementChip(species.element)
                }
                Text(stringResource(R.string.pets_sheet_family, species.familyName), style = MaterialTheme.typography.titleSmall)
                if (discovered && spanish) {
                    Text(stringResource(R.string.pets_sheet_inspiration, form.animal), style = MaterialTheme.typography.bodyMedium)
                    Text(form.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (!discovered) {
                    Text(
                        if (stage == 0) stringResource(R.string.pets_form_locked_family, majorMoney(species.unlockMajor))
                        else stringResource(R.string.pets_form_locked_stage),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Text(stringResource(R.string.pets_evolution_line), style = MaterialTheme.typography.labelLarge)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    for (i in 0 until Pets.STAGES) {
                        val known = species.forms[i].id in found
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            CreatureImage(species, i, 64.dp, silhouette = !known)
                            Text(
                                if (known) species.forms[i].name else stringResource(R.string.pets_unknown),
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                            )
                            Text(
                                when (i) {
                                    0 -> stringResource(R.string.pets_stage_start, stringResource(stageLabelRes(i)))
                                    1 -> stringResource(R.string.pets_stage_at, stringResource(stageLabelRes(i)), Pets.STAGE_2_BPS / 100)
                                    else -> stringResource(R.string.pets_stage_at, stringResource(stageLabelRes(i)), Pets.STAGE_3_BPS / 100)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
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
