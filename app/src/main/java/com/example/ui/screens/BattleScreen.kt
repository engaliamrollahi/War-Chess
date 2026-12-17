package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ai.AdvisorStreamState
import com.example.chess.BoardViewMode
import com.example.chess.ChessMove
import com.example.chess.ChessPiece
import com.example.chess.DomainLockState
import com.example.chess.GameMode
import com.example.chess.GameOutcome
import com.example.chess.MilitaryArsenalCatalog
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.TimeControlMode
import com.example.ui.board.WarChessBoard2D
import com.example.ui.board.WarChessBoard3D
import com.example.ui.board.unitCategoryDrawableRes
import com.example.ui.theme.ChessGreen
import com.example.ui.theme.OmegaCrimson
import com.example.ui.viewmodel.WarChessViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BattleScreen(
    viewModel: WarChessViewModel,
    modifier: Modifier = Modifier
) {
    val boardState by viewModel.boardState.collectAsStateWithLifecycle()
    val gameMode by viewModel.gameMode.collectAsStateWithLifecycle()
    val activeTimeControl by viewModel.activeTimeControl.collectAsStateWithLifecycle()
    val alphaClock by viewModel.alphaClockSeconds.collectAsStateWithLifecycle()
    val omegaClock by viewModel.omegaClockSeconds.collectAsStateWithLifecycle()
    val timeoutBanner by viewModel.timeoutBanner.collectAsStateWithLifecycle()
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
    val resolvedEnvironment by viewModel.resolvedEnvironment.collectAsStateWithLifecycle()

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
    val viewMode = localStats.boardViewMode
    val alphaLoadout = localStats.alphaLoadout
    val omegaLoadout = localStats.omegaLoadout
    val alphaColor = alphaLoadout.colorPreset.primaryColor()
    val omegaColor = omegaLoadout.colorPreset.primaryColor()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Top bar: Mode selector chips + Instant 2D / 3D board toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(GameMode.entries) { mode ->
                        val selected = gameMode == mode
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.selectMode(mode) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("mode_chip_${mode.name.lowercase()}"),
                            label = {
                                Text(
                                    text = mode.persianLabel,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }

                val is3D = viewMode == BoardViewMode.VIEW_3D
                FilterChip(
                    selected = true,
                    onClick = {
                        viewModel.setBoardViewMode(
                            if (is3D) BoardViewMode.VIEW_2D else BoardViewMode.VIEW_3D
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("toggle_board_2d_3d"),
                    leadingIcon = {
                        Icon(
                            imageVector = if (is3D) Icons.Filled.ViewInAr else Icons.Filled.GridOn,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    label = {
                        Text(
                            text = if (is3D) {
                                stringResource(R.string.view_mode_3d)
                            } else {
                                stringResource(R.string.view_mode_2d)
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.24f),
                        selectedLabelColor = MaterialTheme.colorScheme.secondary,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.secondary
                    )
                )
            }

            // Chess.com-style Opponent Commander Bar + Live Chess Clocks
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val omegaKingCategory = omegaLoadout.effectiveCategoryFor(
                            PieceType.KING,
                            MilitaryArsenalCatalog.allUnits
                        )
                        Surface(
                            color = omegaColor.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.5.dp,
                                if (boardState.turn == PieceColor.OMEGA) omegaColor else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Image(
                                painter = painterResource(
                                    id = unitCategoryDrawableRes(
                                        omegaKingCategory,
                                        ChessPiece(PieceType.KING, PieceColor.OMEGA),
                                        is3d = false
                                    )
                                ),
                                contentDescription = "فرمانده امگا",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(3.dp)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val turnColor = if (boardState.turn == PieceColor.ALPHA) {
                                    alphaColor
                                } else {
                                    omegaColor
                                }
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(turnColor, CircleShape)
                                )
                                Text(
                                    text = when {
                                        boardState.outcome != GameOutcome.ONGOING -> outcomeHeadline(boardState.outcome)
                                        boardState.turn == PieceColor.ALPHA -> "نوبت آلفا (شما)"
                                        gameMode == GameMode.GEMINI_AI -> "نوبت فرمانده جمنای"
                                        gameMode == GameMode.OFFLINE_AI -> "نوبت هوش مصنوعی"
                                        else -> "نوبت بازیکن ۲ (امگا)"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "• حرکت ${boardState.fullMoveNumber}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Surface(
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                            ) {
                                val selectedUnitSpec = selectedPiece?.let { piece ->
                                    val loadout = if (piece.color == PieceColor.ALPHA) alphaLoadout else omegaLoadout
                                    loadout.unitSpecFor(piece.type, MilitaryArsenalCatalog.allUnits)
                                }
                                val envTag = when (resolvedEnvironment.domainLock) {
                                    DomainLockState.SEA_LOCKED -> "نبرد دریایی (${resolvedEnvironment.environment.persianLabel})"
                                    DomainLockState.HIGH_ALTITUDE_AIR -> "نبرد هوایی • فراز ${resolvedEnvironment.environment.persianLabel}"
                                    DomainLockState.GROUND -> "میدان ${resolvedEnvironment.environment.persianLabel}"
                                }
                                val dialogueText = when {
                                    !timeoutBanner.isNullOrBlank() -> timeoutBanner.orEmpty()
                                    !aiStatusBanner.isNullOrBlank() -> aiStatusBanner.orEmpty()
                                    selectedPiece != null -> {
                                        val unitName = selectedUnitSpec?.name ?: selectedPiece.type.weaponName
                                        "${selectedPiece.type.persianName}: $unitName"
                                    }
                                    boardState.isInCheck && boardState.outcome == GameOutcome.ONGOING -> "کیش! فرمانده کل زیر آتش مستقیم است!"
                                    aiThinking -> "در حال محاسبه خطوط آتش و شلیک..."
                                    boardState.turn == PieceColor.ALPHA -> "$envTag — یگان خود را برای حرکت انتخاب کنید."
                                    else -> "$envTag — آرایش دفاعی آماده است..."
                                }
                                Text(
                                    text = dialogueText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (!aiStatusBanner.isNullOrBlank()) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        // Compact Clock Badge (cycles Rapid -> Blitz -> Bullet -> No Limit on tap, or shows live time)
                        Surface(
                            color = if (activeTimeControl != TimeControlMode.NO_LIMIT) {
                                MaterialTheme.colorScheme.surface
                            } else {
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                1.dp,
                                if (activeTimeControl != TimeControlMode.NO_LIMIT) ChessGreen else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable {
                                    val all = TimeControlMode.entries
                                    val next = all[(all.indexOf(activeTimeControl) + 1) % all.size]
                                    viewModel.setTimeControl(next)
                                }
                                .testTag("cycle_time_control_btn")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                if (activeTimeControl == TimeControlMode.NO_LIMIT) {
                                    Icon(
                                        Icons.Filled.Timer,
                                        contentDescription = "تغییر ساعت بازی",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "بدون زمان",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    Text(
                                        text = "شما: ${formatClock(alphaClock)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (boardState.turn == PieceColor.ALPHA) ChessGreen else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "حریف: ${formatClock(omegaClock)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (boardState.turn == PieceColor.OMEGA) OmegaCrimson else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        if (boardState.isInCheck && boardState.outcome == GameOutcome.ONGOING) {
                            Surface(
                                color = OmegaCrimson.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, OmegaCrimson)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Warning,
                                        contentDescription = "وضعیت کیش",
                                        tint = OmegaCrimson,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "کیش!",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = OmegaCrimson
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
                            .padding(horizontal = 12.dp, vertical = 6.dp),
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
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("retry_gemini_button")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("تلاش مجدد")
                        }
                    }
                }
            }
        }

        // Arena Container: Switchable 3D Canyon Battlefield OR 2D Tactical Chessboard
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .padding(vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            if (viewMode == BoardViewMode.VIEW_3D) {
                Card(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(18.dp),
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
                        boardTheme = localStats.boardTheme,
                        alphaLoadout = alphaLoadout,
                        omegaLoadout = omegaLoadout,
                        resolvedEnvironment = resolvedEnvironment,
                        modifier = Modifier.testTag("warchess_board_3d")
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.78f))
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    WarChessBoard2D(
                        boardState = boardState,
                        selectedSquare = selectedSquare,
                        legalMoves = legalMoves,
                        lastMove = lastMove,
                        combatEffect = combatEffect,
                        combatVfxEnabled = localStats.combatVfxEnabled,
                        flipped = flipped,
                        contentDescriptionText = stringResource(R.string.cd_board_2d),
                        onSquareTapped = { sq -> viewModel.onSquareTapped(sq) },
                        boardTheme = localStats.boardTheme,
                        alphaLoadout = alphaLoadout,
                        omegaLoadout = omegaLoadout,
                        resolvedEnvironment = resolvedEnvironment,
                        modifier = Modifier
                            .aspectRatio(1f)
                            .testTag("warchess_board_2d")
                    )
                }
            }
        }

        // Captured units & Action controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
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
                        .heightIn(min = 48.dp)
                        .testTag("gemini_advisor_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChessGreen,
                        contentColor = Color.White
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
                        .heightIn(min = 48.dp)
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
                                .heightIn(min = 48.dp)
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
                        ChessGreen
                    } else {
                        MaterialTheme.colorScheme.secondary
                    }
                )
            },
            title = { Text(outcomeHeadline(boardState.outcome)) },
            text = {
                Text(
                    buildString {
                        if (!timeoutBanner.isNullOrBlank()) {
                            append(timeoutBanner)
                            append(" ")
                        }
                        append("نبرد در ${boardState.moveHistory.size} حرکت به پایان رسید. آمار شما ذخیره شد.")
                    },
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.startNewGame() },
                    colors = ButtonDefaults.buttonColors(containerColor = ChessGreen, contentColor = Color.White),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("play_again_button")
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
                                Button(
                                    onClick = { viewModel.requestGeminiAdvice() },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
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

private fun formatClock(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return "%02d:%02d".format(mins, secs)
}

private fun outcomeHeadline(outcome: GameOutcome): String = when (outcome) {
    GameOutcome.ONGOING -> "نبرد در جریان"
    GameOutcome.ALPHA_WIN -> "پیروزی نیروهای آلفا!"
    GameOutcome.OMEGA_WIN -> "پیروزی لژیون امگا!"
    GameOutcome.DRAW_STALEMATE -> "تساوی (پات)"
    GameOutcome.DRAW_INSUFFICIENT -> "تساوی (نیروی ناکافی)"
    GameOutcome.DRAW_FIFTY_MOVE -> "تساوی (قانون ۵۰ حرکت)"
}
