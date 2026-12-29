package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.ui.theme.CamelGold
import com.example.ui.theme.LogoRibbonStageBackdrop
import com.example.ui.theme.OnEmerald
import com.example.ui.theme.PalmEmerald
import com.example.ui.theme.PalmEmeraldLight
import com.example.ui.theme.ReadexProFont
import kotlinx.coroutines.delay

/**
 * Animated Iraqi Midnight Lapis launch screen featuring the Taraqqub logo,
 * subtle terracotta aura, developer credit, and version number.
 * Tapping anywhere skips immediately.
 */
@Composable
fun TaraqqubSplashOverlay(
    visible: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(150)),
        exit = fadeOut(tween(420)),
        modifier = modifier.fillMaxSize()
    ) {
        var entered by remember { mutableStateOf(false) }

        val logoScale by animateFloatAsState(
            targetValue = if (entered) 1f else 0.62f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            ),
            label = "splash_logo_scale"
        )
        val logoAlpha by animateFloatAsState(
            targetValue = if (entered) 1f else 0f,
            animationSpec = tween(420),
            label = "splash_logo_alpha"
        )
        val titleOffsetY by animateFloatAsState(
            targetValue = if (entered) 0f else 18f,
            animationSpec = tween(520),
            label = "splash_title_offset"
        )

        val infiniteTransition = rememberInfiniteTransition(label = "splash_aura")
        val auraScale by infiniteTransition.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.12f,
            animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
            label = "aura_scale"
        )
        val auraAlpha by infiniteTransition.animateFloat(
            initialValue = 0.18f,
            targetValue = 0.42f,
            animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
            label = "aura_alpha"
        )

        val latestOnFinished by rememberUpdatedState(onFinished)
        LaunchedEffect(Unit) {
            entered = true
            delay(1550L)
            latestOnFinished()
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(PalmEmerald, Color(0xFF10243E), PalmEmeraldLight.copy(alpha = 0.96f))
                    )
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onFinished
                )
        ) {
            LogoRibbonStageBackdrop(
                accentColor = CamelGold,
                lineColor = OnEmerald,
                modifier = Modifier.matchParentSize()
            )

            // Centered animated logo & wordmark
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(164.dp)
                            .graphicsLayer {
                                scaleX = auraScale
                                scaleY = auraScale
                                alpha = auraAlpha
                            }
                            .background(
                                Brush.radialGradient(
                                    listOf(CamelGold.copy(alpha = 0.65f), Color.Transparent)
                                ),
                                CircleShape
                            )
                    )
                    Box(
                        modifier = Modifier
                            .size(116.dp)
                            .graphicsLayer {
                                scaleX = logoScale
                                scaleY = logoScale
                                alpha = logoAlpha
                            }
                            .shadow(
                                elevation = 24.dp,
                                shape = RoundedCornerShape(30.dp),
                                ambientColor = CamelGold.copy(alpha = 0.5f),
                                spotColor = CamelGold.copy(alpha = 0.5f)
                            )
                            .clip(RoundedCornerShape(30.dp))
                            .border(2.dp, CamelGold.copy(alpha = 0.8f), RoundedCornerShape(30.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.taraqqub_icon_fg),
                            contentDescription = "شعار ترقّب",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))

                Text(
                    text = "ترقّب",
                    style = MaterialTheme.typography.displayLarge,
                    color = OnEmerald,
                    modifier = Modifier
                        .graphicsLayer { alpha = logoAlpha }
                        .offset { IntOffset(0, titleOffsetY.dp.roundToPx()) }
                )
            }

            // Minimal bottom attribution & version
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 28.dp)
                    .graphicsLayer { alpha = logoAlpha },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "تطوير ربيع العراقي",
                    style = MaterialTheme.typography.titleMedium,
                    color = OnEmerald.copy(alpha = 0.90f)
                )
                Surface(
                    shape = CircleShape,
                    color = OnEmerald.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, CamelGold.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "الإصدار ${BuildConfig.VERSION_NAME}",
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = CamelGold,
                        fontFamily = ReadexProFont,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
