package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.VibeSignCatalog
import com.example.ui.components.MediaArtwork
import com.example.ui.theme.CyberMint
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftPink

enum class CreateMode(val label: String) {
    POST("Post"),
    REEL("Reel 🎬"),
    STORY("Story 24h"),
    SIGN("Custom Sign ✨")
}

@Composable
fun CreateStudioScreen(
    initialMode: CreateMode = CreateMode.POST,
    isBusy: Boolean,
    onPublishPost: (
        caption: String,
        mediaType: String,
        imageKey: String?,
        mediaUri: String?,
        filterName: String,
        soundTitle: String?,
        tags: List<String>,
        visibility: String
    ) -> Unit,
    onPublishStory: (
        caption: String,
        imageKey: String?,
        mediaUri: String?,
        filterName: String,
        closeFriendsOnly: Boolean,
        signPromptGlyph: String
    ) -> Unit,
    onOpenCreateSignDialog: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var createMode by remember(initialMode) { mutableStateOf(initialMode) }
    var caption by remember { mutableStateOf("") }
    var tagsText by remember { mutableStateOf("#AuraEra #NoCap") }
    var soundTitle by remember { mutableStateOf("Midnight Bounce — Original Audio") }
    var selectedFilter by remember { mutableStateOf(VibeSignCatalog.arFilters[1]) }
    var selectedImageKey by remember { mutableStateOf<String?>("img_feed_skate") }
    var pickedMediaUri by remember { mutableStateOf<String?>(null) }
    var closeFriendsOnly by remember { mutableStateOf(false) }
    var useCameraLive by remember { mutableStateOf(false) }
    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (granted) useCameraLive = true
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedMediaUri = uri.toString()
            selectedImageKey = null
            useCameraLive = false
        }
    }

    val presetScenes = remember {
        listOf(
            "img_feed_skate" to "Neon Skate",
            "img_feed_studio" to "Beat Lab",
            "img_feed_streetart" to "Cyber Alley"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .widthIn(max = 620.dp)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Create Studio",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Snap with AR filters, drop a 24h story, publish a reel, or invent an AuraSign",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Mode selector
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            CreateMode.entries.forEach { mode ->
                FilterChip(
                    selected = createMode == mode,
                    onClick = {
                        if (mode == CreateMode.SIGN) {
                            onOpenCreateSignDialog()
                        } else {
                            createMode = mode
                        }
                    },
                    label = { Text(mode.label) },
                    modifier = Modifier.testTag("create_mode_${mode.name.lowercase()}")
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Camera / Media AR Viewport
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(Color(0xFF141026))
        ) {
            if (useCameraLive && hasCameraPermission) {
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
                    captionFallback = caption.ifBlank { "Your Vibe Drop" },
                    contentDescription = "Media preview",
                    modifier = Modifier.fillMaxSize()
                )
            }

            // AR Filter badge overlay
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xAA141026),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            ) {
                Text(
                    text = "${selectedFilter.badge} AR: ${selectedFilter.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            // Top-right camera controls
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
            ) {
                if (useCameraLive && hasCameraPermission) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xAA141026),
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(onClick = {
                            lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                                CameraSelector.LENS_FACING_FRONT
                            } else {
                                CameraSelector.LENS_FACING_BACK
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Rounded.Cameraswitch,
                                contentDescription = "Switch camera",
                                tint = Color.White
                            )
                        }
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
                                useCameraLive = !useCameraLive
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        modifier = Modifier.testTag("toggle_live_camera_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = "Live AR Camera",
                            tint = if (useCameraLive) ElectricBlue else Color.White
                        )
                    }
                }
            }

            // Shutter snap button when camera live
            if (useCameraLive && hasCameraPermission) {
                Surface(
                    shape = CircleShape,
                    border = BorderStroke(3.dp, Color.White),
                    color = NeonPurple.copy(alpha = 0.7f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 14.dp)
                        .size(62.dp)
                        .clickable {
                            useCameraLive = false
                            if (selectedImageKey == null && pickedMediaUri == null) {
                                selectedImageKey = "img_feed_streetart"
                            }
                        }
                        .testTag("snap_shutter_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Capture snap",
                            tint = Color.White
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Gallery Picker + Scene Presets
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            OutlinedButton(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("pick_photo_btn")
            ) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Gallery")
            }

            presetScenes.forEach { (key, label) ->
                val selected = selectedImageKey == key && pickedMediaUri == null
                FilterChip(
                    selected = selected,
                    onClick = {
                        selectedImageKey = key
                        pickedMediaUri = null
                        useCameraLive = false
                    },
                    label = { Text(label) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // AR Filter Strip
        Text("AR Filter Effect", style = MaterialTheme.typography.labelLarge)
        Spacer(modifier = Modifier.height(6.dp))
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

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = caption,
            onValueChange = { if (it.length <= 500) caption = it },
            label = {
                Text(
                    if (createMode == CreateMode.STORY) "Story Caption or Vibe Prompt"
                    else "Caption your drop..."
                )
            },
            maxLines = 3,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("create_caption_input")
        )

        if (createMode == CreateMode.REEL) {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = soundTitle,
                onValueChange = { if (it.length <= 100) soundTitle = it },
                label = { Text("Reel Audio Track") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (createMode != CreateMode.STORY) {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = tagsText,
                onValueChange = { tagsText = it },
                label = { Text("Tags (space separated)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Column {
                Text(
                    text = if (closeFriendsOnly) "Close Friends Only 🔒" else "Public Feed & Discovery 🌍",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (closeFriendsOnly) CyberMint else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (closeFriendsOnly) "Visible strictly to your inner circle" else "Discoverable on Aura",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = closeFriendsOnly,
                onCheckedChange = { closeFriendsOnly = it },
                modifier = Modifier.testTag("create_close_friends_switch")
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = {
                val finalCaption = caption.trim().ifBlank {
                    when (createMode) {
                        CreateMode.STORY -> "Live vibe check ✨"
                        CreateMode.REEL -> "New kinetic reel drop 🎬"
                        else -> "Fresh Aura drop ⚡"
                    }
                }
                if (createMode == CreateMode.STORY) {
                    onPublishStory(
                        finalCaption,
                        selectedImageKey,
                        pickedMediaUri,
                        selectedFilter.label,
                        closeFriendsOnly,
                        "🫰⚡"
                    )
                } else {
                    val mediaType = if (createMode == CreateMode.REEL) "REEL" else "PHOTO"
                    val parsedTags = tagsText.split(" ").filter { it.isNotBlank() }.take(8)
                    onPublishPost(
                        finalCaption,
                        mediaType,
                        selectedImageKey,
                        pickedMediaUri,
                        selectedFilter.label,
                        if (createMode == CreateMode.REEL) soundTitle else null,
                        parsedTags,
                        if (closeFriendsOnly) "CLOSE_FRIENDS" else "PUBLIC"
                    )
                }
                caption = ""
            },
            enabled = !isBusy,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("publish_drop_button")
        ) {
            if (isBusy) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.5.dp
                )
            } else {
                Text(
                    text = when (createMode) {
                        CreateMode.STORY -> "Share 24h Story ✨"
                        CreateMode.REEL -> "Publish Reel 🎬"
                        else -> "Post to Aura ⚡"
                    },
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
internal fun LiveCameraPreview(
    lensFacing: Int,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val previewView = remember { PreviewView(context) }

    DisposableEffect(lensFacing, lifecycleOwner) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        val listener = Runnable {
            try {
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val selector = CameraSelector.Builder()
                    .requireLensFacing(lensFacing)
                    .build()
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview)
            } catch (_: Exception) {
                // Emulator or device without requested lens falls back cleanly
            }
        }
        cameraProviderFuture.addListener(listener, executor)
        onDispose {
            try {
                cameraProviderFuture.get().unbindAll()
            } catch (_: Exception) {
            }
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}
