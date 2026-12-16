package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig

@Composable
fun AboutScreen(modifier: Modifier = Modifier) {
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
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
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
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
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
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    Text(
                        text = "یک بازی شطرنج تاکتیکی سه‌بعدی با آدمک‌های مسلح به سلاح‌های مدرن که هم به صورت کاملاً آفلاین و هم با قدرت هوش مصنوعی ابری جمنای قابل بازی است.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            AboutSpecCard(
                icon = Icons.Filled.ViewInAr,
                title = "موتور رندر سه‌بعدی و تسلیحات مدرن",
                description = "صفحه بازی با پرسپکتیو واقعی سه‌بعدی، سایه‌پردازی حجمی، زاویه دوربین قابل تنظیم و جلوه‌های شلیک و موج انفجار برای تمام ۶ نوع مهره مسلح طراحی شده است."
            )
            AboutSpecCard(
                icon = Icons.Filled.AutoAwesome,
                title = "هوش مصنوعی جمنای و فایربیس",
                description = "متصل به Firebase AI Logic با مدل Gemini 4 Hydrogen و پشتیبان خودکار Gemini 3.5 Flash Lite همراه با Firebase App Check. همچنین همگام‌سازی ابری Firebase Firestore به صورت کاملاً اختیاری (بدون ورود اجباری گوگل) در دسترس است."
            )
            AboutSpecCard(
                icon = Icons.Filled.Speed,
                title = "موتور آفلاین و آپدیت کم‌حجم گوگل پلی",
                description = "بسته نصبی با حذف وابستگی‌های اضافی بهینه شده و از Play In-App Updates (آپدیت انعطاف‌پذیر/دلتا گوگل پلی) برای دریافت به‌روزرسانی‌های کم‌حجم پشتیبانی می‌کند."
            )
            AboutSpecCard(
                icon = Icons.Filled.CloudQueue,
                title = "تغییرات نسخه ${BuildConfig.VERSION_NAME}",
                description = "• افزودن موتور کامل شطرنج جنگی با قلعه، آن‌پاسان و ارتقای سلاح\n• پیاده‌سازی آدمک‌های سه‌بعدی مسلح به M4A1، RPG-29، اسنایپر Barrett و پهپاد لیزری\n• اتصال Gemini AI آنلاین + مشاور تاکتیکی فارسی\n• افزودن ورود اختیاری گوگل و ذخیره ابری در Firestore\n• یکپارچه‌سازی ماژول آپدیت کم‌حجم گوگل پلی"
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
private fun AboutSpecCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String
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
                    description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
