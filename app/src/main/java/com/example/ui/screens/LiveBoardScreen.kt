package com.example.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.LiveConnectionStatus
import com.example.data.model.QueueItem
import com.example.data.model.UserProfile
import com.example.data.model.WinnerDisplayMode
import com.example.ui.components.LiveStatusBadge
import com.example.ui.components.TaraqqubTactileButton
import com.example.ui.components.TaraqqubTactileIconButton
import com.example.ui.components.WinnerModeSwitcher
import com.example.ui.components.WinnersShowcase
import com.example.ui.components.formatQueueCounter
import com.example.ui.state.LiveBoardState
import com.example.ui.theme.AlabasterCanvas
import com.example.ui.theme.CamelGold
import com.example.ui.theme.CamelGoldDeep
import com.example.ui.theme.CamelGoldSoft
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.LiveCrimsonSoft
import com.example.ui.theme.LogoRibbonStageBackdrop
import com.example.ui.theme.OchreSoft
import com.example.ui.theme.OchreWarning
import com.example.ui.theme.OnEmerald
import com.example.ui.theme.PalmEmerald
import com.example.ui.theme.PalmEmeraldLight
import com.example.ui.theme.PalmEmeraldSoft
import com.example.ui.theme.ReadexProFont
import com.example.ui.theme.SandBorder
import com.example.ui.theme.SurfaceIvory
import com.example.ui.theme.UmberSecondary
import com.example.ui.theme.stageBottomArcShape
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Pure, broadcast-safe Live Winners Board:
 * - Floating Midnight Lapis stage dedicated strictly to the customizable Stream Logo & Creator Name.
 * - Slim status bar uniting Question number & LiveStatusBadge with minimal vertical footprint.
 * - Multi-mode numbered Winners Showcase (Pyramid, Sequence, Champion, Grid).
 * - Speed/latency telemetry lives inside the Automatic Connection sheet; test modes live in Settings.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveBoardScreen(
    liveState: LiveBoardState,
    profile: UserProfile,
    queueItems: List<QueueItem>,
    onConnectLive: (String) -> Unit,
    onDisconnect: () -> Unit,
    onStartOrResumeRound: () -> Unit,
    onPauseRound: () -> Unit,
    onResetRound: () -> Unit,
    onCompleteAndAdvance: () -> Unit,
    onNavigateToQueue: () -> Unit,
    onSelectDisplayMode: (WinnerDisplayMode) -> Unit,
    onSaveStreamBrand: (name: String, logoPath: String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var usernameDraft by remember(profile.tiktokUsername, liveState.connectedUsername) {
        mutableStateOf(liveState.connectedUsername.ifBlank { profile.tiktokUsername })
    }
    var showConnectSheet by remember { mutableStateOf(false) }
    var showBrandSheet by remember { mutableStateOf(false) }

    val activeItem = remember(
        queueItems,
        liveState.activeQueueItemId,
        liveState.activeQueueItemInstanceId,
        liveState.activeQueueIndex
    ) {
        if (queueItems.isEmpty()) {
            null
        } else {
            val activeId = liveState.activeQueueItemId
            val activeInstance = liveState.activeQueueItemInstanceId?.trim() ?: ""
            if (activeId != null) {
                queueItems.firstOrNull {
                    it.id == activeId && it.itemInstanceId.trim() == activeInstance
                }
            } else {
                queueItems[liveState.activeQueueIndex.coerceIn(0, queueItems.lastIndex)]
            }
        }
    }
    val safeIndex = remember(queueItems, activeItem, liveState.activeQueueIndex) {
        if (queueItems.isEmpty()) 0
        else activeItem?.let { item -> queueItems.indexOfFirst { it.id == item.id }.takeIf { it >= 0 } }
            ?: liveState.activeQueueIndex.coerceIn(0, queueItems.lastIndex)
    }
    val isConnected = liveState.connectionStatus == LiveConnectionStatus.CONNECTED_LIVE ||
        liveState.connectionStatus == LiveConnectionStatus.CONNECTED_SIMULATION
    val isConnectingOrReconnecting = liveState.connectionStatus == LiveConnectionStatus.CONNECTING
    val logoFile = remember(liveState.streamLogoPath) {
        liveState.streamLogoPath.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AlabasterCanvas),
        contentPadding = PaddingValues(bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Floating Midnight Tigris Lapis Stage — dedicated to Customizable Stream Logo & Creator Name
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(stageBottomArcShape(28.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(PalmEmerald, Color(0xFF10243E), PalmEmeraldLight.copy(alpha = 0.94f))
                        )
                    )
            ) {
                LogoRibbonStageBackdrop(
                    accentColor = CamelGold,
                    lineColor = OnEmerald,
                    modifier = Modifier.matchParentSize()
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 18.dp)
                        .padding(top = 10.dp, bottom = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Compact dedicated app brand mark + connection button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.taraqqub_icon_fg),
                                contentDescription = "شعار ترقّب",
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(1.dp, CamelGold.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
                            )
                            Text(
                                text = "ترقّب",
                                style = MaterialTheme.typography.titleLarge,
                                color = OnEmerald.copy(alpha = 0.92f)
                            )
                        }

                        IconButton(
                            onClick = { showConnectSheet = true },
                            modifier = Modifier
                                .background(
                                    if (isConnected) CamelGold.copy(alpha = 0.30f) else OnEmerald.copy(alpha = 0.14f),
                                    CircleShape
                                )
                                .testTag("open_connect_sheet_button")
                        ) {
                            Icon(
                                imageVector = if (isConnected) Icons.Filled.Wifi else Icons.Filled.WifiOff,
                                contentDescription = "اتصال البث التلقائي",
                                tint = OnEmerald
                            )
                        }
                    }

                    // Customizable Stream Logo & Creator Nickname (tap to personalize)
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { showBrandSheet = true }
                            .padding(horizontal = 18.dp, vertical = 6.dp)
                            .testTag("customize_stream_brand_area"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            Box(
                                modifier = Modifier
                                    .size(86.dp)
                                    .shadow(14.dp, CircleShape, ambientColor = CamelGold.copy(alpha = 0.45f))
                                    .clip(CircleShape)
                                    .background(OnEmerald.copy(alpha = 0.08f))
                                    .border(2.4.dp, CamelGold.copy(alpha = 0.85f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (logoFile != null) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(context)
                                            .data(logoFile)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = "شعار البث",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Image(
                                        painter = painterResource(id = R.drawable.taraqqub_icon_fg),
                                        contentDescription = "شعار البث الافتراضي",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                            Surface(
                                modifier = Modifier.size(26.dp),
                                shape = CircleShape,
                                color = CamelGold,
                                border = BorderStroke(1.5.dp, PalmEmerald)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Edit,
                                        contentDescription = "تخصيص شعار واسم البث",
                                        tint = OnEmerald,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = liveState.streamBrandName.ifBlank { "اضغط لتخصيص اسم البث" },
                            style = if (liveState.streamBrandName.isNotBlank()) MaterialTheme.typography.headlineSmall
                            else MaterialTheme.typography.titleMedium,
                            color = if (liveState.streamBrandName.isNotBlank()) OnEmerald else OnEmerald.copy(alpha = 0.72f),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }

                    if (liveState.connectionStatus == LiveConnectionStatus.CONNECTED_SIMULATION) {
                        Surface(
                            shape = CircleShape,
                            color = OchreWarning.copy(alpha = 0.25f),
                            border = BorderStroke(1.dp, OchreWarning.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = if (liveState.simulationBurstMode) "اختبار ضغط محلي" else "وضع تجربة محلي",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = OnEmerald
                            )
                        }
                    } else if (liveState.isReconnecting) {
                        Surface(
                            shape = CircleShape,
                            color = OchreWarning.copy(alpha = 0.24f),
                            border = BorderStroke(1.dp, OchreWarning.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = liveState.connectionError ?: "إعادة ربط تلقائية...",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = OnEmerald,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Ultra-compact inline bar: Question number + LiveStatusBadge (minimal space!)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = SurfaceIvory,
                    border = BorderStroke(1.dp, SandBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (queueItems.isEmpty()) "السؤال" else {
                                activeItem?.promptLabel?.ifBlank { "السؤال ${safeIndex + 1}" } ?: "السؤال ${safeIndex + 1}"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = EspressoInk,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (queueItems.isEmpty()) formatQueueCounter(0, 40)
                            else formatQueueCounter(safeIndex + 1, queueItems.size),
                            style = MaterialTheme.typography.labelMedium,
                            color = CamelGoldDeep,
                            fontFamily = ReadexProFont,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (liveState.roundWinnerLimitReached) {
                        Surface(
                            shape = CircleShape,
                            color = CamelGoldSoft,
                            border = BorderStroke(1.dp, CamelGold.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = "اكتمل (${liveState.winners.size}/${liveState.roundWinnerLimit})",
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = CamelGoldDeep,
                                fontFamily = ReadexProFont,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    LiveStatusBadge(
                        status = liveState.connectionStatus,
                        isReconnecting = liveState.isReconnecting
                    )
                }
            }
        }

        // Winner Layout Mode Switcher (Pyramid / Sequence / Champion / Grid)
        item {
            WinnerModeSwitcher(
                selectedMode = liveState.winnerDisplayMode,
                onSelectMode = onSelectDisplayMode,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
        }

        // Main Numbered Winners Showcase
        item {
            WinnersShowcase(
                winners = liveState.winners,
                displayMode = liveState.winnerDisplayMode,
                showAvatars = profile.showAvatars,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
        }

        // Tactile Physical Broadcast Controls Dock
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TaraqqubTactileButton(
                    text = if (liveState.roundRunning) "إيقاف" else "بدء",
                    onClick = if (liveState.roundRunning) onPauseRound else onStartOrResumeRound,
                    leadingIcon = if (liveState.roundRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    containerColor = if (liveState.roundRunning) OchreSoft else PalmEmerald,
                    contentColor = if (liveState.roundRunning) OchreWarning else OnEmerald,
                    borderColor = if (liveState.roundRunning) OchreWarning.copy(alpha = 0.5f) else Color.Transparent,
                    height = 54.dp,
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1.05f)
                        .testTag("play_pause_round_button")
                )

                TaraqqubTactileIconButton(
                    icon = Icons.Filled.Refresh,
                    contentDescription = "تصفير السؤال",
                    onClick = onResetRound,
                    containerColor = SurfaceIvory,
                    iconTint = UmberSecondary,
                    borderColor = SandBorder,
                    size = 54.dp,
                    modifier = Modifier.testTag("reset_round_button")
                )

                TaraqqubTactileButton(
                    text = if (queueItems.isEmpty()) "الطابور" else "التالي",
                    onClick = if (queueItems.isEmpty()) onNavigateToQueue else onCompleteAndAdvance,
                    trailingIcon = Icons.AutoMirrored.Filled.NavigateNext,
                    enabled = !liveState.isSavingRound,
                    containerColor = SurfaceIvory,
                    contentColor = EspressoInk,
                    lipColor = Color(0xFFD9D1C0),
                    borderColor = SandBorder,
                    height = 54.dp,
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1.05f)
                        .testTag("next_queue_button")
                )
            }
        }
    }

    // Automatic Connection Modal Bottom Sheet (Speed & Latency live here; tests moved to Settings!)
    if (showConnectSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var handleValidationError by remember { mutableStateOf<String?>(null) }
        ModalBottomSheet(
            onDismissRequest = { showConnectSheet = false },
            sheetState = sheetState,
            containerColor = SurfaceIvory,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "اتصال البث التلقائي",
                        style = MaterialTheme.typography.headlineSmall,
                        color = EspressoInk,
                        modifier = Modifier.weight(1f)
                    )
                    if (isConnected || isConnectingOrReconnecting) {
                        IconButton(
                            onClick = {
                                onDisconnect()
                                showConnectSheet = false
                            },
                            modifier = Modifier
                                .background(LiveCrimsonSoft, CircleShape)
                                .testTag("disconnect_stream_button")
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "قطع الاتصال", tint = LiveCrimson)
                        }
                    }
                }

                // Speed & Relay Telemetry Strip (moved here from main screen!)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = PalmEmeraldSoft,
                    border = BorderStroke(1.dp, PalmEmerald.copy(alpha = 0.18f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Speed, contentDescription = null, tint = PalmEmerald, modifier = Modifier.size(18.dp))
                            Text(
                                text = when {
                                    isConnected && liveState.activeRelayLabel.isNotBlank() -> liveState.activeRelayLabel
                                    liveState.isReconnecting -> "إعادة اختيار الأسرع..."
                                    else -> "جاهز لاختيار أسرع خادم"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = PalmEmerald
                            )
                        }
                        Text(
                            text = when {
                                liveState.commentsPerSecond > 0 -> "${liveState.commentsPerSecond} تعليق/ث"
                                liveState.activeRelayLatencyMs > 0L -> "${liveState.activeRelayLatencyMs}ms"
                                else -> "تلقائي"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = CamelGoldDeep,
                            fontFamily = ReadexProFont,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                OutlinedTextField(
                    value = usernameDraft,
                    onValueChange = {
                        usernameDraft = it.take(36)
                        handleValidationError = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("live_tiktok_handle_input"),
                    label = { Text("يوزر تيك توك للبث") },
                    placeholder = {
                        Text(
                            "rabieealiraqi",
                            style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr)
                        )
                    },
                    isError = handleValidationError != null,
                    supportingText = handleValidationError?.let { msg -> { Text(msg, color = LiveCrimson) } },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                    leadingIcon = {
                        Icon(Icons.Filled.AlternateEmail, contentDescription = null, tint = PalmEmerald)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PalmEmerald,
                        unfocusedBorderColor = SandBorder,
                        focusedLabelColor = PalmEmerald,
                        cursorColor = PalmEmerald
                    )
                )

                TaraqqubTactileButton(
                    text = "اتصال تلقائي بأسرع خادم",
                    onClick = {
                        val cleanUser = com.example.domain.ArabicNormalizer.sanitizeTikTokUsername(usernameDraft)
                        if (!com.example.domain.ArabicNormalizer.isValidTikTokUsername(cleanUser)) {
                            handleValidationError = "اكتب اسم حساب تيك توك صحيحاً (بدون فراغات أو رموز غير مسموحة)"
                        } else {
                            handleValidationError = null
                            onConnectLive(cleanUser)
                            showConnectSheet = false
                        }
                    },
                    leadingIcon = Icons.Filled.Wifi,
                    containerColor = PalmEmerald,
                    contentColor = OnEmerald,
                    height = 52.dp,
                    modifier = Modifier.testTag("connect_live_button")
                )

                if (liveState.connectionError != null) {
                    val isSoftReconnect = liveState.isReconnecting
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSoftReconnect) OchreSoft else LiveCrimsonSoft,
                        border = BorderStroke(
                            1.dp,
                            if (isSoftReconnect) OchreWarning.copy(alpha = 0.35f) else LiveCrimson.copy(alpha = 0.25f)
                        )
                    ) {
                        Text(
                            text = liveState.connectionError,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isSoftReconnect) OchreWarning else LiveCrimson
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
            }
        }
    }

    // Customizable Stream Logo & Creator Name Bottom Sheet (Zero-permission Android Photo Picker)
    if (showBrandSheet) {
        var nameDraft by remember(liveState.streamBrandName) { mutableStateOf(liveState.streamBrandName) }
        var pendingLogoPath by remember(liveState.streamLogoPath) { mutableStateOf<String?>(null) }
        var resetLogo by remember { mutableStateOf(false) }

        val previewFile = remember(pendingLogoPath, liveState.streamLogoPath, resetLogo) {
            when {
                resetLogo -> null
                !pendingLogoPath.isNullOrBlank() -> File(pendingLogoPath!!).takeIf { it.exists() }
                liveState.streamLogoPath.isNotBlank() -> File(liveState.streamLogoPath).takeIf { it.exists() }
                else -> null
            }
        }

        val photoPickerLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri: Uri? ->
            if (uri != null) {
                scope.launch {
                    val savedPath = copyImageUriToInternalStorage(context, uri)
                    if (savedPath != null) {
                        pendingLogoPath?.let { oldTemp ->
                            if (oldTemp != liveState.streamLogoPath && oldTemp != savedPath) {
                                runCatching { File(oldTemp).delete() }
                            }
                        }
                        pendingLogoPath = savedPath
                        resetLogo = false
                    }
                }
            }
        }

        ModalBottomSheet(
            onDismissRequest = {
                pendingLogoPath?.let { temp ->
                    if (temp != liveState.streamLogoPath) {
                        runCatching { File(temp).delete() }
                    }
                }
                showBrandSheet = false
            },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceIvory,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "تخصيص واجهة البث",
                    style = MaterialTheme.typography.headlineSmall,
                    color = EspressoInk,
                    modifier = Modifier.fillMaxWidth()
                )

                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(PalmEmeraldSoft)
                        .border(2.dp, CamelGold, CircleShape)
                        .clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (previewFile != null) {
                        AsyncImage(
                            model = previewFile,
                            contentDescription = "معاينة الشعار",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.taraqqub_icon_fg),
                            contentDescription = "الشعار الافتراضي",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TaraqqubTactileButton(
                        text = "اختيار صورة",
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        leadingIcon = Icons.Filled.AddPhotoAlternate,
                        containerColor = CamelGoldSoft,
                        contentColor = CamelGoldDeep,
                        borderColor = CamelGold.copy(alpha = 0.6f),
                        height = 46.dp,
                        fillMaxWidth = false,
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        modifier = Modifier.testTag("pick_stream_logo_button")
                    )

                    if (previewFile != null) {
                        TextButton(
                            onClick = {
                                pendingLogoPath?.let { temp ->
                                    if (temp != liveState.streamLogoPath) {
                                        runCatching { File(temp).delete() }
                                    }
                                }
                                pendingLogoPath = null
                                resetLogo = true
                            },
                            modifier = Modifier.height(46.dp)
                        ) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = LiveCrimson, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(4.dp))
                            Text("إزالة", color = LiveCrimson)
                        }
                    }
                }

                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = { nameDraft = it.take(36) },
                    label = { Text("اسم مبدع البث") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("stream_brand_name_input"),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PalmEmerald,
                        unfocusedBorderColor = SandBorder,
                        focusedLabelColor = PalmEmerald
                    )
                )

                TaraqqubTactileButton(
                    text = "حفظ",
                    onClick = {
                        val finalLogo = when {
                            resetLogo -> ""
                            pendingLogoPath != null -> pendingLogoPath
                            else -> null
                        }
                        onSaveStreamBrand(nameDraft, finalLogo)
                        showBrandSheet = false
                    },
                    containerColor = PalmEmerald,
                    contentColor = OnEmerald,
                    height = 50.dp,
                    modifier = Modifier.testTag("save_stream_brand_button")
                )
            }
        }
    }
}

private suspend fun copyImageUriToInternalStorage(context: Context, uri: Uri): String? =
    withContext(Dispatchers.IO) {
        runCatching {
            val destFile = File(context.filesDir, "stream_logo_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null
            destFile.absolutePath
        }.getOrNull()
    }
