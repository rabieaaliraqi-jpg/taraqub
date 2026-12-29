package com.example

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.ui.platform.LocalView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Queue
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Queue
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.signOutUser
import com.example.data.firestore.TaraqqubRepository
import com.example.data.live.DefaultTikTokLiveGateway
import com.example.data.model.LiveConnectionStatus
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.security.SecurePrefs
import com.example.domain.ArabicNormalizer
import com.example.ui.components.TaraqqubSplashOverlay
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.LiveBoardScreen
import com.example.ui.screens.QueueScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.state.LiveSessionViewModel
import com.example.ui.theme.AlabasterCanvas
import com.example.ui.theme.CamelGoldDeep
import com.example.ui.theme.CamelGoldSoft
import com.example.ui.theme.PalmEmerald
import com.example.ui.theme.SandBorder
import com.example.ui.theme.SandstoneMuted
import com.example.ui.theme.SurfaceIvory
import com.example.ui.theme.TaraqqubTheme
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.UmberSecondary
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

private enum class TaraqqubDestination(
    val routeTag: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    LIVE("nav_live", "البث", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
    QUEUE("nav_queue", "الطابور", Icons.Filled.Queue, Icons.Outlined.Queue),
    HISTORY("nav_history", "السجل", Icons.Filled.History, Icons.Outlined.History),
    SETTINGS("nav_settings", "الإعدادات", Icons.Filled.Settings, Icons.Outlined.Settings)
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        setContent {
            TaraqqubTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    TaraqqubAppRoot()
                }
            }
        }
    }
}

@Composable
private fun TaraqqubAppRoot() {
    val context = LocalContext.current
    val firebaseReady = remember {
        runCatching {
            FirebaseApp.getInstance()
            true
        }.getOrDefault(false)
    }
    if (!firebaseReady) {
        FirebaseNotConfiguredScreen()
        return
    }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var pendingTiktokHandle by rememberSaveable { mutableStateOf("") }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val openSafeHttpsUrl: (String) -> Unit = { rawUrl ->
        val trimmed = rawUrl.trim().trimEnd('/')
        val safeUrl = if (trimmed.isBlank() || trimmed == "https://www.tiktok.com") {
            UserProfile.DEFAULT_DEV_TIKTOK_URL
        } else {
            rawUrl.trim()
        }
        if (ArabicNormalizer.isValidHttpsUrl(safeUrl) && safeUrl.startsWith("https://")) {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)))
            }.onFailure {
                Toast.makeText(context, "تعذّر فتح الرابط", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "الرابط غير آمن (يجب أن يبدأ بـ https://)", Toast.LENGTH_SHORT).show()
        }
    }

    val user = currentUser
    val view = LocalView.current
    SideEffect {
        val window = context.findActivity()?.window
        if (window != null && user == null) {
            WindowInsetsControllerCompat(window, view).isAppearanceLightStatusBars = false
        }
    }

    var showSplash by rememberSaveable { mutableStateOf(true) }

    Box(modifier = Modifier.fillMaxSize()) {
        if (user == null) {
            AuthScreen(
                onAuthSuccess = { handle ->
                    pendingTiktokHandle = handle
                    currentUser = Firebase.auth.currentUser
                },
                onOpenDeveloperTikTok = { openSafeHttpsUrl(UserProfile.DEFAULT_DEV_TIKTOK_URL) }
            )
        } else {
            val uid = user.uid
            key(uid) {
                val viewModel: LiveSessionViewModel = viewModel(
                    key = uid,
                    factory = viewModelFactory {
                        initializer {
                            LiveSessionViewModel(
                                userId = uid,
                                displayName = user.displayName ?: "مضيف ترقب",
                                email = user.email ?: "",
                                initialTiktokUsername = pendingTiktokHandle,
                                repository = TaraqqubRepository(context.applicationContext),
                                liveGateway = DefaultTikTokLiveGateway(),
                                securePrefs = SecurePrefs(context.applicationContext)
                            )
                        }
                    }
                )
                TaraqqubAuthenticatedShell(
                    viewModel = viewModel,
                    onOpenSafeHttpsUrl = openSafeHttpsUrl
                )
            }
        }

        TaraqqubSplashOverlay(
            visible = showSplash,
            onFinished = { showSplash = false }
        )
    }
}

@Composable
private fun TaraqqubAuthenticatedShell(
    viewModel: LiveSessionViewModel,
    onOpenSafeHttpsUrl: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    var currentDest by rememberSaveable { mutableStateOf(TaraqqubDestination.LIVE) }

    val liveState by viewModel.liveState.collectAsStateWithLifecycle()
    val profileUiState by viewModel.profileState.collectAsStateWithLifecycle()
    val queueUiState by viewModel.queueState.collectAsStateWithLifecycle()
    val roundsUiState by viewModel.roundsState.collectAsStateWithLifecycle()

    val profile = (profileUiState as? UiState.Success)?.data ?: UserProfile()
    val queueItems = (queueUiState as? UiState.Success)?.data.orEmpty()
    val rounds = (roundsUiState as? UiState.Success)?.data.orEmpty()

    // Apply optional hardware FLAG_SECURE screenshot/recording protection live
    DisposableEffect(liveState.screenPrivacyEnabled) {
        val window = context.findActivity()?.window
        if (liveState.screenPrivacyEnabled) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    // Keep screen awake during active live sessions or auto-reconnect so Android does not drop the socket
    val keepScreenOn = liveState.roundRunning ||
        liveState.connectionStatus == LiveConnectionStatus.CONNECTED_LIVE ||
        liveState.connectionStatus == LiveConnectionStatus.CONNECTED_SIMULATION ||
        liveState.connectionStatus == LiveConnectionStatus.CONNECTING
    DisposableEffect(keepScreenOn) {
        val window = context.findActivity()?.window
        if (keepScreenOn) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    BackHandler(enabled = currentDest != TaraqqubDestination.LIVE) {
        currentDest = TaraqqubDestination.LIVE
    }

    // Edge-to-edge contrast: white status icons on Midnight Lapis stage (LIVE), dark icons on light tabs
    val view = LocalView.current
    val isDarkTop = currentDest == TaraqqubDestination.LIVE
    SideEffect {
        val window = context.findActivity()?.window
        if (window != null) {
            WindowInsetsControllerCompat(window, view).isAppearanceLightStatusBars = !isDarkTop
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = AlabasterCanvas,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(bottom = if (useNavigationRail) 12.dp else 82.dp)
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = SurfaceIvory,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            TaraqqubDestination.entries.forEach { dest ->
                                val selected = currentDest == dest
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentDest = dest },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = { Text(dest.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = CamelGoldDeep,
                                        selectedTextColor = PalmEmerald,
                                        indicatorColor = CamelGoldSoft,
                                        unselectedIconColor = SandstoneMuted,
                                        unselectedTextColor = SandstoneMuted
                                    ),
                                    modifier = Modifier.testTag(dest.routeTag)
                                )
                            }
                        }
                    }

                    AnimatedContent(
                        targetState = currentDest,
                        transitionSpec = {
                            (fadeIn(tween(220)) + slideInVertically(tween(240)) { it / 28 }) togetherWith
                                fadeOut(tween(150))
                        },
                        label = "tab_transition",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    ) { dest ->
                        when (dest) {
                            TaraqqubDestination.LIVE -> LiveBoardScreen(
                                liveState = liveState,
                                profile = profile,
                                queueItems = queueItems,
                                onConnectLive = viewModel::connectLiveStream,
                                onDisconnect = viewModel::disconnectStream,
                                onStartOrResumeRound = viewModel::startOrResumeRound,
                                onPauseRound = viewModel::pauseRound,
                                onResetRound = viewModel::resetCurrentRound,
                                onCompleteAndAdvance = viewModel::completeRoundAndAdvance,
                                onNavigateToQueue = { currentDest = TaraqqubDestination.QUEUE },
                                onSelectDisplayMode = viewModel::setWinnerDisplayMode,
                                onSaveStreamBrand = viewModel::saveStreamBrand
                            )

                            TaraqqubDestination.QUEUE -> QueueScreen(
                                queueItems = queueItems,
                                activeIndex = liveState.activeQueueIndex,
                                privacyMaskEnabled = profile.privacyMaskInQueue,
                                onTogglePrivacyMask = { viewModel.updateToggleSetting("privacyMaskInQueue", it) },
                                onAddAnswer = viewModel::addQueueAnswer,
                                onAddBulkAnswers = viewModel::addBulkQueueAnswers,
                                onUpdateAnswer = viewModel::updateQueueAnswer,
                                onMoveItem = viewModel::moveQueueItem,
                                onDeleteItem = viewModel::deleteQueueItem,
                                onActivateItem = { idx ->
                                    viewModel.selectQueueIndex(idx)
                                    currentDest = TaraqqubDestination.LIVE
                                }
                            )

                            TaraqqubDestination.HISTORY -> HistoryScreen(
                                rounds = rounds,
                                onDeleteRound = viewModel::deleteRoundHistory
                            )

                            TaraqqubDestination.SETTINGS -> SettingsScreen(
                                profile = profile,
                                screenPrivacyEnabled = liveState.screenPrivacyEnabled,
                                isDeletingData = liveState.isDeletingAccountData,
                                initialApiKey = remember { viewModel.loadBridgeApiKey() },
                                onToggleSetting = viewModel::updateToggleSetting,
                                onToggleScreenPrivacy = viewModel::setScreenPrivacyEnabled,
                                onSaveConnectionSettings = viewModel::saveConnectionSettings,
                                onStartCalmSimulation = {
                                    viewModel.startSimulationStream(profile.tiktokUsername, burstMode = false)
                                    currentDest = TaraqqubDestination.LIVE
                                },
                                onStartBurstSimulation = {
                                    viewModel.startSimulationStream(profile.tiktokUsername, burstMode = true)
                                    currentDest = TaraqqubDestination.LIVE
                                },
                                onOpenDeveloperTikTok = { onOpenSafeHttpsUrl(profile.developerTiktokUrl) },
                                onSignOut = {
                                    viewModel.teardownBeforeSignOut()
                                    signOutUser(credentialManager, scope)
                                },
                                onDeleteAllData = {
                                    viewModel.deleteAllUserDataAndSignOut {
                                        signOutUser(credentialManager, scope)
                                    }
                                },
                                matchingOptions = liveState.matchingOptions,
                                onUpdateMatchingOptions = viewModel::updateMatchingOptions,
                                roundWinnerLimit = liveState.roundWinnerLimit,
                                onUpdateRoundWinnerLimit = viewModel::updateRoundWinnerLimit
                            )
                        }
                    }
                }

                // Airy Floating Pill Bottom Navigation Bar (Iraqi Lapis & Terracotta aesthetic)
                if (!useNavigationRail) {
                    FloatingPillBottomBar(
                        currentDest = currentDest,
                        onSelect = { currentDest = it },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(horizontal = 24.dp, vertical = 14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingPillBottomBar(
    currentDest: TaraqqubDestination,
    onSelect: (TaraqqubDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(62.dp)
            .shadow(
                elevation = 14.dp,
                shape = CircleShape,
                ambientColor = PalmEmerald.copy(alpha = 0.18f),
                spotColor = PalmEmerald.copy(alpha = 0.18f)
            ),
        shape = CircleShape,
        color = SurfaceIvory.copy(alpha = 0.98f),
        border = BorderStroke(1.dp, SandBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TaraqqubDestination.entries.forEach { dest ->
                val selected = currentDest == dest
                val bgColor by animateColorAsState(
                    targetValue = if (selected) CamelGoldSoft else Color.Transparent,
                    animationSpec = tween(220),
                    label = "pill_bg"
                )
                val iconTint by animateColorAsState(
                    targetValue = if (selected) CamelGoldDeep else PalmEmerald.copy(alpha = 0.62f),
                    animationSpec = tween(200),
                    label = "pill_tint"
                )
                val iconScale by animateFloatAsState(
                    targetValue = if (selected) 1.08f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "pill_scale"
                )
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(bgColor)
                        .clickable { onSelect(dest) }
                        .testTag(dest.routeTag),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = dest.label,
                        tint = iconTint,
                        modifier = Modifier
                            .size(24.dp)
                            .graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            }
                    )
                }
            }
        }
    }
}

@Composable
private fun FirebaseNotConfiguredScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AlabasterCanvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
            color = SurfaceIvory,
            border = BorderStroke(1.dp, SandBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(CamelGoldSoft, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = null,
                        tint = CamelGoldDeep,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    text = "إعداد Firebase غير مكتمل",
                    style = MaterialTheme.typography.titleLarge,
                    color = EspressoInk,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "تم بناء هذه النسخة دون ملف google-services.json. لتفعيل تسجيل الدخول ومزامنة السحابة، أضف ملف الإعدادات الرسمي من مشروع Firebase إلى المجلد app/ ثم أعد البناء.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = UmberSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "لم تُستخدم أي مفاتيح وهمية حفاظاً على أمان التطبيق.",
                    style = MaterialTheme.typography.bodySmall,
                    color = PalmEmerald,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

