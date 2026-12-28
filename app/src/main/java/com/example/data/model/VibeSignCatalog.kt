package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorMatrix
import com.example.R

enum class SignCategory(val label: String, val badgeGlyph: String, val color: Color) {
    LOVE("Love", "🫶", Color(0xFFFF6EC7)),
    RESPECT("Respect", "🫡", Color(0xFF00E5FF)),
    EXCITEMENT("Excitement", "⚡", Color(0xFFB565FF)),
    LAUGHTER("Laughter", "💀", Color(0xFFFFB703)),
    SURPRISE("Surprise", "🫨", Color(0xFF2EE59D)),
    FRIENDSHIP("Friendship", "🤙", Color(0xFF70A1FF)),
    SARCASM("Sarcasm", "💅", Color(0xFFFF5A79)),
    MOOD("Mood", "🫠", Color(0xFFA29BFE)),
    CUSTOM("Custom", "✨", Color(0xFFE056FD))
}

enum class SignMotionStyle(val label: String) {
    PULSE("Pulse"),
    ORBIT("Orbit"),
    BURST("Burst"),
    WAVE("Wave")
}

data class VibeSignDef(
    val id: String,
    val name: String,
    val slangMeaning: String,
    val howToThrow: String,
    val category: SignCategory,
    val gestureGlyph: String,
    val auraSymbol: String,
    val motionStyle: SignMotionStyle,
    val accentColor: Color,
    val originTag: String,
    val popularityScore: Int,
    val isUserCreated: Boolean = false,
    val creatorName: String = "Aura Core"
)

data class ArFilterOption(
    val id: String,
    val label: String,
    val overlayTint: Color,
    val badge: String
)

data class FitCheckFilter(
    val id: String,
    val label: String,
    val badge: String,
    val overlayTint: Color = Color.Transparent,
    val saturation: Float = 1f,
    val contrast: Float = 1f,
    val brightness: Float = 0f,
    val redScale: Float = 1f,
    val greenScale: Float = 1f,
    val blueScale: Float = 1f,
    val vibeNote: String = ""
)

data class ProfileThemeOption(
    val id: String,
    val label: String,
    val startColor: Color,
    val endColor: Color
)

data class ChatThemeOption(
    val id: String,
    val label: String,
    val bubbleGradientStart: Color,
    val bubbleGradientEnd: Color
)

object VibeSignCatalog {
    val builtInSigns: List<VibeSignDef> = listOf(
        VibeSignDef(
            id = "heart_lock",
            name = "Heart Lock",
            slangMeaning = "Pure main-character love — zero doubt, all heart.",
            howToThrow = "Curve both index fingers into an open halo, then tap thumbs twice.",
            category = SignCategory.LOVE,
            gestureGlyph = "🫶",
            auraSymbol = "💖",
            motionStyle = SignMotionStyle.PULSE,
            accentColor = Color(0xFFFF6EC7),
            originTag = "Gen Z Core",
            popularityScore = 98
        ),
        VibeSignDef(
            id = "soft_bloom",
            name = "Soft Bloom",
            slangMeaning = "Wholesome comfort energy — protects your peace.",
            howToThrow = "Cup palm upward and blossom fingers outward in slow motion.",
            category = SignCategory.LOVE,
            gestureGlyph = "🫰",
            auraSymbol = "🌸",
            motionStyle = SignMotionStyle.WAVE,
            accentColor = Color(0xFFFF85D0),
            originTag = "Cozy Tok",
            popularityScore = 89
        ),
        VibeSignDef(
            id = "crown_tap",
            name = "Crown Tap",
            slangMeaning = "Instant respect — aura +1000, real one certified.",
            howToThrow = "Tap two fingers above your brow and flick outward toward them.",
            category = SignCategory.RESPECT,
            gestureGlyph = "🫡",
            auraSymbol = "👑",
            motionStyle = SignMotionStyle.PULSE,
            accentColor = Color(0xFF00E5FF),
            originTag = "Creator Guild",
            popularityScore = 95
        ),
        VibeSignDef(
            id = "bow_wave",
            name = "Lowkey Salute",
            slangMeaning = "Quiet nod of ultimate respect for a clean drop.",
            howToThrow = "Flat palm tilt at chest height with a sharp chin nod.",
            category = SignCategory.RESPECT,
            gestureGlyph = "🙌",
            auraSymbol = "💠",
            motionStyle = SignMotionStyle.WAVE,
            accentColor = Color(0xFF38BDF8),
            originTag = "Street Pack",
            popularityScore = 84
        ),
        VibeSignDef(
            id = "spark_snap",
            name = "Spark Snap",
            slangMeaning = "Unstoppable hype — this just broke the feed.",
            howToThrow = "Double thumb-snap upward while flaring all five fingers.",
            category = SignCategory.EXCITEMENT,
            gestureGlyph = "🫰⚡",
            auraSymbol = "⚡",
            motionStyle = SignMotionStyle.BURST,
            accentColor = Color(0xFFB565FF),
            originTag = "Hype Lab",
            popularityScore = 99
        ),
        VibeSignDef(
            id = "fire_flick",
            name = "Neon Flare",
            slangMeaning = "Zero skips, certified banger, pure adrenaline.",
            howToThrow = "Circle wrist once and launch peace fingers straight up.",
            category = SignCategory.EXCITEMENT,
            gestureGlyph = "🔥🤟",
            auraSymbol = "✨",
            motionStyle = SignMotionStyle.ORBIT,
            accentColor = Color(0xFFC084FC),
            originTag = "Night Shift",
            popularityScore = 92
        ),
        VibeSignDef(
            id = "skull_wave",
            name = "Skull Wave",
            slangMeaning = "I'm actually weak — funniest thing on my timeline.",
            howToThrow = "Drop jaw, cross wrists loosely, and wiggle fingers sideways.",
            category = SignCategory.LAUGHTER,
            gestureGlyph = "💀👋",
            auraSymbol = "💫",
            motionStyle = SignMotionStyle.WAVE,
            accentColor = Color(0xFFFFB703),
            originTag = "Meme Vault",
            popularityScore = 97
        ),
        VibeSignDef(
            id = "tea_spill",
            name = "Spill Dash",
            slangMeaning = "Laughing because the chaos is too accurate.",
            howToThrow = "Pinch imaginary cup and tip wrist 45 degrees with a grin.",
            category = SignCategory.LAUGHTER,
            gestureGlyph = "😂🫖",
            auraSymbol = "💥",
            motionStyle = SignMotionStyle.BURST,
            accentColor = Color(0xFFFBBF24),
            originTag = "Group Chat",
            popularityScore = 88
        ),
        VibeSignDef(
            id = "jaw_drop_v",
            name = "Plot Twist V",
            slangMeaning = "No way fr?! Did NOT see that arc coming.",
            howToThrow = "Pop a V-sign beside your eye and twist outward fast.",
            category = SignCategory.SURPRISE,
            gestureGlyph = "🫨✌️",
            auraSymbol = "🌀",
            motionStyle = SignMotionStyle.BURST,
            accentColor = Color(0xFF2EE59D),
            originTag = "Story Drops",
            popularityScore = 91
        ),
        VibeSignDef(
            id = "gasp_halo",
            name = "Shock Orbit",
            slangMeaning = "Mind blown — pause everything and replay that.",
            howToThrow = "Draw a quick circle around your temple with index finger.",
            category = SignCategory.SURPRISE,
            gestureGlyph = "🤯🖐️",
            auraSymbol = "🌟",
            motionStyle = SignMotionStyle.ORBIT,
            accentColor = Color(0xFF34D399),
            originTag = "Reels Lab",
            popularityScore = 83
        ),
        VibeSignDef(
            id = "pinky_link",
            name = "Pinky Link",
            slangMeaning = "Day one energy — locked in forever, no flaking.",
            howToThrow = "Extend pinky and thumb, twist gently like a lock click.",
            category = SignCategory.FRIENDSHIP,
            gestureGlyph = "🤙🔗",
            auraSymbol = "🤝",
            motionStyle = SignMotionStyle.ORBIT,
            accentColor = Color(0xFF60A5FA),
            originTag = "Bestie Pack",
            popularityScore = 94
        ),
        VibeSignDef(
            id = "squad_bump",
            name = "Squad Pulse",
            slangMeaning = "Squad up! Instant vibe sync with the crew.",
            howToThrow = "Fist bump air twice, then open palm toward the camera.",
            category = SignCategory.FRIENDSHIP,
            gestureGlyph = "🤜✨",
            auraSymbol = "🫂",
            motionStyle = SignMotionStyle.PULSE,
            accentColor = Color(0xFF818CF8),
            originTag = "Squads",
            popularityScore = 86
        ),
        VibeSignDef(
            id = "side_eye_flick",
            name = "Sure Bestie",
            slangMeaning = "Playful sarcasm — okay, delulu mode activated.",
            howToThrow = "Hold relaxed hand upright and flick pinky-side outward once.",
            category = SignCategory.SARCASM,
            gestureGlyph = "💅🙄",
            auraSymbol = "⚡",
            motionStyle = SignMotionStyle.WAVE,
            accentColor = Color(0xFFFF5A79),
            originTag = "Snark Club",
            popularityScore = 93
        ),
        VibeSignDef(
            id = "cap_check",
            name = "Cap Check",
            slangMeaning = "Hmm, suspiciously bold claim — receipts please.",
            howToThrow = "Tap imaginary brim twice with thumb and index pinch.",
            category = SignCategory.SARCASM,
            gestureGlyph = "🧢👌",
            auraSymbol = "🔍",
            motionStyle = SignMotionStyle.PULSE,
            accentColor = Color(0xFFFB7185),
            originTag = "Comment Wars",
            popularityScore = 87
        ),
        VibeSignDef(
            id = "cloud_float",
            name = "Cloud Float",
            slangMeaning = "Lowkey chill, unbothered, floating above the noise.",
            howToThrow = "Drift flat hand slowly across chest like a calm wave.",
            category = SignCategory.MOOD,
            gestureGlyph = "🫠🌊",
            auraSymbol = "☁️",
            motionStyle = SignMotionStyle.WAVE,
            accentColor = Color(0xFFA78BFA),
            originTag = "Late Night",
            popularityScore = 96
        ),
        VibeSignDef(
            id = "aura_reset",
            name = "Aura Reset",
            slangMeaning = "Deep breath, main-quest energy restored.",
            howToThrow = "Bring fingertips together at heart center and exhale outward.",
            category = SignCategory.MOOD,
            gestureGlyph = "🧘✨",
            auraSymbol = "🌙",
            motionStyle = SignMotionStyle.ORBIT,
            accentColor = Color(0xFF9D4EDD),
            originTag = "Wellness Vibe",
            popularityScore = 85
        )
    )

    val arFilters: List<ArFilterOption> = listOf(
        ArFilterOption("none", "Raw", Color.Transparent, "📷"),
        ArFilterOption("cyber_neon", "Cyber Neon", Color(0x44B565FF), "⚡"),
        ArFilterOption("vapor_glow", "Vapor Glow", Color(0x44FF6EC7), "🌸"),
        ArFilterOption("electric_ice", "Electric Ice", Color(0x4400E5FF), "🧊"),
        ArFilterOption("midnight_film", "Midnight Film", Color(0x55141026), "🎞️")
    )

    val fitCheckFilters: List<FitCheckFilter> = listOf(
        FitCheckFilter(
            id = "raw",
            label = "Raw",
            badge = "📷",
            vibeNote = "Natural lens"
        ),
        FitCheckFilter(
            id = "clean_flash",
            label = "Clean Flash",
            badge = "📸",
            overlayTint = Color(0x14FFFFFF),
            saturation = 1.12f,
            contrast = 1.14f,
            brightness = 14f,
            vibeNote = "Crisp mirror flash"
        ),
        FitCheckFilter(
            id = "golden_hour",
            label = "Golden Hour",
            badge = "🌇",
            overlayTint = Color(0x28FF9E2C),
            saturation = 1.22f,
            contrast = 1.06f,
            brightness = 8f,
            redScale = 1.12f,
            greenScale = 1.02f,
            blueScale = 0.84f,
            vibeNote = "Sunset warmth"
        ),
        FitCheckFilter(
            id = "y2k_chrome",
            label = "Y2K Chrome",
            badge = "💿",
            overlayTint = Color(0x26A8D8FF),
            saturation = 0.72f,
            contrast = 1.24f,
            brightness = 6f,
            redScale = 0.94f,
            greenScale = 1.0f,
            blueScale = 1.12f,
            vibeNote = "2000s flash pop"
        ),
        FitCheckFilter(
            id = "bw_noir",
            label = "B&W Noir",
            badge = "🖤",
            overlayTint = Color(0x18000000),
            saturation = 0f,
            contrast = 1.32f,
            brightness = -4f,
            vibeNote = "Editorial mono"
        ),
        FitCheckFilter(
            id = "vintage_98",
            label = "Vintage 98",
            badge = "🎞️",
            overlayTint = Color(0x2CD6A86E),
            saturation = 0.78f,
            contrast = 0.95f,
            brightness = 10f,
            redScale = 1.1f,
            greenScale = 1.0f,
            blueScale = 0.78f,
            vibeNote = "Disposable film"
        ),
        FitCheckFilter(
            id = "cyber_neon",
            label = "Cyber Neon",
            badge = "⚡",
            overlayTint = Color(0x3AB565FF),
            saturation = 1.28f,
            contrast = 1.15f,
            brightness = -2f,
            redScale = 1.06f,
            greenScale = 0.9f,
            blueScale = 1.16f,
            vibeNote = "Purple street glow"
        ),
        FitCheckFilter(
            id = "vapor_rose",
            label = "Vapor Rose",
            badge = "🌸",
            overlayTint = Color(0x36FF6EC7),
            saturation = 1.18f,
            contrast = 1.05f,
            brightness = 10f,
            redScale = 1.12f,
            greenScale = 0.94f,
            blueScale = 1.08f,
            vibeNote = "Soft blush dream"
        ),
        FitCheckFilter(
            id = "electric_ice",
            label = "Electric Ice",
            badge = "🧊",
            overlayTint = Color(0x3200E5FF),
            saturation = 1.1f,
            contrast = 1.12f,
            brightness = 4f,
            redScale = 0.86f,
            greenScale = 1.04f,
            blueScale = 1.18f,
            vibeNote = "Cool studio tint"
        ),
        FitCheckFilter(
            id = "emerald_aura",
            label = "Emerald Aura",
            badge = "💚",
            overlayTint = Color(0x262EE59D),
            saturation = 1.16f,
            contrast = 1.1f,
            brightness = 2f,
            redScale = 0.88f,
            greenScale = 1.12f,
            blueScale = 0.98f,
            vibeNote = "Mint cyber edge"
        ),
        FitCheckFilter(
            id = "faded_matte",
            label = "Faded Matte",
            badge = "☁️",
            overlayTint = Color(0x24C8BEE6),
            saturation = 0.68f,
            contrast = 0.84f,
            brightness = 18f,
            vibeNote = "Low-contrast indie"
        ),
        FitCheckFilter(
            id = "midnight_drip",
            label = "Midnight Drip",
            badge = "🌙",
            overlayTint = Color(0x40141026),
            saturation = 1.05f,
            contrast = 1.28f,
            brightness = -14f,
            redScale = 0.92f,
            greenScale = 0.92f,
            blueScale = 1.12f,
            vibeNote = "High-contrast night"
        )
    )

    val fitCheckVibeTags: List<String> = listOf(
        "#OOTD",
        "#Streetwear",
        "#Y2K",
        "#CleanFit",
        "#NightOut",
        "#Thrifted",
        "#GymFit",
        "#Minimal"
    )

    val fitCheckPrompts: List<String> = listOf(
        "Rate this fit 1–10 ✨",
        "Zero effort, +1000 Aura",
        "Thrifted the whole arc",
        "Outside fit check 🔥",
        "Main character jacket"
    )

    fun resolveFitCheckFilter(filterName: String): FitCheckFilter? =
        fitCheckFilters.firstOrNull { it.label.equals(filterName, ignoreCase = true) }

    fun resolveFilterTint(filterName: String, intensity: Float = 1f): Color {
        val t = intensity.coerceIn(0f, 1f)
        val fitTint = resolveFitCheckFilter(filterName)?.overlayTint
        val base = fitTint ?: arFilters.firstOrNull { it.label.equals(filterName, ignoreCase = true) }
            ?.overlayTint ?: Color.Transparent
        return if (base == Color.Transparent) Color.Transparent
        else base.copy(alpha = (base.alpha * t).coerceIn(0f, 1f))
    }

    fun resolveColorMatrix(filterName: String, intensity: Float = 1f): ColorMatrix? {
        val f = resolveFitCheckFilter(filterName) ?: return null
        if (f.id == "raw") return null
        val t = intensity.coerceIn(0f, 1f)
        if (t <= 0.01f) return null

        val sat = 1f + (f.saturation - 1f) * t
        val con = 1f + (f.contrast - 1f) * t
        val bright = f.brightness * t
        val rMul = 1f + (f.redScale - 1f) * t
        val gMul = 1f + (f.greenScale - 1f) * t
        val bMul = 1f + (f.blueScale - 1f) * t

        val satMatrix = ColorMatrix().apply { setToSaturation(sat) }
        val offset = ((-0.5f * con) + 0.5f) * 255f + bright
        val toneMatrix = ColorMatrix(
            floatArrayOf(
                con * rMul, 0f, 0f, 0f, offset,
                0f, con * gMul, 0f, 0f, offset,
                0f, 0f, con * bMul, 0f, offset,
                0f, 0f, 0f, 1f, 0f
            )
        )
        toneMatrix.timesAssign(satMatrix)
        return toneMatrix
    }

    val profileThemes: List<ProfileThemeOption> = listOf(
        ProfileThemeOption("NEON_OBSIDIAN", "Neon Obsidian", Color(0xFF7B2CBF), Color(0xFF00E5FF)),
        ProfileThemeOption("ELECTRIC_CYBER", "Electric Cyber", Color(0xFF0088CC), Color(0xFF2EE59D)),
        ProfileThemeOption("VAPOR_ROSE", "Vapor Rose", Color(0xFFFF6EC7), Color(0xFF9D4EDD)),
        ProfileThemeOption("AURORA_MINT", "Aurora Mint", Color(0xFF2EE59D), Color(0xFF70A1FF))
    )

    val chatThemes: List<ChatThemeOption> = listOf(
        ChatThemeOption("NEON_PURPLE", "Neon Purple", Color(0xFF7B2CBF), Color(0xFFB565FF)),
        ChatThemeOption("CYBER_BLUE", "Cyber Blue", Color(0xFF0077B6), Color(0xFF00E5FF)),
        ChatThemeOption("PINK_GLOW", "Pink Glow", Color(0xFFD63384), Color(0xFFFF6EC7)),
        ChatThemeOption("OBSIDIAN", "Obsidian", Color(0xFF28204A), Color(0xFF473B7B))
    )

    val moodPresets: List<Pair<String, String>> = listOf(
        "Vibing" to "✨",
        "Hype Mode" to "⚡",
        "Lowkey Chill" to "🫠",
        "Creating" to "🎧",
        "Locked In" to "🤙",
        "Night Owl" to "🌙"
    )

    val badgeOptions: List<String> = listOf(
        "Sign Architect",
        "Day One",
        "Streak Master",
        "Reel Creator",
        "Aura +1000"
    )

    val slangVentPrompts: List<String> = listOf(
        "Lowkey crashing out",
        "It's giving Monday",
        "No cap I'm cooked",
        "Delulu is the solulu",
        "Aura check failed",
        "Overthinking at 2AM",
        "Need a vibe reset",
        "Unfiltered hot take"
    )

    val ventAliasPool: List<String> = listOf(
        "Neon Ghost",
        "Midnight Anon",
        "Cyber Otter",
        "Lowkey Comet",
        "Pixel Nomad",
        "Velvet Static"
    )

    val snapStickerPrompts: List<String> = listOf(
        "POV: Out rn ⚡",
        "Aura check ✨",
        "Unfiltered drop 📸",
        "Streak save 🔥",
        "Send signs back 🫶"
    )

    data class StarterDiscordChannel(
        val serverName: String,
        val channelName: String,
        val topic: String,
        val channelKind: String,
        val initialVoiceCount: Long,
        val starterMessage: String,
        val starterSignGlyph: String
    )

    val starterDiscordChannels: List<StarterDiscordChannel> = listOf(
        StarterDiscordChannel(
            serverName = "Aura HQ",
            channelName = "general-vibes",
            topic = "Main hangout for daily check-ins, streaks, and fresh AuraSigns ✨",
            channelKind = "TEXT",
            initialVoiceCount = 0L,
            starterMessage = "Yo squad! Drop your current mood + signature AuraSign below ⚡",
            starterSignGlyph = "🫰⚡"
        ),
        StarterDiscordChannel(
            serverName = "Aura HQ",
            channelName = "vent-and-rant",
            topic = "No judgment zone — vent about school, work, or 2AM chaos 😤",
            channelKind = "TEXT",
            initialVoiceCount = 0L,
            starterMessage = "Safe space activated. Let off steam & throw supportive signs 🫶",
            starterSignGlyph = "🫶"
        ),
        StarterDiscordChannel(
            serverName = "Meme & Drip Lab",
            channelName = "meme-vault",
            topic = "Unhinged screenshots, hot takes, and Skull Wave moments 💀",
            channelKind = "TEXT",
            initialVoiceCount = 0L,
            starterMessage = "If it makes you drop a 💀👋 it belongs right here.",
            starterSignGlyph = "💀👋"
        ),
        StarterDiscordChannel(
            serverName = "Meme & Drip Lab",
            channelName = "fit-check",
            topic = "Rate fits with Crown Tap & Spark Snap reactions 🔥",
            channelKind = "TEXT",
            initialVoiceCount = 0L,
            starterMessage = "Drop today's fit description or aura score — only honest vibes!",
            starterSignGlyph = "🫡"
        ),
        StarterDiscordChannel(
            serverName = "Voice Stages",
            channelName = "chill-vc",
            topic = "Live study, lo-fi beats & late-night voice hangout 🎧",
            channelKind = "VOICE",
            initialVoiceCount = 4L,
            starterMessage = "Lo-fi radio running in #chill-vc — tap Join Voice to hop in!",
            starterSignGlyph = "🫠🌊"
        )
    )

    @DrawableRes
    fun resolveDrawable(key: String?): Int? = when (key) {
        "img_welcome_hero" -> R.drawable.img_welcome_hero
        "img_feed_skate" -> R.drawable.img_feed_skate
        "img_feed_studio" -> R.drawable.img_feed_studio
        "img_feed_streetart" -> R.drawable.img_feed_streetart
        else -> null
    }

    fun findById(id: String): VibeSignDef? = builtInSigns.firstOrNull { it.id == id }
}

enum class VentMoodLevel(val id: String, val label: String, val emoji: String) {
    LOWKEY("LOWKEY", "Lowkey Annoyed", "🫠"),
    SPICY("SPICY", "Spicy Rant", "🌶️"),
    CRASH_OUT("CRASH_OUT", "Crashing Out", "💥"),
    CHILL_NOW("CHILL_NOW", "Feeling Better", "🫧")
}

data class AuraTierInfo(
    val label: String,
    val badgeEmoji: String,
    val color: Color,
    val tagline: String
)

enum class AuraGameType(val label: String, val emoji: String, val subtitle: String) {
    SIGN_MATCH("Sign Speed Match", "⚡", "Match Gen Z slang meanings to the right AuraSign glyph."),
    VIBE_OR_CAP("Vibe or Cap?", "🧢", "Rapid-fire Gen Z & Alpha slang showdown."),
    AURA_REFLEX("Aura Reflex Tap", "🎯", "Tap glowing Aura orbs and dodge Red Flags!")
}

data class AuraGameLevel(
    val levelNumber: Long,
    val title: String,
    val gameType: AuraGameType,
    val rewardAura: Long,
    val suggestedStake: Long,
    val targetHint: String
)

data class VibeOrCapQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val slangNote: String
)

object AuraCatalog {
    const val AURA_REEL_REWARD = 80L
    const val AURA_PHOTO_REWARD = 50L
    const val AURA_STORY_REWARD = 25L
    const val AURA_VENT_REWARD = 15L
    const val AURA_CHANNEL_MSG_REWARD = 10L
    const val AURA_REACTION_REWARD = 5L
    const val AURA_PER_MINUTE_REWARD = 10L

    fun computeTier(points: Long): AuraTierInfo = when {
        points >= 2000L -> AuraTierInfo("Mythic Aura", "👑", Color(0xFFFFB703), "Literally untouchable")
        points >= 1000L -> AuraTierInfo("Main Character", "✨", Color(0xFF00E5FF), "Whole timeline watches")
        points >= 500L -> AuraTierInfo("Iconic", "⚡", Color(0xFFB565FF), "Major squad energy")
        points >= 200L -> AuraTierInfo("Cooking", "🔥", Color(0xFF2EE59D), "Stacking W's daily")
        points >= 0L -> AuraTierInfo("Rising Aura", "🌟", Color(0xFFFF6EC7), "Building the glow")
        else -> AuraTierInfo("Negative Aura", "💀", Color(0xFFFF5A79), "Time for a comeback arc")
    }

    val gameLevels: List<AuraGameLevel> = listOf(
        AuraGameLevel(
            levelNumber = 1L,
            title = "Level 1 • Sign Speed Match",
            gameType = AuraGameType.SIGN_MATCH,
            rewardAura = 60L,
            suggestedStake = 50L,
            targetHint = "5 slang prompts • Match fast for bonus pts"
        ),
        AuraGameLevel(
            levelNumber = 2L,
            title = "Level 2 • Vibe or Cap?",
            gameType = AuraGameType.VIBE_OR_CAP,
            rewardAura = 90L,
            suggestedStake = 100L,
            targetHint = "5 Gen Z & Alpha trivia rounds"
        ),
        AuraGameLevel(
            levelNumber = 3L,
            title = "Level 3 • Aura Reflex Rush",
            gameType = AuraGameType.AURA_REFLEX,
            rewardAura = 120L,
            suggestedStake = 150L,
            targetHint = "15 sec • Tap ✨ Aura, dodge 🚩 Red Flags"
        )
    )

    val vibeOrCapQuestions: List<VibeOrCapQuestion> = listOf(
        VibeOrCapQuestion(
            prompt = "Your friend drops the cleanest fit check with zero effort. What happens to their Aura?",
            options = listOf("+1000 Aura", "-500 Aura", "NPC Reset", "Timeout"),
            correctIndex = 0,
            slangNote = "Effortless confidence = instant +1000 Aura."
        ),
        VibeOrCapQuestion(
            prompt = "What does 'no cap' mean in Gen Z & Alpha slang?",
            options = listOf("Forgot my hat", "For real / not lying", "Going offline", "Low battery"),
            correctIndex = 1,
            slangNote = "No cap = pure honesty, zero exaggeration."
        ),
        VibeOrCapQuestion(
            prompt = "You wave back at someone waving at the person behind you. What is that?",
            options = listOf("Main Character moment", "Big Aura Win", "-500 Negative Aura", "Zero skip banger"),
            correctIndex = 2,
            slangNote = "Classic -500 Aura embarrassment damage."
        ),
        VibeOrCapQuestion(
            prompt = "When someone says 'let them cook', they mean:",
            options = listOf("Order takeout", "Let them do their thing", "Log off now", "Delete the post"),
            correctIndex = 1,
            slangNote = "Trust the process — they're about to drop heat."
        ),
        VibeOrCapQuestion(
            prompt = "Which phrase means staying optimistic even when odds look wild?",
            options = listOf("It's giving Monday", "Delulu is the solulu", "Left on read", "Caught in 4K"),
            correctIndex = 1,
            slangNote = "Delulu is the solulu = playful unstoppable optimism."
        ),
        VibeOrCapQuestion(
            prompt = "Someone actually remembers your exact coffee order without asking.",
            options = listOf("Certified Day One +Aura", "Negative Aura", "Plot twist cap", "Side eye"),
            correctIndex = 0,
            slangNote = "Elite loyalty energy — instant friendship points."
        )
    )
}
