package com.example.ui.components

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
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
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

@Composable
fun ManagerAvatarPortrait(
    appearance: ManagerAppearance,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier
) {
    val skinColors = listOf(
        Color(0xFFF3CFAF), Color(0xFFE0AF87), Color(0xFFC18558), Color(0xFF8C5327), Color(0xFF5A3117)
    )
    val skin = skinColors.getOrElse(appearance.skinToneIndex) { skinColors[2] }
    val suit = Color(appearance.suitColorHex)
    val hair = Color(appearance.hairColorHex)

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(PitchCardElevated, PitchObsidian)
                )
            )
            .border(1.8.dp, ChampionshipGold.copy(alpha = 0.85f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height

            // Tailored shoulders & blazer
            val torso = Path().apply {
                moveTo(w * 0.12f, h * 1.02f)
                quadraticTo(w * 0.18f, h * 0.66f, w * 0.50f, h * 0.64f)
                quadraticTo(w * 0.82f, h * 0.66f, w * 0.88f, h * 1.02f)
                close()
            }
            drawPath(torso, suit)

            // Shirt V-neck & gold lapel tie / tactical collar
            val collar = Path().apply {
                moveTo(w * 0.39f, h * 0.65f)
                lineTo(w * 0.50f, h * 0.86f)
                lineTo(w * 0.61f, h * 0.65f)
                close()
            }
            drawPath(
                collar,
                if (appearance.outfitStyle == OutfitStyle.SPORT_TRACKSUIT) EmeraldFloodlight.copy(alpha = 0.85f) else ChalkWhite
            )
            if (appearance.outfitStyle != OutfitStyle.SPORT_TRACKSUIT) {
                val tie = Path().apply {
                    moveTo(w * 0.47f, h * 0.68f)
                    lineTo(w * 0.53f, h * 0.68f)
                    lineTo(w * 0.515f, h * 0.90f)
                    lineTo(w * 0.485f, h * 0.90f)
                    close()
                }
                drawPath(tie, ChampionshipGold)
            }

            // Neck shadow
            drawRect(
                color = skin.copy(alpha = 0.88f),
                topLeft = Offset(w * 0.42f, h * 0.54f),
                size = Size(w * 0.16f, h * 0.14f)
            )

            // Stylized geometric head silhouette (clean broadcast look, no cartoon dot eyes)
            drawOval(
                color = skin,
                topLeft = Offset(w * 0.31f, h * 0.24f),
                size = Size(w * 0.38f, h * 0.36f)
            )
            // Subtle cheek shadow plane
            drawOval(
                color = Color.Black.copy(alpha = 0.10f),
                topLeft = Offset(w * 0.50f, h * 0.25f),
                size = Size(w * 0.19f, h * 0.34f)
            )

            // Hair crown
            when (appearance.hairStyle) {
                HairStyle.BALD_TACTICIAN -> {}
                HairStyle.CURLY -> {
                    drawArc(
                        color = hair,
                        startAngle = 172f,
                        sweepAngle = 196f,
                        useCenter = true,
                        topLeft = Offset(w * 0.27f, h * 0.15f),
                        size = Size(w * 0.46f, h * 0.28f)
                    )
                }
                else -> {
                    drawArc(
                        color = hair,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(w * 0.30f, h * 0.20f),
                        size = Size(w * 0.40f, h * 0.22f)
                    )
                }
            }
        }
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
    val textMeasurer = rememberTextMeasurer()
    val numberText = remember(player.jerseyNumber) { "${player.jerseyNumber}" }
    val numStyle = remember(size) {
        TextStyle(
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (size.value * 0.26f).coerceIn(8f, 15f).sp,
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
                    listOf(tierColor.copy(alpha = 0.24f), PitchObsidian)
                )
            )
            .border(1.4.dp, tierColor.copy(alpha = 0.78f), RoundedCornerShape((size.value * 0.28f).dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height

            // Clean football jersey silhouette
            val jerseyPath = Path().apply {
                moveTo(w * 0.34f, h * 0.16f) // left collar
                quadraticTo(w * 0.50f, h * 0.26f, w * 0.66f, h * 0.16f) // right collar
                lineTo(w * 0.88f, h * 0.30f) // right sleeve top
                lineTo(w * 0.80f, h * 0.52f) // right sleeve cuff
                lineTo(w * 0.70f, h * 0.45f) // right armpit
                lineTo(w * 0.70f, h * 0.88f) // right hem
                lineTo(w * 0.30f, h * 0.88f) // left hem
                lineTo(w * 0.30f, h * 0.45f) // left armpit
                lineTo(w * 0.20f, h * 0.52f) // left sleeve cuff
                lineTo(w * 0.12f, h * 0.30f) // left sleeve top
                close()
            }
            drawPath(jerseyPath, kitPrimary)
            // Center vertical accent band + collar rim
            drawRect(
                color = kitSecondary.copy(alpha = 0.82f),
                topLeft = Offset(w * 0.43f, h * 0.22f),
                size = Size(w * 0.14f, h * 0.65f)
            )
            drawPath(jerseyPath, Color.White.copy(alpha = 0.32f), style = Stroke(width = 1.6f))

            // Number pill shadow behind jersey number for guaranteed legibility on any kit color
            drawCircle(
                color = PitchObsidian.copy(alpha = 0.72f),
                radius = w * 0.22f,
                center = Offset(w * 0.50f, h * 0.56f)
            )
            drawText(
                textLayoutResult = numLayout,
                topLeft = Offset(
                    w * 0.50f - numLayout.size.width / 2f,
                    h * 0.56f - numLayout.size.height / 2f
                )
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
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF0C2247), PitchSurface, Color(0xFF0F2D57))
                )
            )
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_capitano_crest_1797554315313),
                        contentDescription = "كابيتانو - Capitano",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.2.dp, ChampionshipGold, RoundedCornerShape(8.dp))
                    )
                    Surface(color = ChampionshipGold, shape = RoundedCornerShape(6.dp)) {
                        Text(
                            text = "كابيتانو",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF1F1600),
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            maxLines = 1
                        )
                    }
                    Text(
                        text = sectionTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = ChalkWhite,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (activeClub != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        if (seasonNumber != null && currentWeek != null) {
                            Surface(
                                color = SkyDim,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, SkyCyan.copy(alpha = 0.55f))
                            ) {
                                Text(
                                    text = "S$seasonNumber • W$currentWeek",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = ChalkWhite,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Surface(
                            color = EmeraldDim,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, EmeraldFloodlight.copy(alpha = 0.8f))
                        ) {
                            Text(
                                text = CareerEngine.formatMoney(activeClub.transferBudget),
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = EmeraldFloodlight,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        ClubKitBadge(
                            primaryHex = activeClub.primaryColorHex,
                            secondaryHex = activeClub.secondaryColorHex,
                            pattern = activeClub.kitPattern,
                            shortName = activeClub.shortName,
                            size = 28.dp
                        )
                    }
                }
            }
            // Signature OSM bright green/gold broadcast accent underline
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(EmeraldFloodlight, ChampionshipGold, SkyCyan)
                        )
                    )
            )
        }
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
        color = PitchCardElevated,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.48f)),
        onClick = onClick,
        modifier = modifier.heightIn(min = 56.dp)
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
    val homeFrac = (homeValue / total).coerceIn(0.06f, 0.94f)
    Column(verticalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(homeText, style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily), color = ChalkWhite, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MutedSlate)
            Text(awayText, style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily), color = ChalkWhite, fontWeight = FontWeight.Bold)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(PitchObsidian),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Box(modifier = Modifier.weight(homeFrac).fillMaxHeight().background(homeColor))
            Box(modifier = Modifier.weight((1f - homeFrac).coerceAtLeast(0.06f)).fillMaxHeight().background(awayColor))
        }
    }
}
