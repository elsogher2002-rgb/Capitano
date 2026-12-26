package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.OwnerSettingsState
import com.example.data.model.CameraViewMode
import com.example.data.model.CommentatorStyle
import com.example.localization.AppLanguage
import com.example.localization.L10n
import com.example.ui.theme.*
import com.example.viewmodel.GameViewModel

@Composable
fun SettingsScreen(
    lang: AppLanguage,
    visualTheme: AppVisualTheme,
    ownerSettings: OwnerSettingsState,
    cameraMode: CameraViewMode,
    commentator: CommentatorStyle,
    soundEnabled: Boolean,
    matchSpeed: Int,
    vm: GameViewModel,
    onBack: (() -> Unit)? = null
) {
    val subtleBorder = BorderStroke(1.dp, Color.White.copy(alpha = 0.07f))

    @Composable
    fun SettingsHeader() {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = ChalkWhite)
                }
            }
            Column {
                Text(
                    "كابيتانو - Capitano",
                    style = MaterialTheme.typography.labelLarge,
                    color = ChampionshipGold,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    L10n.text(lang, "الإعدادات", "Settings"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = ChalkWhite,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    @Composable
    fun LanguageAndThemeCard() {
        Card(
            colors = CardDefaults.cardColors(containerColor = PitchCard),
            shape = RoundedCornerShape(18.dp),
            border = subtleBorder
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Translate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        L10n.text(lang, "اللغة والمظهر", "Language & Theme"),
                        style = MaterialTheme.typography.titleMedium,
                        color = ChalkWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    L10n.text(lang, "لغة اللعبة", "App Language"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedSlate
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AppLanguage.entries) { l ->
                        FilterChip(
                            selected = l == lang,
                            onClick = { vm.setLanguage(l) },
                            label = { Text(l.nativeName) }
                        )
                    }
                }
                Text(
                    L10n.text(lang, "المظهر البصري", "Visual Theme"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedSlate
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AppVisualTheme.entries) { th ->
                        FilterChip(
                            selected = th == visualTheme,
                            onClick = { vm.setVisualTheme(th) },
                            label = { Text(if (lang == AppLanguage.ARABIC) th.labelAr else th.labelEn) }
                        )
                    }
                }
            }
        }
    }

    @Composable
    fun BroadcastAndAudioCard() {
        Card(
            colors = CardDefaults.cardColors(containerColor = PitchCard),
            shape = RoundedCornerShape(18.dp),
            border = subtleBorder
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Tune, contentDescription = null, tint = SkyCyan)
                    Text(
                        L10n.text(lang, "البث المباشر والصوت", "Broadcast, Audio & Speed"),
                        style = MaterialTheme.typography.titleMedium,
                        color = ChalkWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(L10n.text(lang, "مؤثرات صوت الملعب", "Stadium Sound Effects"), color = ChalkWhite)
                    Switch(checked = soundEnabled, onCheckedChange = { vm.setSoundEnabled(it) })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(L10n.text(lang, "مستوى الصوت", "Volume"), style = MaterialTheme.typography.labelMedium, color = MutedSlate)
                    Text(
                        "${(ownerSettings.soundVolume * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = EmeraldFloodlight,
                        fontWeight = FontWeight.Bold
                    )
                }
                Slider(value = ownerSettings.soundVolume, onValueChange = { vm.setSoundVolume(it) })

                Text(L10n.text(lang, "سرعة المباراة الافتراضية", "Default Match Speed"), style = MaterialTheme.typography.labelMedium, color = MutedSlate)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1 to "1x", 2 to "2x", 4 to "4x").forEach { (sp, lbl) ->
                        FilterChip(
                            selected = matchSpeed == sp,
                            onClick = { vm.setMatchSpeed(sp) },
                            label = { Text(lbl) }
                        )
                    }
                }

                Text(L10n.text(lang, "أسلوب التعليق", "Commentator Style"), style = MaterialTheme.typography.labelMedium, color = MutedSlate)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(CommentatorStyle.entries) { c ->
                        FilterChip(
                            selected = commentator == c,
                            onClick = { vm.setCommentator(c) },
                            label = { Text(if (lang == AppLanguage.ARABIC) c.labelAr else c.labelEn) }
                        )
                    }
                }

                Text(L10n.text(lang, "زاوية الكاميرا", "Match Camera Angle"), style = MaterialTheme.typography.labelMedium, color = MutedSlate)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(CameraViewMode.entries) { cam ->
                        FilterChip(
                            selected = cameraMode == cam,
                            onClick = { vm.setCameraMode(cam) },
                            label = { Text(if (lang == AppLanguage.ARABIC) cam.labelAr else cam.labelEn) }
                        )
                    }
                }
            }
        }
    }

    @Composable
    fun AboutCapitanoCard() {
        Card(
            colors = CardDefaults.cardColors(containerColor = PitchCardElevated),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.35f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(Color(0xFF0E2920), PitchCardElevated)))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val isPreviewCrest = LocalInspectionMode.current
                AsyncImage(
                    model = R.drawable.ic_capitano_crest_1797554315313,
                    contentDescription = "كابيتانو - Capitano",
                    contentScale = ContentScale.Crop,
                    placeholder = if (isPreviewCrest) painterResource(id = R.drawable.ic_capitano_crest_1797554315313) else null,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "كابيتانو - Capitano",
                        style = MaterialTheme.typography.titleMedium,
                        color = ChampionshipGold,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        L10n.text(
                            lang,
                            "محاكي إدارة كرة القدم — 15 دوري عالمي درجة أولى، بطولات قارية، ورومات أونلاين.",
                            "World-Class Football Manager — 15 Top-Tier Leagues, Global Cups & Live Online Rooms."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSlate
                    )
                }
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
    ) {
        if (maxWidth >= 720.dp) {
            Row(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item { SettingsHeader() }
                    item { LanguageAndThemeCard() }
                    item { AboutCapitanoCard() }
                }
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item { BroadcastAndAudioCard() }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { SettingsHeader() }
                item { LanguageAndThemeCard() }
                item { BroadcastAndAudioCard() }
                item { AboutCapitanoCard() }
            }
        }
    }
}
