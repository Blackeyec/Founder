package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.AuraCatalog
import com.example.data.model.AuraGameLevel
import com.example.data.model.AuraGameType
import com.example.data.model.GameRoom
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.VibeSignDef
import com.example.ui.components.AuraPointsPill
import com.example.ui.components.AvatarBubble
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.CyberMint
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftPink
import com.example.ui.theme.StreakAmber

private enum class ArenaTab(val label: String) {
    LEVELS("Levels"),
    CHALLENGES("Challenges"),
    LEADERBOARD("Aura Ranks")
}

private sealed interface ActiveArenaRun {
    data class Solo(val level: AuraGameLevel) : ActiveArenaRun
    data class HostChallenge(
        val title: String,
        val level: AuraGameLevel,
        val stakeAura: Long
    ) : ActiveArenaRun
    data class AcceptChallenge(
        val room: GameRoom,
        val level: AuraGameLevel
    ) : ActiveArenaRun
}

private data class CompletedSoloSummary(
    val level: AuraGameLevel,
    val score: Long,
    val didWin: Boolean
)

@Composable
fun AuraArenaScreen(
    currentUserId: String,
    myProfile: UserProfile?,
    gameRoomsState: UiState<List<GameRoom>>,
    creatorsState: UiState<List<UserProfile>>,
    allSigns: List<VibeSignDef>,
    onBack: () -> Unit,
    onCompleteSoloLevel: (
        levelTitle: String,
        score: Long,
        winThreshold: Long,
        rewardAura: Long,
        penaltyAura: Long
    ) -> Unit,
    onCreateChallengeRoom: (
        title: String,
        gameType: String,
        levelNumber: Long,
        stakeAura: Long,
        hostScore: Long
    ) -> Unit,
    onSubmitChallengeResult: (room: GameRoom, myScore: Long) -> Unit,
    onDeleteGameRoom: (String) -> Unit
) {
    var activeTab by remember { mutableStateOf(ArenaTab.LEVELS) }
    var activeRun by remember { mutableStateOf<ActiveArenaRun?>(null) }
    var lastSoloSummary by remember { mutableStateOf<CompletedSoloSummary?>(null) }
    var showHostDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = activeRun != null) {
        activeRun = null
    }

    val creators = (creatorsState as? UiState.Success)?.data.orEmpty()
    val leaderboard = remember(creators, myProfile) {
        val merged = (creators + listOfNotNull(myProfile)).distinctBy { it.userId }
        merged.sortedByDescending { it.auraPoints }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .widthIn(max = 640.dp)
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        if (activeRun != null) activeRun = null else onBack()
                    },
                    modifier = Modifier.testTag("arena_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back"
                    )
                }
                Column {
                    Text(
                        text = "Aura Arena",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "W ${myProfile?.gamesWon ?: 0L} • L ${myProfile?.gamesLost ?: 0L} • Squad Challenges",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            AuraPointsPill(
                auraPoints = myProfile?.auraPoints ?: 100L,
                compact = true,
                modifier = Modifier.padding(end = 8.dp)
            )
        }

        val currentRun = activeRun
        if (currentRun != null) {
            val level = when (currentRun) {
                is ActiveArenaRun.Solo -> currentRun.level
                is ActiveArenaRun.HostChallenge -> currentRun.level
                is ActiveArenaRun.AcceptChallenge -> currentRun.level
            }
            val banner = when (currentRun) {
                is ActiveArenaRun.Solo -> "Win ${winThresholdFor(level.gameType)}+ pts for +${level.rewardAura} Aura"
                is ActiveArenaRun.HostChallenge -> "Lock in your score • Stake ±${currentRun.stakeAura} Aura"
                is ActiveArenaRun.AcceptChallenge -> "Beat ${currentRun.room.hostName}'s ${currentRun.room.hostScore} pts • Stake ±${currentRun.room.stakeAura} Aura"
            }
            AuraMiniGameRunner(
                level = level,
                allSigns = allSigns,
                headerBanner = banner,
                onCancel = { activeRun = null },
                onFinish = { score ->
                    when (currentRun) {
                        is ActiveArenaRun.Solo -> {
                            val threshold = winThresholdFor(currentRun.level.gameType)
                            onCompleteSoloLevel(
                                currentRun.level.title,
                                score,
                                threshold,
                                currentRun.level.rewardAura,
                                25L
                            )
                            lastSoloSummary = CompletedSoloSummary(
                                level = currentRun.level,
                                score = score,
                                didWin = score >= threshold
                            )
                        }
                        is ActiveArenaRun.HostChallenge -> {
                            onCreateChallengeRoom(
                                currentRun.title,
                                currentRun.level.gameType.name,
                                currentRun.level.levelNumber,
                                currentRun.stakeAura,
                                score
                            )
                            activeTab = ArenaTab.CHALLENGES
                        }
                        is ActiveArenaRun.AcceptChallenge -> {
                            onSubmitChallengeResult(currentRun.room, score)
                            activeTab = ArenaTab.CHALLENGES
                        }
                    }
                    activeRun = null
                }
            )
            return@Column
        }

        // Tabs
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            ArenaTab.entries.forEach { tab ->
                val selected = activeTab == tab
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable { activeTab = tab }
                        .testTag("arena_tab_${tab.name.lowercase()}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        when (activeTab) {
            ArenaTab.LEVELS -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                NeonPurple.copy(alpha = 0.2f),
                                                ElectricBlue.copy(alpha = 0.14f)
                                            )
                                        )
                                    )
                                    .padding(16.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SportsEsports,
                                    contentDescription = null,
                                    tint = ElectricBlue,
                                    modifier = Modifier.size(34.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Win = Aura Positive ✨",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CyberMint,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Loss = Negative Aura 💀. Beat levels or stake Aura against your squad!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    lastSoloSummary?.let { summary ->
                        item {
                            val accent = if (summary.didWin) CyberMint else AlertCoral
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = accent.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = if (summary.didWin) {
                                            "Last Run: ${summary.score} pts • AURA POSITIVE ✨"
                                        } else {
                                            "Last Run: ${summary.score} pts • NEGATIVE AURA 💀"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = accent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Button(
                                        onClick = {
                                            onCreateChallengeRoom(
                                                "${myProfile?.username ?: "Squad"} ${summary.level.gameType.label}",
                                                summary.level.gameType.name,
                                                summary.level.levelNumber,
                                                summary.level.suggestedStake,
                                                summary.score
                                            )
                                            lastSoloSummary = null
                                            activeTab = ArenaTab.CHALLENGES
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF0B0914)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("turn_score_into_challenge_btn")
                                    ) {
                                        Text("Turn Score into Squad Challenge", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    items(AuraCatalog.gameLevels, key = { it.levelNumber }) { level ->
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "${level.gameType.emoji} ${level.title}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = CyberMint.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = "+${level.rewardAura} Aura",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyberMint,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = level.gameType.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = level.targetHint,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricBlue
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { activeRun = ActiveArenaRun.Solo(level) },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("play_level_${level.levelNumber}")
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Play Level")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            activeRun = ActiveArenaRun.HostChallenge(
                                                title = "${myProfile?.username ?: "Squad"} ${level.gameType.label}",
                                                level = level,
                                                stakeAura = level.suggestedStake
                                            )
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("challenge_level_${level.levelNumber}")
                                    ) {
                                        Text("Challenge ±${level.suggestedStake}")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ArenaTab.CHALLENGES -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Live Squad Battles",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Button(
                            onClick = { showHostDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("host_challenge_btn")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Host Challenge")
                        }
                    }

                    when (gameRoomsState) {
                        is UiState.Loading -> {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                CircularProgressIndicator()
                            }
                        }
                        is UiState.Error -> {
                            Text(
                                text = gameRoomsState.message,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                        is UiState.Success -> {
                            val rooms = gameRoomsState.data
                            if (rooms.isEmpty()) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                    Text(
                                        text = "No squad challenges yet — host the first battle!",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    items(rooms, key = { it.id }) { room ->
                                        val level = AuraCatalog.gameLevels.firstOrNull {
                                            it.gameType.name == room.gameType
                                        } ?: AuraCatalog.gameLevels.first()
                                        val isFinished = room.status == "FINISHED"
                                        val isHost = room.hostId == currentUserId

                                        Surface(
                                            shape = RoundedCornerShape(22.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(
                                                1.dp,
                                                (if (isFinished) CyberMint else SoftPink).copy(alpha = 0.45f)
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(14.dp)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = "${level.gameType.emoji} ${room.title}",
                                                            style = MaterialTheme.typography.titleSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = "Host: ${room.hostName} • Target ${room.hostScore} pts",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = ElectricBlue
                                                        )
                                                    }
                                                    Surface(
                                                        shape = RoundedCornerShape(50),
                                                        color = StreakAmber.copy(alpha = 0.16f)
                                                    ) {
                                                        Text(
                                                            text = "±${room.stakeAura} Aura",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = StreakAmber,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                        )
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(10.dp))

                                                if (isFinished) {
                                                    val wonByMe = room.winnerId == currentUserId
                                                    val statusText = when {
                                                        room.winnerId == "TIE" -> "TIE • ${room.hostName} ${room.hostScore} vs ${room.challengerName} ${room.challengerScore}"
                                                        wonByMe -> "AURA POSITIVE ✨ You won (+${room.stakeAura})!"
                                                        room.challengerId == currentUserId -> "NEGATIVE AURA 💀 ${room.winnerName} won (-${room.stakeAura})"
                                                        else -> "Winner: ${room.winnerName} (${room.hostScore} vs ${room.challengerScore})"
                                                    }
                                                    Text(
                                                        text = statusText,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = if (wonByMe) CyberMint else MaterialTheme.colorScheme.onSurfaceVariant,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                } else {
                                                    Row(
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Button(
                                                            onClick = {
                                                                activeRun = ActiveArenaRun.AcceptChallenge(room, level)
                                                            },
                                                            shape = RoundedCornerShape(14.dp),
                                                            colors = ButtonDefaults.buttonColors(containerColor = SoftPink),
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .height(48.dp)
                                                                .testTag("accept_challenge_${room.id}")
                                                        ) {
                                                            Text(
                                                                text = if (isHost) "Rematch Own Score" else "Accept & Beat ${room.hostScore}",
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                        }
                                                        if (isHost) {
                                                            IconButton(
                                                                onClick = { onDeleteGameRoom(room.id) },
                                                                modifier = Modifier.testTag("delete_room_${room.id}")
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Rounded.DeleteOutline,
                                                                    contentDescription = "Delete challenge",
                                                                    tint = MaterialTheme.colorScheme.error
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ArenaTab.LEADERBOARD -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(leaderboard, key = { _, p -> p.userId }) { index, user ->
                        val tier = AuraCatalog.computeTier(user.auraPoints)
                        val rankBadge = when (index) {
                            0 -> "🥇"
                            1 -> "🥈"
                            2 -> "🥉"
                            else -> "#${index + 1}"
                        }
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (index < 3) tier.color.copy(alpha = 0.55f)
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Text(
                                    text = rankBadge,
                                    fontSize = if (index < 3) 24.sp else 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(38.dp)
                                )
                                AvatarBubble(
                                    name = user.username,
                                    photoUrl = user.photoUrl,
                                    size = 46.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = user.username + if (user.userId == currentUserId) " (You)" else "",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${tier.label} • W${user.gamesWon}/L${user.gamesLost}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tier.color
                                    )
                                }
                                AuraPointsPill(
                                    auraPoints = user.auraPoints,
                                    compact = true
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showHostDialog) {
        HostChallengeDialog(
            onDismiss = { showHostDialog = false },
            onStart = { title, level, stake ->
                showHostDialog = false
                activeRun = ActiveArenaRun.HostChallenge(
                    title = title.ifBlank { "${myProfile?.username ?: "Squad"} ${level.gameType.label}" },
                    level = level,
                    stakeAura = stake
                )
            }
        )
    }
}

@Composable
private fun HostChallengeDialog(
    onDismiss: () -> Unit,
    onStart: (title: String, level: AuraGameLevel, stakeAura: Long) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedLevel by remember { mutableStateOf(AuraCatalog.gameLevels.first()) }
    var stake by remember { mutableLongStateOf(100L) }
    val stakeChoices = listOf(50L, 100L, 150L, 250L)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Host Squad Challenge",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Play a round first to lock your score. Winners get Aura Positive ✨; losers get Negative Aura 💀.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 50) title = it },
                    label = { Text("Challenge Title") },
                    placeholder = { Text("Beat my streak rn") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("challenge_title_input")
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text("Game Level", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(4.dp))
                AuraCatalog.gameLevels.forEach { level ->
                    FilterChip(
                        selected = selectedLevel.levelNumber == level.levelNumber,
                        onClick = { selectedLevel = level },
                        label = { Text("${level.gameType.emoji} ${level.gameType.label}") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text("Aura Stake (±$stake)", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    stakeChoices.forEach { amount ->
                        FilterChip(
                            selected = stake == amount,
                            onClick = { stake = amount },
                            label = { Text("$amount") }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onStart(title.trim(), selectedLevel, stake) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("start_host_challenge_btn")
                    ) {
                        Text("Play & Post")
                    }
                }
            }
        }
    }
}
