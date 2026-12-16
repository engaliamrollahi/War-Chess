package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ai.AdvisorStreamState
import com.example.chess.ChessMove
import com.example.chess.GameMode
import com.example.chess.GameOutcome
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.ui.board.WarChessBoard3D
import com.example.ui.viewmodel.WarChessViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BattleScreen(
    viewModel: WarChessViewModel,
    modifier: Modifier = Modifier
) {
    val boardState by viewModel.boardState.collectAsStateWithLifecycle()
    val gameMode by viewModel.gameMode.collectAsStateWithLifecycle()
    val selectedSquare by viewModel.selectedSquare.collectAsStateWithLifecycle()
    val legalMoves by viewModel.legalMovesForSelected.collectAsStateWithLifecycle()
    val promotionChoices by viewModel.pendingPromotionChoices.collectAsStateWithLifecycle()
    val flipped by viewModel.boardFlipped.collectAsStateWithLifecycle()
    val aiThinking by viewModel.aiThinking.collectAsStateWithLifecycle()
    val aiStatusBanner by viewModel.aiStatusBanner.collectAsStateWithLifecycle()
    val aiErrorBanner by viewModel.aiErrorBanner.collectAsStateWithLifecycle()
    val combatEffect by viewModel.combatEffect.collectAsStateWithLifecycle()
    val advisorState by viewModel.advisorState.collectAsStateWithLifecycle()
    val localStats by viewModel.localStats.collectAsStateWithLifecycle()

    val haptics = LocalHapticFeedback.current
    var showAdvisorSheet by remember { mutableStateOf(false) }

    LaunchedEffect(combatEffect?.id) {
        val eff = combatEffect
        if (eff != null && localStats.hapticsEnabled) {
            haptics.performHapticFeedback(
                if (eff.isCapture) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
            )
        }
    }

    val lastMove = boardState.moveHistory.lastOrNull()
    val selectedPiece = selectedSquare?.let { boardState.board[it.index] }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Mode selector strip
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                items(GameMode.entries) { mode ->
                    val selected = gameMode == mode
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.selectMode(mode) },
                        modifier = Modifier.testTag("mode_chip_${mode.name.lowercase()}"),
                        label = {
                            Text(
                                text = mode.persianLabel,
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }

            // Tactical Turn & Unit Status HUD
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val turnColor = if (boardState.turn == PieceColor.ALPHA) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .background(turnColor, CircleShape)
                        )
                        Column {
                            Text(
                                text = when {
                                    boardState.outcome != GameOutcome.ONGOING -> outcomeHeadline(boardState.outcome)
                                    boardState.turn == PieceColor.ALPHA -> "نوبت نیروهای آلفا (شما)"
                                    gameMode == GameMode.GEMINI_AI -> "نوبت فرمانده جمنای (امگا)"
                                    gameMode == GameMode.OFFLINE_AI -> "نوبت هوش مصنوعی آفلاین (امگا)"
                                    else -> "نوبت لژیون امگا (بازیکن ۲)"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (selectedPiece != null) {
                                    "${selectedPiece.type.persianName}: ${selectedPiece.type.weaponName}"
                                } else {
                                    "حرکت ${boardState.fullMoveNumber} • سطح: ${localStats.difficulty.persianLabel}"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (boardState.isInCheck && boardState.outcome == GameOutcome.ONGOING) {
                        Surface(
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = "وضعیت کیش",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "کیش!",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
                if (aiThinking) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // AI Status or Error Banner
            AnimatedVisibility(visible = aiStatusBanner != null) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = aiStatusBanner.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            AnimatedVisibility(visible = aiErrorBanner != null) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = aiErrorBanner.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        TextButton(
                            onClick = { viewModel.retryGeminiTurn() },
                            modifier = Modifier.testTag("retry_gemini_button")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("تلاش مجدد")
                        }
                    }
                }
            }
        }

        // 3D Tactical Arena Canvas
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .padding(vertical = 6.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background)
            ) {
                WarChessBoard3D(
                    boardState = boardState,
                    selectedSquare = selectedSquare,
                    legalMoves = legalMoves,
                    lastMove = lastMove,
                    combatEffect = combatEffect,
                    combatVfxEnabled = localStats.combatVfxEnabled,
                    cameraTiltDegrees = localStats.cameraTiltDegrees,
                    flipped = flipped,
                    contentDescriptionText = stringResource(R.string.cd_board_3d),
                    onSquareTapped = { sq -> viewModel.onSquareTapped(sq) },
                    modifier = Modifier.testTag("warchess_board_3d")
                )
            }
        }

        // Captured units & Action controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (boardState.capturedByAlpha.isNotEmpty() || boardState.capturedByOmega.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "غنائم آلفا: ${boardState.capturedByAlpha.joinToString(" ") { it.type.persianName }}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "تلفات: ${boardState.capturedByOmega.joinToString(" ") { it.type.persianName }}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        showAdvisorSheet = true
                        viewModel.requestGeminiAdvice()
                    },
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("gemini_advisor_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_gemini_advisor),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = { viewModel.undoLastTurn() },
                    enabled = !aiThinking && boardState.moveHistory.isNotEmpty(),
                    modifier = Modifier
                        .weight(0.9f)
                        .testTag("undo_move_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("برگشت", maxLines = 1)
                }

                IconButton(
                    onClick = { viewModel.toggleBoardFlip() },
                    modifier = Modifier.testTag("flip_board_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.FlipCameraAndroid,
                        contentDescription = stringResource(R.string.action_flip_board),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(
                    onClick = { viewModel.startNewGame() },
                    modifier = Modifier.testTag("new_game_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Replay,
                        contentDescription = stringResource(R.string.action_new_game),
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }

    // Pawn Promotion Weapon Upgrade Dialog
    if (promotionChoices.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissPromotionDialog() },
            icon = { Icon(Icons.Filled.MilitaryTech, contentDescription = null, tint = MaterialTheme.colorScheme.secondary) },
            title = { Text("ارتقای واحد خط مقدم") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "سرباز پیاده‌نظام به انتهای میدان رسید! سلاح تخصصی جدید را انتخاب کنید:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    promotionChoices.forEach { move: ChessMove ->
                        val promoType = move.promotion ?: PieceType.QUEEN
                        Button(
                            onClick = { viewModel.choosePromotionMove(move) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("promo_${promoType.name.lowercase()}")
                        ) {
                            Text("${promoType.persianName} (${promoType.weaponName})")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.dismissPromotionDialog() }) {
                    Text("بستن")
                }
            }
        )
    }

    // Match Result Dialog
    if (boardState.outcome != GameOutcome.ONGOING) {
        AlertDialog(
            onDismissRequest = {},
            icon = {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = null,
                    tint = if (boardState.outcome == GameOutcome.ALPHA_WIN) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.secondary
                    }
                )
            },
            title = { Text(outcomeHeadline(boardState.outcome)) },
            text = {
                Text(
                    "نبرد در ${boardState.moveHistory.size} حرکت به پایان رسید. آمار شما ذخیره شد.",
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.startNewGame() },
                    modifier = Modifier.testTag("play_again_button")
                ) {
                    Text("شروع نبرد جدید")
                }
            }
        )
    }

    // Gemini Tactical Advisor Bottom Sheet
    if (showAdvisorSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showAdvisorSheet = false
                viewModel.dismissAdvisor()
            },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            "مشاور تاکتیکی جمنای",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    IconButton(
                        onClick = {
                            showAdvisorSheet = false
                            viewModel.dismissAdvisor()
                        }
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "بستن مشاور")
                    }
                }

                when (val state = advisorState) {
                    AdvisorStreamState.Idle, AdvisorStreamState.Loading -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp))
                            Text(
                                "در حال اسکن صفحه و تحلیل تاکتیکی با Gemini...",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                    is AdvisorStreamState.Streaming -> {
                        Text(state.text, style = MaterialTheme.typography.bodyLarge)
                    }
                    is AdvisorStreamState.Success -> {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = state.text,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                    is AdvisorStreamState.Error -> {
                        Surface(
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(state.message, style = MaterialTheme.typography.bodyMedium)
                                Button(onClick = { viewModel.requestGeminiAdvice() }) {
                                    Text("تحلیل مجدد")
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

private fun outcomeHeadline(outcome: GameOutcome): String = when (outcome) {
    GameOutcome.ONGOING -> "نبرد در جریان"
    GameOutcome.ALPHA_WIN -> "پیروزی نیروهای آلفا! (کیش و مات)"
    GameOutcome.OMEGA_WIN -> "پیروزی لژیون امگا! (کیش و مات)"
    GameOutcome.DRAW_STALEMATE -> "تساوی (پات)"
    GameOutcome.DRAW_INSUFFICIENT -> "تساوی (نیروی ناکافی)"
    GameOutcome.DRAW_FIFTY_MOVE -> "تساوی (قانون ۵۰ حرکت)"
}
