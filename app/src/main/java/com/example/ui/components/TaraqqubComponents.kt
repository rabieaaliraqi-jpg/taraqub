package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.data.model.AnswerVisibilityState
import com.example.data.model.LiveConnectionStatus
import com.example.data.model.MatchedWinner
import com.example.ui.theme.CamelGold
import com.example.ui.theme.CamelGoldDeep
import com.example.ui.theme.CamelGoldGlow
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
import com.example.ui.theme.RankBronze
import com.example.ui.theme.RankBronzeSoft
import com.example.ui.theme.RankSilver
import com.example.ui.theme.RankSilverSoft
import com.example.ui.theme.ReadexProFont
import com.example.ui.theme.SandBorder
import com.example.ui.theme.SandstoneMuted
import com.example.ui.theme.SurfaceIvory
import com.example.ui.theme.SurfaceSand
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.ui.theme.UmberSecondary
import com.example.ui.theme.YearOfTheCamelFont

@Composable
fun LiveStatusBadge(
    status: LiveConnectionStatus,
    modifier: Modifier = Modifier,
    isReconnecting: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "live_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(tween(720), RepeatMode.Reverse),
        label = "pulse_alpha"
    )
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.15f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(720), RepeatMode.Reverse),
        label = "pulse_scale"
    )

    val (label, dotColor, bgColor) = when {
        status == LiveConnectionStatus.CONNECTED_LIVE -> Triple("مباشر", LiveCrimson, LiveCrimsonSoft)
        status == LiveConnectionStatus.CONNECTED_SIMULATION -> Triple("تجربة", OchreWarning, OchreSoft)
        status == LiveConnectionStatus.CONNECTING && isReconnecting -> Triple("إعادة ربط", OchreWarning, OchreSoft)
        status == LiveConnectionStatus.CONNECTING -> Triple("جارٍ الربط", PalmEmerald, PalmEmeraldSoft)
        status == LiveConnectionStatus.ERROR -> Triple("تنبيه", LiveCrimson, LiveCrimsonSoft)
        else -> Triple("غير متصل", UmberSecondary, SurfaceSand)
    }

    val isPulsing = status == LiveConnectionStatus.CONNECTED_LIVE ||
        status == LiveConnectionStatus.CONNECTED_SIMULATION ||
        status == LiveConnectionStatus.CONNECTING

    Surface(
        modifier = modifier,
        color = bgColor,
        shape = CircleShape,
        border = BorderStroke(1.dp, dotColor.copy(alpha = 0.30f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .graphicsLayer {
                        val s = if (isPulsing) pulseScale else 1f
                        scaleX = s
                        scaleY = s
                        alpha = if (isPulsing) pulseAlpha else 1f
                    }
                    .background(dotColor, CircleShape)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = dotColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Broadcast-Safe Answer Vault Card (Iraqi Midnight Lapis & Terracotta):
 * Smooth spring transitions, haptic feedback, and zero answer leaks until the host chooses to reveal.
 */
@Composable
fun BroadcastSafeAnswerCard(
    promptLabel: String,
    answers: List<String>,
    visibility: AnswerVisibilityState,
    roundIndexDisplay: String,
    onToggleReveal: () -> Unit,
    onPeekingChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var isPeekingPressed by remember { mutableStateOf(false) }

    val isVisible = visibility != AnswerVisibilityState.MASKED
    val borderColor by animateColorAsState(
        targetValue = when (visibility) {
            AnswerVisibilityState.MASKED -> CamelGold.copy(alpha = 0.55f)
            AnswerVisibilityState.PEEKING -> OchreWarning
            AnswerVisibilityState.REVEALED -> PalmEmerald
        },
        animationSpec = tween(260),
        label = "vault_border"
    )
    val badgeBg by animateColorAsState(
        targetValue = when (visibility) {
            AnswerVisibilityState.MASKED -> CamelGoldSoft
            AnswerVisibilityState.PEEKING -> OchreSoft
            AnswerVisibilityState.REVEALED -> PalmEmeraldSoft
        },
        animationSpec = tween(240),
        label = "vault_badge_bg"
    )
    val emblemScale by animateFloatAsState(
        targetValue = if (isVisible) 1.08f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "emblem_scale"
    )
    val peekButtonScale by animateFloatAsState(
        targetValue = if (isPeekingPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "peek_scale"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 10.dp,
                    shape = RoundedCornerShape(24.dp),
                    ambientColor = PalmEmerald.copy(alpha = 0.14f),
                    spotColor = PalmEmerald.copy(alpha = 0.12f)
                ),
            shape = RoundedCornerShape(24.dp),
            color = SurfaceIvory,
            border = BorderStroke(1.3.dp, borderColor)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = promptLabel.ifBlank { "الجولة الحالية" },
                        style = MaterialTheme.typography.titleMedium,
                        color = UmberSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = CircleShape,
                        color = CamelGoldSoft
                    ) {
                        Text(
                            text = roundIndexDisplay,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = CamelGoldDeep,
                            fontFamily = ReadexProFont,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Animated Lock / Eye emblem
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .graphicsLayer {
                            scaleX = emblemScale
                            scaleY = emblemScale
                        }
                        .background(badgeBg, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = isVisible,
                        transitionSpec = {
                            (scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn()) togetherWith
                                (scaleOut() + fadeOut())
                        },
                        label = "lock_icon_swap"
                    ) { visible ->
                        Icon(
                            imageVector = if (visible) Icons.Filled.Visibility else Icons.Filled.Lock,
                            contentDescription = if (visible) "الإجابة ظاهرة" else "الإجابة مخفية عن البث",
                            tint = when (visibility) {
                                AnswerVisibilityState.MASKED -> CamelGoldDeep
                                AnswerVisibilityState.PEEKING -> OchreWarning
                                AnswerVisibilityState.REVEALED -> PalmEmerald
                            },
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                AnimatedContent(
                    targetState = visibility,
                    transitionSpec = {
                        (fadeIn(tween(240)) + slideInVertically(tween(260)) { it / 5 }) togetherWith
                            fadeOut(tween(150))
                    },
                    label = "lapis_answer_transition"
                ) { state ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (answers.isEmpty()) {
                            Text(
                                text = "الطابور فارغ حالياً",
                                style = MaterialTheme.typography.headlineSmall,
                                color = EspressoInk
                            )
                            Text(
                                text = "أضف حتى 40 إجابة من تبويب الطابور",
                                style = MaterialTheme.typography.bodySmall,
                                color = UmberSecondary
                            )
                        } else if (state == AnswerVisibilityState.MASKED) {
                            Text(
                                text = "●  ●  ●  ●  ●  ●",
                                style = MaterialTheme.typography.headlineMedium,
                                color = EspressoInk.copy(alpha = 0.72f),
                                letterSpacing = 2.sp
                            )
                            Text(
                                text = "الإجابة مخفية عن البث المباشر",
                                style = MaterialTheme.typography.titleMedium,
                                color = EspressoInk
                            )
                            Text(
                                text = "${answers.size} صيغ إجابة معتمدة للمطابقة الفورية",
                                style = MaterialTheme.typography.bodySmall,
                                color = SandstoneMuted
                            )
                        } else {
                            Text(
                                text = answers.joinToString("  •  "),
                                style = MaterialTheme.typography.displaySmall,
                                color = if (state == AnswerVisibilityState.PEEKING) OchreWarning else PalmEmerald,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (state == AnswerVisibilityState.PEEKING) "معاينة سريعة — ارفع إصبعك للإخفاء" else "الإجابة ظاهرة الآن للمشتركين",
                                style = MaterialTheme.typography.bodySmall,
                                color = UmberSecondary
                            )
                        }
                    }
                }
            }
        }

        if (answers.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TaraqqubTactileButton(
                    text = if (visibility == AnswerVisibilityState.REVEALED) "إخفاء الإجابة" else "كشف الإجابة",
                    onClick = onToggleReveal,
                    leadingIcon = if (visibility == AnswerVisibilityState.REVEALED) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    containerColor = if (visibility == AnswerVisibilityState.REVEALED) SurfaceSand else PalmEmerald,
                    contentColor = if (visibility == AnswerVisibilityState.REVEALED) EspressoInk else OnEmerald,
                    borderColor = if (visibility == AnswerVisibilityState.REVEALED) SandBorder else Color.Transparent,
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("toggle_reveal_button")
                )

                // Tactile hold-to-peek terracotta button with physical depression + haptics
                val peekOffset by animateDpAsState(
                    targetValue = if (isPeekingPressed) 2.5.dp else 0.dp,
                    animationSpec = spring(stiffness = Spring.StiffnessHigh),
                    label = "peek_press_offset"
                )
                Box(
                    modifier = Modifier
                        .weight(0.7f)
                        .height(52.dp)
                        .testTag("peek_answer_button")
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    isPeekingPressed = true
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onPeekingChanged(true)
                                    tryAwaitRelease()
                                    isPeekingPressed = false
                                    onPeekingChanged(false)
                                }
                            )
                        }
                ) {
                    // Bottom physical lip
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(49.dp)
                            .align(Alignment.BottomCenter)
                            .background(CamelGoldDeep.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    )
                    // Pressed top face
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(49.dp)
                            .offset { IntOffset(0, peekOffset.roundToPx()) },
                        shape = RoundedCornerShape(14.dp),
                        color = CamelGoldSoft,
                        border = BorderStroke(1.2.dp, CamelGold.copy(alpha = 0.7f))
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "معاينة مؤقتة",
                                tint = CamelGoldDeep,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "معاينة",
                                style = MaterialTheme.typography.labelLarge,
                                color = CamelGoldDeep,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Showstopping 3-Column Iraqi Lapis & Terracotta Winner Podium with spring-animated pedestals.
 */
@Composable
fun HeritageWinnerPodium(
    winners: List<MatchedWinner>,
    showAvatars: Boolean,
    answerRevealed: Boolean,
    modifier: Modifier = Modifier
) {
    val first = winners.getOrNull(0)
    val second = winners.getOrNull(1)
    val third = winners.getOrNull(2)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = SurfaceIvory,
        border = BorderStroke(1.dp, SandBorder),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(top = 18.dp, bottom = 6.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PodiumColumn(
                    winner = second,
                    rank = 2,
                    showAvatars = showAvatars,
                    modifier = Modifier.weight(1f)
                )
                PodiumColumn(
                    winner = first,
                    rank = 1,
                    showAvatars = showAvatars,
                    modifier = Modifier.weight(1.14f)
                )
                PodiumColumn(
                    winner = third,
                    rank = 3,
                    showAvatars = showAvatars,
                    modifier = Modifier.weight(1f)
                )
            }

            if (winners.size > 3) {
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = DividerSand)
                winners.drop(3).take(12).forEachIndexed { idx, w ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RankNumberBadge(rank = w.rank, size = 28.dp)

                        if (showAvatars) {
                            SmallAvatar(w.avatarUrl, w.displayName, PalmEmerald, 30.dp)
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = w.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = EspressoInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Text(
                            text = formatDeltaSeconds(w.deltaFromStartMs),
                            style = MaterialTheme.typography.labelMedium,
                            color = CamelGoldDeep,
                            fontFamily = ReadexProFont,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (idx < winners.drop(3).take(12).lastIndex) {
                        HorizontalDivider(
                            color = DividerSand.copy(alpha = 0.7f),
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            } else {
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun PodiumColumn(
    winner: MatchedWinner?,
    rank: Int,
    showAvatars: Boolean,
    modifier: Modifier = Modifier
) {
    val isFirst = rank == 1
    val targetHeight = when {
        winner != null && isFirst -> 136.dp
        winner != null && rank == 2 -> 110.dp
        winner != null -> 98.dp
        isFirst -> 118.dp
        rank == 2 -> 98.dp
        else -> 90.dp
    }
    val animatedHeight by animateDpAsState(
        targetValue = targetHeight,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "pedestal_height_$rank"
    )
    val ringColor = when (rank) {
        1 -> CamelGold
        2 -> RankSilver
        else -> RankBronze
    }
    val pedestalBrush = when (rank) {
        1 -> Brush.verticalGradient(listOf(CamelGold, Color(0xFFBC4224)))
        2 -> Brush.verticalGradient(listOf(RankSilverSoft, Color(0xFFD5DCE6)))
        else -> Brush.verticalGradient(listOf(RankBronzeSoft, Color(0xFFE5CFC0)))
    }
    val avatarSize = if (isFirst) 58.dp else 46.dp

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.padding(bottom = 2.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            AnimatedContent(
                targetState = winner?.userId,
                transitionSpec = {
                    (scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn()) togetherWith
                        fadeOut(tween(120))
                },
                label = "avatar_pop_$rank"
            ) {
                Box(modifier = Modifier.padding(bottom = 10.dp)) {
                    if (showAvatars) {
                        SmallAvatar(
                            avatarUrl = winner?.avatarUrl.orEmpty(),
                            displayName = winner?.displayName ?: "",
                            ringColor = ringColor,
                            size = avatarSize
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(avatarSize)
                                .background(SurfaceIvory, CircleShape)
                                .border(2.5.dp, ringColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isFirst) {
                                Icon(
                                    Icons.Filled.EmojiEvents,
                                    contentDescription = "المركز الأول",
                                    tint = CamelGoldDeep,
                                    modifier = Modifier.size(26.dp)
                                )
                            } else {
                                Icon(
                                    Icons.Filled.Person,
                                    contentDescription = "المركز $rank",
                                    tint = ringColor,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
            // Crisp rank pill cleanly overlapping the bottom-center of the avatar (100% readable)
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .size(if (isFirst) 24.dp else 22.dp),
                shape = CircleShape,
                color = if (isFirst) CamelGold else if (rank == 2) PalmEmerald else CamelGoldDeep,
                border = BorderStroke(1.8.dp, SurfaceIvory),
                shadowElevation = 2.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "$rank",
                        fontFamily = ReadexProFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = if (isFirst) 12.sp else 11.sp,
                        color = OnEmerald,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(animatedHeight)
                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = if (isFirst) 10.dp else 18.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
                .background(pedestalBrush)
                .border(
                    width = if (isFirst) 1.dp else 0.6.dp,
                    color = ringColor.copy(alpha = 0.42f),
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = if (isFirst) 10.dp else 18.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
                )
                .padding(horizontal = 6.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            // Signature lapis dot echo of the official Taraqqub logo's top terracotta winner block
            if (isFirst) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 4.dp, end = 4.dp)
                        .size(12.dp)
                        .background(PalmEmerald, CircleShape)
                )
            }
            AnimatedContent(
                targetState = winner,
                transitionSpec = {
                    (fadeIn(tween(220)) + slideInVertically { it / 3 }) togetherWith fadeOut(tween(120))
                },
                label = "pedestal_text_$rank"
            ) { currentWinner ->
                if (currentWinner == null) {
                    Text(
                        text = "بانتظار...",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isFirst) OnEmerald.copy(alpha = 0.85f) else UmberSecondary.copy(alpha = 0.72f),
                        textAlign = TextAlign.Center
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = currentWinner.displayName,
                            style = if (isFirst) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isFirst) OnEmerald else EspressoInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                        Surface(
                            shape = CircleShape,
                            color = SurfaceIvory.copy(alpha = 0.94f)
                        ) {
                            Text(
                                text = formatDeltaSeconds(currentWinner.deltaFromStartMs),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isFirst) CamelGoldDeep else EspressoInk,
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

@Composable
private fun SmallAvatar(
    avatarUrl: String,
    displayName: String,
    ringColor: Color,
    size: androidx.compose.ui.unit.Dp
) {
    val context = LocalContext.current
    if (avatarUrl.startsWith("https://")) {
        val request = remember(avatarUrl) {
            ImageRequest.Builder(context)
                .data(avatarUrl)
                .crossfade(true)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .diskCachePolicy(CachePolicy.ENABLED)
                .size(128)
                .build()
        }
        AsyncImage(
            model = request,
            contentDescription = "صورة $displayName",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(SurfaceIvory)
                .border(2.5.dp, ringColor, CircleShape)
        )
    } else {
        Box(
            modifier = Modifier
                .size(size)
                .background(SurfaceSand, CircleShape)
                .border(2.5.dp, ringColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (displayName.isBlank()) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = null,
                    tint = SandstoneMuted,
                    modifier = Modifier.size(size * 0.55f)
                )
            } else {
                Text(
                    text = displayName.take(1),
                    style = MaterialTheme.typography.titleMedium,
                    color = EspressoInk
                )
            }
        }
    }
}

@Composable
fun DeveloperAttributionFooter(
    onOpenTikTok: () -> Unit,
    modifier: Modifier = Modifier,
    featured: Boolean = false
) {
    if (featured) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenTikTok)
                .testTag("developer_attribution_card"),
            shape = RoundedCornerShape(24.dp),
            color = PalmEmerald,
            border = BorderStroke(1.3.dp, CamelGold.copy(alpha = 0.55f)),
            shadowElevation = 6.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                PalmEmerald,
                                Color(0xFF132946),
                                PalmEmerald
                            )
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .shadow(6.dp, CircleShape)
                                .clip(CircleShape)
                                .border(2.2.dp, CamelGold, CircleShape)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_dev_rabiee_badge_1798051490312),
                                contentDescription = "شعار المطور ربيع العراقي",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "من تطوير ربيع العراقي",
                                style = MaterialTheme.typography.headlineSmall,
                                color = OnEmerald,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2
                            )
                            Text(
                                text = "الصفحة الرسمية على تيك توك",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnEmerald.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    TaraqqubTactileButton(
                        text = "فتح حساب تيك توك",
                        onClick = onOpenTikTok,
                        trailingIcon = Icons.AutoMirrored.Filled.OpenInNew,
                        containerColor = CamelGold,
                        contentColor = OnEmerald,
                        lipColor = Color(0xFF9F361C),
                        height = 50.dp,
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        modifier = Modifier.testTag("open_developer_tiktok_button")
                    )
                }
            }
        }
    } else {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenTikTok)
                .testTag("developer_attribution_card"),
            shape = RoundedCornerShape(20.dp),
            color = SurfaceIvory,
            border = BorderStroke(1.dp, SandBorder),
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .border(1.8.dp, CamelGold.copy(alpha = 0.85f), CircleShape)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_dev_rabiee_badge_1798051490312),
                            contentDescription = "شعار المطور ربيع العراقي",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "من تطوير ربيع العراقي",
                            style = MaterialTheme.typography.titleLarge,
                            color = PalmEmerald,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2
                        )
                        Text(
                            text = "حساب المطور على تيك توك",
                            style = MaterialTheme.typography.bodySmall,
                            color = UmberSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                TaraqqubTactileButton(
                    text = "فتح حساب تيك توك",
                    onClick = onOpenTikTok,
                    trailingIcon = Icons.AutoMirrored.Filled.OpenInNew,
                    containerColor = CamelGoldSoft,
                    contentColor = CamelGoldDeep,
                    borderColor = CamelGold.copy(alpha = 0.65f),
                    height = 48.dp,
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    modifier = Modifier.testTag("open_developer_tiktok_button")
                )
            }
        }
    }
}

/**
 * Tactile 3D physical button crafted for Taraqqub:
 * Features a crisp extruded bottom rim/lip that physically depresses on press with subtle haptics.
 */
@Composable
fun TaraqqubTactileButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    enabled: Boolean = true,
    containerColor: Color = PalmEmerald,
    contentColor: Color = OnEmerald,
    lipColor: Color? = null,
    borderColor: Color = Color.Transparent,
    height: Dp = 52.dp,
    lipHeight: Dp = 3.dp,
    cornerRadius: Dp = 14.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp),
    fillMaxWidth: Boolean = true
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) lipHeight - 0.5.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "tactile_press_offset"
    )
    val effectiveContainer = if (enabled) containerColor else SurfaceSand
    val effectiveContent = if (enabled) contentColor else SandstoneMuted
    val effectiveLip = when {
        !enabled -> SandBorder
        lipColor != null -> lipColor
        else -> lerp(containerColor, Color.Black, 0.28f)
    }
    val shape = RoundedCornerShape(cornerRadius)
    val faceHeight = (height - lipHeight).coerceAtLeast(42.dp)

    Box(
        modifier = modifier
            .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
            .height(height)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
    ) {
        // Solid physical bottom lip
        Box(
            modifier = Modifier
                .then(
                    if (fillMaxWidth) Modifier.fillMaxWidth().height(faceHeight).align(Alignment.BottomCenter)
                    else Modifier.matchParentSize().padding(top = lipHeight)
                )
                .background(effectiveLip, shape)
        )
        // Top clickable face with material ripple
        Surface(
            modifier = Modifier
                .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
                .height(faceHeight)
                .offset { IntOffset(0, pressOffset.roundToPx()) }
                .clip(shape),
            shape = shape,
            color = effectiveContainer,
            border = if (borderColor != Color.Transparent) BorderStroke(1.1.dp, borderColor) else null
        ) {
            Row(
                modifier = Modifier
                    .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
                    .height(faceHeight)
                    .padding(contentPadding),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = effectiveContent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = effectiveContent,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
                if (trailingIcon != null) {
                    Spacer(Modifier.width(5.dp))
                    Icon(
                        imageVector = trailingIcon,
                        contentDescription = null,
                        tint = effectiveContent,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}

/**
 * Tactile square physical icon button matching TaraqqubTactileButton height & depression feel.
 */
@Composable
fun TaraqqubTactileIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = SurfaceIvory,
    iconTint: Color = UmberSecondary,
    borderColor: Color = SandBorder,
    size: Dp = 52.dp,
    lipHeight: Dp = 3.dp,
    cornerRadius: Dp = 14.dp
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) lipHeight - 0.5.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "tactile_icon_offset"
    )
    val shape = RoundedCornerShape(cornerRadius)
    val faceHeight = (size - lipHeight).coerceAtLeast(42.dp)

    Box(
        modifier = modifier
            .size(width = size, height = size)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, radius = size / 2),
                enabled = enabled,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(faceHeight)
                .align(Alignment.BottomCenter)
                .background(lerp(containerColor, Color.Black, 0.16f), shape)
        )
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(faceHeight)
                .offset { IntOffset(0, pressOffset.roundToPx()) },
            shape = shape,
            color = containerColor,
            border = BorderStroke(1.1.dp, borderColor)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = if (enabled) iconTint else SandstoneMuted,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

fun formatQueueCounter(current: Int, total: Int = 40): String = "$current من $total"

fun formatDeltaSeconds(ms: Long): String {
    val safeMs = ms.coerceAtLeast(0L)
    return if (safeMs < 1000L) {
        "${safeMs}ms"
    } else {
        val sec = safeMs / 1000.0
        String.format(java.util.Locale.US, "%.2fs", sec)
    }
}
