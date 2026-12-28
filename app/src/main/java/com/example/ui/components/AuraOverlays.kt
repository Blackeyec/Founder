package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AuraCatalog
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.CyberMint
import com.example.ui.theme.ElectricBlue
import com.example.ui.viewmodel.AuraResultEvent

@Composable
fun AuraPointsPill(
    auraPoints: Long,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val tier = AuraCatalog.computeTier(auraPoints)
    val isNegative = auraPoints < 0L
    val accent = if (isNegative) AlertCoral else tier.color
    val signPrefix = if (auraPoints > 0L) "+" else ""

    Surface(
        shape = RoundedCornerShape(50),
        color = accent.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        modifier = modifier.let {
            if (onClick != null) it.clickable(onClick = onClick) else it
        }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(
                horizontal = if (compact) 8.dp else 12.dp,
                vertical = if (compact) 4.dp else 6.dp
            )
        ) {
            Text(
                text = if (isNegative) "💀" else tier.badgeEmoji,
                fontSize = if (compact) 12.sp else 14.sp
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (compact) "$signPrefix$auraPoints" else "$signPrefix$auraPoints Aura",
                style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelLarge,
                color = accent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun AuraResultOverlay(
    event: AuraResultEvent?,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = event != null,
        enter = fadeIn() + scaleIn(initialScale = 0.85f),
        exit = fadeOut() + scaleOut(targetScale = 0.9f)
    ) {
        if (event != null) {
            val isPositive = event.delta > 0L
            val isNegative = event.delta < 0L
            val accent = when {
                isPositive -> CyberMint
                isNegative -> AlertCoral
                else -> ElectricBlue
            }
            val signPrefix = if (isPositive) "+" else ""
            val emoji = when {
                isPositive -> "✨"
                isNegative -> "💀"
                else -> "⚡"
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xB80B0914))
                    .clickable(onClick = onDismiss)
                    .padding(24.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(2.dp, accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("aura_result_overlay")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .background(
                                Brush.verticalGradient(
                                    listOf(accent.copy(alpha = 0.2f), Color.Transparent)
                                )
                            )
                            .padding(horizontal = 24.dp, vertical = 28.dp)
                    ) {
                        Text(text = emoji, fontSize = 54.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = event.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = accent,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "$signPrefix${event.delta} AURA",
                            style = MaterialTheme.typography.displaySmall,
                            color = accent,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = event.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = accent.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = when {
                                    isPositive -> "Aura Positive — Profile glow increased!"
                                    isNegative -> "Negative Aura — Run it back to recover!"
                                    else -> "Even match — Aura unchanged"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                contentColor = Color(0xFF0B0914)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("aura_result_dismiss_btn")
                        ) {
                            Text(
                                text = if (isPositive) "Keep Glowing ✨" else if (isNegative) "Run It Back" else "Nice",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
