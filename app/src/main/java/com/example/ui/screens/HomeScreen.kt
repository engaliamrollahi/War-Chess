package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.chess.BoardViewMode
import com.example.chess.ChessPiece
import com.example.chess.DomainLockState
import com.example.chess.GameMode
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.TacticalTrainingCatalog
import com.example.chess.TimeControlMode
import com.example.ui.board.piece2dDrawableRes
import com.example.ui.theme.AlphaCyan
import com.example.ui.theme.ChessGreen
import com.example.ui.theme.ChessGreenPressed
import com.example.ui.theme.OmegaAmber
import com.example.ui.theme.OmegaCrimson
import com.example.ui.theme.RoyalGold
import com.example.ui.viewmodel.CloudMatchesUiState
import com.example.ui.viewmodel.WarChessViewModel

@Composable
fun HomeScreen(
    viewModel: WarChessViewModel,
    onNavigateToBattle: () -> Unit,
    onNavigateToGuide: (GuideSubTab) -> Unit,
    onNavigateToSettings: (SettingsSection) -> Unit,
    onNavigateToAbout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val localStats by viewModel.localStats.collectAsStateWithLifecycle()
    val resolvedEnv by viewModel.resolvedEnvironment.collectAsStateWithLifecycle()
    val cloudMatchesState by viewModel.cloudMatchesState.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val awards = TacticalTrainingCatalog.evaluateAwards(localStats)
    val unlockedAwardsCount = awards.count { it.unlocked }

    val envSummary = when (resolvedEnv.domainLock) {
        DomainLockState.SEA_LOCKED -> "دریا (قفل کشتی)"
        DomainLockState.HIGH_ALTITUDE_AIR -> "ارتفاع بالا • فراز ${resolvedEnv.environment.persianLabel}"
        DomainLockState.GROUND -> resolvedEnv.environment.persianLabel
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Primary Battle Status Hero (Active Armies, Colors, Environment & Quick Play)
            Card(
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.5.dp, ChessGreen.copy(alpha = 0.65f)),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF396126), Color(0xFF213C15))
                            )
                        )
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "آماده نبرد تاکتیکی",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(localStats.alphaLoadout.colorPreset.primaryColor())
                                            .border(1.dp, Color.White, CircleShape)
                                    )
                                    Text(
                                        text = "${localStats.alphaLoadout.activeCategory.persianLabel} vs ${localStats.omegaLoadout.activeCategory.persianLabel}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFFDDF3C3)
                                    )
                                    Box(
                                        Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(localStats.omegaLoadout.colorPreset.primaryColor())
                                            .border(1.dp, Color.White, CircleShape)
                                    )
                                }
                                Text(
                                    text = "زمینه فعال: $envSummary  •  ${if (localStats.boardViewMode == BoardViewMode.VIEW_3D) "نمای ۳D" else "نمای ۲D"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFE7F5D8)
                                )
                            }
                            Image(
                                painter = painterResource(
                                    id = piece2dDrawableRes(ChessPiece(PieceType.KING, PieceColor.ALPHA))
                                ),
                                contentDescription = "فرمانده آلفا",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(58.dp)
                            )
                        }

                        // Quick Battle Opponents right inside Hero
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HomeModePill(
                                title = "هوش آفلاین",
                                icon = Icons.Filled.SmartToy,
                                tint = Color(0xFFDDF3C3),
                                modifier = Modifier.weight(1f),
                                testTag = "home_mode_offline",
                                onClick = {
                                    viewModel.selectMode(GameMode.OFFLINE_AI)
                                    onNavigateToBattle()
                                }
                            )
                            HomeModePill(
                                title = "جمنای آنلاین",
                                icon = Icons.Filled.AutoAwesome,
                                tint = AlphaCyan,
                                modifier = Modifier.weight(1f),
                                testTag = "home_mode_gemini",
                                onClick = {
                                    viewModel.selectMode(GameMode.GEMINI_AI)
                                    onNavigateToBattle()
                                }
                            )
                            HomeModePill(
                                title = "دونفره",
                                icon = Icons.Filled.Groups,
                                tint = RoyalGold,
                                modifier = Modifier.weight(1f),
                                testTag = "home_mode_pvp",
                                onClick = {
                                    viewModel.selectMode(GameMode.LOCAL_PVP)
                                    onNavigateToBattle()
                                }
                            )
                        }
                    }
                }
            }

            // 2. Main Organized Menu — All former tabs brought onto Home, each in its own dedicated section
            Text(
                text = "منوی اصلی و بخش‌های برنامه",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HomeMenuRow(
                        icon = Icons.Filled.MilitaryTech,
                        iconTint = AlphaCyan,
                        title = "شخصی‌سازی ارتش و رنگ دو طرف",
                        subtitle = "پیاده، خودرو زرهی، هلیکوپتر، هواپیما، کشتی • کشور / جنگ / بازی",
                        badge = "${localStats.alphaLoadout.colorPreset.persianLabel} / ${localStats.omegaLoadout.colorPreset.persianLabel}",
                        testTag = "menu_army_settings",
                        onClick = { onNavigateToSettings(SettingsSection.ARMY) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    HomeMenuRow(
                        icon = Icons.Filled.Landscape,
                        iconTint = ChessGreen,
                        title = "زمینه نبرد و اقلیم",
                        subtitle = "صحرا، جنگل، ساحل، دریا با قفل خودکار ارتفاع و دریا",
                        badge = envSummary,
                        testTag = "menu_environment_settings",
                        onClick = { onNavigateToSettings(SettingsSection.ENVIRONMENT) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    HomeMenuRow(
                        icon = Icons.Filled.Palette,
                        iconTint = RoyalGold,
                        title = "ظاهر صفحه، تم و جلوه‌ها",
                        subtitle = "تم تخته، نمای ۳D/۲D، زاویه دوربین، لیزر و لرزش",
                        badge = localStats.boardTheme.persianLabel,
                        testTag = "menu_display_settings",
                        onClick = { onNavigateToSettings(SettingsSection.DISPLAY) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    HomeMenuRow(
                        icon = Icons.Filled.Timer,
                        iconTint = OmegaAmber,
                        title = "تنظیمات بازی، ساعت و هوش مصنوعی",
                        subtitle = "ساعت پیش‌فرض، سختی آفلاین و جمنای، چرخش دونفره",
                        badge = "${localStats.timeControl.englishBadge} • ${localStats.difficulty.persianLabel}",
                        testTag = "menu_gameplay_settings",
                        onClick = { onNavigateToSettings(SettingsSection.GAMEPLAY) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    HomeMenuRow(
                        icon = Icons.Filled.Tune,
                        iconTint = MaterialTheme.colorScheme.primary,
                        title = "فهرست کامل تنظیمات",
                        subtitle = "مرور تمام دسته‌بندی‌های تنظیمات در یک نگاه",
                        badge = "۵ بخش",
                        testTag = "menu_all_settings",
                        onClick = { onNavigateToSettings(SettingsSection.OVERVIEW) }
                    )
                }
            }

            // 3. Training, Puzzles & Guide (from former Guide tab, directly on Home)
            Text(
                text = "آموزش، تمرین و راهنما",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HomeTrainingCard(
                    title = "معماهای جنگی",
                    subtitle = "امتیاز ${localStats.puzzleRating} • ${localStats.puzzleStreak} پیاپی",
                    icon = Icons.Filled.Extension,
                    tint = ChessGreen,
                    progress = ((localStats.puzzlesSolved % 5) / 5f).coerceAtLeast(0.18f),
                    modifier = Modifier.weight(1f),
                    testTag = "home_solve_puzzles_btn",
                    onClick = { onNavigateToGuide(GuideSubTab.PUZZLES) }
                )
                HomeTrainingCard(
                    title = "آخر بازی",
                    subtitle = "حل‌شده: ${localStats.puzzlesSolved} تمرین",
                    icon = Icons.Filled.Flag,
                    tint = RoyalGold,
                    progress = null,
                    modifier = Modifier.weight(1f),
                    testTag = "home_endgame_card",
                    onClick = { onNavigateToGuide(GuideSubTab.ENDGAMES) }
                )
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HomeMenuRow(
                        icon = Icons.Filled.MenuBook,
                        iconTint = AlphaCyan,
                        title = "راهنمای یگان‌ها، ادوات و قوانین",
                        subtitle = "معرفی ۵ دسته نظامی، فیلتر کشور/جنگ/بازی و قفل محیطی",
                        badge = "راهنما",
                        testTag = "menu_units_guide",
                        onClick = { onNavigateToGuide(GuideSubTab.UNITS) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    HomeMenuRow(
                        icon = Icons.Filled.GpsFixed,
                        iconTint = OmegaAmber,
                        title = "چالش بینش مختصات (Vision)",
                        subtitle = "تمرین ۳۰ ثانیه‌ای شناخت سریع خانه‌های صفحه",
                        badge = "رکورد ${localStats.visionBestScore}",
                        testTag = "menu_vision_drill",
                        onClick = { onNavigateToGuide(GuideSubTab.VISION) }
                    )
                }
            }

            // 4. Time Controls & Live Ratings
            Text(
                text = "رتبه‌بندی و ساعت نبرد",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                item {
                    HomeRatingTile(
                        title = "سریع",
                        subtitle = "۱۰ دقیقه",
                        rating = localStats.rapidRating,
                        icon = Icons.Filled.Timer,
                        iconTint = ChessGreen,
                        testTag = "rating_card_rapid",
                        onClick = {
                            viewModel.setTimeControl(TimeControlMode.RAPID)
                            onNavigateToBattle()
                        }
                    )
                }
                item {
                    HomeRatingTile(
                        title = "برق‌آسا",
                        subtitle = "۳ دقیقه",
                        rating = localStats.blitzRating,
                        icon = Icons.Filled.Bolt,
                        iconTint = RoyalGold,
                        testTag = "rating_card_blitz",
                        onClick = {
                            viewModel.setTimeControl(TimeControlMode.BLITZ)
                            onNavigateToBattle()
                        }
                    )
                }
                item {
                    HomeRatingTile(
                        title = "گلوله",
                        subtitle = "۱ دقیقه",
                        rating = localStats.bulletRating,
                        icon = Icons.Filled.RocketLaunch,
                        iconTint = OmegaAmber,
                        testTag = "rating_card_bullet",
                        onClick = {
                            viewModel.setTimeControl(TimeControlMode.BULLET)
                            onNavigateToBattle()
                        }
                    )
                }
                item {
                    HomeRatingTile(
                        title = "کلاسیک",
                        subtitle = "بدون زمان",
                        rating = localStats.rating,
                        icon = Icons.Filled.PlayArrow,
                        iconTint = AlphaCyan,
                        testTag = "rating_card_classic",
                        onClick = {
                            viewModel.setTimeControl(TimeControlMode.NO_LIMIT)
                            onNavigateToBattle()
                        }
                    )
                }
            }

            // 5. Stats, Updates, Cloud & About (from former About & Settings tabs)
            Text(
                text = "آمار، آپدیت و اطلاعات",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatBadge("برد", localStats.wins.toString(), ChessGreen)
                        StatBadge("باخت", localStats.losses.toString(), OmegaCrimson)
                        StatBadge("تساوی", localStats.draws.toString(), MaterialTheme.colorScheme.onSurface)
                        StatBadge("نشان‌ها", "$unlockedAwardsCount/${awards.size}", RoyalGold)
                    }

                    val recentCloud = (cloudMatchesState as? CloudMatchesUiState.Success)?.matches.orEmpty()
                    if (recentCloud.isNotEmpty()) {
                        recentCloud.take(2).forEach { rec ->
                            Text(
                                text = "• ${rec.mode} — ${rec.outcome} (${rec.moveCount} حرکت)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HomeMenuRow(
                        icon = Icons.Filled.SystemUpdate,
                        iconTint = if (currentUser != null) ChessGreen else AlphaCyan,
                        title = "آپدیت کم‌حجم و همگام‌سازی ابری",
                        subtitle = "بررسی به‌روزرسانی گوگل پلی و ورود اختیاری گوگل",
                        badge = if (currentUser != null) "متصل" else "آفلاین",
                        testTag = "menu_updates_cloud",
                        onClick = { onNavigateToSettings(SettingsSection.UPDATES_CLOUD) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    HomeMenuRow(
                        icon = Icons.Filled.Info,
                        iconTint = RoyalGold,
                        title = "درباره شطرنج جنگی و دستاوردها",
                        subtitle = "نشان‌های افتخار، مشخصات فنی و تاریخچه نسخه‌ها",
                        badge = "جوایز",
                        testTag = "menu_about_awards",
                        onClick = onNavigateToAbout
                    )
                }
            }

            Spacer(Modifier.height(4.dp))
        }

        // Fixed Primary Play CTA at bottom of Home (no tabs!)
        Surface(
            color = ChessGreenPressed,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .padding(top = 8.dp)
        ) {
            Button(
                onClick = onNavigateToBattle,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChessGreen,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp)
                    .heightIn(min = 52.dp)
                    .testTag("home_play_button")
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "شروع بازی (Play)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun HomeModePill(
    title: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        color = Color.Black.copy(alpha = 0.28f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
        modifier = modifier
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HomeMenuRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    badge: String,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(iconTint.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun HomeTrainingCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    progress: Float?,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .heightIn(min = 112.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
            if (progress != null) {
                LinearProgressIndicator(
                    progress = { progress },
                    color = tint,
                    trackColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
                    Text(
                        text = "شروع تمرین",
                        style = MaterialTheme.typography.labelMedium,
                        color = tint,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeRatingTile(
    title: String,
    subtitle: String,
    rating: Int,
    icon: ImageVector,
    iconTint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(114.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = rating.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun StatBadge(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
