package com.example.ui.screens

import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.BrandConfig
import com.example.ui.components.QaribuFullLogo
import com.example.ui.theme.Manrope
import com.example.ui.theme.PlusJakartaSans
import com.example.ui.theme.QaribuBurgundy
import com.example.ui.theme.QaribuCoral
import com.example.ui.theme.QaribuMint
import com.example.ui.theme.QaribuThemeTokens
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Stage 1: Initial Loading Screen
 * Displayed immediately while Room vault & DataStore preferences bootstrap.
 */
@Composable
fun InitialLoadingScreen(
    progress: Float,
    statusText: String,
    modifier: Modifier = Modifier
) {
    val ext = QaribuThemeTokens.colors
    val primary = MaterialTheme.colorScheme.primary
    val bg = MaterialTheme.colorScheme.background

    val smoothProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0.05f, 1f),
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "loading_progress"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "loading_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.16f,
        targetValue = 0.36f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    val logoRes = if (ext.isDark) R.drawable.qaribu_logo_mark_badge else R.drawable.qaribu_logo_mark

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bg)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(primary.copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.44f),
                        radius = size.minDimension * 0.65f
                    ),
                    radius = size.minDimension * 0.65f,
                    center = Offset(size.width * 0.5f, size.height * 0.44f)
                )
            }
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("initial_loading_screen")
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Centered Spiral Q Mark with soft breathing halo
            Box(
                modifier = Modifier.size(144.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = QaribuCoral.copy(alpha = pulseAlpha * 0.55f),
                        radius = (size.minDimension * 0.46f) * pulseScale,
                        style = Stroke(width = 1.6.dp.toPx())
                    )
                    drawCircle(
                        color = primary.copy(alpha = pulseAlpha * 0.38f),
                        radius = (size.minDimension * 0.38f) * pulseScale
                    )
                }
                Image(
                    painter = painterResource(logoRes),
                    contentDescription = "QaribuChat Loading Mark",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(84.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Refined rounded progress track
            Box(
                modifier = Modifier
                    .width(210.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(ext.border.copy(alpha = 0.85f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(smoothProgress)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(primary, QaribuCoral)
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Animated status line
            AnimatedContent(
                targetState = statusText,
                transitionSpec = {
                    fadeIn(tween(240)) togetherWith fadeOut(tween(180))
                },
                label = "loading_status_text"
            ) { text ->
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.2.sp
                    ),
                    textAlign = TextAlign.Center
                )
            }
        }

        // Bottom Brand Attribution
        BrandAttributionFooter(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp)
        )
    }
}

/**
 * Stage 2: Animated Splash Screen
 * Spring logo reveal with concentric wave ripples, horizontal QaribuChat wordmark,
 * bouncing coral dots, and "from QaribuTech by Johns Leonel" pinned at the bottom.
 */
@Composable
fun AnimatedSplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val reducedMotion = remember {
        try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        } catch (_: Exception) {
            false
        }
    }

    val ext = QaribuThemeTokens.colors
    val primary = MaterialTheme.colorScheme.primary
    val bg = MaterialTheme.colorScheme.background

    val emblemScale = remember { Animatable(if (reducedMotion) 1f else 0.52f) }
    val emblemAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val emblemShiftY = remember { Animatable(if (reducedMotion) -8f else 20f) }
    val ring1Progress = remember { Animatable(0f) }
    val ring2Progress = remember { Animatable(0f) }
    val wordmarkAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val wordmarkOffsetY = remember { Animatable(if (reducedMotion) 0f else 18f) }
    val taglineAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val footerAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }

    val infinite = rememberInfiniteTransition(label = "splash_dots")
    val dotPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1050, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dot_phase"
    )
    val auraDrift by infinite.animateFloat(
        initialValue = -14f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura_drift"
    )

    LaunchedEffect(Unit) {
        if (reducedMotion) {
            delay(1300)
            onFinished()
            return@LaunchedEffect
        }

        // Beat 1: Emblem pop-in & expanding encrypted ripple rings
        launch {
            emblemAlpha.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
        }
        launch {
            emblemScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
            )
        }
        launch {
            ring1Progress.animateTo(1f, tween(950, easing = FastOutSlowInEasing))
        }
        launch {
            delay(180)
            ring2Progress.animateTo(1f, tween(950, easing = FastOutSlowInEasing))
        }
        launch {
            footerAlpha.animateTo(1f, tween(600, easing = FastOutSlowInEasing))
        }

        // Beat 2: Gently lift emblem & reveal full QaribuChat logo
        delay(340)
        launch {
            emblemShiftY.animateTo(-6f, spring(stiffness = Spring.StiffnessLow))
        }
        launch {
            wordmarkAlpha.animateTo(1f, tween(480, easing = FastOutSlowInEasing))
        }
        launch {
            wordmarkOffsetY.animateTo(0f, spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow))
        }

        // Beat 3: Tagline & rhythmic coral dots settle in
        delay(320)
        taglineAlpha.animateTo(1f, tween(420, easing = FastOutSlowInEasing))

        // Hold for a refined beat so the user admires the reveal & attribution
        delay(1350)
        onFinished()
    }

    val logoMarkRes = if (ext.isDark) R.drawable.qaribu_logo_mark_badge else R.drawable.qaribu_logo_mark

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bg)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onFinished() }
            .drawBehind {
                // Soft editorial ambient washes inspired by QaribuTech brand identity
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(QaribuBurgundy.copy(alpha = if (ext.isDark) 0.28f else 0.10f), Color.Transparent),
                        center = Offset(size.width * 0.15f, size.height * 0.18f + auraDrift),
                        radius = size.width * 0.72f
                    ),
                    radius = size.width * 0.72f,
                    center = Offset(size.width * 0.15f, size.height * 0.18f + auraDrift)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(QaribuCoral.copy(alpha = if (ext.isDark) 0.18f else 0.13f), Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.78f - auraDrift),
                        radius = size.width * 0.68f
                    ),
                    radius = size.width * 0.68f,
                    center = Offset(size.width * 0.88f, size.height * 0.78f - auraDrift)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(QaribuMint.copy(alpha = if (ext.isDark) 0.08f else 0.16f), Color.Transparent),
                        center = Offset(size.width * 0.82f, size.height * 0.16f),
                        radius = size.width * 0.44f
                    ),
                    radius = size.width * 0.44f,
                    center = Offset(size.width * 0.82f, size.height * 0.16f)
                )
            }
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("animated_splash_screen")
    ) {
        // Main animated center lockup
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(164.dp)
                    .offset(y = emblemShiftY.value.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (ring1Progress.value > 0f && ring1Progress.value < 1f) {
                        val r = 42.dp.toPx() + (size.minDimension * 0.46f) * ring1Progress.value
                        drawCircle(
                            color = primary.copy(alpha = (1f - ring1Progress.value) * 0.35f),
                            radius = r,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                    if (ring2Progress.value > 0f && ring2Progress.value < 1f) {
                        val r = 42.dp.toPx() + (size.minDimension * 0.42f) * ring2Progress.value
                        drawCircle(
                            color = QaribuCoral.copy(alpha = (1f - ring2Progress.value) * 0.42f),
                            radius = r,
                            style = Stroke(width = 1.6.dp.toPx())
                        )
                    }
                    // Subtle resting ring halo
                    drawCircle(
                        color = ext.border.copy(alpha = 0.65f * emblemAlpha.value),
                        radius = 58.dp.toPx(),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }

                Image(
                    painter = painterResource(logoMarkRes),
                    contentDescription = "QaribuChat Spiral Mark",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(98.dp)
                        .scale(emblemScale.value)
                        .alpha(emblemAlpha.value)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Full horizontal QaribuChat logo wordmark reveal
            QaribuFullLogo(
                height = 48.dp,
                modifier = Modifier
                    .offset(y = wordmarkOffsetY.value.dp)
                    .alpha(wordmarkAlpha.value)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Tagline
            Text(
                text = BrandConfig.TAGLINE,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontFamily = Manrope,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.15.sp
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(taglineAlpha.value)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Three rhythmic coral dots echoing the Q speech bubble
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.alpha(taglineAlpha.value)
            ) {
                repeat(3) { idx ->
                    val distance = kotlin.math.abs(dotPhase - idx)
                    val active = (1f - distance.coerceAtMost(1f))
                    Box(
                        modifier = Modifier
                            .offset(y = (-(active * 5f)).dp)
                            .size((7f + active * 2f).dp)
                            .clip(CircleShape)
                            .background(
                                if (active > 0.35f) QaribuCoral else primary.copy(alpha = 0.32f)
                            )
                    )
                }
            }
        }

        // Exact requested attribution pinned cleanly at the bottom
        BrandAttributionFooter(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp)
                .alpha(footerAlpha.value)
        )
    }
}

@Composable
fun BrandAttributionFooter(modifier: Modifier = Modifier) {
    val ext = QaribuThemeTokens.colors
    Column(
        modifier = modifier.testTag("brand_attribution_footer"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = BrandConfig.ATTRIBUTION_PREFIX.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                letterSpacing = 2.0.sp,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = BrandConfig.ORGANIZATION_NAME,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    color = if (ext.isDark) Color.White else MaterialTheme.colorScheme.primary,
                    letterSpacing = (-0.2).sp
                )
            )
            Text(
                text = "  ·  ",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = QaribuCoral,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "by ${BrandConfig.FOUNDER_NAME}",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = Manrope,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                )
            )
        }
    }
}
