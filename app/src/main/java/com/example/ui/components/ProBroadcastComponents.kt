package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Broadcast-grade cinematic hero banner with async raster loading, volumetric scrim,
 * subtle animated diagonal light sweep, and glowing metallic accent hairlines.
 */
@Composable
fun CinematicHeroBanner(
    @DrawableRes drawableRes: Int,
    contentDescription: String,
    accentColor: Color = EmeraldFloodlight,
    height: Dp = 152.dp,
    cornerRadius: Dp = 20.dp,
    scrimTopAlpha: Float = 0.25f,
    scrimBottomAlpha: Float = 0.90f,
    enableLightSweep: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val isPreview = LocalInspectionMode.current

    val sweepProgress = if (enableLightSweep) {
        val transition = rememberInfiniteTransition(label = "hero_light_sweep")
        val progress by transition.animateFloat(
            initialValue = -0.5f,
            targetValue = 1.6f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5600, easing = LinearOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "sweep_x"
        )
        progress
    } else -1f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.72f),
                        Color.White.copy(alpha = 0.16f),
                        ChampionshipGold.copy(alpha = 0.45f)
                    )
                ),
                shape = shape
            )
            .background(PitchObsidian)
    ) {
        val previewPainter = if (isPreview) painterResource(id = drawableRes) else null
        AsyncImage(
            model = drawableRes,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            placeholder = previewPainter,
            error = previewPainter,
            modifier = Modifier.fillMaxSize()
        )

        // Cinematic vertical + side vignette scrim for razor-sharp text contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to PitchObsidian.copy(alpha = scrimTopAlpha),
                            0.45f to PitchObsidian.copy(alpha = (scrimTopAlpha + scrimBottomAlpha) * 0.42f),
                            1.0f to PitchObsidian.copy(alpha = scrimBottomAlpha)
                        )
                    )
                )
        )

        // Volumetric corner accent glow
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(accentColor.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(120f, 40f),
                        radius = 480f
                    )
                )
        )

        // Animated diagonal broadcast specular shimmer
        if (enableLightSweep && sweepProgress in -0.45f..1.55f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val startX = size.width * sweepProgress
                val bandWidth = size.width * 0.22f
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.09f),
                            accentColor.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        start = Offset(startX - bandWidth, 0f),
                        end = Offset(startX + bandWidth, size.height)
                    )
                )
            }
        }

        // Top subtle specular hairline
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(1.5.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, accentColor.copy(alpha = 0.85f), Color.White.copy(alpha = 0.5f), Color.Transparent)
                    )
                )
        )

        content()
    }
}

/**
 * Elevated obsidian glass card with multi-stop metallic rim highlight and subtle corner light bloom.
 */
@Composable
fun GlassBroadcastCard(
    modifier: Modifier = Modifier,
    accentColor: Color = EmeraldFloodlight,
    cornerRadius: Dp = 18.dp,
    containerColor: Color = PitchCardElevated,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        containerColor.copy(alpha = 0.96f),
                        PitchSurface.copy(alpha = 0.98f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        accentColor.copy(alpha = 0.42f),
                        Color.White.copy(alpha = 0.12f),
                        Color.White.copy(alpha = 0.04f)
                    )
                ),
                shape = shape
            )
    ) {
        // Subtle ambient corner bloom
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(accentColor.copy(alpha = 0.10f), Color.Transparent),
                        center = Offset(0f, 0f),
                        radius = 360f
                    )
                )
        )
        Column(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

/**
 * High-graphics circular radial gauge for live manager/club telemetry (Board, Fans, Form, Chem).
 */
@Composable
fun BroadcastStatGauge(
    label: String,
    value: Int,
    maxValue: Int = 100,
    accentColor: Color = EmeraldFloodlight,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier
) {
    val targetFraction = (value.toFloat() / maxValue.coerceAtLeast(1)).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "gauge_sweep_$label"
    )
    val dynamicColor = when {
        accentColor != EmeraldFloodlight -> accentColor
        value >= 75 -> EmeraldFloodlight
        value >= 50 -> ChampionshipGold
        else -> CrimsonRed
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                val strokeW = 5.5.dp.toPx()
                val arcSize = Size(this.size.width, this.size.height)
                // Track ring
                drawArc(
                    color = Color.White.copy(alpha = 0.10f),
                    startAngle = 135f,
                    sweepAngle = 270f,
                    useCenter = false,
                    topLeft = Offset.Zero,
                    size = arcSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
                // Soft glow under active arc
                drawArc(
                    color = dynamicColor.copy(alpha = 0.28f),
                    startAngle = 135f,
                    sweepAngle = 270f * animatedFraction,
                    useCenter = false,
                    topLeft = Offset.Zero,
                    size = arcSize,
                    style = Stroke(width = strokeW + 4.dp.toPx(), cap = StrokeCap.Round)
                )
                // Active crisp arc
                drawArc(
                    color = dynamicColor,
                    startAngle = 135f,
                    sweepAngle = 270f * animatedFraction,
                    useCenter = false,
                    topLeft = Offset.Zero,
                    size = arcSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
                // Glowing tip dot
                val angleRad = ((135f + 270f * animatedFraction) * PI / 180.0).toFloat()
                val r = this.size.width / 2f
                val cx = r + cos(angleRad) * r
                val cy = r + sin(angleRad) * r
                drawCircle(color = Color.White, radius = 2.8.dp.toPx(), center = Offset(cx, cy))
            }
            Text(
                text = "$value",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = (size.value * 0.24f).sp
                ),
                color = ChalkWhite,
                fontWeight = FontWeight.Black
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MutedSlate,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/**
 * Broadcast-style section header with glowing vertical accent bar.
 */
@Composable
fun ProSectionHeader(
    title: String,
    accentColor: Color = ChampionshipGold,
    badgeText: String? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(18.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        Brush.verticalGradient(listOf(accentColor, accentColor.copy(alpha = 0.25f)))
                    )
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = ChalkWhite,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (!badgeText.isNullOrBlank()) {
            Surface(
                color = accentColor.copy(alpha = 0.16f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.55f))
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = accentColor,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

/**
 * Subtle drifting stadium floodlight cones & glowing bokeh atmosphere overlay.
 */
@Composable
fun AnimatedFloodlightOverlay(
    primaryBeamColor: Color = EmeraldFloodlight,
    secondaryBeamColor: Color = ChampionshipGold,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "floodlight_atmosphere")
    val sway by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "beam_sway"
    )

    val motes = remember {
        List(8) { i ->
            Triple(
                ((i * 73 + 11) % 100) / 100f,
                ((i * 41 + 9) % 72) / 100f,
                (1.4f + (i % 3) * 0.9f)
            )
        }
    }

    Canvas(modifier = modifier) {
        val leftX = size.width * (0.14f + sway * 0.04f)
        val rightX = size.width * (0.86f - sway * 0.04f)
        val leftR = size.width * 0.50f
        val rightR = size.width * 0.46f
        // Left floodlight cone
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primaryBeamColor.copy(alpha = 0.13f), Color.Transparent),
                center = Offset(leftX, -size.height * 0.04f),
                radius = leftR
            ),
            radius = leftR,
            center = Offset(leftX, -size.height * 0.04f)
        )
        // Right warm gold floodlight cone
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(secondaryBeamColor.copy(alpha = 0.10f), Color.Transparent),
                center = Offset(rightX, -size.height * 0.02f),
                radius = rightR
            ),
            radius = rightR,
            center = Offset(rightX, -size.height * 0.02f)
        )
        // Lightweight floating stadium dust motes (derived from single sway clock)
        val twinkle = 0.55f + 0.45f * kotlin.math.abs(sway)
        motes.forEachIndexed { idx, (fx, fy, radDp) ->
            val alphaBase = if (idx % 2 == 0) 0.17f * twinkle else 0.12f * (1.25f - twinkle)
            val yDrift = (sin((sway * PI + idx).toFloat()) * 4f).dp.toPx()
            drawCircle(
                color = if (idx % 3 == 0) secondaryBeamColor.copy(alpha = alphaBase) else Color.White.copy(alpha = alphaBase),
                radius = radDp.dp.toPx(),
                center = Offset(size.width * fx, size.height * fy + yDrift)
            )
        }
    }
}

/**
 * Metallic live status dot with pulsing outer ring for broadcast headers & match bugs.
 */
@Composable
fun LivePulseDot(
    color: Color = CrimsonRed,
    size: Dp = 8.dp,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "live_pulse")
    val pulse by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1050, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_scale"
    )
    Box(modifier = modifier.size(size * 2), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(size * pulse)
                .clip(CircleShape)
                .background(color.copy(alpha = (1.6f - pulse).coerceIn(0f, 0.55f)))
        )
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(color)
        )
    }
}

/**
 * Lightweight broadcast breaking-news ticker that rotates club, window, board, and fixture headlines.
 */
@Composable
fun BroadcastNewsTicker(
    badge: String,
    headlines: List<String>,
    accentColor: Color = CrimsonRed,
    intervalMillis: Long = 4200L,
    modifier: Modifier = Modifier
) {
    if (headlines.isEmpty()) return
    var currentIndex by remember(headlines) { mutableIntStateOf(0) }

    LaunchedEffect(headlines, intervalMillis) {
        if (headlines.size <= 1) return@LaunchedEffect
        while (true) {
            delay(intervalMillis)
            currentIndex = (currentIndex + 1) % headlines.size
        }
    }

    val safeIndex = currentIndex.coerceIn(0, headlines.lastIndex)
    val shape = RoundedCornerShape(12.dp)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = PitchObsidian.copy(alpha = 0.92f),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.horizontalGradient(
                listOf(
                    accentColor.copy(alpha = 0.65f),
                    Color.White.copy(alpha = 0.14f),
                    ChampionshipGold.copy(alpha = 0.28f)
                )
            )
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = accentColor.copy(alpha = 0.18f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    LivePulseDot(color = accentColor, size = 5.dp)
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp
                        ),
                        color = ChalkWhite,
                        fontWeight = FontWeight.Black,
                        maxLines = 1
                    )
                }
            }

            AnimatedContent(
                targetState = headlines[safeIndex],
                transitionSpec = {
                    (slideInVertically(tween(340)) { it / 2 } + fadeIn(tween(300))) togetherWith
                        (slideOutVertically(tween(260)) { -it / 2 } + fadeOut(tween(220)))
                },
                label = "broadcast_ticker_text",
                modifier = Modifier.weight(1f)
            ) { headline ->
                Text(
                    text = headline,
                    style = MaterialTheme.typography.labelMedium,
                    color = ChalkWhite.copy(alpha = 0.92f),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

