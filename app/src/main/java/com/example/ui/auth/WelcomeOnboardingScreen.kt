package com.example.ui.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.VibeSignCatalog
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftPink
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.delay

@Composable
fun WelcomeOnboardingScreen(
    onAuthSuccess: () -> Unit
) {
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var activeSlide by remember { mutableIntStateOf(0) }
    val featuredSigns = remember {
        listOf(
            VibeSignCatalog.builtInSigns[4], // Spark Snap
            VibeSignCatalog.builtInSigns[0], // Heart Lock
            VibeSignCatalog.builtInSigns[2], // Crown Tap
            VibeSignCatalog.builtInSigns[10] // Pinky Link
        )
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(2600)
            activeSlide = (activeSlide + 1) % featuredSigns.size
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "welcome_pulse")
    val signScale by pulseTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "sign_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        Color(0xFF17102E),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Hero Artwork Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(28.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_welcome_hero),
                    contentDescription = "Aura Gen Z and Gen Alpha digital hand gesture artwork",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color(0xCC0B0914))
                            )
                        )
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xCC1E1838),
                    border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                ) {
                    Text(
                        text = "NEXT-GEN SOCIAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricBlue,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                // Floating live VibeSign showcase inside hero
                val sign = featuredSigns[activeSlide]
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(54.dp)
                            .scale(signScale)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(sign.accentColor, NeonPurple)
                                )
                            )
                    ) {
                        Text(text = sign.gestureGlyph, fontSize = 24.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    AnimatedContent(targetState = sign, label = "sign_hero_text") { current ->
                        Column {
                            Text(
                                text = current.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                text = current.slangMeaning,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFD9D2F5),
                                maxLines = 2
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Aura",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Ditch plain likes. Throw kinetic AuraSigns, vent freely, hang in squad servers, and drop quick snaps.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 3 USP Pillar Cards
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                WelcomeFeatureRow(
                    icon = Icons.Rounded.Gesture,
                    accent = SoftPink,
                    title = "Gen Z & Alpha Sign System",
                    subtitle = "16+ kinetic AuraSigns + create & publish your own"
                )
                WelcomeFeatureRow(
                    icon = Icons.Rounded.CameraAlt,
                    accent = ElectricBlue,
                    title = "AR Filter Snaps & 24h Stories",
                    subtitle = "Instant camera effects, reels & Close Friends drops"
                )
                WelcomeFeatureRow(
                    icon = Icons.Rounded.Forum,
                    accent = NeonPurple,
                    title = "Streak Chats & Voice Notes",
                    subtitle = "Disappearing threads, squad rooms & neon chat themes"
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (errorMessage != null) {
                Surface(
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Text(
                        text = errorMessage ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            GoogleSignInButton(
                onAuthSuccess = {
                    errorMessage = null
                    onAuthSuccess()
                },
                onAuthError = { msg -> errorMessage = msg }
            )

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Original Gen Z gesture art • Powered by your Google account",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun WelcomeFeatureRow(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.18f))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VibeOnboardingSetupScreen(
    firebaseUser: FirebaseUser?,
    isBusy: Boolean,
    darkModeEnabled: Boolean,
    onCompleteSetup: (
        username: String,
        handle: String,
        bio: String,
        mood: String,
        moodEmoji: String,
        themeId: String,
        favoriteSigns: List<String>,
        darkModeEnabled: Boolean
    ) -> Unit
) {
    val defaultName = firebaseUser?.displayName?.takeIf { it.isNotBlank() } ?: "Luna Vibe"
    val defaultHandle = "@" + (defaultName.lowercase().replace(Regex("[^a-z0-9]"), "")
        .take(14).ifBlank { "viber" })

    var username by remember { mutableStateOf(defaultName) }
    var handle by remember { mutableStateOf(defaultHandle) }
    var bio by remember { mutableStateOf("Throwing neon signs & capturing midnight moments ✨") }
    var selectedMood by remember { mutableStateOf(VibeSignCatalog.moodPresets.first()) }
    var selectedThemeId by remember { mutableStateOf(VibeSignCatalog.profileThemes.first().id) }
    val selectedFavSigns = remember {
        mutableStateListOf("heart_lock", "spark_snap", "cloud_float")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = ElectricBlue,
            modifier = Modifier.size(36.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Claim Your Vibe Identity",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Customize your profile mood, theme, and signature Gen Z signs.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { if (it.length <= 50) username = it },
            label = { Text("Display Name") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_name_input")
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = handle,
            onValueChange = { if (it.length <= 32) handle = it },
            label = { Text("Handle") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_handle_input")
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = bio,
            onValueChange = { if (it.length <= 220) bio = it },
            label = { Text("Bio") },
            maxLines = 3,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "Current Mood",
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            VibeSignCatalog.moodPresets.forEach { preset ->
                val isSelected = selectedMood == preset
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedMood = preset },
                    label = { Text("${preset.second} ${preset.first}") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "Profile Aura Theme",
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            VibeSignCatalog.profileThemes.forEach { theme ->
                val active = theme.id == selectedThemeId
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        if (active) 2.5.dp else 1.dp,
                        if (active) Color.White else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .clickable { selectedThemeId = theme.id }
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.linearGradient(listOf(theme.startColor, theme.endColor)))
                            .padding(4.dp)
                    ) {
                        Text(
                            text = theme.label.split(" ").first(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "Pick Signature AuraSigns (up to 4)",
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            VibeSignCatalog.builtInSigns.take(8).forEach { sign ->
                val picked = sign.id in selectedFavSigns
                FilterChip(
                    selected = picked,
                    onClick = {
                        if (picked) {
                            if (selectedFavSigns.size > 1) selectedFavSigns.remove(sign.id)
                        } else if (selectedFavSigns.size < 4) {
                            selectedFavSigns.add(sign.id)
                        }
                    },
                    label = { Text("${sign.gestureGlyph} ${sign.name}") }
                )
            }
        }

        Spacer(modifier = Modifier.height(26.dp))
        Button(
            onClick = {
                onCompleteSetup(
                    username,
                    handle,
                    bio,
                    selectedMood.first,
                    selectedMood.second,
                    selectedThemeId,
                    selectedFavSigns.toList(),
                    darkModeEnabled
                )
            },
            enabled = !isBusy && username.isNotBlank() && handle.isNotBlank(),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("finish_onboarding_button")
        ) {
            if (isBusy) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.5.dp
                )
            } else {
                Text("Launch My VibeFeed", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
