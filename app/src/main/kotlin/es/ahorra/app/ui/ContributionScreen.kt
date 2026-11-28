package es.ahorra.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import es.ahorra.app.R
import es.ahorra.app.ui.theme.LocalBrand
import es.ahorra.app.ui.theme.OnBrand
import es.ahorra.core.Goal
import es.ahorra.core.Limits
import es.ahorra.core.MoneyMath
import es.ahorra.core.PlanCalculator
import java.text.DecimalFormatSymbols
import java.util.Currency
import java.util.Locale

private const val MAX_INT_DIGITS = 9

/** Aplica una pulsación del teclado propio. El texto interno usa siempre "." como separador decimal. */
private fun applyKey(text: String, key: Char, fractionDigits: Int): String = when {
    key == '<' -> text.dropLast(1)
    key == '.' -> when {
        fractionDigits == 0 || text.contains('.') -> text
        text.isEmpty() -> "0."
        else -> "$text."
    }
    text.contains('.') -> if (text.substringAfter('.').length >= fractionDigits) text else text + key
    text == "0" -> key.toString()
    text.length >= MAX_INT_DIGITS -> text
    else -> text + key
}

private fun displayAmount(raw: String, decimalSeparator: Char, groupSeparator: Char): String {
    if (raw.isEmpty()) return "0"
    val intPart = raw.substringBefore('.')
    val hasSeparator = raw.contains('.')
    val decimals = raw.substringAfter('.', "")
    val grouped = intPart.reversed().chunked(3).joinToString(groupSeparator.toString()).reversed()
    return if (hasSeparator) grouped + decimalSeparator + decimals else grouped
}

/**
 * Anotar aportación: pantalla completa con importe grande, teclado propio, importes rápidos y un segundo paso de
 * revisión que muestra el efecto sobre el progreso antes de registrar nada.
 */
@Composable
internal fun ContributionFlow(
    goal: Goal,
    savedMinor: Long,
    suggestedMinor: Long?,
    onDismiss: () -> Unit,
    onConfirm: (PendingContribution) -> Unit,
) {
    var amountText by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var extra by rememberSaveable { mutableStateOf(false) }
    var step by rememberSaveable { mutableIntStateOf(0) }
    val fractionDigits = remember(goal.currencyCode) { MoneyMath.fractionDigits(goal.currencyCode) }
    val amount = MoneyMath.parseToMinor(amountText.trimEnd('.'), goal.currencyCode)?.takeIf { it > 0 }

    Dialog(
        onDismissRequest = { if (step == 1) step = 0 else onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    val forward = targetState > initialState
                    (slideInHorizontally(tween(380, easing = EmphasizedDecelerate)) { if (forward) it / 5 else -it / 5 } +
                        fadeIn(tween(300, delayMillis = 60))) togetherWith
                        (slideOutHorizontally(tween(260, easing = EmphasizedAccelerate)) { if (forward) -it / 8 else it / 8 } +
                            fadeOut(tween(160)))
                },
                label = "contributionStep",
            ) { current ->
                if (current == 0) {
                    EntryStep(
                        goal = goal,
                        savedMinor = savedMinor,
                        suggestedMinor = suggestedMinor,
                        amountText = amountText,
                        amount = amount,
                        fractionDigits = fractionDigits,
                        extra = extra,
                        onAmountText = { amountText = it },
                        onExtra = { extra = it },
                        onClose = onDismiss,
                        onContinue = { step = 1 },
                    )
                } else if (amount != null) {
                    ReviewStep(
                        goal = goal,
                        savedMinor = savedMinor,
                        amount = amount,
                        extra = extra,
                        note = note,
                        onNote = { note = it.take(Limits.MAX_NOTE) },
                        onBack = { step = 0 },
                        onConfirm = { onConfirm(PendingContribution(amount, note.trim(), extra)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun EntryStep(
    goal: Goal,
    savedMinor: Long,
    suggestedMinor: Long?,
    amountText: String,
    amount: Long?,
    fractionDigits: Int,
    extra: Boolean,
    onAmountText: (String) -> Unit,
    onExtra: (Boolean) -> Unit,
    onClose: () -> Unit,
    onContinue: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val brand = LocalBrand.current
    val symbols = remember { DecimalFormatSymbols.getInstance(Locale.getDefault()) }
    val symbol = remember(goal.currencyCode) {
        runCatching { Currency.getInstance(goal.currencyCode).getSymbol(Locale.getDefault()) }.getOrDefault(goal.currencyCode)
    }
    val shown = displayAmount(amountText, symbols.decimalSeparator, symbols.groupingSeparator)
    val unit = remember(fractionDigits) { Math.pow(10.0, fractionDigits.toDouble()).toLong() }
    val quick = remember(unit, suggestedMinor) {
        buildList {
            if (suggestedMinor != null && suggestedMinor > 0) add(suggestedMinor)
            listOf(10L, 25L, 50L, 100L).map { it * unit }.forEach { if (it !in this) add(it) }
        }
    }
    val closeLabel = stringResource(R.string.action_cancel)

    Column(
        Modifier
            .fillMaxSize()
            .systemBarsPadding(),
    ) {
        // Cabecera con degradado: objetivo, importe grande y efecto sobre el progreso.
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                .background(brand.gradient)
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                GlassIconButton(Glyph.Close, closeLabel, onClose)
                Spacer(Modifier.weight(1f))
                Row(
                    Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.42f))
                        .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)), CircleShape)
                        .padding(start = 6.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    GlyphBadge(goalGlyph(goal.icon), size = 28.dp, selected = true, tint = OnBrand)
                    Text(goal.name, color = OnBrand, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
                Spacer(Modifier.weight(1f))
                Spacer(Modifier.padding(22.dp))
            }
            Spacer(Modifier.height(18.dp))
            Text(
                stringResource(R.string.contribution_title),
                color = OnBrand.copy(alpha = 0.75f),
                style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.5.sp),
            )
            BigAmount(shown = shown, symbol = symbol, empty = amountText.isEmpty(), description = amount?.let { money(it, goal.currencyCode) } ?: "0")
            Spacer(Modifier.height(10.dp))
            val before = PlanCalculator.progressBasisPoints(savedMinor, goal.targetMinor)
            val after = PlanCalculator.progressBasisPoints(savedMinor + (amount ?: 0L), goal.targetMinor)
            ProgressBar(
                fraction = after / 10_000f,
                description = stringResource(R.string.home_progress, after / 100),
                trackColor = OnBrand.copy(alpha = 0.18f),
                barBrush = androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(OnBrand.copy(alpha = 0.75f), OnBrand)),
                thickness = 8.dp,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                if (amount == null) stringResource(R.string.contribution_hint)
                else stringResource(R.string.contribution_preview, before / 100, after / 100),
                color = OnBrand.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        }

        Spacer(Modifier.height(14.dp))
        Row(
            Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            quick.forEachIndexed { index, minor ->
                val label = if (index == 0 && suggestedMinor != null && minor == suggestedMinor) {
                    stringResource(R.string.contribution_quick_plan, money(minor, goal.currencyCode))
                } else {
                    money(minor, goal.currencyCode)
                }
                QuickChip(
                    label = label,
                    selected = amount == minor,
                    highlighted = index == 0 && suggestedMinor != null && minor == suggestedMinor,
                ) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onAmountText(MoneyMath.toPlain(minor, goal.currencyCode).replace(',', '.'))
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        ExtraToggle(extra, onExtra, Modifier.padding(horizontal = 16.dp))

        Spacer(Modifier.weight(1f))
        Keypad(
            fractionDigits = fractionDigits,
            decimalSeparator = symbols.decimalSeparator,
            modifier = Modifier.padding(horizontal = 16.dp),
        ) { key ->
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onAmountText(applyKey(amountText, key, fractionDigits))
        }
        Spacer(Modifier.height(12.dp))
        PremiumButton(
            text = stringResource(R.string.action_continue),
            onClick = onContinue,
            enabled = amount != null,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun BigAmount(shown: String, symbol: String, empty: Boolean, description: String) {
    val pop = remember { Animatable(1f) }
    LaunchedEffect(shown) {
        pop.snapTo(1.07f)
        pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
    }
    val size = when {
        shown.length <= 8 -> 64.sp
        shown.length <= 11 -> 52.sp
        else -> 42.sp
    }
    Row(
        Modifier
            .padding(top = 4.dp)
            .graphicsLayer {
                scaleX = pop.value
                scaleY = pop.value
                alpha = if (empty) 0.45f else 1f
            }
            .semantics { contentDescription = description },
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.Center,
    ) {
        Text(
            symbol,
            color = OnBrand.copy(alpha = 0.7f),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(end = 6.dp, bottom = 8.dp),
        )
        Text(
            shown,
            color = OnBrand,
            style = MaterialTheme.typography.displayMedium.copy(fontSize = size, fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold),
            maxLines = 1,
        )
    }
}

@Composable
private fun QuickChip(label: String, selected: Boolean, highlighted: Boolean, onClick: () -> Unit) {
    val brand = LocalBrand.current
    val shape = RoundedCornerShape(18.dp)
    PressableBox(
        onClick = onClick,
        shape = shape,
        pressedScale = 0.93f,
        modifier = Modifier
            .then(
                if (selected) Modifier.background(brand.gradient, shape)
                else Modifier.background(MaterialTheme.colorScheme.surfaceContainerLowest, shape),
            )
            .border(
                BorderStroke(
                    if (highlighted && !selected) 1.6.dp else 1.dp,
                    if (selected) Color.Transparent else if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                ),
                shape,
            ),
    ) {
        Text(
            label,
            color = if (selected) OnBrand else MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
        )
    }
}

@Composable
private fun ExtraToggle(extra: Boolean, onExtra: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(22.dp)
    PressableBox(
        onClick = { onExtra(!extra) },
        shape = shape,
        pressedScale = 0.98f,
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLowest, shape)
            .border(BorderStroke(1.dp, if (extra) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant), shape),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlyphBadge(Glyph.Bolt, size = 36.dp, selected = extra)
            Text(
                stringResource(R.string.contribution_extra),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
            Switch(checked = extra, onCheckedChange = null)
        }
    }
}

@Composable
private fun Keypad(
    fractionDigits: Int,
    decimalSeparator: Char,
    modifier: Modifier = Modifier,
    onKey: (Char) -> Unit,
) {
    val rows = listOf(
        listOf('1', '2', '3'),
        listOf('4', '5', '6'),
        listOf('7', '8', '9'),
        listOf(if (fractionDigits > 0) '.' else ' ', '0', '<'),
    )
    val deleteLabel = stringResource(R.string.contribution_keypad_delete)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { key ->
                    Box(Modifier.weight(1f)) {
                        when (key) {
                            ' ' -> Spacer(Modifier.height(56.dp))
                            '<' -> KeypadKey(onClick = { onKey(key) }) {
                                AppIcon(Glyph.Backspace, size = 26.dp, tint = MaterialTheme.colorScheme.onSurface, description = deleteLabel)
                            }
                            else -> KeypadKey(onClick = { onKey(key) }) {
                                Text(
                                    if (key == '.') decimalSeparator.toString() else key.toString(),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KeypadKey(onClick: () -> Unit, content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    PressableBox(
        onClick = onClick,
        shape = shape,
        pressedScale = 0.9f,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest, shape)
            .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), shape),
    ) { content() }
}

// ---- Paso 2: revisión ----------------------------------------------------------------------------------------

@Composable
private fun ReviewStep(
    goal: Goal,
    savedMinor: Long,
    amount: Long,
    extra: Boolean,
    note: String,
    onNote: (String) -> Unit,
    onBack: () -> Unit,
    onConfirm: () -> Unit,
) {
    val brand = LocalBrand.current
    val before = PlanCalculator.progressBasisPoints(savedMinor, goal.targetMinor)
    val after = PlanCalculator.progressBasisPoints(savedMinor + amount, goal.targetMinor)
    val remaining = (goal.targetMinor - savedMinor - amount).coerceAtLeast(0L)
    val backLabel = stringResource(R.string.action_back)

    Column(
        Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState()),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                .background(brand.gradient)
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                GlassIconButton(Glyph.Back, backLabel, onBack)
            }
            Spacer(Modifier.height(10.dp))
            GlyphBadge(goalGlyph(goal.icon), size = 56.dp)
            Spacer(Modifier.height(10.dp))
            Text(
                stringResource(R.string.contribution_review_title),
                color = OnBrand.copy(alpha = 0.8f),
                style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.5.sp),
            )
            Text(
                money(amount, goal.currencyCode),
                color = OnBrand,
                style = MaterialTheme.typography.displaySmall,
                textAlign = TextAlign.Center,
            )
            Text(goal.name, color = OnBrand.copy(alpha = 0.85f), style = MaterialTheme.typography.titleMedium, maxLines = 1)
            if (extra) {
                Spacer(Modifier.height(10.dp))
                GlassPill(stringResource(R.string.contribution_kind_extra), glyph = Glyph.Bolt)
            }
        }

        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                    .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), RoundedCornerShape(26.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(stringResource(R.string.contribution_review_progress), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${before / 100} %", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    AppIcon(Glyph.Back, size = 18.dp, tint = LocalBrand.current.accentText, modifier = Modifier.graphicsLayer { rotationZ = 180f })
                    Text("${after / 100} %", style = MaterialTheme.typography.headlineMedium, color = LocalBrand.current.accentText)
                }
                ProgressBar(
                    fraction = after / 10_000f,
                    description = stringResource(R.string.home_progress, after / 100),
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    barBrush = brand.gradient,
                    thickness = 10.dp,
                )
                Text(
                    if (remaining == 0L) stringResource(R.string.contribution_review_complete)
                    else stringResource(R.string.contribution_review_remaining, money(remaining, goal.currencyCode)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            OutlinedTextField(
                value = note,
                onValueChange = onNote,
                label = { Text(stringResource(R.string.contribution_note)) },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Text(
                stringResource(R.string.contribution_confirm_body, money(amount, goal.currencyCode), goal.name),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            PremiumButton(
                text = stringResource(R.string.contribution_confirm_cta),
                onClick = onConfirm,
                glyph = Glyph.Check,
            )
            QuietButton(stringResource(R.string.contribution_edit), onBack, glyph = Glyph.Note)
        }
    }
}
