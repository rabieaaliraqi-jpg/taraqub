package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.attemptAutoSignIn
import com.example.auth.onGoogleSignInClicked
import com.example.domain.ArabicNormalizer
import com.example.ui.components.DeveloperAttributionFooter
import com.example.ui.components.TaraqqubTactileButton
import com.example.ui.theme.AlabasterCanvas
import com.example.ui.theme.CamelGold
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.LiveCrimsonSoft
import com.example.ui.theme.LogoRibbonStageBackdrop
import com.example.ui.theme.OnEmerald
import com.example.ui.theme.PalmEmerald
import com.example.ui.theme.PalmEmeraldLight
import com.example.ui.theme.SandBorder
import com.example.ui.theme.SandstoneMuted
import com.example.ui.theme.SurfaceIvory
import com.example.ui.theme.SurfaceSand
import com.example.ui.theme.UmberSecondary
import com.example.ui.theme.stageBottomArcShape

@Composable
fun AuthScreen(
    onAuthSuccess: (initialTiktokUsername: String) -> Unit,
    onOpenDeveloperTikTok: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var tiktokUsername by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { onAuthSuccess(tiktokUsername) },
            onUnauthenticated = {},
            scope = scope
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AlabasterCanvas)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Signature Midnight Tigris Lapis Hero Stage with sweeping Iraqi logo ribbon geometry
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(stageBottomArcShape(32.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(PalmEmerald, Color(0xFF10243E), PalmEmeraldLight.copy(alpha = 0.92f))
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
                    .padding(horizontal = 24.dp)
                    .padding(top = 28.dp, bottom = 58.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .shadow(20.dp, RoundedCornerShape(28.dp), ambientColor = CamelGold.copy(alpha = 0.45f), spotColor = CamelGold.copy(alpha = 0.4f))
                        .clip(RoundedCornerShape(28.dp))
                        .border(2.dp, CamelGold.copy(alpha = 0.72f), RoundedCornerShape(28.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.taraqqub_icon_fg),
                        contentDescription = "شعار تطبيق ترقّب",
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "ترقّب",
                        style = MaterialTheme.typography.displayLarge,
                        color = OnEmerald
                    )
                    Text(
                        text = "منصة مسابقات تيك توك لايف بأقصى سرعة وأعلى حماية للبث",
                        style = MaterialTheme.typography.bodyLarge,
                        color = OnEmerald.copy(alpha = 0.80f),
                        textAlign = TextAlign.Center
                    )
                }

                Row(
                    modifier = Modifier
                        .widthIn(max = 460.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StageFeaturePill(Icons.Filled.Bolt, "رصد لحظي", Modifier.weight(1f))
                    StageFeaturePill(Icons.Filled.Lock, "إخفاء الإجابة", Modifier.weight(1f))
                    StageFeaturePill(Icons.Filled.Shield, "توثيق Gmail", Modifier.weight(1f))
                }
            }
        }

        // Overlapping Floating Sign-in Card
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .offset(y = (-28).dp)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = SurfaceIvory,
                border = BorderStroke(1.dp, SandBorder),
                shadowElevation = 10.dp
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 6.dp, height = 22.dp)
                                .clip(CircleShape)
                                .background(CamelGold)
                        )
                        Text(
                            text = "تسجيل الدخول وبدء البث",
                            style = MaterialTheme.typography.headlineSmall,
                            color = EspressoInk
                        )
                    }

                    OutlinedTextField(
                        value = tiktokUsername,
                        onValueChange = { tiktokUsername = it.take(36) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_tiktok_username_input"),
                        label = { Text("اسم حسابك على تيك توك (اختياري)") },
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
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PalmEmerald,
                            unfocusedBorderColor = SandBorder,
                            focusedLabelColor = PalmEmerald,
                            unfocusedLabelColor = UmberSecondary,
                            cursorColor = PalmEmerald
                        )
                    )

                    if (isLoading) {
                        Button(
                            onClick = {},
                            enabled = false,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("google_signin_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                disabledContainerColor = PalmEmerald.copy(alpha = 0.85f),
                                disabledContentColor = OnEmerald
                            )
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = OnEmerald,
                                strokeWidth = 2.5.dp
                            )
                        }
                    } else {
                        TaraqqubTactileButton(
                            text = "الدخول بحساب Google",
                            onClick = {
                                errorMessage = null
                                isLoading = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isLoading = false
                                        val clean = ArabicNormalizer.sanitizeTikTokUsername(tiktokUsername)
                                        onAuthSuccess(clean)
                                    },
                                    onAuthError = { msg ->
                                        isLoading = false
                                        errorMessage = msg
                                    },
                                    scope = scope,
                                    onAuthCancelled = { isLoading = false }
                                )
                            },
                            leadingIcon = Icons.Filled.VerifiedUser,
                            containerColor = PalmEmerald,
                            contentColor = OnEmerald,
                            height = 56.dp,
                            modifier = Modifier.testTag("google_signin_button")
                        )
                    }

                    if (errorMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = LiveCrimsonSoft,
                            border = BorderStroke(1.dp, LiveCrimson.copy(alpha = 0.3f))
                        ) {
                            Text(
                                text = errorMessage ?: "",
                                modifier = Modifier.padding(12.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = LiveCrimson
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceSand.copy(alpha = 0.6f)
                    ) {
                        Text(
                            text = "حماية الحسابات: يُتحقّق من بريد Gmail (@gmail.com) الشخصي حصراً، وتُعزل بيانات كل مضيف بتشفير كامل.",
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = SandstoneMuted
                        )
                    }
                }
            }

            DeveloperAttributionFooter(onOpenTikTok = onOpenDeveloperTikTok)
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun StageFeaturePill(
    icon: ImageVector,
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = OnEmerald.copy(alpha = 0.09f),
        border = BorderStroke(1.dp, OnEmerald.copy(alpha = 0.18f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = CamelGold, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(4.dp))
            Text(text, style = MaterialTheme.typography.labelSmall, color = OnEmerald)
        }
    }
}
