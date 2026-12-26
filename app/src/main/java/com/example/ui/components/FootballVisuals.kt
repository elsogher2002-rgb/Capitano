package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.*
import com.example.engine.CareerEngine
import com.example.localization.AppLanguage
import com.example.localization.L10n
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ClubKitBadge(
    primaryHex: Long,
    secondaryHex: Long,
    pattern: KitPattern,
    shortName: String,
    size: Dp = 46.dp,
    modifier: Modifier = Modifier
) {
    val primary = Color(primaryHex)
    val secondary = Color(secondaryHex)
    val radius = (size.value * 0.26f).dp
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(radius))
            .border(1.2.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(radius)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(primary)
            when (pattern) {
                KitPattern.VERTICAL_STRIPES -> {
                    val stripeW = this.size.width / 5f
                    drawRect(secondary, topLeft = Offset(stripeW, 0f), size = Size(stripeW, this.size.height))
                    drawRect(secondary, topLeft = Offset(stripeW * 3f, 0f), size = Size(stripeW, this.size.height))
                }
                KitPattern.HOOPS -> {
                    val hoopH = this.size.height / 5f
                    drawRect(secondary, topLeft = Offset(0f, hoopH), size = Size(this.size.width, hoopH))
                    drawRect(secondary, topLeft = Offset(0f, hoopH * 3f), size = Size(this.size.width, hoopH))
                }
                KitPattern.DIAGONAL_SASH -> {
                    val path = Path().apply {
                        moveTo(0f, this@Canvas.size.height * 0.72f)
                        lineTo(this@Canvas.size.width * 0.72f, 0f)
                        lineTo(this@Canvas.size.width, 0f)
                        lineTo(0f, this@Canvas.size.height)
                        close()
                    }
                    drawPath(path, secondary)
                }
                KitPattern.HALVES -> {
                    drawRect(secondary, topLeft = Offset(this.size.width / 2f, 0f), size = Size(this.size.width / 2f, this.size.height))
                }
                KitPattern.SOLID -> {
                    drawRect(secondary, topLeft = Offset(0f, this.size.height * 0.80f), size = Size(this.size.width, this.size.height * 0.20f))
                }
            }
            // Top subtle specular sheen
            drawRect(
                Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.22f), Color.Transparent)
                ),
                size = Size(this.size.width, this.size.height * 0.5f)
            )
        }
        Surface(
            color = Color(0xCC060A12),
            shape = RoundedCornerShape(5.dp),
            border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.18f))
        ) {
            Text(
                text = shortName.take(3).uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = if (size <= 30.dp) 8.sp else 10.sp),
                color = Color.White,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
            )
        }
    }
}

data class CoachPortraitPreset(
    val id: String,
    val drawableRes: Int,
    val labelAr: String,
    val labelEn: String
)

val CoachPortraitPresets = listOf(
    CoachPortraitPreset("coach_3d_1", R.drawable.img_coach_3d_1_1798275783448, "التكتيكي الأنيق", "Tactician 3D"),
    CoachPortraitPreset("coach_3d_2", R.drawable.img_coach_3d_2_1798275784997, "المدرب الخبير", "Veteran 3D"),
    CoachPortraitPreset("coach_3d_3", R.drawable.img_coach_3d_3_1798275787262, "المدرب العصري", "Modern 3D")
)

fun resolveCoachPortraitRes(appearance: ManagerAppearance): Int {
    return when (appearance.customAvatarUri) {
        "coach_3d_1", "coach_1" -> R.drawable.img_coach_3d_1_1798275783448
        "coach_3d_2", "coach_2" -> R.drawable.img_coach_3d_2_1798275784997
        "coach_3d_3", "coach_3", "coach_4" -> R.drawable.img_coach_3d_3_1798275787262
        else -> when {
            appearance.outfitStyle == OutfitStyle.SPORT_TRACKSUIT -> R.drawable.img_coach_3d_3_1798275787262
            appearance.skinToneIndex <= 1 -> R.drawable.img_coach_3d_2_1798275784997
            else -> R.drawable.img_coach_3d_1_1798275783448
        }
    }
}

@Composable
fun ManagerAvatarPortrait(
    appearance: ManagerAppearance,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier
) {
    val customUri = appearance.customAvatarUri
    val fallbackRes = remember(
        customUri,
        appearance.hairStyle,
        appearance.outfitStyle,
        appearance.skinToneIndex
    ) { resolveCoachPortraitRes(appearance) }

    val model: Any = remember(customUri, fallbackRes) {
        if (!customUri.isNullOrBlank() && (
                customUri.startsWith("file://") ||
                    customUri.startsWith("content://") ||
                    customUri.startsWith("/")
                )
        ) {
            if (customUri.startsWith("/")) java.io.File(customUri) else android.net.Uri.parse(customUri)
        } else {
            fallbackRes
        }
    }
    val isPreview = LocalInspectionMode.current

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(listOf(PitchCardElevated, PitchObsidian))
            )
            .border(2.dp, ChampionshipGold.copy(alpha = 0.88f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = model,
            contentDescription = "Coach Avatar",
            contentScale = ContentScale.Crop,
            placeholder = if (isPreview) painterResource(id = fallbackRes) else null,
            error = painterResource(id = fallbackRes),
            modifier = Modifier.fillMaxSize().clip(CircleShape)
        )
    }
}

@Composable
fun PlayerAvatarPortrait(
    player: Player,
    primaryClubHex: Long = 0xFF1E293B,
    secondaryClubHex: Long = 0xFF10B981,
    size: Dp = 54.dp,
    modifier: Modifier = Modifier
) {
    val kitPrimary = Color(primaryClubHex)
    val kitSecondary = Color(secondaryClubHex)
    val tierColor = Color(player.cardTier.badgeHex)
    val seed = remember(player.id, player.name) { kotlin.math.abs(player.name.hashCode() * 31 + player.id.hashCode()) }

    val skinTone = remember(seed, player.nationality) {
        val light = listOf(Color(0xFFF3CFAF), Color(0xFFEAC19A))
        val med = listOf(Color(0xFFD9A276), Color(0xFFC48B5D), Color(0xFFB57B4C))
        val dark = listOf(Color(0xFF8C5327), Color(0xFF6B3E1E), Color(0xFF563018))
        when (player.nationality) {
            "Norway", "Sweden", "Denmark", "Poland", "Germany", "England", "Croatia" ->
                light[seed % light.size]
            "Nigeria", "Senegal", "Ghana", "Cameroon", "Ivory Coast", "Mali", "South Africa" ->
                dark[seed % dark.size]
            else -> med[seed % med.size]
        }
    }
    val skinShade = remember(skinTone) {
        Color(
            red = (skinTone.red * 0.80f).coerceIn(0f, 1f),
            green = (skinTone.green * 0.78f).coerceIn(0f, 1f),
            blue = (skinTone.blue * 0.75f).coerceIn(0f, 1f)
        )
    }
    val hairPalette = remember {
        listOf(Color(0xFF161311), Color(0xFF2B1F16), Color(0xFF4A311D), Color(0xFF6D4C2D), Color(0xFF9C7644))
    }
    val hairColor = hairPalette[(seed / 3) % hairPalette.size]
    val hairVariant = (seed / 7) % 5 // 0: fade, 1: curly, 2: swept, 3: buzz/short, 4: headband/long
    val hasBeard = (seed / 13) % 3 == 0 && player.age >= 20
    val hasStripe = (seed / 5) % 2 == 0

    val textMeasurer = rememberTextMeasurer()
    val numberText = remember(player.jerseyNumber) { "${player.jerseyNumber}" }
    val numStyle = remember(size) {
        TextStyle(
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (size.value * 0.19f).coerceIn(7f, 11f).sp,
            color = Color.White
        )
    }
    val numLayout = remember(numberText, numStyle) {
        textMeasurer.measure(numberText, numStyle)
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape((size.value * 0.28f).dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        tierColor.copy(alpha = 0.30f),
                        PitchCardElevated,
                        PitchObsidian
                    )
                )
            )
            .border(1.5.dp, tierColor.copy(alpha = 0.85f), RoundedCornerShape((size.value * 0.28f).dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height

            // Soft spotlight halo behind head
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(w * 0.50f, h * 0.36f),
                    radius = w * 0.44f
                ),
                radius = w * 0.44f,
                center = Offset(w * 0.50f, h * 0.36f)
            )

            // Stylized 3D-shaded shoulders & football kit
            val torsoPath = Path().apply {
                moveTo(w * 0.08f, h * 1.02f)
                quadraticTo(w * 0.14f, h * 0.66f, w * 0.38f, h * 0.63f)
                lineTo(w * 0.62f, h * 0.63f)
                quadraticTo(w * 0.86f, h * 0.66f, w * 0.92f, h * 1.02f)
                close()
            }
            drawPath(torsoPath, kitPrimary)
            if (hasStripe) {
                drawRect(
                    color = kitSecondary.copy(alpha = 0.72f),
                    topLeft = Offset(w * 0.41f, h * 0.64f),
                    size = Size(w * 0.18f, h * 0.40f)
                )
            } else {
                drawPath(
                    Path().apply {
                        moveTo(w * 0.08f, h * 0.96f)
                        lineTo(w * 0.34f, h * 0.64f)
                        lineTo(w * 0.46f, h * 0.64f)
                        lineTo(w * 0.22f, h * 1.02f)
                        close()
                    },
                    kitSecondary.copy(alpha = 0.65f)
                )
            }
            // Subtle shadow under shoulders
            drawPath(torsoPath, Color.Black.copy(alpha = 0.16f), style = Stroke(width = 1.6f))
            // V-neck collar
            drawPath(
                Path().apply {
                    moveTo(w * 0.39f, h * 0.63f)
                    lineTo(w * 0.50f, h * 0.77f)
                    lineTo(w * 0.61f, h * 0.63f)
                    close()
                },
                skinTone
            )
            drawPath(
                Path().apply {
                    moveTo(w * 0.37f, h * 0.63f)
                    lineTo(w * 0.50f, h * 0.79f)
                    lineTo(w * 0.63f, h * 0.63f)
                },
                color = kitSecondary,
                style = Stroke(width = w * 0.045f)
            )

            // Neck with chin cast shadow
            drawRoundRect(
                color = skinTone,
                topLeft = Offset(w * 0.41f, h * 0.51f),
                size = Size(w * 0.18f, h * 0.18f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.06f, w * 0.06f)
            )
            drawOval(
                color = skinShade.copy(alpha = 0.55f),
                topLeft = Offset(w * 0.41f, h * 0.52f),
                size = Size(w * 0.18f, h * 0.08f)
            )

            // Ears
            drawOval(color = skinShade, topLeft = Offset(w * 0.255f, h * 0.34f), size = Size(w * 0.075f, h * 0.12f))
            drawOval(color = skinShade, topLeft = Offset(w * 0.67f, h * 0.34f), size = Size(w * 0.075f, h * 0.12f))

            // Sculpted head with side highlight/shadow (gives clean semi-realistic 3D volume)
            drawOval(
                brush = Brush.horizontalGradient(
                    colors = listOf(skinTone, skinTone, skinShade),
                    startX = w * 0.28f,
                    endX = w * 0.74f
                ),
                topLeft = Offset(w * 0.29f, h * 0.17f),
                size = Size(w * 0.42f, h * 0.40f)
            )

            // Soft beard / stubble
            if (hasBeard) {
                drawArc(
                    color = hairColor.copy(alpha = 0.85f),
                    startAngle = 12f,
                    sweepAngle = 156f,
                    useCenter = false,
                    topLeft = Offset(w * 0.305f, h * 0.36f),
                    size = Size(w * 0.39f, h * 0.21f),
                    style = Stroke(width = w * 0.07f)
                )
            }

            // Expressive stylized eyebrows, eyes, nose bridge & subtle smile
            drawLine(hairColor, Offset(w * 0.35f, h * 0.325f), Offset(w * 0.455f, h * 0.315f), strokeWidth = w * 0.032f)
            drawLine(hairColor, Offset(w * 0.545f, h * 0.315f), Offset(w * 0.65f, h * 0.325f), strokeWidth = w * 0.032f)

            drawCircle(Color.White.copy(alpha = 0.92f), radius = w * 0.036f, center = Offset(w * 0.405f, h * 0.37f))
            drawCircle(Color.White.copy(alpha = 0.92f), radius = w * 0.036f, center = Offset(w * 0.595f, h * 0.37f))
            drawCircle(Color(0xFF1A1C22), radius = w * 0.020f, center = Offset(w * 0.405f, h * 0.37f))
            drawCircle(Color(0xFF1A1C22), radius = w * 0.020f, center = Offset(w * 0.595f, h * 0.37f))
            drawCircle(Color.White, radius = w * 0.008f, center = Offset(w * 0.412f, h * 0.362f))
            drawCircle(Color.White, radius = w * 0.008f, center = Offset(w * 0.602f, h * 0.362f))

            // Subtle nose line & mouth
            drawLine(skinShade.copy(alpha = 0.7f), Offset(w * 0.50f, h * 0.37f), Offset(w * 0.49f, h * 0.445f), strokeWidth = w * 0.018f)
            drawArc(
                color = skinShade.copy(alpha = 0.9f),
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(w * 0.42f, h * 0.445f),
                size = Size(w * 0.16f, h * 0.075f),
                style = Stroke(width = w * 0.022f)
            )

            // Stylized Hairstyles
            when (hairVariant) {
                0 -> { // Modern slick fade
                    drawArc(
                        color = hairColor,
                        startAngle = 178f,
                        sweepAngle = 184f,
                        useCenter = true,
                        topLeft = Offset(w * 0.275f, h * 0.125f),
                        size = Size(w * 0.45f, h * 0.24f)
                    )
                    drawLine(hairColor.copy(alpha = 0.6f), Offset(w * 0.31f, h * 0.25f), Offset(w * 0.30f, h * 0.33f), strokeWidth = w * 0.04f)
                    drawLine(hairColor.copy(alpha = 0.6f), Offset(w * 0.69f, h * 0.25f), Offset(w * 0.70f, h * 0.33f), strokeWidth = w * 0.04f)
                }
                1 -> { // Curly volume top
                    listOf(0.32f, 0.41f, 0.50f, 0.59f, 0.68f).forEachIndexed { i, cx ->
                        drawCircle(
                            color = hairColor,
                            radius = w * (if (i == 2) 0.115f else 0.095f),
                            center = Offset(w * cx, h * (if (i == 0 || i == 4) 0.24f else 0.19f))
                        )
                    }
                }
                2 -> { // Side swept wave
                    drawArc(
                        color = hairColor,
                        startAngle = 172f,
                        sweepAngle = 198f,
                        useCenter = true,
                        topLeft = Offset(w * 0.26f, h * 0.11f),
                        size = Size(w * 0.48f, h * 0.27f)
                    )
                    drawOval(
                        color = hairColor,
                        topLeft = Offset(w * 0.29f, h * 0.13f),
                        size = Size(w * 0.28f, h * 0.13f)
                    )
                }
                3 -> { // Tight buzz / short crop
                    drawArc(
                        color = hairColor.copy(alpha = 0.85f),
                        startAngle = 186f,
                        sweepAngle = 168f,
                        useCenter = true,
                        topLeft = Offset(w * 0.295f, h * 0.155f),
                        size = Size(w * 0.41f, h * 0.17f)
                    )
                }
                else -> { // Hair + sporty headband accent
                    drawArc(
                        color = hairColor,
                        startAngle = 175f,
                        sweepAngle = 190f,
                        useCenter = true,
                        topLeft = Offset(w * 0.27f, h * 0.12f),
                        size = Size(w * 0.46f, h * 0.25f)
                    )
                    drawRect(
                        color = kitSecondary,
                        topLeft = Offset(w * 0.295f, h * 0.24f),
                        size = Size(w * 0.41f, h * 0.045f)
                    )
                }
            }

            // Tiny crisp jersey number badge in bottom-right corner
            val badgeR = (w * 0.17f).coerceAtLeast(8f)
            val bx = w - badgeR - w * 0.04f
            val by = h - badgeR - h * 0.04f
            drawCircle(color = PitchObsidian.copy(alpha = 0.9f), radius = badgeR, center = Offset(bx, by))
            drawCircle(color = tierColor, radius = badgeR, center = Offset(bx, by), style = Stroke(width = 1.4f))
            drawText(
                textLayoutResult = numLayout,
                topLeft = Offset(bx - numLayout.size.width / 2f, by - numLayout.size.height / 2f)
            )
        }
    }
}

fun nationalityFlagCode(nat: String): String = when (nat) {
    "Egypt" -> "🇪🇬 EGY"
    "Saudi Arabia" -> "🇸🇦 KSA"
    "England" -> "🏴󠁧󠁢󠁥󠁮󠁧󠁿 ENG"
    "Spain" -> "🇪🇸 ESP"
    "Italy" -> "🇮🇹 ITA"
    "Germany" -> "🇩🇪 GER"
    "France" -> "🇫🇷 FRA"
    "Brazil" -> "🇧🇷 BRA"
    "Argentina" -> "🇦🇷 ARG"
    "Portugal" -> "🇵🇹 POR"
    "Netherlands" -> "🇳🇱 NED"
    "Morocco" -> "🇲🇦 MAR"
    "Tunisia" -> "🇹🇳 TUN"
    "Algeria" -> "🇩🇿 ALG"
    "Nigeria" -> "🇳🇬 NGA"
    "Senegal" -> "🇸🇳 SEN"
    "South Africa" -> "🇿🇦 RSA"
    "Turkey" -> "🇹🇷 TUR"
    "Norway" -> "🇳🇴 NOR"
    "Belgium" -> "🇧🇪 BEL"
    "Croatia" -> "🇭🇷 CRO"
    "Uruguay" -> "🇺🇾 URU"
    "Colombia" -> "🇨🇴 COL"
    "Japan" -> "🇯🇵 JPN"
    "South Korea" -> "🇰🇷 KOR"
    "USA" -> "🇺🇸 USA"
    "Mexico" -> "🇲🇽 MEX"
    "Palestine" -> "🇵🇸 PLE"
    "Sweden" -> "🇸🇪 SWE"
    "Denmark" -> "🇩🇰 DEN"
    "Poland" -> "🇵🇱 POL"
    "Switzerland" -> "🇨🇭 SUI"
    "Serbia" -> "🇷🇸 SRB"
    "UAE" -> "🇦🇪 UAE"
    "Qatar" -> "🇶🇦 QAT"
    else -> nat.take(3).uppercase()
}

fun osmPositionLineColor(position: Position): Color = when {
    position == Position.GK -> OsmKeeperOrange
    position.line == 1 -> OsmDefenseAmber
    position.line == 2 -> OsmMidfieldGreen
    else -> OsmAttackBlue
}

@Composable
fun PlayerRatingBadge(player: Player, modifier: Modifier = Modifier) {
    val posColor = osmPositionLineColor(player.position)
    val ovrColor = when {
        player.overall >= 88 -> ChampionshipGold
        player.overall >= 78 -> EmeraldFloodlight
        player.overall >= 68 -> SkyCyan
        else -> ChalkWhite
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(PitchObsidian)
            .border(1.3.dp, posColor.copy(alpha = 0.85f), RoundedCornerShape(10.dp)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .widthIn(min = 42.dp)
                .background(posColor)
                .padding(horizontal = 6.dp, vertical = 1.5.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = player.position.code,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = if (player.position.line == 1) Color(0xFF231400) else Color.White,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Text(
            text = "${player.overall}",
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
            color = ovrColor,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun OsmStatTriad(player: Player, modifier: Modifier = Modifier) {
    val att = ((player.shooting + player.passing + player.pace) / 3).coerceIn(1, 99)
    val def = ((player.defending + player.physical + player.mentality) / 3).coerceIn(1, 99)
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(color = OsmAttackBlue.copy(alpha = 0.18f), shape = RoundedCornerShape(6.dp), border = BorderStroke(0.7.dp, OsmAttackBlue.copy(alpha = 0.6f))) {
            Text("ATT $att", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontFamily = JetBrainsMonoFontFamily), color = SkyCyan, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp))
        }
        Surface(color = OsmDefenseAmber.copy(alpha = 0.18f), shape = RoundedCornerShape(6.dp), border = BorderStroke(0.7.dp, OsmDefenseAmber.copy(alpha = 0.6f))) {
            Text("DEF $def", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontFamily = JetBrainsMonoFontFamily), color = ChampionshipGold, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp))
        }
    }
}

@Composable
fun StatBarRow(label: String, value: Int, maxValue: Int = 99, color: Color = EmeraldFloodlight) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
            Text(
                "$value",
                style = MaterialTheme.typography.labelSmall,
                color = ChalkWhite
            )
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { (value.toFloat() / maxValue.toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = PitchBorder.copy(alpha = 0.65f)
        )
    }
}

@Composable
fun SectionHeader(title: String, subtitle: String? = null, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = ChalkWhite,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
fun MetricPill(label: String, value: String, color: Color = EmeraldFloodlight, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = PitchCardElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.38f))
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(color.copy(alpha = 0.85f))
            )
            Column(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    value,
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = ChalkWhite,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    color = color,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun FormStrip(form: List<String>, modifier: Modifier = Modifier) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        form.takeLast(5).forEach { res ->
            val bg = when (res) {
                "W" -> EmeraldFloodlight
                "D" -> ChampionshipGold
                else -> CrimsonRed
            }
            Surface(
                color = bg.copy(alpha = 0.16f),
                shape = RoundedCornerShape(5.dp),
                border = BorderStroke(0.8.dp, bg.copy(alpha = 0.7f))
            ) {
                Text(
                    text = res,
                    style = MaterialTheme.typography.labelSmall,
                    color = bg,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
fun LowFundsSponsorCard(
    lang: AppLanguage,
    club: Club,
    onWatchSponsorAd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val grantAmount = CareerEngine.formatMoney(CareerEngine.computeSponsorGrant(club))
    Card(
        colors = CardDefaults.cardColors(containerColor = PitchCardElevated),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.65f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(color = GoldContainer, shape = RoundedCornerShape(10.dp), modifier = Modifier.size(38.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = ChampionshipGold)
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        L10n.text(lang, "دعم الخزينة", "Treasury Boost"),
                        style = MaterialTheme.typography.titleSmall,
                        color = ChampionshipGold,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        L10n.text(lang, "+$grantAmount عند العودة", "+$grantAmount on return"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Button(
                onClick = onWatchSponsorAd,
                colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = Color(0xFF140E00)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("low_funds_sponsor_ad_btn")
            ) {
                Icon(Icons.Rounded.CardGiftcard, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    L10n.text(lang, "منحة الراعي (+$grantAmount)", "Sponsor (+$grantAmount)"),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun CapitanoScreenHeader(
    lang: AppLanguage,
    sectionTitle: String,
    activeClub: Club? = null,
    seasonNumber: Int? = null,
    currentWeek: Int? = null,
    onOpenSettings: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(PitchSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                val isPreviewCrest = LocalInspectionMode.current
                AsyncImage(
                    model = R.drawable.ic_capitano_crest_1797554315313,
                    contentDescription = "كابيتانو - Capitano",
                    contentScale = ContentScale.Crop,
                    placeholder = if (isPreviewCrest) painterResource(id = R.drawable.ic_capitano_crest_1797554315313) else null,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .border(1.dp, ChampionshipGold.copy(alpha = 0.55f), RoundedCornerShape(9.dp))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = sectionTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = ChalkWhite,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (seasonNumber != null && currentWeek != null) {
                        Text(
                            text = L10n.text(lang, "الموسم $seasonNumber • الجولة $currentWeek", "Season $seasonNumber • Week $currentWeek"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSlate,
                            maxLines = 1
                        )
                    }
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (activeClub != null) {
                    Surface(
                        color = EmeraldDim,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, EmeraldFloodlight.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = CareerEngine.formatMoney(activeClub.transferBudget),
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = EmeraldFloodlight,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            maxLines = 1
                        )
                    }
                    ClubKitBadge(
                        primaryHex = activeClub.primaryColorHex,
                        secondaryHex = activeClub.secondaryColorHex,
                        pattern = activeClub.kitPattern,
                        shortName = activeClub.shortName,
                        size = 30.dp
                    )
                }
                if (onOpenSettings != null) {
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("header_settings_btn")
                    ) {
                        Icon(
                            Icons.Rounded.Settings,
                            contentDescription = L10n.text(lang, "الإعدادات", "Settings"),
                            tint = MutedSlate
                        )
                    }
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = Color.White.copy(alpha = 0.06f))
    }
}

@Composable
fun OsmQuickActionTile(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    badgeText: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = PitchCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.07f)),
        onClick = onClick,
        modifier = modifier.heightIn(min = 58.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.2f))
                    .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(18.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = ChalkWhite,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (badgeText != null) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun AttributeHexagonChart(
    pace: Int,
    shooting: Int,
    passing: Int,
    defending: Int,
    physical: Int,
    mentality: Int,
    accentColor: Color = EmeraldFloodlight,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val stats = remember(pace, shooting, passing, physical, defending, mentality) {
        listOf(
            "PAC" to pace,
            "SHO" to shooting,
            "PAS" to passing,
            "PHY" to physical,
            "DEF" to defending,
            "MEN" to mentality
        )
    }
    val labelLayouts = remember(stats, textMeasurer) {
        stats.map { (lbl, value) ->
            textMeasurer.measure(
                text = "$lbl $value",
                style = TextStyle(
                    fontFamily = JetBrainsMonoFontFamily,
                    color = if (value >= 80) ChampionshipGold else ChalkWhite,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val maxR = (minOf(size.width, size.height) * 0.34f).coerceAtLeast(24f)

        listOf(0.35f, 0.68f, 1.0f).forEach { scale ->
            val ringPath = Path()
            for (i in 0 until 6) {
                val angle = -PI / 2.0 + i * (PI / 3.0)
                val px = cx + (maxR * scale * cos(angle)).toFloat()
                val py = cy + (maxR * scale * sin(angle)).toFloat()
                if (i == 0) ringPath.moveTo(px, py) else ringPath.lineTo(px, py)
            }
            ringPath.close()
            drawPath(
                path = ringPath,
                color = PitchBorder.copy(alpha = if (scale == 1f) 0.9f else 0.55f),
                style = Stroke(width = if (scale == 1f) 2f else 1.2f)
            )
        }

        for (i in 0 until 6) {
            val angle = -PI / 2.0 + i * (PI / 3.0)
            val vx = cx + (maxR * cos(angle)).toFloat()
            val vy = cy + (maxR * sin(angle)).toFloat()
            drawLine(
                color = PitchBorder.copy(alpha = 0.55f),
                start = Offset(cx, cy),
                end = Offset(vx, vy),
                strokeWidth = 1.2f
            )

            val measured = labelLayouts[i]
            val labelR = maxR + 18f
            val lx = cx + (labelR * cos(angle)).toFloat() - measured.size.width / 2f
            val ly = cy + (labelR * sin(angle)).toFloat() - measured.size.height / 2f
            drawText(
                textLayoutResult = measured,
                topLeft = Offset(
                    lx.coerceIn(2f, (size.width - measured.size.width - 2f).coerceAtLeast(2f)),
                    ly.coerceIn(2f, (size.height - measured.size.height - 2f).coerceAtLeast(2f))
                )
            )
        }

        val polyPath = Path()
        val points = stats.mapIndexed { idx, (_, value) ->
            val ratio = (value / 99f).coerceIn(0.18f, 1f)
            val angle = -PI / 2.0 + idx * (PI / 3.0)
            Offset(
                cx + (maxR * ratio * cos(angle)).toFloat(),
                cy + (maxR * ratio * sin(angle)).toFloat()
            )
        }
        points.forEachIndexed { idx, pt ->
            if (idx == 0) polyPath.moveTo(pt.x, pt.y) else polyPath.lineTo(pt.x, pt.y)
        }
        polyPath.close()

        drawPath(path = polyPath, color = accentColor.copy(alpha = 0.25f))
        drawPath(path = polyPath, color = accentColor, style = Stroke(width = 2.6f))
        points.forEach { pt ->
            drawCircle(ChampionshipGold, radius = 3.5f, center = pt)
        }
    }
}

@Composable
fun BroadcastStatComparisonRow(
    label: String,
    homeValue: Float,
    awayValue: Float,
    homeText: String,
    awayText: String,
    homeColor: Color,
    awayColor: Color
) {
    val total = (homeValue + awayValue).coerceAtLeast(0.001f)
    val rawHomeFrac = (homeValue / total).coerceIn(0.06f, 0.94f)
    val homeFrac by animateFloatAsState(
        targetValue = rawHomeFrac,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
        label = "stat_bar_anim"
    )
    val homeLeads = homeValue > awayValue + 0.001f
    val awayLeads = awayValue > homeValue + 0.001f
    Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                homeText,
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                color = if (homeLeads) EmeraldFloodlight else ChalkWhite,
                fontWeight = if (homeLeads) FontWeight.ExtraBold else FontWeight.SemiBold
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MutedSlate,
                fontWeight = FontWeight.Medium
            )
            Text(
                awayText,
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                color = if (awayLeads) ChampionshipGold else ChalkWhite,
                fontWeight = if (awayLeads) FontWeight.ExtraBold else FontWeight.SemiBold
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.White.copy(alpha = 0.07f)),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(homeFrac.coerceAtLeast(0.06f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (homeLeads) homeColor else homeColor.copy(alpha = 0.72f))
            )
            Box(
                modifier = Modifier
                    .weight((1f - homeFrac).coerceAtLeast(0.06f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (awayLeads) awayColor else awayColor.copy(alpha = 0.72f))
            )
        }
    }
}

@Composable
fun LivePulseBadge(
    label: String,
    dotColor: Color = CrimsonRed,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "live_pulse")
    val pulseAlpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 720, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )
    Surface(
        color = dotColor.copy(alpha = 0.16f),
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, dotColor.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .alpha(pulseAlpha)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = dotColor,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun FormStripDots(
    form: List<String>,
    modifier: Modifier = Modifier
) {
    val recent = form.takeLast(5)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (recent.isEmpty()) {
            repeat(3) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color.White.copy(alpha = 0.08f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("-", fontSize = 9.sp, color = MutedSlate, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            recent.forEach { res ->
                val (bg, fg, txt) = when (res.uppercase()) {
                    "W" -> Triple(EmeraldFloodlight.copy(alpha = 0.22f), EmeraldFloodlight, "W")
                    "D" -> Triple(ChampionshipGold.copy(alpha = 0.22f), ChampionshipGold, "D")
                    else -> Triple(CrimsonRed.copy(alpha = 0.22f), CrimsonRed, "L")
                }
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(bg)
                        .border(0.8.dp, fg.copy(alpha = 0.55f), RoundedCornerShape(5.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(txt, fontSize = 9.sp, color = fg, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
fun WinProbabilityBar(
    homePct: Int,
    drawPct: Int,
    awayPct: Int,
    drawLabel: String,
    homeColor: Color = EmeraldFloodlight,
    awayColor: Color = SkyCyan,
    modifier: Modifier = Modifier
) {
    val total = (homePct + drawPct + awayPct).coerceAtLeast(1).toFloat()
    val hFrac by animateFloatAsState(
        targetValue = (homePct / total).coerceAtLeast(0.08f),
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
        label = "win_h"
    )
    val dFrac by animateFloatAsState(
        targetValue = (drawPct / total).coerceAtLeast(0.08f),
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
        label = "win_d"
    )
    val aFrac by animateFloatAsState(
        targetValue = (awayPct / total).coerceAtLeast(0.08f),
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
        label = "win_a"
    )
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "$homePct%",
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = homeColor,
                fontWeight = FontWeight.Bold
            )
            Text(
                "$drawLabel $drawPct%",
                style = MaterialTheme.typography.labelSmall,
                color = MutedSlate,
                fontWeight = FontWeight.Medium
            )
            Text(
                "$awayPct%",
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = awayColor,
                fontWeight = FontWeight.Bold
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp)),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Box(modifier = Modifier.weight(hFrac).fillMaxHeight().clip(RoundedCornerShape(4.dp)).background(homeColor))
            Box(modifier = Modifier.weight(dFrac).fillMaxHeight().clip(RoundedCornerShape(4.dp)).background(Color.White.copy(alpha = 0.25f)))
            Box(modifier = Modifier.weight(aFrac).fillMaxHeight().clip(RoundedCornerShape(4.dp)).background(awayColor))
        }
    }
}

@Composable
fun AdaptiveTwoPane(
    firstLabel: String,
    secondLabel: String,
    firstWeight: Float = 1f,
    secondWeight: Float = 1f,
    modifier: Modifier = Modifier,
    firstContent: @Composable (Modifier) -> Unit,
    secondContent: @Composable (Modifier) -> Unit
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        if (maxWidth >= 720.dp) {
            Row(
                modifier = Modifier.fillMaxSize().padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                firstContent(Modifier.weight(firstWeight).fillMaxHeight())
                secondContent(Modifier.weight(secondWeight).fillMaxHeight())
            }
        } else {
            var pane by remember { mutableIntStateOf(0) }
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = PitchCard,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.07f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(firstLabel, secondLabel).forEachIndexed { idx, lbl ->
                            val selected = pane == idx
                            Surface(
                                color = if (selected) EmeraldFloodlight else Color.Transparent,
                                shape = RoundedCornerShape(10.dp),
                                onClick = { pane = idx },
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                    Text(
                                        lbl,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) Color(0xFF042112) else MutedSlate,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
                if (pane == 0) {
                    firstContent(Modifier.weight(1f).fillMaxWidth())
                } else {
                    secondContent(Modifier.weight(1f).fillMaxWidth())
                }
            }
        }
    }
}
