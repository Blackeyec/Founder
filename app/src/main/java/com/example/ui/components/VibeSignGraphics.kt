package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.SignMotionStyle
import com.example.data.model.VibeSignCatalog
import com.example.data.model.VibeSignDef
import com.example.ui.theme.CyberMint
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftPink
import com.example.ui.theme.StreakAmber
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SignBurstOverlay(
    sign: VibeSignDef?,
    modifier: Modifier = Modifier
) {
    val burstProgress = remember { Animatable(0f) }

    LaunchedEffect(sign?.id, sign?.gestureGlyph) {
        if (sign != null) {
            burstProgress.snapTo(0f)
            burstProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 950, easing = FastOutSlowInEasing)
            )
        }
    }

    AnimatedVisibility(
        visible = sign != null,
        enter = fadeIn(tween(140)) + scaleIn(spring(dampingRatio = 0.55f)),
        exit = fadeOut(tween(240)) + scaleOut(tween(220)),
        modifier = modifier
    ) {
        if (sign != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                val progress = burstProgress.value
                Canvas(modifier = Modifier.size(260.dp)) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val maxRadius = size.minDimension / 2f
                    val ringRadius = maxRadius * (0.25f + 0.7f * progress)
                    drawCircle(
                        color = sign.accentColor.copy(alpha = (1f - progress) * 0.55f),
                        radius = ringRadius,
                        center = center,
                        style = Stroke(width = 6.dp.toPx() * (1f - progress * 0.6f))
                    )
                    val count = 10
                    for (i in 0 until count) {
                        val angle = (2.0 * PI * i / count) + (progress * 1.4)
                        val dist = maxRadius * (0.22f + 0.75f * progress)
                        val px = center.x + (cos(angle) * dist).toFloat()
                        val py = center.y + (sin(angle) * dist).toFloat()
                        drawCircle(
                            color = if (i % 2 == 0) sign.accentColor else ElectricBlue,
                            radius = (9.dp.toPx() * (1f - progress * 0.7f)).coerceAtLeast(2f),
                            center = Offset(px, py),
                            alpha = (1f - progress).coerceIn(0f, 1f)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = Color(0xEE141026),
                    tonalElevation = 10.dp,
                    modifier = Modifier
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(listOf(sign.accentColor, ElectricBlue)),
                            shape = RoundedCornerShape(28.dp)
                        )
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 18.dp)
                    ) {
                        Text(
                            text = "${sign.gestureGlyph} ${sign.auraSymbol}",
                            fontSize = 44.sp
                        )
                        Text(
                            text = sign.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = sign.slangMeaning,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD9D2F5),
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AnimatedSignBadge(
    sign: VibeSignDef,
    size: Dp = 56.dp,
    animate: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "sign_badge_${sign.id}")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(950), RepeatMode.Reverse),
        label = "pulse"
    )
    val orbit by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
        label = "orbit"
    )
    val waveTilt by infiniteTransition.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "wave"
    )

    val scaleMod = if (animate && (sign.motionStyle == SignMotionStyle.PULSE || sign.motionStyle == SignMotionStyle.BURST)) pulse else 1f
    val rotMod = if (animate && sign.motionStyle == SignMotionStyle.WAVE) waveTilt else 0f

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(size)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .rotate(if (animate && sign.motionStyle == SignMotionStyle.ORBIT) orbit else 0f)
        ) {
            drawCircle(
                brush = Brush.sweepGradient(
                    listOf(sign.accentColor, ElectricBlue, SoftPink, sign.accentColor)
                ),
                radius = this.size.minDimension / 2f - 2.dp.toPx(),
                style = Stroke(width = 2.5.dp.toPx())
            )
            if (sign.motionStyle == SignMotionStyle.ORBIT) {
                drawCircle(
                    color = ElectricBlue,
                    radius = 4.dp.toPx(),
                    center = Offset(this.size.width / 2f, 3.dp.toPx())
                )
            }
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size - 8.dp)
                .scale(scaleMod)
                .rotate(rotMod)
                .clip(CircleShape)
                .background(sign.accentColor.copy(alpha = 0.18f))
        ) {
            Text(
                text = sign.gestureGlyph,
                fontSize = (size.value * 0.40f).sp
            )
        }
    }
}

@Composable
fun AvatarBubble(
    name: String,
    photoUrl: String?,
    size: Dp = 42.dp,
    ringColors: List<Color> = listOf(NeonPurple, ElectricBlue, SoftPink),
    closeFriendsRing: Boolean = false
) {
    val activeRing = if (closeFriendsRing) listOf(CyberMint, SoftPink) else ringColors
    val initials = remember(name) {
        name.trim().split(" ").filter { it.isNotBlank() }.take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "VS" }
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(activeRing))
            .padding(2.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .padding(2.dp)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(NeonPurple.copy(alpha = 0.5f), ElectricBlue.copy(alpha = 0.4f))
                )
            )
    ) {
        if (!photoUrl.isNullOrBlank()) {
            AsyncImage(
                model = photoUrl,
                contentDescription = "$name avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        } else {
            Text(
                text = initials,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun MediaArtwork(
    imageKey: String?,
    mediaUri: String?,
    filterName: String,
    captionFallback: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    filterIntensity: Float = 1f
) {
    val drawableRes = remember(imageKey) { VibeSignCatalog.resolveDrawable(imageKey) }
    val filterTint = remember(filterName, filterIntensity) {
        VibeSignCatalog.resolveFilterTint(filterName, filterIntensity)
    }
    val colorFilter = remember(filterName, filterIntensity) {
        VibeSignCatalog.resolveColorMatrix(filterName, filterIntensity)?.let { ColorFilter.colorMatrix(it) }
    }

    Box(modifier = modifier) {
        when {
            !mediaUri.isNullOrBlank() -> {
                AsyncImage(
                    model = mediaUri,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    colorFilter = colorFilter,
                    modifier = Modifier.fillMaxSize()
                )
            }
            drawableRes != null -> {
                Image(
                    painter = painterResource(id = drawableRes),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    colorFilter = colorFilter,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF28174A), Color(0xFF13294B), Color(0xFF3E1444))
                            )
                        )
                        .padding(24.dp)
                ) {
                    Text(
                        text = captionFallback,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        if (filterTint != Color.Transparent) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(filterTint)
            )
        }
    }
}

@Composable
fun StreakBadgePill(streakCount: Long, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(50),
        color = StreakAmber.copy(alpha = 0.18f),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(text = "🔥", fontSize = 13.sp)
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "${streakCount}d",
                style = MaterialTheme.typography.labelMedium,
                color = StreakAmber,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
