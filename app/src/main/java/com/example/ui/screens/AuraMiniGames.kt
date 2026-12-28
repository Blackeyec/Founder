package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AuraCatalog
import com.example.data.model.AuraGameLevel
import com.example.data.model.AuraGameType
import com.example.data.model.VibeSignDef
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.CyberMint
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftPink
import com.example.ui.theme.StreakAmber
import kotlinx.coroutines.delay
import kotlin.random.Random

fun winThresholdFor(gameType: AuraGameType): Long = when (gameType) {
    AuraGameType.SIGN_MATCH -> 550L
    AuraGameType.VIBE_OR_CAP -> 450L
    AuraGameType.AURA_REFLEX -> 500L
}

@Composable
fun AuraMiniGameRunner(
    level: AuraGameLevel,
    allSigns: List<VibeSignDef>,
    headerBanner: String,
    onCancel: () -> Unit,
    onFinish: (score: Long) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = NeonPurple.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${level.gameType.emoji} ${level.title}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = headerBanner,
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricBlue
                    )
                }
                OutlinedButton(
                    onClick = onCancel,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("game_quit_btn")
                ) {
                    Text("Quit")
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        when (level.gameType) {
            AuraGameType.SIGN_MATCH -> SignSpeedMatchGame(
                allSigns = allSigns,
                onFinish = onFinish
            )
            AuraGameType.VIBE_OR_CAP -> VibeOrCapGame(onFinish = onFinish)
            AuraGameType.AURA_REFLEX -> AuraReflexRushGame(onFinish = onFinish)
        }
    }
}

private data class SignMatchRound(
    val target: VibeSignDef,
    val choices: List<VibeSignDef>
)

@Composable
private fun SignSpeedMatchGame(
    allSigns: List<VibeSignDef>,
    onFinish: (Long) -> Unit
) {
    val rounds = remember(allSigns) {
        val pool = allSigns.shuffled()
        pool.take(5.coerceAtMost(pool.size)).map { target ->
            val distractors = allSigns.filter { it.id != target.id }.shuffled().take(3)
            SignMatchRound(target = target, choices = (listOf(target) + distractors).shuffled())
        }
    }

    var roundIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableLongStateOf(0L) }
    var secondsLeft by remember { mutableIntStateOf(8) }
    var selectedId by remember { mutableStateOf<String?>(null) }
    var locked by remember { mutableStateOf(false) }

    val currentRound = rounds.getOrNull(roundIndex)

    LaunchedEffect(roundIndex, locked) {
        if (!locked && currentRound != null) {
            secondsLeft = 8
            while (secondsLeft > 0 && !locked) {
                delay(1000L)
                secondsLeft -= 1
            }
            if (!locked) {
                locked = true
                delay(600L)
                if (roundIndex + 1 >= rounds.size) {
                    onFinish(score)
                } else {
                    selectedId = null
                    locked = false
                    roundIndex += 1
                }
            }
        }
    }

    LaunchedEffect(locked, selectedId) {
        if (locked && selectedId != null && currentRound != null) {
            delay(650L)
            if (roundIndex + 1 >= rounds.size) {
                onFinish(score)
            } else {
                selectedId = null
                locked = false
                roundIndex += 1
            }
        }
    }

    if (currentRound == null) {
        onFinish(score)
        return
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Round ${roundIndex + 1}/${rounds.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Score: $score",
                style = MaterialTheme.typography.titleMedium,
                color = CyberMint,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "⏱ ${secondsLeft}s",
                style = MaterialTheme.typography.labelLarge,
                color = if (secondsLeft <= 3) AlertCoral else StreakAmber,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { secondsLeft / 8f },
            color = if (secondsLeft <= 3) AlertCoral else ElectricBlue,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
        )

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "WHICH AURASIGN MATCHES:",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricBlue,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "\"${currentRound.target.slangMeaning}\"",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        val rows = currentRound.choices.chunked(2)
        rows.forEach { pair ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
            ) {
                pair.forEach { option ->
                    val isPicked = selectedId == option.id
                    val isRight = option.id == currentRound.target.id
                    val bgColor = when {
                        locked && isRight -> CyberMint.copy(alpha = 0.22f)
                        locked && isPicked && !isRight -> AlertCoral.copy(alpha = 0.22f)
                        else -> MaterialTheme.colorScheme.surface
                    }
                    val borderColor = when {
                        locked && isRight -> CyberMint
                        locked && isPicked && !isRight -> AlertCoral
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = bgColor,
                        border = BorderStroke(1.5.dp, borderColor),
                        modifier = Modifier
                            .weight(1f)
                            .height(104.dp)
                            .clickable(enabled = !locked) {
                                selectedId = option.id
                                locked = true
                                if (option.id == currentRound.target.id) {
                                    score += 100L + (secondsLeft * 12L)
                                }
                            }
                            .testTag("sign_match_option_${option.id}")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(10.dp)
                        ) {
                            Text(text = option.gestureGlyph, fontSize = 30.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = option.name,
                                style = MaterialTheme.typography.labelMedium,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VibeOrCapGame(onFinish: (Long) -> Unit) {
    val questions = remember { AuraCatalog.vibeOrCapQuestions.shuffled().take(5) }
    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableLongStateOf(0L) }
    var pickedIndex by remember { mutableStateOf<Int?>(null) }

    val q = questions.getOrNull(index)
    if (q == null) {
        onFinish(score)
        return
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Question ${index + 1}/${questions.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Score: $score",
                style = MaterialTheme.typography.titleMedium,
                color = CyberMint,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { (index + 1f) / questions.size },
            color = SoftPink,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
        )

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, SoftPink.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "VIBE OR CAP? 🧢",
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftPink,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = q.prompt,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        q.options.forEachIndexed { optIdx, text ->
            val answered = pickedIndex != null
            val isCorrect = optIdx == q.correctIndex
            val isPicked = pickedIndex == optIdx
            val bg = when {
                answered && isCorrect -> CyberMint.copy(alpha = 0.2f)
                answered && isPicked && !isCorrect -> AlertCoral.copy(alpha = 0.2f)
                else -> MaterialTheme.colorScheme.surface
            }
            val border = when {
                answered && isCorrect -> CyberMint
                answered && isPicked && !isCorrect -> AlertCoral
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = bg,
                border = BorderStroke(1.5.dp, border),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .height(54.dp)
                    .clickable(enabled = !answered) {
                        pickedIndex = optIdx
                        if (optIdx == q.correctIndex) score += 150L
                    }
                    .testTag("vibe_cap_option_$optIdx")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    if (answered && isCorrect) Text("✅", fontSize = 18.sp)
                    if (answered && isPicked && !isCorrect) Text("💀", fontSize = 18.sp)
                }
            }
        }

        if (pickedIndex != null) {
            val wasRight = pickedIndex == q.correctIndex
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = (if (wasRight) CyberMint else AlertCoral).copy(alpha = 0.14f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = (if (wasRight) "W answer! " else "Cap caught! ") + q.slangNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (wasRight) CyberMint else AlertCoral,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = {
                    if (index + 1 >= questions.size) {
                        onFinish(score)
                    } else {
                        pickedIndex = null
                        index += 1
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("vibe_cap_next_btn")
            ) {
                Text(
                    text = if (index + 1 >= questions.size) "See Final Aura" else "Next Question →",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private enum class ReflexTileKind { EMPTY, AURA_ORB, BOLT_ORB, RED_FLAG }

@Composable
private fun AuraReflexRushGame(onFinish: (Long) -> Unit) {
    var timeLeft by remember { mutableIntStateOf(15) }
    var score by remember { mutableLongStateOf(0L) }
    var combo by remember { mutableIntStateOf(0) }
    var board by remember { mutableStateOf(List(9) { ReflexTileKind.EMPTY }) }
    var finished by remember { mutableStateOf(false) }

    fun spawnWave(): List<ReflexTileKind> {
        val next = MutableList(9) { ReflexTileKind.EMPTY }
        val indices = (0..8).shuffled()
        next[indices[0]] = if (Random.nextBoolean()) ReflexTileKind.AURA_ORB else ReflexTileKind.BOLT_ORB
        if (Random.nextFloat() < 0.65f) next[indices[1]] = ReflexTileKind.AURA_ORB
        if (Random.nextFloat() < 0.72f) next[indices[2]] = ReflexTileKind.RED_FLAG
        if (Random.nextFloat() < 0.35f) next[indices[3]] = ReflexTileKind.RED_FLAG
        return next
    }

    LaunchedEffect(Unit) {
        board = spawnWave()
        var ticks = 0
        while (timeLeft > 0) {
            delay(500L)
            ticks += 1
            if (ticks % 2 == 0) {
                timeLeft -= 1
            }
            if (timeLeft > 0) {
                board = spawnWave()
            }
        }
        finished = true
        onFinish(score.coerceAtLeast(0L))
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "⏱ ${timeLeft}s",
                style = MaterialTheme.typography.titleMedium,
                color = if (timeLeft <= 4) AlertCoral else StreakAmber,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Score: $score",
                style = MaterialTheme.typography.titleMedium,
                color = CyberMint,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Streak x$combo",
                style = MaterialTheme.typography.labelLarge,
                color = SoftPink,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { timeLeft / 15f },
            color = if (timeLeft <= 4) AlertCoral else CyberMint,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Tap ✨/⚡ (+100) • Dodge 🚩 (-80)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(14.dp))

        for (r in 0..2) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
            ) {
                for (c in 0..2) {
                    val idx = r * 3 + c
                    val kind = board[idx]
                    val bg = when (kind) {
                        ReflexTileKind.AURA_ORB -> CyberMint.copy(alpha = 0.22f)
                        ReflexTileKind.BOLT_ORB -> ElectricBlue.copy(alpha = 0.24f)
                        ReflexTileKind.RED_FLAG -> AlertCoral.copy(alpha = 0.24f)
                        ReflexTileKind.EMPTY -> MaterialTheme.colorScheme.surface
                    }
                    val border = when (kind) {
                        ReflexTileKind.AURA_ORB -> CyberMint
                        ReflexTileKind.BOLT_ORB -> ElectricBlue
                        ReflexTileKind.RED_FLAG -> AlertCoral
                        ReflexTileKind.EMPTY -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    }
                    val glyph = when (kind) {
                        ReflexTileKind.AURA_ORB -> "✨"
                        ReflexTileKind.BOLT_ORB -> "⚡"
                        ReflexTileKind.RED_FLAG -> "🚩"
                        ReflexTileKind.EMPTY -> ""
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1.1f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(bg)
                            .clickable(enabled = !finished && kind != ReflexTileKind.EMPTY) {
                                when (kind) {
                                    ReflexTileKind.AURA_ORB, ReflexTileKind.BOLT_ORB -> {
                                        combo += 1
                                        score += 100L + (combo.coerceAtMost(5) * 10L)
                                    }
                                    ReflexTileKind.RED_FLAG -> {
                                        combo = 0
                                        score = (score - 80L).coerceAtLeast(0L)
                                    }
                                    ReflexTileKind.EMPTY -> Unit
                                }
                                val updated = board.toMutableList()
                                updated[idx] = ReflexTileKind.EMPTY
                                board = updated
                            }
                            .testTag("reflex_tile_$idx")
                    ) {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = bg,
                            border = BorderStroke(1.5.dp, border),
                            modifier = Modifier.matchParentSize()
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (glyph.isNotEmpty()) {
                                    Text(text = glyph, fontSize = 36.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
