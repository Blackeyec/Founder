package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import com.example.data.model.FitCheckFilter
import com.example.data.model.SavedPostRef
import com.example.data.model.SocialPost
import com.example.data.model.UiState
import com.example.data.model.VibeSignCatalog
import com.example.data.model.VibeSignDef
import com.example.ui.components.AvatarBubble
import com.example.ui.components.MediaArtwork
import com.example.ui.components.SignReactionKeyboardSheet
import com.example.ui.theme.CyberMint
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftPink
import com.example.ui.theme.StreakAmber

private enum class FitCheckTab(val label: String) {
    STUDIO("Upload Fit"),
    FEED("Fit Feed")
}

@Composable
fun FitCheckScreen(
    postsState: UiState<List<SocialPost>>,
    savedPosts: List<SavedPostRef>,
    allSigns: List<VibeSignDef>,
    isBusy: Boolean,
    onBack: () -> Unit,
    onPublishFitCheck: (
        caption: String,
        imageKey: String?,
        mediaUri: String?,
        filterName: String,
        tags: List<String>,
        soundTitle: String,
        onPublished: () -> Unit
    ) -> Unit,
    onOpenReactionKeyboard: (SocialPost) -> Unit,
    onQuickReact: (SocialPost, VibeSignDef) -> Unit,
    onOpenComments: (SocialPost) -> Unit,
    onToggleSave: (SocialPost, Boolean) -> Unit,
    onOpenCreateSign: () -> Unit,
    onOpenDictionary: () -> Unit
) {
    var activeTab by remember { mutableStateOf(FitCheckTab.STUDIO) }

    val savedIds = remember(savedPosts) { savedPosts.map { it.postId }.toSet() }
    val allPosts = (postsState as? UiState.Success)?.data.orEmpty()
    val fitCheckPosts = remember(allPosts) {
        allPosts.filter { post ->
            post.mediaType == "PHOTO" && post.tags.any { tag ->
                tag.equals("#FitCheck", ignoreCase = true) || tag.equals("FitCheck", ignoreCase = true)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .widthIn(max = 620.dp)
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
                    onClick = onBack,
                    modifier = Modifier.testTag("fitcheck_back_btn")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text(
                        text = "Fit Check 🪞",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Fit photos only • 12 studio filters • +50 Aura",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = SoftPink.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, SoftPink.copy(alpha = 0.45f)),
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Text(
                    text = "${fitCheckPosts.size} Fits",
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftPink,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        // Tabs
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            FitCheckTab.entries.forEach { tab ->
                val selected = activeTab == tab
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable { activeTab = tab }
                        .testTag("fitcheck_tab_${tab.name.lowercase()}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        when (activeTab) {
            FitCheckTab.STUDIO -> FitCheckUploadStudio(
                allSigns = allSigns,
                isBusy = isBusy,
                onPublishFitCheck = { caption, imageKey, mediaUri, filterName, tags, soundTitle ->
                    onPublishFitCheck(caption, imageKey, mediaUri, filterName, tags, soundTitle) {
                        activeTab = FitCheckTab.FEED
                    }
                },
                onOpenCreateSign = onOpenCreateSign,
                onOpenDictionary = onOpenDictionary
            )
            FitCheckTab.FEED -> FitCheckOnlyFeed(
                fitPosts = fitCheckPosts,
                savedIds = savedIds,
                quickSigns = allSigns.take(4),
                onJumpToStudio = { activeTab = FitCheckTab.STUDIO },
                onOpenReactionKeyboard = onOpenReactionKeyboard,
                onQuickReact = onQuickReact,
                onOpenComments = onOpenComments,
                onToggleSave = onToggleSave
            )
        }
    }
}

@Composable
private fun FitCheckUploadStudio(
    allSigns: List<VibeSignDef>,
    isBusy: Boolean,
    onPublishFitCheck: (
        caption: String,
        imageKey: String?,
        mediaUri: String?,
        filterName: String,
        tags: List<String>,
        soundTitle: String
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
    var useLiveCamera by remember { mutableStateOf(false) }
    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }

    var pickedMediaUri by remember { mutableStateOf<String?>(null) }
    var selectedImageKey by remember { mutableStateOf<String?>("img_feed_streetart") }
    var selectedFilter by remember { mutableStateOf(VibeSignCatalog.fitCheckFilters[1]) }
    var filterIntensity by remember { mutableFloatStateOf(0.95f) }
    var selectedVibeTag by remember { mutableStateOf(VibeSignCatalog.fitCheckVibeTags.first()) }
    var caption by remember { mutableStateOf(VibeSignCatalog.fitCheckPrompts.first()) }
    var selectedSign by remember { mutableStateOf(allSigns.firstOrNull()) }
    var showSignSheet by remember { mutableStateOf(false) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (granted) {
            useLiveCamera = true
        }
    }

    // Zero-permission Android Photo Picker (Images ONLY for Fit Check!)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedMediaUri = uri.toString()
            selectedImageKey = null
            useLiveCamera = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Editorial 4:5 Fit Check Frame
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.92f)
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    BorderStroke(1.5.dp, SoftPink.copy(alpha = 0.4f)),
                    RoundedCornerShape(28.dp)
                )
        ) {
            if (useLiveCamera && hasCameraPermission) {
                LiveCameraPreview(
                    lensFacing = lensFacing,
                    lifecycleOwner = lifecycleOwner,
                    modifier = Modifier.fillMaxSize()
                )
                val liveTint = VibeSignCatalog.resolveFilterTint(selectedFilter.label, filterIntensity)
                if (liveTint != Color.Transparent) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(liveTint)
                    )
                }
            } else {
                MediaArtwork(
                    imageKey = selectedImageKey,
                    mediaUri = pickedMediaUri,
                    filterName = selectedFilter.label,
                    filterIntensity = filterIntensity,
                    captionFallback = "Upload your Fit Check photo 🪞",
                    contentDescription = "Fit Check photo preview",
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Top badges + Photo Picker / Camera actions
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xBB0B0914)
                ) {
                    Text(
                        text = "${selectedFilter.badge} ${selectedFilter.label} • ${(filterIntensity * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xBB0B0914),
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.testTag("fitcheck_upload_photo_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoLibrary,
                                contentDescription = "Upload fit photo",
                                tint = ElectricBlue
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color(0xBB0B0914),
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(
                            onClick = {
                                if (!hasCameraPermission) {
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                } else if (useLiveCamera) {
                                    lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                                        CameraSelector.LENS_FACING_FRONT
                                    } else {
                                        CameraSelector.LENS_FACING_BACK
                                    }
                                } else {
                                    useLiveCamera = true
                                }
                            },
                            modifier = Modifier.testTag("fitcheck_camera_btn")
                        ) {
                            Icon(
                                imageVector = if (useLiveCamera) Icons.Rounded.Cameraswitch else Icons.Rounded.CameraAlt,
                                contentDescription = if (useLiveCamera) "Flip camera" else "Snap fit photo",
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            // Bottom Frame Overlay with Vibe Tag + Upload CTA
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC0B0914))))
                    .padding(14.dp)
            ) {
                if (useLiveCamera) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = CircleShape,
                            border = BorderStroke(4.dp, Color.White),
                            color = SoftPink.copy(alpha = 0.85f),
                            modifier = Modifier
                                .size(62.dp)
                                .clickable {
                                    useLiveCamera = false
                                    if (pickedMediaUri == null && selectedImageKey == null) {
                                        selectedImageKey = "img_feed_streetart"
                                    }
                                }
                                .testTag("fitcheck_shutter_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.CameraAlt, contentDescription = "Capture fit", tint = Color.White)
                            }
                        }
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = SoftPink.copy(alpha = 0.88f)
                        ) {
                            Text(
                                text = "FIT CHECK • $selectedVibeTag",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF0B0914),
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                        if (pickedMediaUri != null) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xCC141026),
                                modifier = Modifier.clickable {
                                    pickedMediaUri = null
                                    selectedImageKey = "img_feed_streetart"
                                }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Reset", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                }
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xCC141026),
                                modifier = Modifier.clickable {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            ) {
                                Text(
                                    text = "Tap to upload fit photo",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricBlue,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Quick photo upload & camera action row
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("fitcheck_pick_gallery_btn")
            ) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Upload Fit Photo")
            }
            OutlinedButton(
                onClick = {
                    if (hasCameraPermission) {
                        useLiveCamera = !useLiveCamera
                    } else {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("fitcheck_toggle_cam_btn")
            ) {
                Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Cam")
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 12 Live Filter Preview Strip
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Studio Filters (${VibeSignCatalog.fitCheckFilters.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = selectedFilter.vibeNote,
                style = MaterialTheme.typography.labelSmall,
                color = ElectricBlue
            )
        }
        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(VibeSignCatalog.fitCheckFilters, key = { it.id }) { filter ->
                FilterThumbnailCard(
                    filter = filter,
                    selected = selectedFilter.id == filter.id,
                    imageKey = selectedImageKey,
                    mediaUri = pickedMediaUri,
                    onClick = { selectedFilter = filter }
                )
            }
        }

        // Filter Intensity Slider
        if (selectedFilter.id != "raw") {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Intensity",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(10.dp))
                Slider(
                    value = filterIntensity,
                    onValueChange = { filterIntensity = it },
                    valueRange = 0.2f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = SoftPink,
                        activeTrackColor = NeonPurple
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("fitcheck_intensity_slider")
                )
                Text(
                    text = "${(filterIntensity * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = SoftPink,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(42.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Style / Vibe Tags
        Text("Style Tag", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            VibeSignCatalog.fitCheckVibeTags.forEach { tag ->
                FilterChip(
                    selected = selectedVibeTag == tag,
                    onClick = { selectedVibeTag = tag },
                    label = { Text(tag) }
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Quick Caption Chips
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            VibeSignCatalog.fitCheckPrompts.forEach { prompt ->
                FilterChip(
                    selected = caption == prompt,
                    onClick = { caption = prompt },
                    label = { Text(prompt) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Caption + AuraSign Stamp
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = caption,
                onValueChange = { if (it.length <= 240) caption = it },
                label = { Text("Fit caption / brands") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("fitcheck_caption_input")
            )
            OutlinedButton(
                onClick = { showSignSheet = true },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .height(54.dp)
                    .testTag("fitcheck_sign_btn")
            ) {
                Text(selectedSign?.gestureGlyph ?: "🫡", fontSize = 20.sp)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Publish Fit Check Button
        Button(
            onClick = {
                val finalCaption = "${caption.trim().ifBlank { "Fit check drop 🪞" }} ${selectedSign?.gestureGlyph.orEmpty()}".trim()
                onPublishFitCheck(
                    finalCaption,
                    selectedImageKey,
                    pickedMediaUri,
                    selectedFilter.label,
                    listOf("#FitCheck", selectedVibeTag),
                    "${selectedFilter.badge} ${selectedFilter.label} • Fit Check"
                )
            },
            enabled = !isBusy,
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SoftPink),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("fitcheck_publish_btn")
        ) {
            if (isBusy) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
            } else {
                Icon(Icons.Rounded.Checkroom, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Drop Fit Check (+50 Aura)", fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }

    if (showSignSheet) {
        SignReactionKeyboardSheet(
            title = "Stamp Fit with AuraSign",
            allSigns = allSigns,
            onDismiss = { showSignSheet = false },
            onSelectSign = { selectedSign = it },
            onOpenCreateSign = onOpenCreateSign,
            onOpenDictionary = onOpenDictionary
        )
    }
}

@Composable
private fun FilterThumbnailCard(
    filter: FitCheckFilter,
    selected: Boolean,
    imageKey: String?,
    mediaUri: String?,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(74.dp)
            .clickable(onClick = onClick)
            .testTag("fitcheck_filter_${filter.id}")
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(
                    width = if (selected) 2.5.dp else 1.dp,
                    color = if (selected) SoftPink else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(16.dp)
                )
        ) {
            MediaArtwork(
                imageKey = imageKey,
                mediaUri = mediaUri,
                filterName = filter.label,
                filterIntensity = 1f,
                captionFallback = filter.badge,
                contentDescription = "${filter.label} filter preview",
                modifier = Modifier.fillMaxSize()
            )
            Text(
                text = filter.badge,
                fontSize = 14.sp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = filter.label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) SoftPink else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FitCheckOnlyFeed(
    fitPosts: List<SocialPost>,
    savedIds: Set<String>,
    quickSigns: List<VibeSignDef>,
    onJumpToStudio: () -> Unit,
    onOpenReactionKeyboard: (SocialPost) -> Unit,
    onQuickReact: (SocialPost, VibeSignDef) -> Unit,
    onOpenComments: (SocialPost) -> Unit,
    onToggleSave: (SocialPost, Boolean) -> Unit
) {
    if (fitPosts.isEmpty()) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(28.dp)
                ) {
                    Text(text = "🪞", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No Fit Checks dropped yet",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Upload your outfit photo with 12 studio filters to kick off the Fit Check feed and earn +50 Aura!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onJumpToStudio,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SoftPink),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Upload First Fit 🪞", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(fitPosts, key = { it.id }) { post ->
            val isSaved = post.id in savedIds
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, SoftPink.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AvatarBubble(
                                name = post.authorName,
                                photoUrl = post.authorPhotoUrl,
                                size = 40.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(post.authorName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${post.authorHandle} • ${post.filterName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricBlue
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = CyberMint.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "FIT CHECK",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberMint,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(0.95f)
                            .clip(RoundedCornerShape(20.dp))
                    ) {
                        MediaArtwork(
                            imageKey = post.imageKey,
                            mediaUri = post.mediaUri,
                            filterName = post.filterName,
                            captionFallback = post.caption,
                            contentDescription = "Fit check by ${post.authorName}",
                            modifier = Modifier.fillMaxSize()
                        )
                        val styleTag = post.tags.firstOrNull { !it.equals("#FitCheck", ignoreCase = true) }
                        if (!styleTag.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xCC0B0914),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = styleTag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StreakAmber,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(post.caption, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            quickSigns.forEach { sign ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = sign.accentColor.copy(alpha = 0.14f),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clickable { onQuickReact(post, sign) }
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 10.dp)
                                    ) {
                                        Text(sign.gestureGlyph, fontSize = 18.sp)
                                    }
                                }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onOpenReactionKeyboard(post) }) {
                                Icon(Icons.Rounded.Gesture, contentDescription = "Rate with sign", tint = NeonPurple)
                            }
                            IconButton(onClick = { onOpenComments(post) }) {
                                Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comments")
                            }
                            IconButton(onClick = { onToggleSave(post, isSaved) }) {
                                Icon(
                                    imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = "Save fit",
                                    tint = if (isSaved) SoftPink else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
