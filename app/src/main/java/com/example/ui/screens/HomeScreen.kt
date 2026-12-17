package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.example.R
import com.example.chess.ChessPiece
import com.example.chess.GameMode
import com.example.chess.PieceColor
import com.example.chess.PieceType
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
    onNavigateToPuzzles: () -> Unit,
    onNavigateToEndgames: () -> Unit,
    modifier: Modifier = Modifier
) {
    val localStats by viewModel.localStats.collectAsStateWithLifecycle()
    val cloudMatchesState by viewModel.cloudMatchesState.collectAsStateWithLifecycle()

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
            // 1. Featured Tactical Puzzles & Daily Drill Banner (Chess.com Home style)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1.75f)
                        .clickable { onNavigateToPuzzles() }
                        .testTag("home_puzzle_hero"),
                    shape = RoundedCornerShape(18.dp),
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
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Extension,
                                        contentDescription = null,
                                        tint = RoyalGold,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        text = "معماهای جنگی",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Image(
                                    painter = painterResource(
                                        id = piece2dDrawableRes(ChessPiece(PieceType.KNIGHT, PieceColor.ALPHA))
                                    ),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(38.dp)
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${localStats.puzzleRating}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Icon(
                                    imageVector = Icons.Filled.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = ChessGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "${localStats.puzzleStreak} برد پیاپی",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFFDDF3C3)
                                )
                            }

                            LinearProgressIndicator(
                                progress = { ((localStats.puzzlesSolved % 5) / 5f).coerceAtLeast(0.18f) },
                                color = ChessGreen,
                                trackColor = Color(0xFF17290F),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )

                            Button(
                                onClick = onNavigateToPuzzles,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ChessGreen,
                                    contentColor = Color(0xFF0E1B05)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("home_solve_puzzles_btn")
                            ) {
                                Text(
                                    text = "حل معما!",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Side Quick Endgame Card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToEndgames() }
                        .testTag("home_endgame_card"),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            painter = painterResource(
                                id = piece2dDrawableRes(ChessPiece(PieceType.QUEEN, PieceColor.ALPHA))
                            ),
                            contentDescription = "تمرین آخر بازی",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(52.dp)
                        )
                        Text(
                            text = "آخر بازی",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = "حل‌شده: ${localStats.puzzlesSolved}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "شروع تمرین",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 2. Ratings Strip (Rapid, Blitz, Bullet, Overall)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "رتبه‌بندی و ساعت نبرد",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "انتخاب و شروع",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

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

            // 3. Battle Opponents / Modes Row (like Friends/Challenge cards)
            Text(
                text = "حالت‌های نبرد",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HomeModeActionTile(
                    title = "هوش مصنوعی",
                    subtitle = "کاملاً آفلاین",
                    icon = Icons.Filled.SmartToy,
                    tint = ChessGreen,
                    modifier = Modifier.weight(1f),
                    testTag = "home_mode_offline",
                    onClick = {
                        viewModel.selectMode(GameMode.OFFLINE_AI)
                        onNavigateToBattle()
                    }
                )
                HomeModeActionTile(
                    title = "جمنای آنلاین",
                    subtitle = "تحلیل + حریف",
                    icon = Icons.Filled.AutoAwesome,
                    tint = AlphaCyan,
                    modifier = Modifier.weight(1f),
                    testTag = "home_mode_gemini",
                    onClick = {
                        viewModel.selectMode(GameMode.GEMINI_AI)
                        onNavigateToBattle()
                    }
                )
                HomeModeActionTile(
                    title = "دونفره",
                    subtitle = "روی یک گوشی",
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

            // 4. Game History & Commander Record
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "تاریخچه و آمار نبردها",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${localStats.wins + localStats.losses + localStats.draws} بازی",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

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
                        StatBadge("رکورد بینش", localStats.visionBestScore.toString(), RoyalGold)
                    }

                    val recentCloud = (cloudMatchesState as? CloudMatchesUiState.Success)?.matches.orEmpty()
                    if (recentCloud.isNotEmpty()) {
                        Spacer(Modifier.height(2.dp))
                        recentCloud.take(3).forEach { rec ->
                            Text(
                                text = "• ${rec.mode} — ${rec.outcome} (${rec.moveCount} حرکت)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Text(
                            text = "نبردهای آفلاین، معماها و ساعت بازی بلافاصله ذخیره می‌شوند. ورود به حساب گوگل کاملاً اختیاری است.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
        }

        // 5. Giant Signature Green "شروع نبرد (Play)" Button anchored at bottom of Home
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
            .width(116.dp)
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
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(30.dp)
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
private fun HomeModeActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = tint,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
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
