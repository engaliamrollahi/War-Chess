package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.chess.TacticalTrainingCatalog
import com.example.ui.theme.ChessGreen
import com.example.ui.theme.RoyalGold
import com.example.ui.viewmodel.WarChessViewModel

@Composable
fun AboutScreen(
    viewModel: WarChessViewModel? = null,
    onNavigateToGuide: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val localStats = viewModel?.localStats?.collectAsStateWithLifecycle()?.value
    val awards = localStats?.let { TacticalTrainingCatalog.evaluateAwards(it) }.orEmpty()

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
            // Chess.com-style Account / Brand Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, ChessGreen.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = ChessGreen,
                            modifier = Modifier.size(30.dp)
                        )
                        Column {
                            Text(
                                text = "شطرنج جنگی (War Chess)",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "نسخه ${BuildConfig.VERSION_NAME} (کد ساخت ${BuildConfig.VERSION_CODE})",
                                style = MaterialTheme.typography.labelLarge,
                                color = RoyalGold
                            )
                        }
                    }

                    Text(
                        text = "نسخه بازطراحی‌شده با الهام از طراحی چرمی و تاکتیکی، شامل ساعت شطرنج، معماها، تمرین بینش صفحه، زمین بازی دوگانه 3D/2D و کاراکترهای مسلح به سلاح‌های مدرن.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            // Quick Menu Rows (mirroring Chess.com "More" / "Account" menu)
            if (viewModel != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        MoreMenuRow(
                            icon = Icons.Filled.MenuBook,
                            tint = ChessGreen,
                            title = "معماها، تمرین‌ها و راهنمای یگان‌ها",
                            subtitle = "حل معما، آخر بازی، بینش صفحه و معرفی تسلیحات",
                            onClick = onNavigateToGuide
                        )
                        MoreMenuRow(
                            icon = Icons.Filled.Palette,
                            tint = RoyalGold,
                            title = "شخصی‌سازی ارتش، رنگ‌ها، زمینه و تم",
                            subtitle = "تنظیم مهره‌های پیاده/زرهی/هوایی/دریایی، رنگ دو طرف و اقلیم نبرد",
                            onClick = onNavigateToSettings
                        )
                        MoreMenuRow(
                            icon = Icons.Filled.Settings,
                            tint = MaterialTheme.colorScheme.tertiary,
                            title = "آپدیت کم‌حجم و همگام‌سازی اختیاری گوگل",
                            subtitle = "بررسی به‌روزرسانی گوگل پلی و اتصال اختیاری Firestore",
                            onClick = onNavigateToSettings
                        )
                    }
                }
            }

            // Dynamic Awards Section (Chess.com "Awards")
            if (awards.isNotEmpty()) {
                Text(
                    text = "نشان‌ها و دستاوردها (Awards)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        awards.forEach { award ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.EmojiEvents,
                                    contentDescription = null,
                                    tint = if (award.unlocked) RoyalGold else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                    modifier = Modifier.size(26.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = award.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (award.unlocked) RoyalGold else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = award.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = if (award.unlocked) "کسب‌شده" else "قفل",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (award.unlocked) ChessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            AboutSpecCard(
                icon = Icons.Filled.ViewInAr,
                title = "ارتش‌های متنوع، زمینه‌های ۳D/۲D و قفل محیطی",
                description = "شخصی‌سازی کامل دو طرف سفید و مشکی شامل رنگ تیم، ۵ رده تسلیحاتی (پیاده، زرهی، هلیکوپتر، هواپیما، کشتی)، فیلتر بر اساس کشور، جنگ تاریخی با تفکیک کشورها و بازی‌های محبوب، همراه با قفل خودکار دریا و ارتفاع بالا."
            )
            AboutSpecCard(
                icon = Icons.Filled.AutoAwesome,
                title = "هوش مصنوعی جمنای و فایربیس",
                description = "متصل به Firebase AI Logic با مدل Gemini 4 Hydrogen و پشتیبان خودکار Gemini 3.5 Flash Lite همراه با Firebase App Check. همگام‌سازی ابری Firebase Firestore کاملاً اختیاری است."
            )
            AboutSpecCard(
                icon = Icons.Filled.Speed,
                title = "ساعت شطرنج، معماها و آپدیت کم‌حجم گوگل پلی",
                description = "دارای ساعت‌های Rapid / Blitz / Bullet، معماهای تاکتیکی، آخر بازی، بینش صفحه و پشتیبانی از Play In-App Updates برای آپدیت‌های کم‌حجم."
            )
            AboutSpecCard(
                icon = Icons.Filled.CloudQueue,
                title = "تغییرات نسخه ${BuildConfig.VERSION_NAME}",
                description = "• افزودن شخصی‌سازی مستقل برای هر دو طرف سفید (آلفا) و مشکی (امگا) همراه با انتخاب رنگ تیم\n• افزودن ۵ دسته مهره: پیاده، خودرو زرهی، هلیکوپتر، هواپیما و کشتی\n• افزودن ۴ حالت فیلتر بالای دسته‌بندی: پیش‌فرض، کشورها (ایران، روسیه، آمریکا، چین)، جنگ‌ها با تفکیک کشور (WWI، WWII، ایران و عراق) و بازی‌ها (Call of Duty و Battlefield)\n• افزودن زمینه‌های صحرا، جنگل، ساحل و دریا با قفل خودکار دریا برای کشتی و ارتفاع بالا (فراز درختان جنگل) برای یگان‌های پروازی\n• بروزرسانی کامل تب‌های تنظیمات، راهنما و درباره"
            )

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "شناسه بسته: ${BuildConfig.APPLICATION_ID}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun MoreMenuRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(26.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AboutSpecCard(
    icon: ImageVector,
    title: String,
    description: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
