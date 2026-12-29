package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.firestore.TaraqqubRepository
import com.example.data.model.RoundHistory
import com.example.data.model.RoundMode
import com.example.data.model.UserProfile
import com.example.domain.ArabicMatchingOptions
import com.example.domain.ArabicNormalizer
import com.example.domain.FastestAnswerStat
import com.example.domain.RoundAnalytics
import com.example.domain.TopAnswererStat
import com.example.ui.components.DeveloperAttributionFooter
import com.example.ui.components.RankNumberBadge
import com.example.ui.components.TaraqqubTactileButton
import com.example.ui.components.formatDeltaSeconds
import com.example.ui.theme.AlabasterCanvas
import com.example.ui.theme.CamelGold
import com.example.ui.theme.CamelGoldDeep
import com.example.ui.theme.CamelGoldSoft
import com.example.ui.theme.DividerSand
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.LiveCrimsonSoft
import com.example.ui.theme.OchreSoft
import com.example.ui.theme.OchreWarning
import com.example.ui.theme.OnEmerald
import com.example.ui.theme.PalmEmerald
import com.example.ui.theme.PalmEmeraldSoft
import com.example.ui.theme.ReadexProFont
import com.example.ui.theme.SandBorder
import com.example.ui.theme.SandstoneMuted
import com.example.ui.theme.SurfaceIvory
import com.example.ui.theme.UmberSecondary
import kotlinx.coroutines.delay

@Composable
fun HistoryScreen(
    rounds: List<RoundHistory>,
    onDeleteRound: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Live ticker so expired rounds (>30 min) disappear immediately even while screen stays open
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            nowMs = System.currentTimeMillis()
        }
    }

    val visibleRounds = remember(rounds, nowMs) {
        val cutoff = nowMs - TaraqqubRepository.ROUND_TTL_MS
        rounds.filter { round ->
            val createdMs = round.createdAt?.toDate()?.time ?: nowMs
            createdMs >= cutoff
        }
    }
    val analytics = remember(visibleRounds) { RoundAnalytics.compute(visibleRounds, limit = 5) }
    var showAnalytics by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AlabasterCanvas)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "سجل الأسئلة",
                style = MaterialTheme.typography.displaySmall,
                color = EspressoInk
            )
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SurfaceIvory,
                border = BorderStroke(1.dp, SandBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val tabs = listOf(false to "السجل", true to "التحليلات")
                    tabs.forEach { (isAnalyticsTab, label) ->
                        val selected = showAnalytics == isAnalyticsTab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (selected) PalmEmerald else Color.Transparent,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { showAnalytics = isAnalyticsTab }
                                .padding(vertical = 11.dp)
                                .testTag(if (isAnalyticsTab) "history_tab_analytics" else "history_tab_list"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) OnEmerald else UmberSecondary,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        if (showAnalytics) {
            if (analytics.isEmpty) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = SurfaceIvory,
                        border = BorderStroke(1.dp, SandBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = CamelGold, modifier = Modifier.size(36.dp))
                            Text("لا توجد بيانات بعد", style = MaterialTheme.typography.titleLarge, color = EspressoInk)
                        }
                    }
                }
            } else {
                item {
                    TopAnswerersCard(stats = analytics.topAnswerers)
                }
                item {
                    FastestAnswersCard(stats = analytics.fastestAnswers)
                }
            }
        } else if (visibleRounds.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = SurfaceIvory,
                    border = BorderStroke(1.dp, SandBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.History, contentDescription = null, tint = CamelGold, modifier = Modifier.size(36.dp))
                        Text("لا توجد أسئلة محفوظة", style = MaterialTheme.typography.titleLarge, color = EspressoInk)
                    }
                }
            }
        } else {
            items(visibleRounds, key = { it.id }) { round ->
                val isSim = round.parsedMode == RoundMode.SIMULATION
                val winners = round.parsedWinners()
                val createdMs = round.createdAt?.toDate()?.time ?: nowMs
                val remainingMinutes = (((createdMs + TaraqqubRepository.ROUND_TTL_MS) - nowMs) / 60_000L)
                    .coerceIn(1L, 30L)

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem(),
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceIvory,
                    border = BorderStroke(1.dp, SandBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(round.promptLabel.ifBlank { "سؤال مكتمل" }, style = MaterialTheme.typography.titleMedium, color = EspressoInk)
                                Text(
                                    text = "$remainingMinutes دقيقة متبقية",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SandstoneMuted
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (isSim) OchreSoft else LiveCrimsonSoft
                                ) {
                                    Text(
                                        text = if (isSim) "تجربة" else "مباشر",
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSim) OchreWarning else LiveCrimson
                                    )
                                }
                                IconButton(onClick = { onDeleteRound(round.id) }) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف السؤال", tint = SandstoneMuted)
                                }
                            }
                        }

                        HorizontalDivider(color = DividerSand)

                        if (winners.isEmpty()) {
                            Text("لم يُسجّل فائزون", style = MaterialTheme.typography.bodySmall, color = SandstoneMuted)
                        } else {
                            winners.take(5).forEach { w ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.EmojiEvents,
                                            contentDescription = null,
                                            tint = if (w.rank == 1L) CamelGold else PalmEmerald,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "#${w.rank}",
                                            style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr),
                                            color = EspressoInk,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "@${w.username.trimStart('@')}",
                                            style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr),
                                            color = EspressoInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = formatDeltaSeconds(w.deltaMs),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CamelGoldDeep,
                                        fontFamily = ReadexProFont,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopAnswerersCard(stats: List<TopAnswererStat>) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("analytics_top_answerers_card"),
        shape = RoundedCornerShape(22.dp),
        color = SurfaceIvory,
        border = BorderStroke(1.dp, SandBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(CamelGoldSoft, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = CamelGoldDeep, modifier = Modifier.size(18.dp))
                }
                Text("أكثر 5 إجابةً", style = MaterialTheme.typography.titleLarge, color = EspressoInk)
            }

            HorizontalDivider(color = DividerSand)

            stats.forEachIndexed { idx, stat ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RankNumberBadge(rank = stat.rank, size = 28.dp)
                    Text(
                        text = "@${stat.username.trimStart('@')}",
                        style = MaterialTheme.typography.titleMedium.copy(textDirection = TextDirection.Ltr),
                        color = EspressoInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = CircleShape,
                        color = if (stat.rank == 1) CamelGoldSoft else PalmEmeraldSoft
                    ) {
                        Text(
                            text = "${stat.correctCount} إجابة",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (stat.rank == 1) CamelGoldDeep else PalmEmerald,
                            fontFamily = ReadexProFont,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (idx < stats.lastIndex) {
                    HorizontalDivider(color = DividerSand.copy(alpha = 0.65f))
                }
            }
        }
    }
}

@Composable
private fun FastestAnswersCard(stats: List<FastestAnswerStat>) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("analytics_fastest_card"),
        shape = RoundedCornerShape(22.dp),
        color = SurfaceIvory,
        border = BorderStroke(1.dp, SandBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(PalmEmeraldSoft, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Speed, contentDescription = null, tint = PalmEmerald, modifier = Modifier.size(18.dp))
                }
                Text("أسرع 5", style = MaterialTheme.typography.titleLarge, color = EspressoInk)
            }

            HorizontalDivider(color = DividerSand)

            stats.forEachIndexed { idx, stat ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RankNumberBadge(rank = stat.rank, size = 28.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "@${stat.username.trimStart('@')}",
                            style = MaterialTheme.typography.titleMedium.copy(textDirection = TextDirection.Ltr),
                            color = EspressoInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stat.questionLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = SandstoneMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = if (stat.rank == 1) CamelGoldSoft else PalmEmeraldSoft
                    ) {
                        Text(
                            text = formatDeltaSeconds(stat.deltaMs),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (stat.rank == 1) CamelGoldDeep else PalmEmerald,
                            fontFamily = ReadexProFont,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (idx < stats.lastIndex) {
                    HorizontalDivider(color = DividerSand.copy(alpha = 0.65f))
                }
            }
        }
    }
}

/**
 * Broadcast-safe Settings Screen:
 * - Visible area contains ONLY shareable display preferences, automatic multi-server status,
 *   and the featured Iraqi developer card with artwork.
 * - ALL personal/sensitive data (email, TikTok handle, relays, API key, sign out, delete data)
 *   is kept strictly hidden inside a collapsed expandable tab by default.
 */
@Composable
fun SettingsScreen(
    profile: UserProfile,
    screenPrivacyEnabled: Boolean,
    isDeletingData: Boolean,
    initialApiKey: String,
    onToggleSetting: (key: String, value: Boolean) -> Unit,
    onToggleScreenPrivacy: (Boolean) -> Unit,
    onSaveConnectionSettings: (tiktokUser: String, wssUrl: String, devUrl: String, apiKey: String) -> Unit,
    onStartCalmSimulation: () -> Unit,
    onStartBurstSimulation: () -> Unit,
    onOpenDeveloperTikTok: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAllData: () -> Unit,
    matchingOptions: ArabicMatchingOptions = ArabicMatchingOptions.DEFAULT_SMART,
    onUpdateMatchingOptions: (ArabicMatchingOptions) -> Unit = {},
    roundWinnerLimit: Int = 200,
    onUpdateRoundWinnerLimit: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var tiktokDraft by remember(profile.tiktokUsername) { mutableStateOf(profile.tiktokUsername) }
    var wssUrlDraft by remember(profile.wssBridgeUrl) { mutableStateOf(profile.wssBridgeUrl) }
    var apiKeyDraft by remember(initialApiKey) { mutableStateOf(initialApiKey) }
    var showApiKey by remember { mutableStateOf(false) }
    var showMatchingLabTab by remember { mutableStateOf(false) }
    var showTestsTab by remember { mutableStateOf(false) }
    var showPrivateTab by remember { mutableStateOf(false) }
    var showServerTab by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var ignoredWordsDraft by remember(matchingOptions.ignoredWords) {
        mutableStateOf(matchingOptions.ignoredWords.joinToString("، "))
    }
    var testerAnswerDraft by remember { mutableStateOf("بغداد | مدينة بغداد") }
    var testerCommentDraft by remember { mutableStateOf("الجواب: بغدااااد!") }
    val effectiveTesterOptions = remember(
        profile.smartArabicMatch,
        profile.equivalentDigits,
        profile.equivalentCommas,
        matchingOptions
    ) {
        if (profile.smartArabicMatch) {
            matchingOptions.copy(
                equivalentDigits = profile.equivalentDigits,
                equivalentCommas = profile.equivalentCommas
            )
        } else {
            ArabicMatchingOptions.EXACT
        }
    }
    val testerResult = remember(testerAnswerDraft, testerCommentDraft, effectiveTesterOptions) {
        val variants = testerAnswerDraft.split("|").map { it.trim() }.filter { it.isNotEmpty() }
        ArabicNormalizer.testMatch(variants, testerCommentDraft, effectiveTesterOptions)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AlabasterCanvas)
            .statusBarsPadding()
            .imePadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("الإعدادات", style = MaterialTheme.typography.displaySmall, color = EspressoInk)
        }

        // Shareable Automatic Multi-Server Speed Card (no URLs or keys shown)
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = PalmEmeraldSoft,
                border = BorderStroke(1.dp, PalmEmerald.copy(alpha = 0.16f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(PalmEmerald, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Speed,
                            contentDescription = null,
                            tint = OnEmerald,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "اختيار أسرع خادم تلقائياً",
                            style = MaterialTheme.typography.titleMedium,
                            color = PalmEmerald
                        )
                        Text(
                            text = "يفحص التطبيق عدة خوادم مشفّرة ويعتمد الأسرع فوراً",
                            style = MaterialTheme.typography.bodySmall,
                            color = UmberSecondary
                        )
                    }
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = PalmEmerald, modifier = Modifier.size(20.dp))
                }
            }
        }

        // Shareable Public Preferences
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = SurfaceIvory,
                border = BorderStroke(1.dp, SandBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("العرض والمطابقة", style = MaterialTheme.typography.titleLarge, color = EspressoInk)
                    ToggleRow(
                        title = "إظهار صور المتابعين",
                        subtitle = "أوقفها للسرعة القصوى في البثوث المزدحمة",
                        checked = profile.showAvatars,
                        onCheckedChange = { onToggleSetting("showAvatars", it) }
                    )
                    HorizontalDivider(color = DividerSand)
                    ToggleRow(
                        title = "مطابقة ذكية للعربية",
                        subtitle = "يتجاهل الهمزات والتشكيل والفرق بين ة وه",
                        checked = profile.smartArabicMatch,
                        onCheckedChange = { onToggleSetting("smartArabicMatch", it) }
                    )
                    HorizontalDivider(color = DividerSand)
                    ToggleRow(
                        title = "إخفاء الإجابات في الطابور",
                        subtitle = "يبقي الإجابات مخفية أثناء التجهيز",
                        checked = profile.privacyMaskInQueue,
                        onCheckedChange = { onToggleSetting("privacyMaskInQueue", it) }
                    )
                    HorizontalDivider(color = DividerSand)
                    ToggleRow(
                        title = "منع تصوير الشاشة",
                        subtitle = "يمنع لقطات وتسجيل شاشة التطبيق",
                        checked = screenPrivacyEnabled,
                        onCheckedChange = onToggleScreenPrivacy
                    )
                    HorizontalDivider(color = DividerSand)
                    ToggleRow(
                        title = "الانتقال التلقائي",
                        subtitle = "يجهّز السؤال التالي بعد الحفظ",
                        checked = profile.autoAdvanceQueue,
                        onCheckedChange = { onToggleSetting("autoAdvanceQueue", it) }
                    )
                }
            }
        }

        // Collapsible Granular Arabic Matching Rules & Deterministic Rule Tester (closed by default)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                shape = RoundedCornerShape(22.dp),
                color = SurfaceIvory,
                border = BorderStroke(1.dp, if (showMatchingLabTab) PalmEmerald.copy(alpha = 0.45f) else SandBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showMatchingLabTab = !showMatchingLabTab }
                            .padding(vertical = 2.dp)
                            .testTag("toggle_matching_rules_tab"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(PalmEmeraldSoft, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Tune, contentDescription = null, tint = PalmEmerald, modifier = Modifier.size(18.dp))
                            }
                            Column {
                                Text(
                                    text = "قواعد المطابقة المتقدمة وتجربتها",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = EspressoInk
                                )
                                Text(
                                    text = if (profile.smartArabicMatch) "مطابقة حتمية بدون ذكاء اصطناعي" else "المطابقة الذكية متوقفة — تُطبّق المطابقة الحرفية",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = UmberSecondary
                                )
                            }
                        }
                        Icon(
                            imageVector = if (showMatchingLabTab) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = "عرض قواعد المطابقة المتقدمة",
                            tint = UmberSecondary
                        )
                    }

                    AnimatedVisibility(
                        visible = showMatchingLabTab,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HorizontalDivider(color = DividerSand)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "الحد الأقصى للفائزين في الجولة",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = EspressoInk
                                )
                                Text(
                                    text = "يُغلق احتساب الفائزين تلقائياً بمجرد وصول العدد المطلوب ($roundWinnerLimit) لضمان العدالة.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = UmberSecondary
                                )
                                val presets = listOf(1, 3, 5, 10, 20, 50, 200)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    presets.forEach { preset ->
                                        val selected = roundWinnerLimit == preset
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .clickable { onUpdateRoundWinnerLimit(preset) }
                                                .testTag("winner_limit_preset_$preset"),
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (selected) PalmEmerald else PalmEmeraldSoft,
                                            border = BorderStroke(
                                                1.dp,
                                                if (selected) PalmEmerald else SandBorder
                                            )
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(vertical = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = preset.toString(),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (selected) OnEmerald else PalmEmerald,
                                                    fontFamily = ReadexProFont,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(color = DividerSand)
                            ToggleRow(
                                title = "توحيد الهمزات",
                                subtitle = "أ / إ / آ / ٱ ← ا ، ؤ ← و ، ئ ← ي",
                                checked = matchingOptions.ignoreHamza,
                                onCheckedChange = { onUpdateMatchingOptions(matchingOptions.copy(ignoreHamza = it)) }
                            )
                            HorizontalDivider(color = DividerSand)
                            ToggleRow(
                                title = "توحيد التاء المربوطة والألف المقصورة",
                                subtitle = "ة ← ه ، ى ← ي",
                                checked = matchingOptions.unifyTaaAndYa,
                                onCheckedChange = { onUpdateMatchingOptions(matchingOptions.copy(unifyTaaAndYa = it)) }
                            )
                            HorizontalDivider(color = DividerSand)
                            ToggleRow(
                                title = "تجاهل التشكيل والحركات",
                                subtitle = "يتجاهل الفتحة والضمة والكسرة والشدّة",
                                checked = matchingOptions.ignoreDiacritics,
                                onCheckedChange = { onUpdateMatchingOptions(matchingOptions.copy(ignoreDiacritics = it)) }
                            )
                            HorizontalDivider(color = DividerSand)
                            ToggleRow(
                                title = "تجاهل التطويل (الكشيدة)",
                                subtitle = "يزيل رمز التطويل (ـ) داخل الكلمة",
                                checked = matchingOptions.ignoreTatweel,
                                onCheckedChange = { onUpdateMatchingOptions(matchingOptions.copy(ignoreTatweel = it)) }
                            )
                            HorizontalDivider(color = DividerSand)
                            ToggleRow(
                                title = "ضغط الحروف المكرّرة (اختياري)",
                                subtitle = "يختصر 3 حروف متتالية أو أكثر مثل بغدااااد ← بغداد",
                                checked = matchingOptions.collapseElongation,
                                onCheckedChange = { onUpdateMatchingOptions(matchingOptions.copy(collapseElongation = it)) }
                            )
                            HorizontalDivider(color = DividerSand)
                            ToggleRow(
                                title = "تجاهل علامات الترقيم والنقاط",
                                subtitle = "يتجاهل النقاط وعلامات التعجّب والاستفهام",
                                checked = matchingOptions.ignorePunctuation,
                                onCheckedChange = { onUpdateMatchingOptions(matchingOptions.copy(ignorePunctuation = it)) }
                            )
                            HorizontalDivider(color = DividerSand)
                            ToggleRow(
                                title = "توحيد الفواصل (متزامن)",
                                subtitle = "يعامل الفاصلة العربية (، / ؛) مثل (, / ;)",
                                checked = profile.equivalentCommas,
                                onCheckedChange = { onToggleSetting("equivalentCommas", it) }
                            )
                            HorizontalDivider(color = DividerSand)
                            ToggleRow(
                                title = "توحيد الأرقام العربية والفارسية (متزامن)",
                                subtitle = "٠-٩ و ۰-۹ ← 0-9",
                                checked = profile.equivalentDigits,
                                onCheckedChange = { onToggleSetting("equivalentDigits", it) }
                            )
                            HorizontalDivider(color = DividerSand)
                            ToggleRow(
                                title = "إزالة الرمز @",
                                subtitle = "يتجاهل @ داخل تعليقات الإجابة",
                                checked = matchingOptions.stripAtSymbol,
                                onCheckedChange = { onUpdateMatchingOptions(matchingOptions.copy(stripAtSymbol = it)) }
                            )
                            HorizontalDivider(color = DividerSand)
                            ToggleRow(
                                title = "ضغط المسافات الزائدة",
                                subtitle = "يحوّل المسافات المتعددة إلى مسافة واحدة",
                                checked = matchingOptions.collapseWhitespace,
                                onCheckedChange = { onUpdateMatchingOptions(matchingOptions.copy(collapseWhitespace = it)) }
                            )

                            HorizontalDivider(color = DividerSand)
                            OutlinedTextField(
                                value = ignoredWordsDraft,
                                onValueChange = { ignoredWordsDraft = it.take(240) },
                                label = { Text("كلمات مستثناة اختيارية (افصل بفاصلة)") },
                                placeholder = { Text("مثال: الجواب، هو، هي") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PalmEmerald,
                                    unfocusedBorderColor = SandBorder
                                )
                            )
                            TaraqqubTactileButton(
                                text = "حفظ الكلمات المستثناة",
                                onClick = {
                                    onUpdateMatchingOptions(
                                        matchingOptions.copy(
                                            ignoredWords = ArabicNormalizer.parseIgnoredWords(ignoredWordsDraft)
                                        )
                                    )
                                },
                                leadingIcon = Icons.Filled.Save,
                                containerColor = PalmEmeraldSoft,
                                contentColor = PalmEmerald,
                                borderColor = PalmEmerald.copy(alpha = 0.35f),
                                height = 46.dp,
                                modifier = Modifier.testTag("save_ignored_words_button")
                            )

                            HorizontalDivider(color = DividerSand)
                            Text("اختبار القواعد الفوري", style = MaterialTheme.typography.titleMedium, color = EspressoInk)
                            OutlinedTextField(
                                value = testerAnswerDraft,
                                onValueChange = { testerAnswerDraft = it.take(240) },
                                label = { Text("الإجابات المقبولة (افصل بـ |)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PalmEmerald,
                                    unfocusedBorderColor = SandBorder
                                )
                            )
                            OutlinedTextField(
                                value = testerCommentDraft,
                                onValueChange = { testerCommentDraft = it.take(240) },
                                label = { Text("تعليق تجريبي من متابع") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PalmEmerald,
                                    unfocusedBorderColor = SandBorder
                                )
                            )
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (testerResult.matched) PalmEmeraldSoft else LiveCrimsonSoft,
                                border = BorderStroke(
                                    1.dp,
                                    if (testerResult.matched) PalmEmerald.copy(alpha = 0.3f) else LiveCrimson.copy(alpha = 0.3f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (testerResult.matched) {
                                            "مطابقة ✓ (${testerResult.matchedVariant.orEmpty()})"
                                        } else {
                                            "غير مطابقة ✗"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (testerResult.matched) PalmEmerald else LiveCrimson,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "التعليق بعد التطبيع: ${testerResult.normalizedComment.ifEmpty { "—" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = UmberSecondary
                                    )
                                    Text(
                                        text = "الإجابات بعد التطبيع: ${testerResult.normalizedVariants.joinToString(" | ").ifEmpty { "—" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = UmberSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Dedicated isolated tab for Simulation & Stress Tests (removed from main live sheet!)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                shape = RoundedCornerShape(22.dp),
                color = SurfaceIvory,
                border = BorderStroke(1.dp, if (showTestsTab) OchreWarning.copy(alpha = 0.55f) else SandBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showTestsTab = !showTestsTab }
                            .padding(vertical = 2.dp)
                            .testTag("toggle_test_tools_tab"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(OchreSoft, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Science, contentDescription = null, tint = OchreWarning, modifier = Modifier.size(18.dp))
                            }
                            Text(
                                text = "أدوات الاختبار والتجربة",
                                style = MaterialTheme.typography.titleMedium,
                                color = EspressoInk
                            )
                        }
                        Icon(
                            imageVector = if (showTestsTab) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = "عرض أدوات الاختبار",
                            tint = UmberSecondary
                        )
                    }

                    AnimatedVisibility(
                        visible = showTestsTab,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TaraqqubTactileButton(
                                text = "تجربة هادئة",
                                onClick = onStartCalmSimulation,
                                leadingIcon = Icons.Filled.Science,
                                containerColor = CamelGoldSoft,
                                contentColor = CamelGoldDeep,
                                borderColor = CamelGold.copy(alpha = 0.6f),
                                height = 50.dp,
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_start_simulation_button")
                            )

                            TaraqqubTactileButton(
                                text = "اختبار زخم",
                                onClick = onStartBurstSimulation,
                                leadingIcon = Icons.Filled.Bolt,
                                containerColor = PalmEmeraldSoft,
                                contentColor = PalmEmerald,
                                borderColor = PalmEmerald.copy(alpha = 0.35f),
                                height = 50.dp,
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_start_burst_simulation_button")
                            )
                        }
                    }
                }
            }
        }

        // Featured Iraqi Developer Card with generous full-width Arabic typography
        item {
            DeveloperAttributionFooter(
                onOpenTikTok = onOpenDeveloperTikTok,
                featured = true
            )
        }

        // Hidden Collapsed Private Account & Sensitive Tab (closed by default so nothing leaks on stream!)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                shape = RoundedCornerShape(22.dp),
                color = SurfaceIvory,
                border = BorderStroke(1.dp, if (showPrivateTab) CamelGold.copy(alpha = 0.6f) else SandBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showPrivateTab = !showPrivateTab }
                            .padding(vertical = 2.dp)
                            .testTag("toggle_private_settings_tab"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(CamelGoldSoft, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Lock, contentDescription = null, tint = CamelGoldDeep, modifier = Modifier.size(18.dp))
                            }
                            Column {
                                Text(
                                    text = "الحساب والخصوصية",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = EspressoInk
                                )
                                Text(
                                    text = if (showPrivateTab) "بيانات خاصة — أغلقها قبل مشاركة الشاشة" else "مخفي عن البث • اضغط للفتح",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (showPrivateTab) OchreWarning else UmberSecondary
                                )
                            }
                        }
                        Icon(
                            imageVector = if (showPrivateTab) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = if (showPrivateTab) "إخفاء البيانات الخاصة" else "إظهار البيانات الخاصة",
                            tint = UmberSecondary
                        )
                    }

                    AnimatedVisibility(
                        visible = showPrivateTab,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            HorizontalDivider(color = DividerSand)

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = PalmEmeraldSoft
                            ) {
                                Text(
                                    text = profile.email.ifBlank { "حساب Google موثّق" },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr),
                                    color = PalmEmerald
                                )
                            }

                            OutlinedTextField(
                                value = tiktokDraft,
                                onValueChange = { tiktokDraft = it.take(36) },
                                label = { Text("اسم حسابك على تيك توك") },
                                placeholder = {
                                    Text(
                                        "rabieealiraqi",
                                        style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr)
                                    )
                                },
                                textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                                leadingIcon = {
                                    Icon(Icons.Filled.AlternateEmail, contentDescription = null, tint = PalmEmerald)
                                },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PalmEmerald,
                                    unfocusedBorderColor = SandBorder
                                )
                            )

                            // Nested hidden advanced server override tab
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showServerTab = !showServerTab }
                                    .padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Filled.Tune, contentDescription = null, tint = SandstoneMuted, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "خوادم إضافية ومفتاح البث (اختياري)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = UmberSecondary
                                    )
                                }
                                Icon(
                                    imageVector = if (showServerTab) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = "عرض خيارات الخوادم",
                                    tint = SandstoneMuted
                                )
                            }

                            AnimatedVisibility(
                                visible = showServerTab,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = apiKeyDraft,
                                        onValueChange = { apiKeyDraft = it.take(240) },
                                        label = { Text("مفتاح خدمة البث (اختياري)") },
                                        leadingIcon = { Icon(Icons.Filled.Key, contentDescription = null, tint = CamelGoldDeep) },
                                        trailingIcon = {
                                            IconButton(onClick = { showApiKey = !showApiKey }) {
                                                Icon(
                                                    if (showApiKey) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                                    contentDescription = "إظهار أو إخفاء المفتاح"
                                                )
                                            }
                                        },
                                        visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PalmEmerald, unfocusedBorderColor = SandBorder)
                                    )
                                    OutlinedTextField(
                                        value = wssUrlDraft,
                                        onValueChange = { wssUrlDraft = it.take(240) },
                                        label = { Text("روابط خوادم إضافية (افصل بفاصلة)") },
                                        placeholder = {
                                            Text(
                                                "wss://relay1.example.com, wss://relay2.example.com",
                                                style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr)
                                            )
                                        },
                                        textStyle = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr),
                                        singleLine = false,
                                        maxLines = 2,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PalmEmerald, unfocusedBorderColor = SandBorder)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = OchreSoft
                                    ) {
                                        Text(
                                            text = "ملاحظة: قراءة تعليقات البث المباشر تعتمد على خوادم WSS وسيطة من طرف ثالث وليست واجهة رسمية عامة من TikTok؛ ويتم ترتيب وصول التعليقات حسب لحظة استلامها، بينما تُحفظ أوقات سجل الجولات بوقت خادم Firestore.",
                                            modifier = Modifier.padding(10.dp),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = UmberSecondary
                                        )
                                    }
                                }
                            }

                            TaraqqubTactileButton(
                                text = "حفظ الإعدادات",
                                onClick = {
                                    onSaveConnectionSettings(
                                        tiktokDraft,
                                        wssUrlDraft,
                                        UserProfile.DEFAULT_DEV_TIKTOK_URL,
                                        apiKeyDraft
                                    )
                                },
                                leadingIcon = Icons.Filled.Save,
                                containerColor = PalmEmerald,
                                contentColor = OnEmerald,
                                height = 50.dp,
                                modifier = Modifier.testTag("save_settings_button")
                            )

                            HorizontalDivider(color = DividerSand)

                            TaraqqubTactileButton(
                                text = "تسجيل الخروج",
                                onClick = onSignOut,
                                leadingIcon = Icons.AutoMirrored.Filled.Logout,
                                containerColor = SurfaceIvory,
                                contentColor = EspressoInk,
                                lipColor = Color(0xFFD9D1C0),
                                borderColor = SandBorder,
                                height = 50.dp,
                                modifier = Modifier.testTag("sign_out_button")
                            )

                            TaraqqubTactileButton(
                                text = if (isDeletingData) "جارٍ مسح البيانات..." else "حذف جميع بياناتي نهائياً",
                                onClick = { showDeleteConfirm = true },
                                leadingIcon = Icons.Filled.DeleteOutline,
                                enabled = !isDeletingData,
                                containerColor = LiveCrimsonSoft,
                                contentColor = LiveCrimson,
                                lipColor = LiveCrimson.copy(alpha = 0.25f),
                                borderColor = LiveCrimson.copy(alpha = 0.35f),
                                height = 50.dp,
                                modifier = Modifier.testTag("delete_all_data_button")
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = SurfaceIvory,
            title = {
                Text("حذف جميع البيانات نهائياً؟", style = MaterialTheme.typography.headlineSmall, color = EspressoInk)
            },
            text = {
                Text(
                    "سيتم حذف طابور الإجابات وسجل الجولات وبيانات حسابك نهائياً ثم تسجيل الخروج.",
                    style = MaterialTheme.typography.bodySmall,
                    color = UmberSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAllData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LiveCrimson, contentColor = OnEmerald),
                    modifier = Modifier.testTag("confirm_delete_all_data_button")
                ) {
                    Text("نعم، احذف نهائياً", style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("إلغاء", color = UmberSecondary)
                }
            }
        )
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = EspressoInk)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = UmberSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = OnEmerald, checkedTrackColor = PalmEmerald)
        )
    }
}
