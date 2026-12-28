package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.SignCategory
import com.example.data.model.SignMotionStyle
import com.example.data.model.VibeSignDef

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateSignDialog(
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onCreateSign: (
        name: String,
        slangMeaning: String,
        category: SignCategory,
        gestureGlyph: String,
        auraSymbol: String,
        motionStyle: SignMotionStyle,
        accentHex: String,
        visibility: String
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var meaning by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(SignCategory.EXCITEMENT) }
    var gestureGlyph by remember { mutableStateOf("🫰⚡") }
    var auraSymbol by remember { mutableStateOf("✨") }
    var motionStyle by remember { mutableStateOf(SignMotionStyle.BURST) }
    var accentHex by remember { mutableStateOf("#B565FF") }
    var isPublic by remember { mutableStateOf(true) }

    val glyphOptions = listOf("🫰⚡", "🫶✨", "🤙🔥", "🫡💎", "💅🌙", "🫨🌀", "💀👋", "🙌🦋")
    val auraOptions = listOf("✨", "⚡", "💖", "🔥", "💎", "🌊", "🌀", "🦋")
    val colorOptions = listOf(
        "#B565FF" to Color(0xFFB565FF),
        "#00E5FF" to Color(0xFF00E5FF),
        "#FF6EC7" to Color(0xFFFF6EC7),
        "#2EE59D" to Color(0xFF2EE59D),
        "#FFB703" to Color(0xFFFFB703)
    )

    val previewColor = colorOptions.firstOrNull { it.first == accentHex }?.second ?: Color(0xFFB565FF)
    val previewSign = VibeSignDef(
        id = "preview",
        name = name.ifBlank { "Your Sign" },
        slangMeaning = meaning.ifBlank { "Custom Gen Z reaction" },
        howToThrow = "",
        category = category,
        gestureGlyph = gestureGlyph,
        auraSymbol = auraSymbol,
        motionStyle = motionStyle,
        accentColor = previewColor,
        originTag = "Custom",
        popularityScore = 100,
        isUserCreated = true
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Text(
                    text = "Create Custom AuraSign",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Live Animated Preview
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        AnimatedSignBadge(sign = previewSign, size = 56.dp, animate = true)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = previewSign.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${category.label} • ${motionStyle.label} aura $auraSymbol",
                                style = MaterialTheme.typography.labelSmall,
                                color = previewColor
                            )
                            Text(
                                text = previewSign.slangMeaning,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 36) name = it },
                    label = { Text("Sign Name (e.g. Prism Wink)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_sign_name_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = meaning,
                    onValueChange = { if (it.length <= 160) meaning = it },
                    label = { Text("Slang Meaning") },
                    maxLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_sign_meaning_input")
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text("Hand Gesture", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    glyphOptions.forEach { glyph ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (glyph == gestureGlyph) previewColor.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, if (glyph == gestureGlyph) previewColor else Color.Transparent),
                            modifier = Modifier
                                .size(48.dp)
                                .clickable { gestureGlyph = glyph }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(glyph, fontSize = 18.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Aura Particle", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    auraOptions.forEach { aura ->
                        Surface(
                            shape = CircleShape,
                            color = if (aura == auraSymbol) previewColor.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .size(48.dp)
                                .clickable { auraSymbol = aura }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(aura, fontSize = 18.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Motion Style & Category", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SignMotionStyle.entries.forEach { style ->
                        FilterChip(
                            selected = motionStyle == style,
                            onClick = { motionStyle = style },
                            label = { Text(style.label) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    SignCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text("${cat.badgeGlyph} ${cat.label}") }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Neon Color", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    colorOptions.forEach { (hex, col) ->
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(col.copy(alpha = 0.2f))
                                .clickable { accentHex = hex }
                                .padding(8.dp)
                                .clip(CircleShape)
                                .background(col)
                                .then(
                                    if (accentHex == hex) Modifier.padding(2.dp) else Modifier
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text("Share to Public Dictionary", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Let friends throw this sign too",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = isPublic, onCheckedChange = { isPublic = it })
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onCreateSign(
                                name,
                                meaning,
                                category,
                                gestureGlyph,
                                auraSymbol,
                                motionStyle,
                                accentHex,
                                if (isPublic) "PUBLIC" else "PRIVATE"
                            )
                        },
                        enabled = !isBusy && name.trim().length >= 2 && meaning.trim().length >= 2,
                        modifier = Modifier.testTag("publish_custom_sign_btn")
                    ) {
                        Text("Publish Sign")
                    }
                }
            }
        }
    }
}
