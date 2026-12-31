package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.BrandConfig
import com.example.ui.components.QaribuFullLogo
import com.example.ui.theme.QaribuCoral
import com.example.ui.theme.QaribuMint
import com.example.ui.theme.QaribuRadii
import com.example.ui.theme.QaribuThemeTokens
import kotlinx.coroutines.launch

private data class OnboardingPage(
    val eyebrow: String,
    val title: String,
    val body: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
fun OnboardingAuthScreen(
    onComplete: (displayName: String?, username: String?) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAuthStep by remember { mutableStateOf(false) }

    BackHandler(enabled = showAuthStep) {
        showAuthStep = false
    }

    AnimatedContent(
        targetState = showAuthStep,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "onboarding_auth_switch",
        modifier = modifier
    ) { inAuth ->
        if (!inAuth) {
            OnboardingSlides(
                onFinish = { showAuthStep = true },
                onSkip = { showAuthStep = true }
            )
        } else {
            ProfileSetupAuthStep(
                onBack = { showAuthStep = false },
                onEnterApp = onComplete
            )
        }
    }
}

@Composable
private fun OnboardingSlides(
    onFinish: () -> Unit,
    onSkip: () -> Unit
) {
    val pages = remember {
        listOf(
            OnboardingPage(
                eyebrow = "PRIVACY BY DESIGN",
                title = "Conversations that stay yours.",
                body = "End-to-end encryption architecture protects private chats and media so relay servers only see ciphertext.",
                icon = Icons.Rounded.Lock,
                accent = Color(0xFF72283F)
            ),
            OnboardingPage(
                eyebrow = "COMMUNITIES & ROOMS",
                title = "From close friends to vibrant guilds.",
                body = "Organize public or private communities with structured rooms, moderation roles, and optional DJ lounges.",
                icon = Icons.Rounded.Groups,
                accent = Color(0xFFE77B75)
            ),
            OnboardingPage(
                eyebrow = "OFFLINE-FIRST ENGINE",
                title = "Always fast. Ready everywhere.",
                body = "Local Room storage keeps drafts, history, and pending queues intact even when your connection drops.",
                icon = Icons.Rounded.CloudOff,
                accent = Color(0xFF2E7A66)
            )
        )
    }

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val ext = QaribuThemeTokens.colors

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                QaribuFullLogo(height = 28.dp)
                TextButton(
                    onClick = onSkip,
                    modifier = Modifier.testTag("onboarding_skip_button")
                ) {
                    Text(
                        text = "Skip",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { index ->
                val page = pages[index]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OnboardingIllustration(
                        icon = page.icon,
                        accent = page.accent,
                        seed = index
                    )

                    Spacer(modifier = Modifier.height(36.dp))

                    Surface(
                        color = page.accent.copy(alpha = if (ext.isDark) 0.24f else 0.12f),
                        shape = RoundedCornerShape(QaribuRadii.pill)
                    ) {
                        Text(
                            text = page.eyebrow,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (ext.isDark) Color.White else page.accent,
                                letterSpacing = 1.4.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = page.title,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Bold
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = page.body,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 23.sp
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                }
            }

            // Animated dot indicator
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(pages.size) { index ->
                    val selected = pagerState.currentPage == index
                    val dotWidth by animateDpAsState(
                        targetValue = if (selected) 26.dp else 8.dp,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "pager_dot_width"
                    )
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(dotWidth)
                            .clip(CircleShape)
                            .background(
                                if (selected) MaterialTheme.colorScheme.primary
                                else ext.border
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            val isLast = pagerState.currentPage == pages.lastIndex
            Button(
                onClick = {
                    if (isLast) onFinish()
                    else scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                },
                shape = RoundedCornerShape(QaribuRadii.control + 4.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("onboarding_continue_button")
            ) {
                Text(
                    text = if (isLast) "Get Started" else "Continue",
                    style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun OnboardingIllustration(
    icon: ImageVector,
    accent: Color,
    seed: Int
) {
    val ext = QaribuThemeTokens.colors
    Box(
        modifier = Modifier.size(210.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(size.width / 2, size.height / 2),
                    radius = size.minDimension * 0.52f
                )
            )
            drawCircle(
                color = accent.copy(alpha = 0.18f),
                radius = size.minDimension * 0.42f,
                style = Stroke(width = 1.5.dp.toPx())
            )
            drawCircle(
                color = QaribuCoral.copy(alpha = 0.35f),
                radius = 7.dp.toPx(),
                center = Offset(
                    x = if (seed == 1) size.width * 0.85f else size.width * 0.18f,
                    y = if (seed == 2) size.height * 0.82f else size.height * 0.22f
                )
            )
            drawCircle(
                color = QaribuMint.copy(alpha = 0.65f),
                radius = 10.dp.toPx(),
                center = Offset(
                    x = if (seed == 0) size.width * 0.84f else size.width * 0.20f,
                    y = if (seed == 0) size.height * 0.78f else size.height * 0.76f
                )
            )
        }

        Surface(
            color = if (ext.isDark) ext.elevatedSurface else Color.White,
            shape = RoundedCornerShape(32.dp),
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, ext.border),
            modifier = Modifier.size(106.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (ext.isDark) QaribuCoral else accent,
                    modifier = Modifier.size(46.dp)
                )
            }
        }
    }
}

@Composable
private fun ProfileSetupAuthStep(
    onBack: () -> Unit,
    onEnterApp: (displayName: String?, username: String?) -> Unit
) {
    var displayName by remember { mutableStateOf("Johns Leonel") }
    var username by remember { mutableStateOf("johnsleonel") }
    var selectedMethod by remember { mutableStateOf("Local Vault") }
    val ext = QaribuThemeTokens.colors

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to onboarding"
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            QaribuFullLogo(height = 34.dp)
            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Set up your identity",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Create your profile locally now. Connect a cloud or self-hosted ${BrandConfig.ORGANIZATION_NAME} server anytime in Settings.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Profile inputs
            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it },
                label = { Text("Display Name") },
                leadingIcon = {
                    Icon(Icons.Outlined.Person, contentDescription = null)
                },
                singleLine = true,
                shape = RoundedCornerShape(QaribuRadii.control),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = ext.border,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_display_name_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = username,
                onValueChange = { username = it.lowercase().replace(" ", "") },
                label = { Text("Username") },
                leadingIcon = {
                    Icon(Icons.Outlined.AlternateEmail, contentDescription = null)
                },
                singleLine = true,
                shape = RoundedCornerShape(QaribuRadii.control),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = ext.border,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_username_input")
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Authentication mode selector cards (honest local-first readiness)
            Text(
                text = "Identity profile",
                style = MaterialTheme.typography.titleSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AuthMethodChip(
                    label = "Local Vault",
                    icon = Icons.Outlined.Shield,
                    selected = selectedMethod == "Local Vault",
                    onClick = { selectedMethod = "Local Vault" },
                    modifier = Modifier.weight(1f)
                )
                AuthMethodChip(
                    label = "Phone",
                    icon = Icons.Outlined.Phone,
                    selected = selectedMethod == "Phone",
                    onClick = { selectedMethod = "Phone" },
                    modifier = Modifier.weight(1f)
                )
                AuthMethodChip(
                    label = "Email",
                    icon = Icons.Outlined.Lock,
                    selected = selectedMethod == "Email",
                    onClick = { selectedMethod = "Email" },
                    modifier = Modifier.weight(1f)
                )
            }

            if (selectedMethod != "Local Vault") {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = ext.coralSoft.copy(alpha = if (ext.isDark) 0.35f else 0.75f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, QaribuCoral.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "$selectedMethod OTP verification requires a live Ktor auth relay. Continuing will store your identity locally in offline-first vault mode.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            Button(
                onClick = { onEnterApp(displayName, username) },
                shape = RoundedCornerShape(QaribuRadii.control + 4.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("auth_enter_app_button")
            ) {
                Text(
                    text = "Enter ${BrandConfig.APP_NAME}",
                    style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = { onEnterApp(displayName, username) },
                shape = RoundedCornerShape(QaribuRadii.control + 4.dp),
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = "Explore Local Preview Mode",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                BrandAttributionFooter()
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun AuthMethodChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = QaribuThemeTokens.colors
    Surface(
        onClick = onClick,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else ext.border
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(12.dp)
                            .align(Alignment.TopEnd)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                maxLines = 1
            )
        }
    }
}
