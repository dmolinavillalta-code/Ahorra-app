package es.ahorra.app.ui

import kotlinx.coroutines.launch
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import es.ahorra.core.Gamification
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import es.ahorra.app.R
import es.ahorra.app.data.Gate
import es.ahorra.app.data.RepoState
import es.ahorra.app.ui.theme.AhorraTheme
import es.ahorra.core.AppState

private object Routes {
    const val MAIN = "main"
    const val NEW_GOAL = "new"
    const val GOAL = "goal/{id}"
    const val PIN = "pin/{mode}"
    const val ACCOUNTS = "accounts"
    const val IMPACT = "impact"
    fun goal(id: String) = "goal/$id"
    fun pin(mode: PinMode) = "pin/${mode.name}"
}

@Composable
fun AhorraRoot(vm: AhorraViewModel = viewModel()) {
    val repoState by vm.repoState.collectAsStateWithLifecycle()
    val gate by vm.gate.collectAsStateWithLifecycle()
    val lockConfig by vm.lockConfig.collectAsStateWithLifecycle()
    val name = (repoState as? RepoState.Ready)?.data?.settings?.displayName.orEmpty()

    AhorraTheme {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            // El bloqueo manda sobre todo lo demás: mientras esté cerrado no se compone ningún dato.
            Crossfade(targetState = gate, animationSpec = tween(450), label = "gate") { g ->
                when (g) {
                    Gate.Loading -> Splash()
                    Gate.Broken -> UnreadableScreen(vm, locked = true)
                    Gate.Locked -> LockScreen(vm, name, lockConfig)
                    Gate.Open -> when (val s = repoState) {
                        RepoState.Loading -> Splash()
                        RepoState.Unreadable -> UnreadableScreen(vm, locked = false)
                        is RepoState.Ready -> if (!s.data.settings.welcomeSeen) {
                            WelcomeFlow(vm, s.data)
                        } else {
                            AppNavigation(vm)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Splash() = BrandedSplash()

/** Primera vez: bienvenida y, si la persona quiere, creación del PIN antes de entrar. */
@Composable
private fun WelcomeFlow(vm: AhorraViewModel, data: AppState) {
    var settingPin by rememberSaveable { mutableStateOf(false) }
    if (settingPin) {
        SetPinScreen(vm, PinMode.CREATE, onDone = { settingPin = false }, onCancel = { settingPin = false })
    } else {
        OnboardingScreen(data.settings, vm, onSetupPin = { settingPin = true })
    }
}

/** Estado actual de los datos; null si en este instante no están listos (la raíz mostrará otra pantalla). */
@Composable
private fun readyData(vm: AhorraViewModel): AppState? {
    val state by vm.repoState.collectAsStateWithLifecycle()
    return (state as? RepoState.Ready)?.data
}

// El grafo de navegación solo captura `nav` y `vm` (estables): si capturase los datos, se reconstruiría
// con cada cambio. Cada destino lee el estado por su cuenta.
@Composable
private fun AppNavigation(vm: AhorraViewModel) {
    val nav = rememberNavController()
    // Transición "de página" como en TikTok o Canva: la pantalla nueva entra OPACA y desliza encima mientras la de
    // debajo se aparta un poco (paralaje) sin desvanecerse, así nunca se ve el fondo ni un parpadeo. Al volver atrás
    // se hace exactamente al revés, y con el gesto de retroceso del sistema sigue al dedo.
    val slide = tween<IntOffset>(380, easing = EmphasizedDecelerate)
    val slideBack = tween<IntOffset>(320, easing = EmphasizedAccelerate)
    NavHost(
        navController = nav,
        startDestination = Routes.MAIN,
        enterTransition = { slideInHorizontally(slide) { it } },
        exitTransition = { slideOutHorizontally(slideBack) { -it / 4 } },
        popEnterTransition = { slideInHorizontally(slide) { -it / 4 } },
        popExitTransition = { slideOutHorizontally(slideBack) { it } },
    ) {
        composable(
            Routes.MAIN,
            // Al abrir "nuevo objetivo" (que sube desde abajo) la pantalla de debajo se encoge un poco en vez de apartarse.
            exitTransition = {
                if (targetState.destination.route == Routes.NEW_GOAL) scaleOut(tween(440, easing = EmphasizedDecelerate), targetScale = 0.94f)
                else slideOutHorizontally(slideBack) { -it / 4 }
            },
            popEnterTransition = {
                if (initialState.destination.route == Routes.NEW_GOAL) scaleIn(tween(380, easing = EmphasizedDecelerate), initialScale = 0.94f)
                else slideInHorizontally(slide) { -it / 4 }
            },
        ) {
            val data = readyData(vm) ?: return@composable
            MainTabs(
                data = data,
                vm = vm,
                onOpenGoal = { nav.navigate(Routes.goal(it)) },
                onNewGoal = { nav.navigate(Routes.NEW_GOAL) },
                onPinMode = { nav.navigate(Routes.pin(it)) },
                onOpenAccounts = { nav.navigate(Routes.ACCOUNTS) },
                onOpenImpact = { nav.navigate(Routes.IMPACT) },
            )
        }
        composable(
            Routes.NEW_GOAL,
            enterTransition = { slideInVertically(tween(440, easing = EmphasizedDecelerate)) { it } },
            popExitTransition = { slideOutVertically(tween(340, easing = EmphasizedAccelerate)) { it } },
        ) { NewGoalScreen(vm) { nav.popBackStack() } }
        composable(Routes.ACCOUNTS) {
            val data = readyData(vm) ?: return@composable
            AccountsScreen(data, vm) { nav.popBackStack() }
        }
        composable(Routes.IMPACT) { ImpactScreen { nav.popBackStack() } }
        composable(Routes.GOAL) { entry ->
            val data = readyData(vm) ?: return@composable
            val id = entry.arguments?.getString("id").orEmpty()
            GoalDetailScreen(data, vm, id) { nav.popBackStack() }
        }
        composable(
            Routes.PIN,
            arguments = listOf(navArgument("mode") { type = NavType.StringType }),
        ) { entry ->
            val mode = entry.arguments?.getString("mode")?.let { name -> PinMode.entries.firstOrNull { it.name == name } }
                ?: PinMode.CREATE
            SetPinScreen(vm, mode, onDone = { nav.popBackStack() }, onCancel = { nav.popBackStack() })
        }
    }
}

@Composable
private fun MainTabs(
    data: AppState,
    vm: AhorraViewModel,
    onOpenGoal: (String) -> Unit,
    onNewGoal: () -> Unit,
    onPinMode: (PinMode) -> Unit,
    onOpenAccounts: () -> Unit,
    onOpenImpact: () -> Unit,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    // Atrás desde cualquier pestaña vuelve primero a "Hoy" antes de salir de la app.
    BackHandler(enabled = tab != 0) { tab = 0 }
    val tabs = remember {
        listOf(
            TabSpec(Glyph.Home, R.string.tab_today),
            TabSpec(Glyph.Target, R.string.tab_goals),
            TabSpec(Glyph.Bolt, R.string.tab_insights),
            TabSpec(Glyph.Trophy, R.string.tab_collection),
            TabSpec(Glyph.User, R.string.tab_profile),
        )
    }
    val context = LocalContext.current
    val view = LocalView.current
    LaunchedEffect(Unit) { Feedback.init(context) }

    // Momentos de recompensa: trofeos nuevos, aportación guardada y subida de nivel. La primera lectura solo fija la
    // referencia (no se celebra lo que ya existía); una importación masiva (más de 3 a la vez) tampoco se celebra.
    var pendingTrophies by remember { mutableStateOf<List<String>>(emptyList()) }
    var knownTrophies by remember { mutableStateOf<Set<String>?>(null) }
    val trophyIds = data.rewards.achievements.map { it.id }.toSet()
    LaunchedEffect(trophyIds) {
        val base = knownTrophies
        if (base != null) {
            val fresh = (trophyIds - base).toList()
            if (fresh.isNotEmpty() && fresh.size <= 3) {
                pendingTrophies = pendingTrophies + fresh
                Feedback.play(Sfx.TROPHY); Feedback.celebrate(view)
            }
        }
        knownTrophies = trophyIds
    }
    var knownContributions by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(data.contributions.size) {
        val base = knownContributions
        if (base != null && data.contributions.size == base + 1) { Feedback.play(Sfx.SAVE); Feedback.tick(view) }
        knownContributions = data.contributions.size
    }
    var knownLevel by remember { mutableStateOf<Int?>(null) }
    val levelNumber = Gamification.level(data.contributions.size).number
    LaunchedEffect(levelNumber) {
        val base = knownLevel
        if (base != null && levelNumber > base) Feedback.play(Sfx.LEVEL_UP)
        knownLevel = levelNumber
    }
    val snackbar = remember { androidx.compose.material3.SnackbarHostState() }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val undoLabel = stringResource(R.string.action_undo)
    val resources = androidx.compose.ui.platform.LocalResources.current
    fun quickAdd(goal: es.ahorra.core.Goal, amount: Long) {
        val now = java.time.LocalDate.now()
        val id = java.util.UUID.randomUUID().toString()
        val contribution = es.ahorra.core.Contribution(id = id, goalId = goal.id, amountMinor = amount, date = now)
        vm.submit({ es.ahorra.core.Ledger.addContribution(it, contribution, now) }) { result ->
            if (result is es.ahorra.core.LedgerResult.Ok && result.changed) {
                val msg = resources.getString(R.string.quickadd_done, money(amount, goal.currencyCode), goal.name)
                scope.launch {
                    snackbar.currentSnackbarData?.dismiss()
                    val r = snackbar.showSnackbar(msg, actionLabel = undoLabel, duration = androidx.compose.material3.SnackbarDuration.Short)
                    if (r == androidx.compose.material3.SnackbarResult.ActionPerformed) {
                        vm.submit({ es.ahorra.core.Ledger.removeContribution(it, id, now) })
                    }
                }
            } else if (result is es.ahorra.core.LedgerResult.Rejected) {
                Feedback.error(view)
            }
        }
    }
    if (pendingTrophies.isNotEmpty()) TrophyUnlockDialog(pendingTrophies) { pendingTrophies = pendingTrophies.drop(1) }

    androidx.compose.material3.Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { androidx.compose.material3.SnackbarHost(snackbar) },
        bottomBar = { FloatingTabBar(tabs, tab, onSelect = { tab = it; Feedback.play(Sfx.TAP); Feedback.tick(view) }) },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            AnimatedContent(
                targetState = tab,
                transitionSpec = {
                    val dir = if (targetState > initialState) 1 else -1
                    if (Feedback.reducedMotion) {
                        fadeIn(tween(120)) togetherWith fadeOut(tween(90))
                    } else
                    (slideInHorizontally(tween(360, easing = EmphasizedDecelerate)) { dir * it / 10 } +
                        fadeIn(tween(280, delayMillis = 50))) togetherWith
                        (slideOutHorizontally(tween(260, easing = EmphasizedAccelerate)) { -dir * it / 14 } +
                            fadeOut(tween(140)))
                },
                label = "tabs",
            ) { current ->
                when (current) {
                    0 -> HomeScreen(data, onOpenGoal, onNewGoal, onOpenCollection = { tab = 3 }, onQuickAdd = ::quickAdd, onOpenAccounts = onOpenAccounts, onOpenImpact = onOpenImpact)
                    1 -> GoalsScreen(data, vm, onOpenGoal, onNewGoal)
                    2 -> InsightsScreen(data)
                    3 -> CollectionScreen(data)
                    else -> ProfileScreen(data, vm, onPinMode, onWiped = { tab = 0 }, onOpenAccounts = onOpenAccounts, onOpenImpact = onOpenImpact)
                }
            }
        }
    }
}

/**
 * Hay un archivo, pero no se puede descifrar (por ejemplo, tras restaurar una copia en otro móvil, donde la
 * clave del Keystore no existe). La app NO lo sobrescribe: se ofrece una salida explícita.
 */
@Composable
private fun UnreadableScreen(vm: AhorraViewModel, locked: Boolean) {
    var confirm by remember { mutableStateOf(false) }
    Column(
        Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        Text(stringResource(R.string.unreadable_title), style = MaterialTheme.typography.headlineSmall)
        Text(
            stringResource(if (locked) R.string.unreadable_lock_body else R.string.unreadable_body),
            style = MaterialTheme.typography.bodyLarge,
        )
        Button(onClick = { confirm = true }) { Text(stringResource(R.string.unreadable_reset)) }
    }
    if (confirm) {
        ConfirmDialog(
            title = stringResource(R.string.settings_wipe_title),
            text = stringResource(R.string.settings_wipe_body),
            confirmLabel = stringResource(R.string.settings_wipe_confirm),
            onDismiss = { confirm = false },
            onConfirm = { confirm = false; vm.wipe {} },
        )
    }
}
