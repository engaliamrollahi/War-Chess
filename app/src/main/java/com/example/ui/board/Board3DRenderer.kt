package com.example.ui.board

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.chess.BoardTheme
import com.example.chess.ChessMove
import com.example.chess.ChessPiece
import com.example.chess.CombatEffect
import com.example.chess.GameBoardState
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.ui.theme.AlphaCyan
import com.example.ui.theme.OmegaAmber
import com.example.ui.theme.OmegaCrimson
import com.example.ui.theme.TacticalEmerald
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

fun piece3dDrawableRes(piece: ChessPiece): Int = when (piece.color) {
    PieceColor.ALPHA -> when (piece.type) {
        PieceType.PAWN -> R.drawable.unit_3d_alpha_pawn
        PieceType.ROOK -> R.drawable.unit_3d_alpha_rook
        PieceType.KNIGHT -> R.drawable.unit_3d_alpha_knight
        PieceType.BISHOP -> R.drawable.unit_3d_alpha_bishop
        PieceType.QUEEN -> R.drawable.unit_3d_alpha_queen
        PieceType.KING -> R.drawable.unit_3d_alpha_king
    }
    PieceColor.OMEGA -> when (piece.type) {
        PieceType.PAWN -> R.drawable.unit_3d_omega_pawn
        PieceType.ROOK -> R.drawable.unit_3d_omega_rook
        PieceType.KNIGHT -> R.drawable.unit_3d_omega_knight
        PieceType.BISHOP -> R.drawable.unit_3d_omega_bishop
        PieceType.QUEEN -> R.drawable.unit_3d_omega_queen
        PieceType.KING -> R.drawable.unit_3d_omega_king
    }
}

fun piece2dDrawableRes(piece: ChessPiece): Int = when (piece.color) {
    PieceColor.ALPHA -> when (piece.type) {
        PieceType.PAWN -> R.drawable.unit_2d_alpha_pawn
        PieceType.ROOK -> R.drawable.unit_2d_alpha_rook
        PieceType.KNIGHT -> R.drawable.unit_2d_alpha_knight
        PieceType.BISHOP -> R.drawable.unit_2d_alpha_bishop
        PieceType.QUEEN -> R.drawable.unit_2d_alpha_queen
        PieceType.KING -> R.drawable.unit_2d_alpha_king
    }
    PieceColor.OMEGA -> when (piece.type) {
        PieceType.PAWN -> R.drawable.unit_2d_omega_pawn
        PieceType.ROOK -> R.drawable.unit_2d_omega_rook
        PieceType.KNIGHT -> R.drawable.unit_2d_omega_knight
        PieceType.BISHOP -> R.drawable.unit_2d_omega_bishop
        PieceType.QUEEN -> R.drawable.unit_2d_omega_queen
        PieceType.KING -> R.drawable.unit_2d_omega_king
    }
}

@Composable
private fun remember3dSpriteMap(): Map<Pair<PieceColor, PieceType>, ImageBitmap> {
    val aPawn = ImageBitmap.imageResource(R.drawable.unit_3d_alpha_pawn)
    val aRook = ImageBitmap.imageResource(R.drawable.unit_3d_alpha_rook)
    val aKnight = ImageBitmap.imageResource(R.drawable.unit_3d_alpha_knight)
    val aBishop = ImageBitmap.imageResource(R.drawable.unit_3d_alpha_bishop)
    val aQueen = ImageBitmap.imageResource(R.drawable.unit_3d_alpha_queen)
    val aKing = ImageBitmap.imageResource(R.drawable.unit_3d_alpha_king)
    val oPawn = ImageBitmap.imageResource(R.drawable.unit_3d_omega_pawn)
    val oRook = ImageBitmap.imageResource(R.drawable.unit_3d_omega_rook)
    val oKnight = ImageBitmap.imageResource(R.drawable.unit_3d_omega_knight)
    val oBishop = ImageBitmap.imageResource(R.drawable.unit_3d_omega_bishop)
    val oQueen = ImageBitmap.imageResource(R.drawable.unit_3d_omega_queen)
    val oKing = ImageBitmap.imageResource(R.drawable.unit_3d_omega_king)

    return remember {
        mapOf(
            (PieceColor.ALPHA to PieceType.PAWN) to aPawn,
            (PieceColor.ALPHA to PieceType.ROOK) to aRook,
            (PieceColor.ALPHA to PieceType.KNIGHT) to aKnight,
            (PieceColor.ALPHA to PieceType.BISHOP) to aBishop,
            (PieceColor.ALPHA to PieceType.QUEEN) to aQueen,
            (PieceColor.ALPHA to PieceType.KING) to aKing,
            (PieceColor.OMEGA to PieceType.PAWN) to oPawn,
            (PieceColor.OMEGA to PieceType.ROOK) to oRook,
            (PieceColor.OMEGA to PieceType.KNIGHT) to oKnight,
            (PieceColor.OMEGA to PieceType.BISHOP) to oBishop,
            (PieceColor.OMEGA to PieceType.QUEEN) to oQueen,
            (PieceColor.OMEGA to PieceType.KING) to oKing
        )
    }
}

private data class ProjectedPoint(
    val x: Float,
    val y: Float,
    val depth: Float,
    val scale: Float
)

private class Camera3D(
    width: Float,
    height: Float,
    tiltDegrees: Float
) {
    private val tiltRad = (tiltDegrees.coerceIn(22f, 56f) * PI / 180.0).toFloat()
    private val cosT = cos(tiltRad)
    private val sinT = sin(tiltRad)
    private val camDist = 11.8f
    private val boardScale = minOf(width * 0.96f, height * 0.96f) / 8.2f
    private val centerX = width * 0.5f
    private val centerY = height * 0.63f

    fun project(wx: Float, wy: Float, wz: Float): ProjectedPoint {
        val yRot = wy * cosT - wz * sinT
        val zRot = wy * sinT + wz * cosT
        val depth = camDist + zRot
        val perspective = camDist / depth.coerceAtLeast(2.2f)
        val sx = centerX + wx * boardScale * perspective
        val sy = centerY - yRot * boardScale * perspective
        return ProjectedPoint(sx, sy, depth, perspective)
    }
}

@Composable
fun WarChessBoard3D(
    boardState: GameBoardState,
    selectedSquare: Square?,
    legalMoves: List<ChessMove>,
    lastMove: ChessMove?,
    combatEffect: CombatEffect?,
    combatVfxEnabled: Boolean,
    cameraTiltDegrees: Float,
    flipped: Boolean,
    contentDescriptionText: String,
    onSquareTapped: (Square) -> Unit,
    modifier: Modifier = Modifier,
    boardTheme: BoardTheme = BoardTheme.CLASSIC_GREEN
) {
    val sprites = remember3dSpriteMap()
    val arenaBg = ImageBitmap.imageResource(R.drawable.bg_arena_3d)

    val infiniteTransition = rememberInfiniteTransition(label = "holoPulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val effectProgress = remember { Animatable(1f) }
    LaunchedEffect(combatEffect?.id) {
        if (combatEffect != null && combatVfxEnabled) {
            effectProgress.snapTo(0f)
            effectProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
            )
        } else {
            effectProgress.snapTo(1f)
        }
    }

    val legalTargets = remember(legalMoves) { legalMoves.associateBy { it.to } }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .semantics { contentDescription = contentDescriptionText }
                .pointerInput(flipped, cameraTiltDegrees) {
                    detectTapGestures { offset ->
                        val cam = Camera3D(
                            size.width.toFloat(),
                            size.height.toFloat(),
                            cameraTiltDegrees
                        )
                        val tapped = hitTestSquare3D(cam, offset, flipped)
                        if (tapped != null) {
                            onSquareTapped(tapped)
                        }
                    }
                }
        ) {
            // 1. Scenic 3D Battlefield Arena Backdrop
            val bgScale = maxOf(size.width / arenaBg.width, size.height / arenaBg.height)
            val drawnW = (arenaBg.width * bgScale).roundToInt()
            val drawnH = (arenaBg.height * bgScale).roundToInt()
            val offX = ((size.width - drawnW) * 0.5f).roundToInt()
            val offY = ((size.height - drawnH) * 0.35f).roundToInt()
            drawImage(
                image = arenaBg,
                dstOffset = IntOffset(offX, offY),
                dstSize = IntSize(drawnW, drawnH)
            )
            // Subtle atmospheric gradient blend into foreground clearing
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0x22080D17),
                        Color(0x11080D17),
                        Color(0x66080D17)
                    )
                )
            )

            val cam = Camera3D(size.width, size.height, cameraTiltDegrees)
            drawStoneBoardBase3D(cam)
            drawStoneTiles3D(
                cam = cam,
                boardState = boardState,
                selectedSquare = selectedSquare,
                legalTargets = legalTargets,
                lastMove = lastMove,
                flipped = flipped,
                pulse = pulse,
                boardTheme = boardTheme
            )

            // Depth-sort 3D soldiers back-to-front
            data class RenderUnit(
                val square: Square,
                val piece: ChessPiece,
                val wx: Float,
                val wz: Float,
                val depth: Float
            )

            val units = buildList {
                for (idx in 0 until 64) {
                    val piece = boardState.board[idx] ?: continue
                    val sq = Square.fromIndex(idx)
                    val (wx, wz) = squareToWorldCenter(sq, flipped)
                    val projected = cam.project(wx, 0f, wz)
                    add(RenderUnit(sq, piece, wx, wz, projected.depth))
                }
            }.sortedByDescending { it.depth }

            for (unit in units) {
                val isSelected = unit.square == selectedSquare
                val isKingInCheck = boardState.isInCheck &&
                    unit.piece.type == PieceType.KING &&
                    unit.piece.color == boardState.turn

                val sprite = sprites[unit.piece.color to unit.piece.type] ?: continue
                val lift = if (isSelected) 0.16f else 0f
                val baseP = cam.project(unit.wx, lift, unit.wz)
                val heightRef = when (unit.piece.type) {
                    PieceType.KING, PieceType.QUEEN -> 1.72f
                    PieceType.ROOK, PieceType.BISHOP -> 1.56f
                    PieceType.KNIGHT -> 1.52f
                    PieceType.PAWN -> 1.38f
                }
                val topP = cam.project(unit.wx, lift + heightRef, unit.wz)
                val shadowP = cam.project(unit.wx + 0.08f, 0.01f, unit.wz - 0.06f)

                val drawH = (baseP.y - topP.y).coerceAtLeast(24f)
                val drawW = drawH * (sprite.width.toFloat() / sprite.height.toFloat())

                // Ground shadow
                drawOval(
                    color = Color.Black.copy(alpha = if (isSelected) 0.62f else 0.46f),
                    topLeft = Offset(shadowP.x - drawW * 0.28f, shadowP.y - drawW * 0.11f),
                    size = Size(drawW * 0.56f, drawW * 0.22f)
                )

                // Selection or Check glowing base ring
                if (isSelected || isKingInCheck) {
                    val ringColor = if (isKingInCheck) OmegaCrimson else AlphaCyan
                    drawOval(
                        color = ringColor.copy(alpha = 0.88f * pulse),
                        topLeft = Offset(baseP.x - drawW * 0.30f, baseP.y - drawW * 0.12f),
                        size = Size(drawW * 0.60f, drawW * 0.24f),
                        style = Stroke(width = 3.2f)
                    )
                }

                // Draw crisp 3D rendered soldier anchored at feet
                drawImage(
                    image = sprite,
                    dstOffset = IntOffset(
                        (baseP.x - drawW * 0.5f).roundToInt(),
                        (baseP.y - drawH * 0.94f).roundToInt()
                    ),
                    dstSize = IntSize(drawW.roundToInt(), drawH.roundToInt())
                )
            }

            if (combatEffect != null && combatVfxEnabled && effectProgress.value < 1f) {
                drawCombatTracerVfx(
                    cam = cam,
                    effect = combatEffect,
                    progress = effectProgress.value,
                    flipped = flipped
                )
            }
        }

        // Compact Top-Right Tactical 2D Mini-Map Overlay (inspired by classic War Chess!)
        TacticalMiniMap(
            boardState = boardState,
            selectedSquare = selectedSquare,
            flipped = flipped,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
        )
    }
}

@Composable
private fun TacticalMiniMap(
    boardState: GameBoardState,
    selectedSquare: Square?,
    flipped: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(84.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xCC0D1524))
            .border(1.5.dp, Color(0xFFB59B62), RoundedCornerShape(8.dp))
            .padding(4.dp)
    ) {
        val cell = size.minDimension / 8f
        for (visRow in 0..7) {
            for (visCol in 0..7) {
                val row = if (flipped) 7 - visRow else visRow
                val col = if (flipped) 7 - visCol else visCol
                val sq = Square(row, col)
                val isLight = (row + col) % 2 == 0
                val tileColor = when {
                    sq == selectedSquare -> AlphaCyan.copy(alpha = 0.7f)
                    isLight -> Color(0xFFC8C2B0)
                    else -> Color(0xFF424B57)
                }
                drawRect(
                    color = tileColor,
                    topLeft = Offset(visCol * cell, visRow * cell),
                    size = Size(cell, cell)
                )
                val piece = boardState.board[sq.index]
                if (piece != null) {
                    val dotColor = if (piece.color == PieceColor.ALPHA) Color(0xFF00B4D8) else Color(0xFFE63946)
                    drawCircle(
                        color = dotColor,
                        radius = cell * 0.34f,
                        center = Offset((visCol + 0.5f) * cell, (visRow + 0.5f) * cell)
                    )
                }
            }
        }
    }
}

@Composable
fun WarChessBoard2D(
    boardState: GameBoardState,
    selectedSquare: Square?,
    legalMoves: List<ChessMove>,
    lastMove: ChessMove?,
    combatEffect: CombatEffect?,
    combatVfxEnabled: Boolean,
    flipped: Boolean,
    contentDescriptionText: String,
    onSquareTapped: (Square) -> Unit,
    modifier: Modifier = Modifier,
    boardTheme: BoardTheme = BoardTheme.CLASSIC_GREEN
) {
    val legalTargets = remember(legalMoves) { legalMoves.associateBy { it.to } }

    val effectProgress = remember { Animatable(1f) }
    LaunchedEffect(combatEffect?.id) {
        if (combatEffect != null && combatVfxEnabled) {
            effectProgress.snapTo(0f)
            effectProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
            )
        } else {
            effectProgress.snapTo(1f)
        }
    }

    val lightTileColor = Color(boardTheme.lightTileHex)
    val darkTileColor = Color(boardTheme.darkTileHex)
    val borderTileColor = Color(boardTheme.borderHex)
    val highlightTileColor = Color(boardTheme.highlightHex)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(10.dp))
            .border(2.dp, borderTileColor, RoundedCornerShape(10.dp))
            .semantics { contentDescription = contentDescriptionText }
    ) {
        val boardPx = constraints.maxWidth.toFloat()
        val cellPx = boardPx / 8f

        Column(modifier = Modifier.fillMaxSize()) {
            for (visRow in 0..7) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    for (visCol in 0..7) {
                        val row = if (flipped) 7 - visRow else visRow
                        val col = if (flipped) 7 - visCol else visCol
                        val sq = Square(row, col)
                        val isLight = (row + col) % 2 == 0
                        val piece = boardState.board[sq.index]
                        val isSelected = sq == selectedSquare
                        val isLastMove = lastMove != null && (sq == lastMove.from || sq == lastMove.to)
                        val legalMove = legalTargets[sq]
                        val isKingCheck = boardState.isInCheck &&
                            piece?.type == PieceType.KING &&
                            piece.color == boardState.turn

                        val tileBg = when {
                            isKingCheck -> Color(0xFFB7333D)
                            isSelected -> Color(0xFF4F889E)
                            isLastMove -> highlightTileColor.copy(alpha = if (isLight) 0.92f else 0.78f)
                            isLight -> lightTileColor
                            else -> darkTileColor
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .background(tileBg)
                                .clickable { onSquareTapped(sq) }
                        ) {
                            // Subtle stone texture veins like Chess.com marble/stone board
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                if ((row * 7 + col * 3) % 3 == 0) {
                                    drawLine(
                                        color = Color.Black.copy(alpha = 0.06f),
                                        start = Offset(size.width * 0.15f, size.height * 0.25f),
                                        end = Offset(size.width * 0.72f, size.height * 0.68f),
                                        strokeWidth = 1f
                                    )
                                    drawLine(
                                        color = Color.White.copy(alpha = 0.08f),
                                        start = Offset(size.width * 0.55f, size.height * 0.18f),
                                        end = Offset(size.width * 0.85f, size.height * 0.45f),
                                        strokeWidth = 1f
                                    )
                                }
                            }

                            // Rank coordinate on left column
                            if (visCol == 0) {
                                val rankText = if (flipped) (row + 1).toString() else (8 - row).toString()
                                Text(
                                    text = rankText,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isLight) Color(0xFF566352) else Color(0xFFE7ECE0),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(start = 2.dp, top = 1.dp)
                                )
                            }

                            // File coordinate on bottom row
                            if (visRow == 7) {
                                val fileChar = if (flipped) ('h' - col) else ('a' + col)
                                Text(
                                    text = fileChar.toString(),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isLight) Color(0xFF566352) else Color(0xFFE7ECE0),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(end = 2.dp, bottom = 1.dp)
                                )
                            }

                            // Crisp 2D illustrated character piece
                            if (piece != null) {
                                Image(
                                    painter = painterResource(id = piece2dDrawableRes(piece)),
                                    contentDescription = "${piece.type.persianName} ${if (piece.color == PieceColor.ALPHA) "آلفا" else "امگا"}",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(2.dp)
                                )
                            }

                            // Legal move marker
                            if (legalMove != null) {
                                val isCapture = legalMove.captured != null || legalMove.isEnPassant
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    if (isCapture) {
                                        drawCircle(
                                            color = OmegaCrimson.copy(alpha = 0.88f),
                                            radius = size.minDimension * 0.44f,
                                            style = Stroke(width = 4.5f)
                                        )
                                    } else {
                                        drawCircle(
                                            color = Color(0x66102820),
                                            radius = size.minDimension * 0.16f
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2D Laser tracer overlay when firing/capturing
        if (combatEffect != null && combatVfxEnabled && effectProgress.value < 1f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val fVisCol = if (flipped) 7 - combatEffect.from.col else combatEffect.from.col
                val fVisRow = if (flipped) 7 - combatEffect.from.row else combatEffect.from.row
                val tVisCol = if (flipped) 7 - combatEffect.to.col else combatEffect.to.col
                val tVisRow = if (flipped) 7 - combatEffect.to.row else combatEffect.to.row

                val start = Offset((fVisCol + 0.5f) * cellPx, (fVisRow + 0.5f) * cellPx)
                val end = Offset((tVisCol + 0.5f) * cellPx, (tVisRow + 0.5f) * cellPx)
                val p = effectProgress.value
                val headT = (p * 1.4f).coerceIn(0f, 1f)
                val tailT = (p * 1.4f - 0.35f).coerceIn(0f, 1f)
                val head = Offset(start.x + (end.x - start.x) * headT, start.y + (end.y - start.y) * headT)
                val tail = Offset(start.x + (end.x - start.x) * tailT, start.y + (end.y - start.y) * tailT)
                val color = if (combatEffect.attacker.color == PieceColor.ALPHA) AlphaCyan else OmegaCrimson

                drawLine(color = color, start = tail, end = head, strokeWidth = 6f, cap = StrokeCap.Round)
                if (combatEffect.isCapture && p > 0.45f) {
                    val impact = ((p - 0.45f) / 0.55f).coerceIn(0f, 1f)
                    drawCircle(
                        color = OmegaAmber.copy(alpha = 1f - impact),
                        radius = cellPx * (0.25f + impact * 0.45f),
                        center = end,
                        style = Stroke(width = 4f)
                    )
                }
            }
        }
    }
}

@Composable
fun Unit3DPreviewCanvas(
    pieceType: PieceType,
    color: PieceColor,
    modifier: Modifier = Modifier
) {
    val piece = ChessPiece(pieceType, color)
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = piece3dDrawableRes(piece)),
            contentDescription = "${pieceType.persianName} سه‌بعدی",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
        )
    }
}

private fun squareToWorldCenter(square: Square, flipped: Boolean): Pair<Float, Float> {
    val visCol = if (flipped) 7 - square.col else square.col
    val visRow = if (flipped) 7 - square.row else square.row
    val wx = visCol - 3.5f
    val wz = 3.5f - visRow
    return wx to wz
}

private fun squareWorldBounds(square: Square, flipped: Boolean): List<Pair<Float, Float>> {
    val (cx, cz) = squareToWorldCenter(square, flipped)
    return listOf(
        (cx - 0.5f) to (cz + 0.5f),
        (cx + 0.5f) to (cz + 0.5f),
        (cx + 0.5f) to (cz - 0.5f),
        (cx - 0.5f) to (cz - 0.5f)
    )
}

private fun hitTestSquare3D(cam: Camera3D, tap: Offset, flipped: Boolean): Square? {
    for (row in 0..7) {
        for (col in 0..7) {
            val sq = Square(row, col)
            val corners = squareWorldBounds(sq, flipped).map { (x, z) ->
                val p = cam.project(x, 0f, z)
                Offset(p.x, p.y)
            }
            if (isPointInQuad(tap, corners)) {
                return sq
            }
        }
    }
    return null
}

private fun isPointInQuad(p: Offset, quad: List<Offset>): Boolean {
    var sign = 0
    for (i in 0 until 4) {
        val a = quad[i]
        val b = quad[(i + 1) % 4]
        val cross = (b.x - a.x) * (p.y - a.y) - (b.y - a.y) * (p.x - a.x)
        val s = if (cross > 0f) 1 else if (cross < 0f) -1 else 0
        if (s != 0) {
            if (sign == 0) sign = s
            else if (sign != s) return false
        }
    }
    return true
}

private fun DrawScope.drawStoneBoardBase3D(cam: Camera3D) {
    val pad = 4.25f
    val topCorners = listOf(
        cam.project(-pad, 0f, pad),
        cam.project(pad, 0f, pad),
        cam.project(pad, 0f, -pad),
        cam.project(-pad, 0f, -pad)
    )
    val botCorners = listOf(
        cam.project(-pad, -0.45f, pad),
        cam.project(pad, -0.45f, pad),
        cam.project(pad, -0.45f, -pad),
        cam.project(-pad, -0.45f, -pad)
    )

    // Cast ground shadow of the stone slab
    val shadowCorners = listOf(
        cam.project(-pad - 0.15f, -0.48f, pad + 0.15f),
        cam.project(pad + 0.15f, -0.48f, pad + 0.15f),
        cam.project(pad + 0.2f, -0.48f, -pad - 0.2f),
        cam.project(-pad - 0.2f, -0.48f, -pad - 0.2f)
    )
    val shadowPath = Path().apply {
        moveTo(shadowCorners[0].x, shadowCorners[0].y)
        lineTo(shadowCorners[1].x, shadowCorners[1].y)
        lineTo(shadowCorners[2].x, shadowCorners[2].y)
        lineTo(shadowCorners[3].x, shadowCorners[3].y)
        close()
    }
    drawPath(shadowPath, color = Color.Black.copy(alpha = 0.45f))

    // Front bevel slab face
    val frontFace = Path().apply {
        moveTo(topCorners[3].x, topCorners[3].y)
        lineTo(topCorners[2].x, topCorners[2].y)
        lineTo(botCorners[2].x, botCorners[2].y)
        lineTo(botCorners[3].x, botCorners[3].y)
        close()
    }
    drawPath(
        frontFace,
        brush = Brush.verticalGradient(listOf(Color(0xFF4A4235), Color(0xFF211C16)))
    )

    // Top stone border frame
    val deck = Path().apply {
        moveTo(topCorners[0].x, topCorners[0].y)
        lineTo(topCorners[1].x, topCorners[1].y)
        lineTo(topCorners[2].x, topCorners[2].y)
        lineTo(topCorners[3].x, topCorners[3].y)
        close()
    }
    drawPath(deck, color = Color(0xFF2A2520))
    drawPath(deck, color = Color(0xFFB59B62).copy(alpha = 0.65f), style = Stroke(width = 2.5f))
}

private fun DrawScope.drawStoneTiles3D(
    cam: Camera3D,
    boardState: GameBoardState,
    selectedSquare: Square?,
    legalTargets: Map<Square, ChessMove>,
    lastMove: ChessMove?,
    flipped: Boolean,
    pulse: Float,
    boardTheme: BoardTheme
) {
    val themeLight = Color(boardTheme.lightTileHex)
    val themeDark = Color(boardTheme.darkTileHex)
    val themeHighlight = Color(boardTheme.highlightHex)
    for (row in 0..7) {
        for (col in 0..7) {
            val sq = Square(row, col)
            val isLight = (row + col) % 2 == 0
            val corners = squareWorldBounds(sq, flipped).map { (x, z) ->
                cam.project(x, 0f, z)
            }
            val path = Path().apply {
                moveTo(corners[0].x, corners[0].y)
                lineTo(corners[1].x, corners[1].y)
                lineTo(corners[2].x, corners[2].y)
                lineTo(corners[3].x, corners[3].y)
                close()
            }

            val isSelected = sq == selectedSquare
            val isLastMove = lastMove != null && (sq == lastMove.from || sq == lastMove.to)
            val legalMove = legalTargets[sq]
            val pieceAtSq = boardState.board[sq.index]
            val isCheckSq = boardState.isInCheck &&
                pieceAtSq?.type == PieceType.KING &&
                pieceAtSq.color == boardState.turn

            val baseColor = when {
                isCheckSq -> Color(0xFFD93846).copy(alpha = 0.88f)
                isSelected -> Color(0xFF209CEE).copy(alpha = 0.78f)
                isLastMove -> themeHighlight.copy(alpha = 0.78f)
                isLight -> themeLight.copy(alpha = 0.90f)
                else -> themeDark.copy(alpha = 0.92f)
            }
            drawPath(path, color = baseColor)
            drawPath(
                path,
                color = if (isSelected) AlphaCyan else Color(0xFF1F242D).copy(alpha = 0.55f),
                style = Stroke(width = if (isSelected) 2.8f else 1f)
            )

            if (legalMove != null) {
                val (cx, cz) = squareToWorldCenter(sq, flipped)
                val centerP = cam.project(cx, 0.02f, cz)
                val rx = 16f * centerP.scale
                val ry = 9.5f * centerP.scale
                val isCapture = legalMove.captured != null || legalMove.isEnPassant
                if (isCapture) {
                    drawOval(
                        color = OmegaCrimson.copy(alpha = 0.92f * pulse),
                        topLeft = Offset(centerP.x - rx * 1.3f, centerP.y - ry * 1.3f),
                        size = Size(rx * 2.6f, ry * 2.6f),
                        style = Stroke(width = 3.4f)
                    )
                } else {
                    drawOval(
                        color = TacticalEmerald.copy(alpha = 0.85f * pulse),
                        topLeft = Offset(centerP.x - rx * 0.65f, centerP.y - ry * 0.65f),
                        size = Size(rx * 1.3f, ry * 1.3f)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawCombatTracerVfx(
    cam: Camera3D,
    effect: CombatEffect,
    progress: Float,
    flipped: Boolean
) {
    val (fx, fz) = squareToWorldCenter(effect.from, flipped)
    val (tx, tz) = squareToWorldCenter(effect.to, flipped)
    val startP = cam.project(fx, 0.72f, fz)
    val endP = cam.project(tx, 0.55f, tz)

    val beamColor = if (effect.attacker.color == PieceColor.ALPHA) AlphaCyan else OmegaCrimson
    val headT = (progress * 1.4f).coerceIn(0f, 1f)
    val tailT = (progress * 1.4f - 0.35f).coerceIn(0f, 1f)

    val headPos = Offset(
        startP.x + (endP.x - startP.x) * headT,
        startP.y + (endP.y - startP.y) * headT
    )
    val tailPos = Offset(
        startP.x + (endP.x - startP.x) * tailT,
        startP.y + (endP.y - startP.y) * tailT
    )

    if (progress < 0.35f) {
        val flashAlpha = (1f - progress / 0.35f).coerceIn(0f, 1f)
        drawCircle(
            color = OmegaAmber.copy(alpha = flashAlpha * 0.9f),
            radius = 22f * (1f - progress),
            center = Offset(startP.x, startP.y)
        )
    }

    drawLine(
        color = beamColor,
        start = tailPos,
        end = headPos,
        strokeWidth = if (effect.isCapture) 6.5f else 4f,
        cap = StrokeCap.Round
    )

    if (effect.isCapture && progress > 0.45f) {
        val impactProgress = ((progress - 0.45f) / 0.55f).coerceIn(0f, 1f)
        val radius = 14f + impactProgress * 48f
        val alpha = (1f - impactProgress).coerceIn(0f, 1f)
        drawCircle(
            color = OmegaAmber.copy(alpha = alpha * 0.92f),
            radius = radius,
            center = Offset(endP.x, endP.y),
            style = Stroke(width = 4.2f * (1f - impactProgress) + 1f)
        )
        drawCircle(
            color = OmegaCrimson.copy(alpha = alpha * 0.45f),
            radius = radius * 0.6f,
            center = Offset(endP.x, endP.y)
        )
    }
}
