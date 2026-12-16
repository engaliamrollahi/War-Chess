package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.ui.board.Unit3DPreviewCanvas

@Composable
fun GuideScreen(modifier: Modifier = Modifier) {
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_warchess_hero),
                    contentDescription = stringResource(R.string.cd_hero_banner),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    color = MaterialTheme.colorScheme.background.copy(alpha = 0.72f),
                    modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "دفترچه تاکتیکی شطرنج جنگی",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "آشنایی با آدمک‌های سه‌بعدی، سلاح‌های مدرن و هوش مصنوعی دوگانه",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            Text(
                text = "یگان‌های رزمی سه‌بعدی و تسلیحات مدرن",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            PieceType.entries.forEachIndexed { index, unit ->
                val factionColor = if (index % 2 == 0) PieceColor.ALPHA else PieceColor.OMEGA
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.background,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.size(84.dp)
                        ) {
                            Unit3DPreviewCanvas(
                                pieceType = unit,
                                color = factionColor,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${unit.persianName} • ${unit.unitTitle}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (factionColor == PieceColor.ALPHA) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.secondary
                                }
                            )
                            Text(
                                text = "سلاح: ${unit.weaponName}",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = unit.weaponSummary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Text(
                text = "حالت‌های نبرد و قوانین ویژه",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            GuideRuleCard(
                icon = Icons.Filled.GpsFixed,
                title = "هوش مصنوعی آفلاین (بدون اینترنت)",
                body = "موتور جستجوی Alpha-Beta با جدول ارزش مکانی در سه سطح سرباز صفر، افسر تاکتیکی و ژنرال، بدون نیاز به اینترنت و در لحظه حرکت بعدی را محاسبه می‌کند."
            )
            GuideRuleCard(
                icon = Icons.Filled.AutoAwesome,
                title = "هوش مصنوعی آنلاین جمنای (Gemini AI)",
                body = "حالت «جمنای آنلاین» از مدل Gemini 4 Hydrogen (با پشتیبان Gemini 3.5 Flash Lite) از طریق Firebase AI Logic استفاده می‌کند و علاوه بر بازی، گزارش تاکتیکی فارسی و «مشاور زنده جمنای» ارائه می‌دهد."
            )
            GuideRuleCard(
                icon = Icons.Filled.Security,
                title = "قلعه، آن‌پاسان و ارتقای سلاح",
                body = "تمام قوانین رسمی شطرنج از جمله قلعه کوچک و بزرگ، گرفتن در عبور (آن‌پاسان) و ارتقای سرباز خط مقدم به سلاح‌های سنگین‌تر پشتیبانی می‌شوند."
            )
            GuideRuleCard(
                icon = Icons.Filled.CloudDone,
                title = "بازی آزاد بدون ورود اجباری گوگل",
                body = "برای بازی آفلاین و حتی بازی با هوش مصنوعی جمنای نیازی به لاگین نیست. ورود اختیاری گوگل در تب تنظیمات فقط برای ذخیره ابری آمار و تاریخچه نبردها در Firebase Firestore است."
            )

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun GuideRuleCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                    body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
