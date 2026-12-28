package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.ChatThread
import com.example.data.model.UiState
import com.example.data.model.VibeSignCatalog
import com.example.data.model.VibeSignDef
import com.example.ui.components.MediaArtwork
import com.example.ui.components.SignReactionKeyboardSheet
import com.example.ui.theme.CyberMint
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftPink

@Composable
fun QuickSnapScreen(
    chatsState: UiState<List<ChatThread>>,
    allSigns: List<VibeSignDef>,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSendSnapToChat: (chat: ChatThread, caption: String, filterName: String, sign: VibeSignDef?) -> Unit,
    onPostQuickStory: (
        caption: String,
        imageKey: String?,
        mediaUri: String?,
        filterName: String,
        closeFriendsOnly: Boolean,
        signGlyph: String
    ) -> Unit,
    onOpenCreateSign: () -> Unit,
    onOpenDictionary: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_FRONT) }
    var isCaptured by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf(VibeSignCatalog.arFilters[1]) }
    var snapCaption by remember { mutableStateOf(VibeSignCatalog.snapStickerPrompts.first()) }
    var selectedImageKey by remember { mutableStateOf<String?>("img_feed_streetart") }
    var pickedMediaUri by remember { mutableStateOf<String?>(null) }
    var selectedSign by remember { mutableStateOf(allSigns.firstOrNull()) }
    var showSignSheet by remember { mutableStateOf(false) }

    val chats = (chatsState as? UiState.Success)?.data.orEmpty()
    var selectedChatId by remember(chats) { mutableStateOf(chats.firstOrNull()?.id) }
    val activeChat = remember(chats, selectedChatId) {
        chats.firstOrNull { it.id == selectedChatId } ?: chats.firstOrNull()
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedMediaUri = uri.toString()
            selectedImageKey = null
            isCaptured = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .widthIn(max = 620.dp)
            .verticalScroll(rememberScrollState())
            .padding(14.dp)
    ) {
        // Top Bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("quicksnap_back_btn")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = "Quick Snap ⚡",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Instant AR snap — keep your streaks alive",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (isCaptured) {
                OutlinedButton(
                    onClick = {
                        isCaptured = false
                        pickedMediaUri = null
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Retake")
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Snapchat-style Full AR Viewfinder
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFF141026))
        ) {
            if (!isCaptured && hasCameraPermission) {
                LiveCameraPreview(
                    lensFacing = lensFacing,
                    lifecycleOwner = lifecycleOwner,
                    modifier = Modifier.fillMaxSize()
                )
                if (selectedFilter.overlayTint != Color.Transparent) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(selectedFilter.overlayTint)
                    )
                }
            } else {
                MediaArtwork(
                    imageKey = selectedImageKey,
                    mediaUri = pickedMediaUri,
                    filterName = selectedFilter.label,
                    captionFallback = snapCaption,
                    contentDescription = "Quick Snap preview",
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Top overlay controls
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xAA141026)
                ) {
                    Text(
                        text = if (isCaptured) "✨ Snap Ready • ${selectedFilter.label}" else "${selectedFilter.badge} ${selectedFilter.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xAA141026),
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.testTag("quicksnap_gallery_btn")
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = "Pick from gallery", tint = Color.White)
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color(0xAA141026),
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(
                            onClick = {
                                if (hasCameraPermission) {
                                    lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                                        CameraSelector.LENS_FACING_FRONT
                                    } else {
                                        CameraSelector.LENS_FACING_BACK
                                    }
                                    isCaptured = false
                                } else {
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                            modifier = Modifier.testTag("quicksnap_camera_btn")
                        ) {
                            Icon(
                                imageVector = if (hasCameraPermission) Icons.Rounded.Cameraswitch else Icons.Rounded.CameraAlt,
                                contentDescription = if (hasCameraPermission) "Flip camera" else "Enable camera",
                                tint = ElectricBlue
                            )
                        }
                    }
                }
            }

            // Center Slang Banner inside viewfinder
            if (snapCaption.isNotBlank()) {
                Surface(
                    color = Color(0xBB0B0914),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 24.dp)
                ) {
                    Text(
                        text = "$snapCaption ${selectedSign?.gestureGlyph.orEmpty()}".trim(),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }

            // Bottom Shutter / Permission Action
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC0B0914))))
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                if (!hasCameraPermission && !isCaptured) {
                    Button(
                        onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Turn On Quick Camera")
                    }
                } else if (!isCaptured) {
                    Surface(
                        shape = CircleShape,
                        border = BorderStroke(4.dp, Color.White),
                        color = NeonPurple.copy(alpha = 0.75f),
                        modifier = Modifier
                            .size(66.dp)
                            .clickable {
                                isCaptured = true
                                if (selectedImageKey == null && pickedMediaUri == null) {
                                    selectedImageKey = "img_feed_streetart"
                                }
                            }
                            .testTag("quicksnap_shutter_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Bolt, contentDescription = "Snap now", tint = Color.White, modifier = Modifier.size(30.dp))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // AR Filter Chips
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            VibeSignCatalog.arFilters.forEach { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                    label = { Text("${filter.badge} ${filter.label}") }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Quick Sticker Prompts
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            VibeSignCatalog.snapStickerPrompts.forEach { sticker ->
                FilterChip(
                    selected = snapCaption == sticker,
                    onClick = { snapCaption = sticker },
                    label = { Text(sticker) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Caption + Sign Stamp
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = snapCaption,
                onValueChange = { if (it.length <= 200) snapCaption = it },
                label = { Text("Snap caption overlay") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("quicksnap_caption_input")
            )
            OutlinedButton(
                onClick = { showSignSheet = true },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .height(54.dp)
                    .testTag("quicksnap_sign_btn")
            ) {
                Text(selectedSign?.gestureGlyph ?: "🫶", fontSize = 20.sp)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 1-Tap Send to Streak Chat
        Text("Send Instant Disappearing Snap To:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))

        if (chats.isEmpty()) {
            Text(
                text = "Start a DM or Squad chat in Messages to drop streaks here!",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                chats.forEach { chat ->
                    val selected = activeChat?.id == chat.id
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) SoftPink.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (selected) SoftPink else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { selectedChatId = chat.id }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Text(
                                text = "${chat.title} 🔥${chat.streakCount}",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    activeChat?.let { target ->
                        onSendSnapToChat(target, snapCaption, selectedFilter.label, selectedSign)
                    }
                },
                enabled = !isBusy && activeChat != null,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("quicksnap_send_chat_btn")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Send Snap Drop to ${activeChat?.title ?: "Chat"} ⚡")
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Quick 24h Story Drop Buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = {
                    onPostQuickStory(
                        snapCaption.ifBlank { "Quick Snap check-in ⚡" },
                        selectedImageKey,
                        pickedMediaUri,
                        selectedFilter.label,
                        false,
                        selectedSign?.gestureGlyph ?: "🫰⚡"
                    )
                },
                enabled = !isBusy,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("quicksnap_post_story_btn")
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("24h Story", maxLines = 1)
            }

            OutlinedButton(
                onClick = {
                    onPostQuickStory(
                        snapCaption.ifBlank { "Close friends snap 🔒" },
                        selectedImageKey,
                        pickedMediaUri,
                        selectedFilter.label,
                        true,
                        selectedSign?.gestureGlyph ?: "🤙🔗"
                    )
                },
                enabled = !isBusy,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("quicksnap_close_story_btn")
            ) {
                Text("Close Friends 🔒", color = CyberMint, maxLines = 1)
            }
        }
    }

    if (showSignSheet) {
        SignReactionKeyboardSheet(
            title = "Stamp Snap with AuraSign",
            allSigns = allSigns,
            onDismiss = { showSignSheet = false },
            onSelectSign = { selectedSign = it },
            onOpenCreateSign = onOpenCreateSign,
            onOpenDictionary = onOpenDictionary
        )
    }
}
