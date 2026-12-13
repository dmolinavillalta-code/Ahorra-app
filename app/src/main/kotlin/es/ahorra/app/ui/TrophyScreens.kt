package es.ahorra.app.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import es.ahorra.app.R
import es.ahorra.core.AchievementCatalog
import es.ahorra.core.AppState
import es.ahorra.core.Gamification
import es.ahorra.core.Trophies
import es.ahorra.core.TrophyCategory

private val GrayScale = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })

/** Ilustración metálica de un trofeo. Bloqueado: en gris y atenuado (los secretos, además, no revelan su silueta). */
@Composable
fun TrophyImage(id: String, unlocked: Boolean, modifier: Modifier = Modifier, secret: Boolean = false) {
    val res = trophyDrawableRes(id)
    if (res == 0) return
    Box(modifier, contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(res),
            contentDescription = null,
            modifier = Modifier.fillMaxSize().alpha(if (unlocked) 1f else if (secret) 0.12f else 0.32f),
            colorFilter = if (unlocked) null else GrayScale,
        )
        // Bloqueado: silueta apagada con un candado mínimo.
        if (!unlocked) AppIcon(Glyph.Lock, size = 22.dp, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f))
    }
}

/** Pestaña "Colección": la galería de trofeos. La experiencia financiera sigue en Inicio; aquí solo se contempla el progreso. */
@Composable
fun CollectionScreen(data: AppState) {
    val unlocked = remember(data) { data.rewards.achievements.associate { it.id to it.date } }
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    val total = AchievementCatalog.all.size
    val level = remember(data) { Gamification.level(data.contributions.size) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.collection_title), style = MaterialTheme.typography.headlineMedium)
                Text(
                    stringResource(R.string.collection_progress, unlocked.size, total),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LinearProgressIndicator(progress = { unlocked.size / total.toFloat() }, modifier = Modifier.fillMaxWidth())
                Text(
                    "${level.number} · " + stringResource(levelNameRes(level.number)),
                    style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        item { Text(stringResource(R.string.collection_flagships), style = MaterialTheme.typography.titleMedium) }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(Trophies.flagships, key = { it }) { id ->
                    Column(Modifier.clickable { selected = id }, horizontalAlignment = Alignment.CenterHorizontally) {
                        TrophyImage(id, unlocked.containsKey(id), Modifier.size(96.dp))
                        Text(stringResource(achievementTitleRes(id)), style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
                    }
                }
            }
        }
        TrophyCategory.entries.forEach { cat ->
            val defs = Trophies.inCategory(cat)
            item {
                Text(
                    stringResource(cat.labelRes()) + "  ·  " + defs.count { unlocked.containsKey(it.id) } + "/" + defs.size,
                    style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 6.dp),
                )
            }
            items(defs.chunked(3), key = { row -> cat.name + row.first().id }) { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { def ->
                        val done = unlocked.containsKey(def.id)
                        GlassCard(Modifier.weight(1f).aspectRatio(0.9f), onClick = { selected = def.id }) {
                            Column(Modifier.fillMaxSize().padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                TrophyImage(def.id, done, Modifier.weight(1f, fill = false).fillMaxWidth().aspectRatio(1f), secret = def.secret && !done)
                                Text(
                                    if (def.secret && !done) "?" else stringResource(achievementTitleRes(def.id)),
                                    style = MaterialTheme.typography.labelSmall, maxLines = 2, textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
    selected?.let { id -> TrophyDetailDialog(id, unlocked[id]) { selected = null } }
}

@Composable
private fun TrophyDetailDialog(id: String, date: java.time.LocalDate?, onDismiss: () -> Unit) {
    val def = AchievementCatalog.def(id) ?: return
    val hidden = def.secret && date == null
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.trophy_continue)) } },
        title = {
            Text(if (hidden) stringResource(R.string.catalog_secret) else stringResource(achievementTitleRes(id)), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        },
        text = {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                TrophyImage(id, date != null, Modifier.size(180.dp).let { if (date != null) it.tiltCard() else it }, secret = hidden)
                Text(if (hidden) stringResource(R.string.trophy_secret_desc) else stringResource(achievementDescRes(id)), textAlign = TextAlign.Center)
                Text(stringResource(R.string.trophy_metal, stringResource(Trophies.metal(def).labelRes())) + " · " + stringResource(def.rarity.labelRes()), style = MaterialTheme.typography.labelMedium)
                Text(
                    if (date != null) stringResource(R.string.catalog_unlocked_on, date.pretty()) else stringResource(R.string.trophy_locked),
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    )
}

/** Desbloqueo: momento especial (muelle suave, aparece desde pequeño); con movimiento reducido, sin animar. Se puede inclinar con el dedo. */
@Composable
fun TrophyUnlockDialog(ids: List<String>, onDone: () -> Unit) {
    val id = ids.firstOrNull() ?: return
    val scale = remember(id) { Animatable(if (Feedback.reducedMotion) 1f else 0.55f) }
    LaunchedEffect(id) { if (!Feedback.reducedMotion) scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow)) }
    AlertDialog(
        onDismissRequest = onDone,
        confirmButton = { TextButton(onClick = onDone) { Text(stringResource(R.string.trophy_continue)) } },
        title = { Text(stringResource(R.string.trophy_unlock_title), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
        text = {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                TrophyImage(id, true, Modifier.size(200.dp).scale(scale.value).tiltCard())
                Text(stringResource(achievementTitleRes(id)), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                Text(stringResource(achievementDescRes(id)), textAlign = TextAlign.Center)
                if (ids.size > 1) Text("+${ids.size - 1}", style = MaterialTheme.typography.labelMedium)
            }
        },
    )
}
