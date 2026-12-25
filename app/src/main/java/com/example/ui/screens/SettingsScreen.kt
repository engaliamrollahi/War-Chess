package com.example.ui.screens

import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.chess.AiDifficulty
import com.example.chess.BoardTheme
import com.example.chess.BoardViewMode
import com.example.chess.DomainLockState
import com.example.chess.TimeControlMode
import com.example.data.PlayUpdateUiState
import com.example.ui.theme.AlphaCyan
import com.example.ui.theme.ChessGreen
import com.example.ui.theme.RoyalGold
import com.example.ui.viewmodel.CloudMatchesUiState
import com.example.ui.viewmodel.WarChessViewModel
import kotlin.math.roundToInt

enum class SettingsSection(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val testTag: String
) {
    OVERVIEW(
        title = "همه تنظیمات",
        subtitle = "دسترسی مرتب به هر بخش تنظیمات",
        icon = Icons.Filled.Tune,
        testTag = "settings_overview"
    ),
    ARMY(
        title = "شخصی‌سازی ارتش و رنگ‌ها",
        subtitle = "رنگ دو طرف، ۵ دسته مهره و فیلتر کشور/جنگ/بازی",
        icon = Icons.Filled.MilitaryTech,
        testTag = "settings_section_army"
    ),
    ENVIRONMENT(
        title = "زمینه نبرد و اقلیم",
        subtitle = "صحرا، جنگل، ساحل، دریا و قفل هوشمند ارتفاع",
        icon = Icons.Filled.Landscape,
        testTag = "settings_section_environment"
    ),
    DISPLAY(
        title = "ظاهر صفحه و جلوه‌ها",
        subtitle = "تم تخته، نمای ۳D/۲D، دوربین، لیزر و لرزش",
        icon = Icons.Filled.Palette,
        testTag = "settings_section_display"
    ),
    GAMEPLAY(
        title = "ساعت بازی و هوش مصنوعی",
        subtitle = "ساعت پیش‌فرض، سختی آفلاین و جمنای، چرخش دونفره",
        icon = Icons.Filled.Timer,
        testTag = "settings_section_gameplay"
    ),
    UPDATES_CLOUD(
        title = "آپدیت و فضای ابری",
        subtitle = "به‌روزرسانی کم‌حجم گوگل پلی و اتصال اختیاری گوگل",
        icon = Icons.Filled.SystemUpdate,
        testTag = "settings_section_updates"
    )
}

@Composable
fun SettingsScreen(
    viewModel: WarChessViewModel,
    playUpdateLauncher: ActivityResultLauncher<IntentSenderRequest>,
    activeSection: SettingsSection,
    onSelectSection: (SettingsSection) -> Unit,
    modifier: Modifier = Modifier
) {
    val localStats by viewModel.localStats.collectAsStateWithLifecycle()
    val resolvedEnvironment by viewModel.resolvedEnvironment.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val cloudProfile by viewModel.cloudProfile.collectAsStateWithLifecycle()
    val cloudMatchesState by viewModel.cloudMatchesState.collectAsStateWithLifecycle()
    val cloudSyncStatus by viewModel.cloudSyncStatus.collectAsStateWithLifecycle()
    val playUpdateState by viewModel.playUpdateState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (activeSection) {
                SettingsSection.OVERVIEW -> {
                    val envSummary = when (resolvedEnvironment.domainLock) {
                        DomainLockState.SEA_LOCKED -> "قفل دریا (${resolvedEnvironment.environment.persianLabel})"
                        DomainLockState.HIGH_ALTITUDE_AIR -> "ارتفاع بالا • فراز ${resolvedEnvironment.environment.persianLabel}"
                        DomainLockState.GROUND -> resolvedEnvironment.environment.persianLabel
                    }

                    Text(
                        text = "مدیریت بخش‌های تنظیمات (نسخه 1.6.0)",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "هر قابلیت در بخش تنظیمات اختصاصی خودش قرار دارد و تمام تغییرات به‌صورت خودکار ذخیره می‌شوند:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            SettingsHubRow(
                                section = SettingsSection.ARMY,
                                iconTint = AlphaCyan,
                                badge = "${localStats.alphaLoadout.colorPreset.persianLabel} / ${localStats.omegaLoadout.colorPreset.persianLabel}",
                                onClick = { onSelectSection(SettingsSection.ARMY) }
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                            SettingsHubRow(
                                section = SettingsSection.ENVIRONMENT,
                                iconTint = ChessGreen,
                                badge = envSummary,
                                onClick = { onSelectSection(SettingsSection.ENVIRONMENT) }
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                            SettingsHubRow(
                                section = SettingsSection.DISPLAY,
                                iconTint = RoyalGold,
                                badge = "${localStats.boardTheme.persianLabel} • ${if (localStats.boardViewMode == BoardViewMode.VIEW_3D) "۳D" else "۲D"}",
                                onClick = { onSelectSection(SettingsSection.DISPLAY) }
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                            SettingsHubRow(
                                section = SettingsSection.GAMEPLAY,
                                iconTint = ChessGreen,
                                badge = "${localStats.timeControl.englishBadge} • ${localStats.difficulty.persianLabel}",
                                onClick = { onSelectSection(SettingsSection.GAMEPLAY) }
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                            SettingsHubRow(
                                section = SettingsSection.UPDATES_CLOUD,
                                iconTint = if (currentUser != null) ChessGreen else MaterialTheme.colorScheme.secondary,
                                badge = if (currentUser != null) "متصل" else "آفلاین",
                                onClick = { onSelectSection(SettingsSection.UPDATES_CLOUD) }
                            )
                        }
                    }
                }

                SettingsSection.ARMY -> {
                    ArmyCustomizationSection(
                        viewModel = viewModel,
                        alphaLoadout = localStats.alphaLoadout,
                        omegaLoadout = localStats.omegaLoadout,
                        preferredEnvironment = localStats.battleEnvironment,
                        resolvedEnvironment = resolvedEnvironment,
                        showEnvironment = false,
                        showArmy = true
                    )
                }

                SettingsSection.ENVIRONMENT -> {
                    ArmyCustomizationSection(
                        viewModel = viewModel,
                        alphaLoadout = localStats.alphaLoadout,
                        omegaLoadout = localStats.omegaLoadout,
                        preferredEnvironment = localStats.battleEnvironment,
                        resolvedEnvironment = resolvedEnvironment,
                        showEnvironment = true,
                        showArmy = false
                    )
                }

                SettingsSection.DISPLAY -> {
                    // Board Theme Selector
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(
                                    "تم رنگی صفحه بازی (Board Theme)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                BoardTheme.entries.forEach { theme ->
                                    val selected = localStats.boardTheme == theme
                                    Surface(
                                        color = if (selected) {
                                            ChessGreen.copy(alpha = 0.2f)
                                        } else {
                                            MaterialTheme.colorScheme.surface
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) ChessGreen else MaterialTheme.colorScheme.outline
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 76.dp)
                                            .clickable { viewModel.setBoardTheme(theme) }
                                            .testTag("theme_${theme.name.lowercase()}")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .border(1.dp, Color(theme.borderHex), RoundedCornerShape(6.dp))
                                            ) {
                                                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                                    Box(Modifier.weight(1f).fillMaxSize().background(Color(theme.lightTileHex)))
                                                    Box(Modifier.weight(1f).fillMaxSize().background(Color(theme.darkTileHex)))
                                                }
                                                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                                    Box(Modifier.weight(1f).fillMaxSize().background(Color(theme.darkTileHex)))
                                                    Box(Modifier.weight(1f).fillMaxSize().background(Color(theme.lightTileHex)))
                                                }
                                            }
                                            Text(
                                                text = theme.persianLabel,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3D/2D View, Camera Tilt & VFX
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("نمای زمین بازی (قابل تغییر در حین نبرد):", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = localStats.boardViewMode == BoardViewMode.VIEW_3D,
                                    onClick = { viewModel.setBoardViewMode(BoardViewMode.VIEW_3D) },
                                    leadingIcon = { Icon(Icons.Filled.ViewInAr, contentDescription = null) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("setting_view_3d"),
                                    label = { Text("میدان سه‌بعدی (3D)", maxLines = 1) }
                                )
                                FilterChip(
                                    selected = localStats.boardViewMode == BoardViewMode.VIEW_2D,
                                    onClick = { viewModel.setBoardViewMode(BoardViewMode.VIEW_2D) },
                                    leadingIcon = { Icon(Icons.Filled.GridOn, contentDescription = null) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("setting_view_2d"),
                                    label = { Text("صفحه دوبعدی (2D)", maxLines = 1) }
                                )
                            }

                            Text(
                                text = if (localStats.boardViewMode == BoardViewMode.VIEW_3D) {
                                    "زاویه دوربین سه‌بعدی: ${localStats.cameraTiltDegrees.roundToInt()}°"
                                } else {
                                    "زاویه دوربین سه‌بعدی: ${localStats.cameraTiltDegrees.roundToInt()}° (فعال در نمای ۳D)"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (localStats.boardViewMode == BoardViewMode.VIEW_3D) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            Slider(
                                value = localStats.cameraTiltDegrees.coerceIn(22f, 56f),
                                onValueChange = { viewModel.setCameraTilt(it) },
                                valueRange = 22f..56f,
                                enabled = localStats.boardViewMode == BoardViewMode.VIEW_3D,
                                modifier = Modifier.testTag("camera_tilt_slider")
                            )

                            SettingToggleRow(
                                title = "جلوه‌های شلیک و انفجار",
                                subtitle = "نمایش رد لیزر، نور دهانه سلاح و موج انفجار هنگام حمله",
                                checked = localStats.combatVfxEnabled,
                                testTag = "toggle_combat_vfx",
                                onCheckedChange = { viewModel.setCombatVfx(it) }
                            )
                            SettingToggleRow(
                                title = "لرزش لمسی در نبرد",
                                subtitle = "بازخورد لرزشی هنگام حرکت و شلیک مهره‌ها",
                                checked = localStats.hapticsEnabled,
                                testTag = "toggle_haptics",
                                onCheckedChange = { viewModel.setHaptics(it) }
                            )
                        }
                    }
                }

                SettingsSection.GAMEPLAY -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.Timer, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                                Text("ساعت شطرنج پیش‌فرض:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                TimeControlMode.entries.forEach { tc ->
                                    FilterChip(
                                        selected = localStats.timeControl == tc,
                                        onClick = { viewModel.setTimeControl(tc) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("setting_tc_${tc.name.lowercase()}"),
                                        label = { Text(tc.englishBadge, maxLines = 1) }
                                    )
                                }
                            }

                            Text("درجه سختی هوش مصنوعی (آفلاین و جمنای):", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AiDifficulty.entries.forEach { diff ->
                                    FilterChip(
                                        selected = localStats.difficulty == diff,
                                        onClick = { viewModel.selectDifficulty(diff) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("diff_${diff.name.lowercase()}"),
                                        label = { Text(diff.persianLabel, maxLines = 1) }
                                    )
                                }
                            }

                            SettingToggleRow(
                                title = "چرخش خودکار صفحه در حالت دونفره",
                                subtitle = "تغییر خودکار زاویه دید پس از هر نوبت",
                                checked = localStats.autoFlipInPvp,
                                testTag = "toggle_auto_flip",
                                onCheckedChange = { viewModel.setAutoFlipPvp(it) }
                            )
                        }
                    }
                }

                SettingsSection.UPDATES_CLOUD -> {
                    // Lightweight Google Play Update Card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.SystemUpdate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(
                                    "آپدیت کم‌حجم گوگل پلی (In-App Update)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                "پشتیبانی از به‌روزرسانی تفاضلی (دلتا) در پس‌زمینه از طریق Google Play Core برای مصرف حداقل اینترنت.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            when (val upd = playUpdateState) {
                                PlayUpdateUiState.Idle -> Unit
                                PlayUpdateUiState.Checking -> {
                                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                                    Text("در حال بررسی نسخه جدید در گوگل پلی...", style = MaterialTheme.typography.bodyMedium)
                                }
                                PlayUpdateUiState.UpToDate -> {
                                    Text(
                                        "شما از آخرین نسخه شطرنج جنگی استفاده می‌کنید.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                is PlayUpdateUiState.UpdateAvailable -> {
                                    Text(
                                        "نسخه جدید (Build ${upd.availableVersionCode}) با حجم بهینه آماده دریافت است.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Button(
                                        onClick = { viewModel.launchPlayUpdate(upd.info, playUpdateLauncher) },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("start_play_update_button")
                                    ) {
                                        Text("شروع دانلود کم‌حجم")
                                    }
                                }
                                is PlayUpdateUiState.Downloading -> {
                                    LinearProgressIndicator(
                                        progress = { upd.progressPercent / 100f },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Text("در حال دریافت آپدیت: ${upd.progressPercent}%", style = MaterialTheme.typography.bodyMedium)
                                }
                                PlayUpdateUiState.ReadyToInstall -> {
                                    Button(
                                        onClick = { viewModel.completePlayUpdate() },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("complete_play_update_button")
                                    ) {
                                        Text(stringResource(R.string.action_install_play_update))
                                    }
                                }
                                is PlayUpdateUiState.Unavailable -> {
                                    Text(
                                        upd.reason,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = { viewModel.checkPlayUpdates() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("check_play_update_button")
                            ) {
                                Text(stringResource(R.string.action_check_play_update))
                            }
                        }
                    }

                    // Optional Google Sign-In & Firebase Firestore Cloud Sync
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (currentUser != null) Icons.Filled.CloudSync else Icons.Filled.CloudOff,
                                    contentDescription = null,
                                    tint = if (currentUser != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    "ذخیره‌سازی ابری فایربیس (کاملاً اختیاری)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Text(
                                "بازی آفلاین و هوش مصنوعی جمنای بدون ورود به حساب کار می‌کنند. در صورت تمایل می‌توانید آمار و امتیاز رده‌های خود را در Firestore ذخیره کنید:",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("برد: ${localStats.wins}", style = MaterialTheme.typography.labelLarge, color = ChessGreen)
                                    Text("باخت: ${localStats.losses}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
                                    Text("تساوی: ${localStats.draws}", style = MaterialTheme.typography.labelLarge)
                                    Text("امتیاز: ${localStats.rating}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                                }
                            }

                            if (currentUser == null) {
                                Button(
                                    onClick = { viewModel.signInWithGoogleOptional(context) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("optional_google_signin_button")
                                ) {
                                    Text(stringResource(R.string.action_sign_in_google))
                                }
                            } else {
                                Text(
                                    text = "متصل به عنوان: ${cloudProfile?.commanderName ?: currentUser?.displayName ?: "فرمانده آلفا"}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { viewModel.syncNowManually() },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("sync_cloud_now_button")
                                    ) {
                                        Text("همگام‌سازی")
                                    }
                                    OutlinedButton(
                                        onClick = { viewModel.signOutCloud(context) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("cloud_signout_button")
                                    ) {
                                        Text(stringResource(R.string.action_sign_out))
                                    }
                                }

                                when (val matchesState = cloudMatchesState) {
                                    CloudMatchesUiState.SignedOut -> Unit
                                    CloudMatchesUiState.Loading -> {
                                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                                    }
                                    is CloudMatchesUiState.Error -> {
                                        Text(
                                            text = matchesState.message,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                    is CloudMatchesUiState.Success -> {
                                        if (matchesState.matches.isNotEmpty()) {
                                            Text(
                                                "آخرین نبردهای ذخیره‌شده در ابر:",
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                            matchesState.matches.take(3).forEach { rec ->
                                                Text(
                                                    "• ${rec.mode} | ${rec.outcome} | ${rec.moveCount} حرکت",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (!cloudSyncStatus.isNullOrBlank()) {
                                Text(
                                    text = cloudSyncStatus.orEmpty(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SettingsHubRow(
    section: SettingsSection,
    iconTint: Color,
    badge: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 66.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag(section.testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(iconTint.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = section.icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(section.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(
                section.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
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
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
