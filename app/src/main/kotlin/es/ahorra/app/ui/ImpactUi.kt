package es.ahorra.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import es.ahorra.app.R
import es.ahorra.app.ui.theme.Brass
import es.ahorra.app.ui.theme.Champagne
import es.ahorra.app.ui.theme.Ink
import es.ahorra.app.ui.theme.InkRaised

/**
 * Estado del programa GOMV Impact. Es un único punto de verdad: hoy está EN PREPARACIÓN y [results] está vacío.
 * Cuando exista actividad real, se cambia [status] y se rellena [results] con datos verificables (con fuente); la
 * pantalla ya está preparada para mostrarlos y no hay ninguna cifra escrita a mano en ella.
 */
object ImpactProgram {
    enum class Status { PREPARATION, ACTIVE }
    data class Result(val label: String, val value: String, val sourceNote: String)

    val status: Status = Status.PREPARATION
    val results: List<Result> = emptyList()
}

private class Section(val title: Int, val body: Int)

private val sections = listOf(
    Section(R.string.impact_s1_t, R.string.impact_s1_b),
    Section(R.string.impact_s3_t, R.string.impact_s3_b),
    Section(R.string.impact_s4_t, R.string.impact_s4_b),
    Section(R.string.impact_s5_t, R.string.impact_s5_b),
    Section(R.string.impact_s6_t, R.string.impact_s6_b),
    Section(R.string.impact_s8_t, R.string.impact_s8_b),
)
private val faqs = listOf(
    Section(R.string.impact_q1, R.string.impact_a1),
    Section(R.string.impact_q2, R.string.impact_a2),
    Section(R.string.impact_q3, R.string.impact_a3),
    Section(R.string.impact_q4, R.string.impact_a4),
    Section(R.string.impact_q5, R.string.impact_a5),
)

@Composable
private fun PreparationChip(accent: Color = MaterialTheme.colorScheme.primary) {
    Text(
        stringResource(if (ImpactProgram.status == ImpactProgram.Status.PREPARATION) R.string.impact_status_prep else R.string.impact_status_active).uppercase(),
        color = accent,
        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.5.sp),
        modifier = Modifier
            .clip(CircleShape)
            .border(BorderStroke(0.8.dp, accent.copy(alpha = 0.7f)), CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

/** Tarjeta de Inicio: personalidad propia (tinta + latón, símbolo GOMV), propósito en una frase y acceso a la sección. */
@Composable
fun ImpactCard(onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.linearGradient(listOf(InkRaised, Ink)))
            .border(BorderStroke(0.8.dp, Brass.copy(alpha = 0.5f)), shape)
            .clickable(role = Role.Button, onClick = onOpen),
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawCircle(Brush.radialGradient(listOf(Brass.copy(alpha = 0.22f), Color.Transparent), Offset(0f, size.height), size.width * 0.6f), size.width * 0.6f, Offset(0f, size.height))
        }
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            GomvSymbol(size = 44.dp, tint = Brass)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                PreparationChip(Brass)
                Text(stringResource(R.string.impact_card_title), color = Champagne, style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.impact_card_body), color = Champagne.copy(alpha = 0.78f), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun ImpactScreen(onBack: () -> Unit) {
    ScreenScaffold(title = stringResource(R.string.impact_title), onBack = onBack) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 48.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PreparationChip()
                    Text(stringResource(R.string.impact_hero), style = MaterialTheme.typography.headlineSmall)
                    Text(stringResource(R.string.impact_prep_notice), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            items(sections.size, key = { "s$it" }) { i -> Expandable(sections[i], startOpen = i == 0) }
            item { SectionTitle(stringResource(R.string.impact_results_title)) }
            item {
                GlassCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (ImpactProgram.results.isEmpty()) {
                            Text(stringResource(R.string.impact_results_empty), style = MaterialTheme.typography.bodyMedium)
                        } else {
                            ImpactProgram.results.forEach {
                                Text(it.label, style = MaterialTheme.typography.bodyMedium)
                                Text(it.value, style = MaterialTheme.typography.titleMedium)
                                Text(it.sourceNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
            item { SectionTitle(stringResource(R.string.impact_faq_title)) }
            items(faqs.size, key = { "f$it" }) { i -> Expandable(faqs[i], startOpen = false) }
            item { SectionTitle(stringResource(R.string.impact_contact_title)) }
            item { Text(stringResource(R.string.impact_contact_body), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            item { OfficialInstagramCard() }
        }
    }
}

@Composable
private fun Expandable(s: Section, startOpen: Boolean) {
    var open by rememberSaveable(s.title) { mutableStateOf(startOpen) }
    GlassCard(Modifier.fillMaxWidth(), onClick = { open = !open }) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(s.title), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text(if (open) "−" else "+", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.semantics { contentDescription = "" })
            }
            AnimatedVisibility(open) {
                Text(stringResource(s.body), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
