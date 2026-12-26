package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MatchEvent
import com.example.data.model.MatchEventType
import com.example.localization.AppLanguage
import com.example.localization.L10n
import com.example.ui.theme.*
import kotlin.math.sin

/**
 * Interactive broadcast-grade match drama widget rendered directly inside the scoreboard card.
 * Shows animated ball trajectories into a rippling goal net with diving goalkeeper (GOAL/SAVE/WOODWORK),
 * angled yellow/red card popups, and a scanning VAR monitor overlay.
 */
@Composable
fun MatchDramaViewport(
    lang: AppLanguage,
    latestEvent: MatchEvent?,
    varBannerActive: Boolean,
    modifier: Modifier = Modifier
) {
    val eventKey = remember(latestEvent, varBannerActive) {
        if (varBannerActive) "VAR_${latestEvent?.minute ?: 0}_${latestEvent?.playerName}"
        else "${latestEvent?.minute}_${latestEvent?.type}_${latestEvent?.playerName}"
    }

    val showDrama = varBannerActive || latestEvent?.type in setOf(
        MatchEventType.GOAL,
        MatchEventType.FREE_KICK_GOAL,
        MatchEventType.PENALTY_SCORED,
        MatchEventType.SAVE,
        MatchEventType.WOODWORK,
        MatchEventType.YELLOW_CARD,
        MatchEventType.RED_CARD,
        MatchEventType.VAR_DISALLOWED,
        MatchEventType.VAR_RED_UPGRADE
    )

    if (!showDrama) return

    AnimatedContent(
        targetState = Triple(eventKey, latestEvent, varBannerActive),
        transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
        label = "match_drama_viewport",
        modifier = modifier
    ) { (_, ev, isVar) ->
        when {
            isVar || ev?.type == MatchEventType.VAR_DISALLOWED || ev?.type == MatchEventType.VAR_RED_UPGRADE -> {
                VarReviewAnimationCard(lang = lang, event = ev)
            }
            ev?.type == MatchEventType.YELLOW_CARD || ev?.type == MatchEventType.RED_CARD -> {
                CardDramaAnimationCard(lang = lang, event = ev)
            }
            ev != null -> {
                GoalShotNetAnimationCard(lang = lang, event = ev)
            }
        }
    }
}

@Composable
private fun GoalShotNetAnimationCard(
    lang: AppLanguage,
    event: MatchEvent
) {
    val isGoal = event.type == MatchEventType.GOAL ||
        event.type == MatchEventType.FREE_KICK_GOAL ||
        event.type == MatchEventType.PENALTY_SCORED
    val isSave = event.type == MatchEventType.SAVE
    val isWoodwork = event.type == MatchEventType.WOODWORK

    val progress = remember(event.minute, event.type, event.playerName) { Animatable(0f) }
    LaunchedEffect(event.minute, event.type, event.playerName) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1250, easing = FastOutSlowInEasing)
        )
    }

    val accent = when {
        isGoal -> ChampionshipGold
        isSave -> SkyCyan
        isWoodwork -> Color(0xFFFB923C)
        else -> EmeraldFloodlight
    }

    val targetRight = ((event.playerName.hashCode() and 1) == 0)
    val badgeTitle = when {
        isGoal -> L10n.text(lang, "جووووول في الشباك!", "GOAL — BACK OF THE NET!")
        isSave -> L10n.text(lang, "تصدي خرافي من الحارس!", "BRILLIANT GOALKEEPER SAVE!")
        isWoodwork -> L10n.text(lang, "العارضة تمنع الهدف!", "RATTLES THE CROSSBAR!")
        else -> L10n.text(lang, "هجمة خطيرة", "Big Chance")
    }

    Surface(
        color = PitchObsidian.copy(alpha = 0.94f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.78f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF0A1424),
                                Color(0xFF0C221A),
                                Color(0xFF0B3A26)
                            )
                        )
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val t = progress.value
                    val w = size.width
                    val h = size.height

                    // Perspective pitch line
                    drawLine(
                        color = Color.White.copy(alpha = 0.35f),
                        start = Offset(0f, h * 0.78f),
                        end = Offset(w, h * 0.78f),
                        strokeWidth = 2f
                    )

                    // Goal frame dimensions
                    val gLeft = w * 0.16f
                    val gRight = w * 0.84f
                    val gTop = h * 0.18f
                    val gBottom = h * 0.78f
                    val gW = gRight - gLeft
                    val gH = gBottom - gTop

                    // Impact ripple on net (only after ball arrives)
                    val impactPhase = ((t - 0.56f) / 0.44f).coerceIn(0f, 1f)
                    val hitX = if (targetRight) gRight - gW * 0.22f else gLeft + gW * 0.22f
                    val hitY = if (isWoodwork) gTop else gTop + gH * 0.34f
                    val netBulge = if (isGoal && impactPhase > 0f) {
                        sin(impactPhase * Math.PI.toFloat()) * 14f
                    } else 0f
                    val barShake = if (isWoodwork && impactPhase > 0f) {
                        sin(impactPhase * 18f) * (1f - impactPhase) * 6f
                    } else 0f

                    // Dynamic Net Mesh (vertical + horizontal cords curving near impact)
                    val cols = 10
                    val rows = 5
                    for (i in 0..cols) {
                        val u = i.toFloat() / cols
                        val x = gLeft + u * gW
                        val distFactor = (1f - (kotlin.math.abs(x - hitX) / (gW * 0.45f))).coerceIn(0f, 1f)
                        val offset = netBulge * distFactor
                        drawLine(
                            color = Color.White.copy(alpha = 0.24f),
                            start = Offset(x, gTop + barShake * 0.3f),
                            end = Offset(x + (if (targetRight) offset * 0.3f else -offset * 0.3f), gBottom - 2f),
                            strokeWidth = 1.2f
                        )
                    }
                    for (j in 0..rows) {
                        val v = j.toFloat() / rows
                        val y = gTop + v * gH + barShake * (1f - v)
                        val netPath = Path().apply {
                            moveTo(gLeft, y)
                            quadraticTo(hitX, y - netBulge * 0.7f, gRight, y)
                        }
                        drawPath(netPath, Color.White.copy(alpha = 0.24f), style = Stroke(width = 1.1f))
                    }

                    // Crisp white goalposts & crossbar
                    val postColor = if (isWoodwork && impactPhase > 0f) accent else Color.White
                    drawLine(postColor, Offset(gLeft, gBottom), Offset(gLeft, gTop + barShake), strokeWidth = 5.5f)
                    drawLine(postColor, Offset(gRight, gBottom), Offset(gRight, gTop + barShake), strokeWidth = 5.5f)
                    drawLine(postColor, Offset(gLeft - 2f, gTop + barShake), Offset(gRight + 2f, gTop + barShake), strokeWidth = 6f)

                    // Diving Goalkeeper figure
                    val diveProgress = (t * 1.45f).coerceIn(0f, 1f)
                    val gkStartX = w * 0.50f
                    val gkTargetX = if (isSave) hitX else if (isGoal) {
                        if (targetRight) gRight - gW * 0.38f else gLeft + gW * 0.38f
                    } else w * 0.50f
                    val gkX = gkStartX + (gkTargetX - gkStartX) * diveProgress
                    val gkY = gBottom - gH * (0.28f + diveProgress * 0.22f)
                    val tilt = if (targetRight) 38f * diveProgress else -38f * diveProgress

                    // Keeper torso & outstretched gloves
                    drawCircle(
                        color = Color(0xFF0EA5E9),
                        radius = 8.5f,
                        center = Offset(gkX, gkY)
                    )
                    drawCircle(
                        color = Color(0xFFF3CFAF),
                        radius = 5.2f,
                        center = Offset(gkX + tilt * 0.16f, gkY - 11f)
                    )
                    drawLine(
                        color = Color(0xFFFACC15),
                        start = Offset(gkX, gkY),
                        end = Offset(gkX + (if (targetRight) 18f else -18f) * diveProgress, gkY - 10f * diveProgress),
                        strokeWidth = 4.5f
                    )
                    // Keeper gloves
                    drawCircle(
                        color = Color.White,
                        radius = 4.2f,
                        center = Offset(gkX + (if (targetRight) 18f else -18f) * diveProgress, gkY - 10f * diveProgress)
                    )

                    // Shot Ball Trajectory
                    val startX = w * 0.50f
                    val startY = h * 0.96f
                    val ballX: Float
                    val ballY: Float
                    val ballScale: Float
                    if (t <= 0.58f) {
                        val u = t / 0.58f
                        val arcLift = sin(u * Math.PI.toFloat()) * 16f
                        ballX = startX + (hitX - startX) * u
                        ballY = startY + (hitY - startY) * u - arcLift
                        ballScale = 1.25f - u * 0.52f
                    } else {
                        val r = (t - 0.58f) / 0.42f
                        when {
                            isGoal -> {
                                ballX = hitX + (if (targetRight) r * 6f else -r * 6f)
                                ballY = hitY + r * 28f
                                ballScale = 0.72f
                            }
                            isSave -> {
                                // Deflect wide past the post!
                                ballX = hitX + (if (targetRight) r * 42f else -r * 42f)
                                ballY = hitY + r * 14f - sin(r * Math.PI.toFloat()) * 18f
                                ballScale = 0.78f
                            }
                            else -> {
                                // Rebound off crossbar upwards & out!
                                ballX = hitX + (if (targetRight) -r * 35f else r * 35f)
                                ballY = hitY - sin(r * Math.PI.toFloat()) * 22f + r * 18f
                                ballScale = 0.80f
                            }
                        }
                    }

                    // Impact burst ring
                    if (impactPhase > 0f) {
                        drawCircle(
                            color = accent.copy(alpha = (1f - impactPhase) * 0.75f),
                            radius = 6f + impactPhase * 28f,
                            center = Offset(hitX, hitY),
                            style = Stroke(width = 3f)
                        )
                    }

                    // Ball shadow + crisp football sphere
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.45f),
                        radius = 7f * ballScale,
                        center = Offset(ballX, (ballY + 8f).coerceAtMost(gBottom + 8f))
                    )
                    drawCircle(color = Color.White, radius = 7.5f * ballScale, center = Offset(ballX, ballY))
                    drawCircle(color = Color(0xFF1E293B), radius = 3.2f * ballScale, center = Offset(ballX, ballY))
                    drawCircle(color = accent.copy(alpha = 0.85f), radius = 7.5f * ballScale, center = Offset(ballX, ballY), style = Stroke(width = 1.4f))
                }

                // Minute Pill top-start
                Surface(
                    color = accent,
                    shape = RoundedCornerShape(bottomEnd = 10.dp),
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Text(
                        "${event.minute}'",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = Color.Black,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(accent.copy(alpha = 0.14f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.SportsSoccer, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        badgeTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        event.playerName,
                        style = MaterialTheme.typography.labelSmall,
                        color = ChalkWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun CardDramaAnimationCard(
    lang: AppLanguage,
    event: MatchEvent
) {
    val isRed = event.type == MatchEventType.RED_CARD
    val cardColor = if (isRed) Color(0xFFEF4444) else Color(0xFFFACC15)
    val tilt = remember(event.minute, event.playerName) { Animatable(-28f) }
    LaunchedEffect(event.minute, event.playerName) {
        tilt.snapTo(-28f)
        tilt.animateTo(8f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
    }

    Surface(
        color = cardColor.copy(alpha = 0.16f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, cardColor.copy(alpha = 0.85f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 30.dp, height = 42.dp)
                    .rotate(tilt.value)
                    .clip(RoundedCornerShape(5.dp))
                    .background(cardColor)
                    .border(1.5.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(5.dp))
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    if (isRed) L10n.text(lang, "بطاقة حمراء! طرد مباشر (${event.minute}')", "RED CARD — SENT OFF (${event.minute}')")
                    else L10n.text(lang, "بطاقة صفراء — إنذار (${event.minute}')", "YELLOW CARD — BOOKING (${event.minute}')"),
                    style = MaterialTheme.typography.labelLarge,
                    color = cardColor,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    if (lang == AppLanguage.ARABIC) event.textAr else event.textEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = ChalkWhite,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.Rounded.Style, contentDescription = null, tint = cardColor, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun VarReviewAnimationCard(
    lang: AppLanguage,
    event: MatchEvent?
) {
    val infiniteTransition = rememberInfiniteTransition(label = "var_scan")
    val scanX by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "var_scan_x"
    )
    val verdictText = when (event?.type) {
        MatchEventType.VAR_DISALLOWED -> L10n.text(lang, "قرار الفار: إلغاء الهدف بداعي التسلل!", "VAR VERDICT: GOAL DISALLOWED (OFFSIDE)")
        MatchEventType.VAR_RED_UPGRADE -> L10n.text(lang, "قرار الفار: الترقية إلى بطاقة حمراء!", "VAR VERDICT: UPGRADED TO RED CARD")
        else -> L10n.text(lang, "جاري مراجعة اللقطة بتقنية الفيديو...", "Checking replay on VAR monitor...")
    }

    Surface(
        color = Color(0xFF0A0E18),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(2.dp, CrimsonRed.copy(alpha = 0.9f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // TV Monitor scan beam
            Canvas(modifier = Modifier.matchParentSize()) {
                val beamX = scanX * size.width
                drawRect(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, EmeraldFloodlight.copy(alpha = 0.25f), Color.Transparent),
                        startX = beamX - 40f,
                        endX = beamX + 40f
                    ),
                    topLeft = Offset(beamX - 40f, 0f),
                    size = Size(80f, size.height)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.14f),
                    cornerRadius = CornerRadius(10f, 10f),
                    style = Stroke(width = 2f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = CrimsonRed,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Tv, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Text("VAR", style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(verdictText, style = MaterialTheme.typography.labelLarge, color = ChampionshipGold, fontWeight = FontWeight.ExtraBold)
                    if (event != null) {
                        Text(
                            if (lang == AppLanguage.ARABIC) event.textAr else event.textEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = ChalkWhite,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
