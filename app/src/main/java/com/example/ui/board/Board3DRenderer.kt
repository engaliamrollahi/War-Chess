package com.example.ui.board

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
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
import kotlin.math.sin

private data class ProjectedPoint(
    val x: Float,
    val y: Float,
    val depth: Float,
    val scale: Float
)

private class Camera3D(
    private val width: Float,
    private val height: Float,
    tiltDegrees: Float
) {
    private val tiltRad = (tiltDegrees.coerceIn(18f, 54f) * PI / 180.0).toFloat()
    private val cosT = cos(tiltRad)
    private val sinT = sin(tiltRad)
    private val camDist = 14.5f
    private val boardScale = minOf(width * 0.88f, height * 0.92f) / 8.2f
    private val centerX = width * 0.5f
    private val centerY = height * 0.56f

    fun project(wx: Float, wy: Float, wz: Float): ProjectedPoint {
        // Rotate around X axis: y' = wy * cosT - wz * sinT, z' = wy * sinT + wz * cosT
        // Wait: tilting top away (+z away from camera, +y upward):
        val yRot = wy * cosT - wz * sinT
        val zRot = wy * sinT + wz * cosT
        val depth = camDist + zRot
        val perspective = camDist / depth.coerceAtLeast(2.5f)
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
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val infiniteTransition = rememberInfiniteTransition(label = "holoPulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val droneBob by infiniteTransition.animateFloat(
        initialValue = -0.06f,
        targetValue = 0.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "droneBob"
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

    Canvas(
        modifier = modifier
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
        val cam = Camera3D(size.width, size.height, cameraTiltDegrees)

        // Atmospheric battlefield radial glow
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF14243D), Color(0xFF080D17)),
                center = Offset(size.width * 0.5f, size.height * 0.48f),
                radius = size.maxDimension * 0.72f
            )
        )

        drawBoardPedestal3D(cam)
        drawBoardTiles3D(
            cam = cam,
            boardState = boardState,
            selectedSquare = selectedSquare,
            legalTargets = legalTargets,
            lastMove = lastMove,
            flipped = flipped,
            pulse = pulse
        )
        drawBoardCoordinates3D(cam, flipped, textMeasurer)

        // Depth-sort units back-to-front so nearer 3D soldiers naturally overlap farther ones.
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
                val projectedBase = cam.project(wx, 0f, wz)
                add(RenderUnit(sq, piece, wx, wz, projectedBase.depth))
            }
        }.sortedByDescending { it.depth }

        for (unit in units) {
            val isSelected = unit.square == selectedSquare
            val isKingInCheck = boardState.isInCheck &&
                unit.piece.type == PieceType.KING &&
                unit.piece.color == boardState.turn

            // Aiming direction: Alpha faces toward -Z (or flipped), Omega toward +Z
            val facingSign = when {
                !flipped && unit.piece.color == PieceColor.ALPHA -> 1f
                !flipped && unit.piece.color == PieceColor.OMEGA -> -1f
                flipped && unit.piece.color == PieceColor.ALPHA -> -1f
                else -> 1f
            }

            drawArmedSoldier3D(
                cam = cam,
                wx = unit.wx,
                wz = unit.wz,
                piece = unit.piece,
                facingSign = facingSign,
                isSelected = isSelected,
                isInCheck = isKingInCheck,
                pulse = pulse,
                droneBob = droneBob
            )
        }

        // Combat weapon tracer & explosion shockwave
        if (combatEffect != null && combatVfxEnabled && effectProgress.value < 1f) {
            drawCombatTracerVfx(
                cam = cam,
                effect = combatEffect,
                progress = effectProgress.value,
                flipped = flipped
            )
        }
    }
}

@Composable
fun Unit3DPreviewCanvas(
    pieceType: PieceType,
    color: PieceColor,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "previewBob")
    val bob by infiniteTransition.animateFloat(
        initialValue = -0.05f,
        targetValue = 0.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )
    Canvas(modifier = modifier) {
        val cam = Camera3D(size.width * 2.4f, size.height * 2.4f, 28f)
        // Re-center inside preview box
        val scaleUnit = size.minDimension * 0.42f
        val baseCenter = Offset(size.width * 0.5f, size.height * 0.78f)
        drawPreviewSoldier(
            center = baseCenter,
            unitScale = scaleUnit,
            piece = ChessPiece(pieceType, color),
            bob = bob
        )
        // Subtle unused cam reference avoided
        @Suppress("UNUSED_EXPRESSION")
        cam
    }
}

private fun squareToWorldCenter(square: Square, flipped: Boolean): Pair<Float, Float> {
    val visCol = if (flipped) 7 - square.col else square.col
    val visRow = if (flipped) 7 - square.row else square.row
    // x: -3.5..+3.5 (left to right), z: +3.5 (far top) down to -3.5 (near bottom)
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

private fun DrawScope.drawBoardPedestal3D(cam: Camera3D) {
    val pad = 4.35f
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

    // Front extruded face (indices 3 -> 2)
    val frontFace = Path().apply {
        moveTo(topCorners[3].x, topCorners[3].y)
        lineTo(topCorners[2].x, topCorners[2].y)
        lineTo(botCorners[2].x, botCorners[2].y)
        lineTo(botCorners[3].x, botCorners[3].y)
        close()
    }
    drawPath(
        frontFace,
        brush = Brush.verticalGradient(listOf(Color(0xFF1E2D47), Color(0xFF0B111E)))
    )

    // Top deck frame
    val deck = Path().apply {
        moveTo(topCorners[0].x, topCorners[0].y)
        lineTo(topCorners[1].x, topCorners[1].y)
        lineTo(topCorners[2].x, topCorners[2].y)
        lineTo(topCorners[3].x, topCorners[3].y)
        close()
    }
    drawPath(deck, color = Color(0xFF10192A))
    drawPath(
        deck,
        color = AlphaCyan.copy(alpha = 0.35f),
        style = Stroke(width = 2.5f)
    )
}

private fun DrawScope.drawBoardTiles3D(
    cam: Camera3D,
    boardState: GameBoardState,
    selectedSquare: Square?,
    legalTargets: Map<Square, ChessMove>,
    lastMove: ChessMove?,
    flipped: Boolean,
    pulse: Float
) {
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
                isCheckSq -> OmegaCrimson.copy(alpha = 0.45f)
                isSelected -> AlphaCyan.copy(alpha = 0.32f)
                isLastMove -> OmegaAmber.copy(alpha = 0.22f)
                isLight -> Color(0xFF283A57)
                else -> Color(0xFF162135)
            }
            drawPath(path, color = baseColor)
            drawPath(
                path,
                color = if (isSelected) AlphaCyan else Color(0xFF33496D).copy(alpha = 0.45f),
                style = Stroke(width = if (isSelected) 2.6f else 1f)
            )

            // Draw legal move tactical indicators
            if (legalMove != null) {
                val (cx, cz) = squareToWorldCenter(sq, flipped)
                val centerP = cam.project(cx, 0.02f, cz)
                val rx = 16f * centerP.scale
                val ry = 10f * centerP.scale
                val isCapture = legalMove.captured != null || legalMove.isEnPassant
                if (isCapture) {
                    drawOval(
                        color = OmegaCrimson.copy(alpha = 0.85f * pulse),
                        topLeft = Offset(centerP.x - rx * 1.25f, centerP.y - ry * 1.25f),
                        size = Size(rx * 2.5f, ry * 2.5f),
                        style = Stroke(width = 3f)
                    )
                    drawLine(
                        color = OmegaCrimson,
                        start = Offset(centerP.x - rx * 1.4f, centerP.y),
                        end = Offset(centerP.x + rx * 1.4f, centerP.y),
                        strokeWidth = 2f
                    )
                } else {
                    drawOval(
                        color = TacticalEmerald.copy(alpha = 0.78f * pulse),
                        topLeft = Offset(centerP.x - rx * 0.65f, centerP.y - ry * 0.65f),
                        size = Size(rx * 1.3f, ry * 1.3f)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawBoardCoordinates3D(
    cam: Camera3D,
    flipped: Boolean,
    textMeasurer: TextMeasurer
) {
    val style = TextStyle(
        color = Color(0xFF8FA6CB),
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold
    )
    for (col in 0..7) {
        val fileChar = if (flipped) ('h' - col) else ('a' + col)
        val p = cam.project(col - 3.5f, 0f, -4.16f)
        val measured = textMeasurer.measure(fileChar.uppercase(), style)
        drawText(
            textLayoutResult = measured,
            topLeft = Offset(
                p.x - measured.size.width / 2f,
                p.y - measured.size.height / 2f
            )
        )
    }
    for (row in 0..7) {
        val rankNum = if (flipped) (row + 1) else (8 - row)
        val p = cam.project(-4.18f, 0f, 3.5f - row)
        val measured = textMeasurer.measure(rankNum.toString(), style)
        drawText(
            textLayoutResult = measured,
            topLeft = Offset(
                p.x - measured.size.width / 2f,
                p.y - measured.size.height / 2f
            )
        )
    }
}

private fun DrawScope.drawArmedSoldier3D(
    cam: Camera3D,
    wx: Float,
    wz: Float,
    piece: ChessPiece,
    facingSign: Float,
    isSelected: Boolean,
    isInCheck: Boolean,
    pulse: Float,
    droneBob: Float
) {
    val lift = if (isSelected) 0.14f else 0f
    val baseP = cam.project(wx, lift, wz)
    val headTopP = cam.project(wx, lift + 1.12f, wz)
    val shadowP = cam.project(wx + 0.06f, 0.01f, wz - 0.06f)

    val unitHeight = (baseP.y - headTopP.y).coerceAtLeast(18f)
    val unitWidth = unitHeight * 0.62f

    // Ground cast shadow
    drawOval(
        color = Color.Black.copy(alpha = if (isSelected) 0.55f else 0.42f),
        topLeft = Offset(shadowP.x - unitWidth * 0.55f, shadowP.y - unitWidth * 0.24f),
        size = Size(unitWidth * 1.1f, unitWidth * 0.48f)
    )

    drawSoldierFigure(
        footCenter = Offset(baseP.x, baseP.y),
        unitHeight = unitHeight,
        unitWidth = unitWidth,
        piece = piece,
        facingSign = facingSign,
        isSelected = isSelected,
        isInCheck = isInCheck,
        pulse = pulse,
        droneBob = droneBob
    )
}

private fun DrawScope.drawPreviewSoldier(
    center: Offset,
    unitScale: Float,
    piece: ChessPiece,
    bob: Float
) {
    drawOval(
        color = Color.Black.copy(alpha = 0.45f),
        topLeft = Offset(center.x - unitScale * 0.58f, center.y - unitScale * 0.16f),
        size = Size(unitScale * 1.16f, unitScale * 0.34f)
    )
    drawSoldierFigure(
        footCenter = center,
        unitHeight = unitScale * 1.45f,
        unitWidth = unitScale * 0.92f,
        piece = piece,
        facingSign = 1f,
        isSelected = true,
        isInCheck = false,
        pulse = 0.9f,
        droneBob = bob
    )
}

private fun DrawScope.drawSoldierFigure(
    footCenter: Offset,
    unitHeight: Float,
    unitWidth: Float,
    piece: ChessPiece,
    facingSign: Float,
    isSelected: Boolean,
    isInCheck: Boolean,
    pulse: Float,
    droneBob: Float
) {
    val isAlpha = piece.color == PieceColor.ALPHA
    val accent = if (isAlpha) AlphaCyan else OmegaCrimson
    val armorLight = if (isAlpha) Color(0xFF4F6B8E) else Color(0xFF5A3746)
    val armorMid = if (isAlpha) Color(0xFF283A54) else Color(0xFF331D27)
    val armorDark = if (isAlpha) Color(0xFF131D2D) else Color(0xFF1A0E14)

    // 1. 3D Circular Pedestal Base
    val baseRx = unitWidth * 0.52f
    val baseRy = unitWidth * 0.22f
    val baseThick = unitHeight * 0.08f
    drawOval(
        color = armorDark,
        topLeft = Offset(footCenter.x - baseRx, footCenter.y - baseRy + baseThick * 0.5f),
        size = Size(baseRx * 2f, baseRy * 2f)
    )
    drawOval(
        brush = Brush.linearGradient(listOf(armorLight, armorMid)),
        topLeft = Offset(footCenter.x - baseRx, footCenter.y - baseRy - baseThick * 0.3f),
        size = Size(baseRx * 2f, baseRy * 2f)
    )
    drawOval(
        color = if (isInCheck) OmegaCrimson else accent.copy(alpha = if (isSelected) 0.95f * pulse else 0.55f),
        topLeft = Offset(footCenter.x - baseRx, footCenter.y - baseRy - baseThick * 0.3f),
        size = Size(baseRx * 2f, baseRy * 2f),
        style = Stroke(width = if (isSelected || isInCheck) 2.5f else 1.4f)
    )

    val standY = footCenter.y - baseThick * 0.3f
    val bodyWidthScale = when (piece.type) {
        PieceType.ROOK -> 1.18f
        PieceType.QUEEN -> 0.96f
        PieceType.PAWN -> 0.88f
        else -> 1.0f
    }
    val torsoW = unitWidth * 0.48f * bodyWidthScale
    val legH = unitHeight * 0.30f
    val torsoH = unitHeight * 0.34f
    val headR = unitWidth * 0.17f

    // 2. Armored Legs & Tactical Boots
    val legGap = torsoW * 0.24f
    val legW = torsoW * 0.32f
    for (side in listOf(-1f, 1f)) {
        val lx = footCenter.x + side * legGap - legW * 0.5f
        drawRect(
            brush = Brush.horizontalGradient(listOf(armorLight, armorDark), startX = lx, endX = lx + legW),
            topLeft = Offset(lx, standY - legH),
            size = Size(legW, legH)
        )
    }

    // 3. 3D Shaded Tactical Torso / Plate Carrier
    val torsoTop = standY - legH - torsoH
    val torsoPath = Path().apply {
        moveTo(footCenter.x - torsoW * 0.58f, torsoTop)
        lineTo(footCenter.x + torsoW * 0.58f, torsoTop)
        lineTo(footCenter.x + torsoW * 0.44f, standY - legH)
        lineTo(footCenter.x - torsoW * 0.44f, standY - legH)
        close()
    }
    drawPath(
        torsoPath,
        brush = Brush.horizontalGradient(
            colors = listOf(armorLight, armorMid, armorDark),
            startX = footCenter.x - torsoW * 0.6f,
            endX = footCenter.x + torsoW * 0.6f
        )
    )
    drawPath(torsoPath, color = accent.copy(alpha = 0.45f), style = Stroke(width = 1.2f))

    // Glowing Tactical Core / Armor Chest Plate
    drawCircle(
        color = accent,
        radius = unitWidth * 0.055f,
        center = Offset(footCenter.x, torsoTop + torsoH * 0.36f)
    )

    // 4. Helmet / Head / Role Gear
    val headCenter = Offset(footCenter.x, torsoTop - headR * 0.95f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(armorLight, armorMid, armorDark),
            center = Offset(headCenter.x - headR * 0.3f, headCenter.y - headR * 0.3f),
            radius = headR * 1.4f
        ),
        radius = headR,
        center = headCenter
    )
    // Glowing tactical visor
    drawRoundRect(
        color = accent,
        topLeft = Offset(headCenter.x - headR * 0.55f, headCenter.y - headR * 0.22f),
        size = Size(headR * 1.1f, headR * 0.32f)
    )

    // Role-specific headgear & 3D modern weaponry
    val shoulderY = torsoTop + torsoH * 0.24f
    val gunDir = facingSign

    when (piece.type) {
        PieceType.PAWN -> {
            // M4A1 Tactical Carbine held diagonally across torso
            val barrelStart = Offset(footCenter.x - unitWidth * 0.22f * gunDir, shoulderY + unitHeight * 0.08f)
            val barrelEnd = Offset(footCenter.x + unitWidth * 0.52f * gunDir, shoulderY - unitHeight * 0.06f)
            drawModernRifle(barrelStart, barrelEnd, accent, hasScope = true, heavyBarrel = false)
        }
        PieceType.ROOK -> {
            // Heavy Juggernaut Helmet Crest + Shoulder-Mounted RPG-29 Rocket Launcher
            drawRect(
                color = armorLight,
                topLeft = Offset(headCenter.x - headR * 1.1f, headCenter.y - headR * 1.15f),
                size = Size(headR * 2.2f, headR * 0.4f)
            )
            val rpgStart = Offset(footCenter.x - unitWidth * 0.46f * gunDir, shoulderY - unitHeight * 0.02f)
            val rpgEnd = Offset(footCenter.x + unitWidth * 0.62f * gunDir, shoulderY - unitHeight * 0.14f)
            drawLine(Color(0xFF475569), rpgStart, rpgEnd, strokeWidth = unitWidth * 0.13f, cap = StrokeCap.Round)
            drawLine(accent, rpgStart, rpgEnd, strokeWidth = unitWidth * 0.03f)
            // Warhead cone
            drawCircle(
                color = OmegaAmber,
                radius = unitWidth * 0.08f,
                center = rpgEnd
            )
        }
        PieceType.KNIGHT -> {
            // Spec-Ops Recon NVG Lenses + Long-Range Barrett Sniper Rifle + Laser Sight
            drawCircle(TacticalEmerald, radius = headR * 0.22f, center = Offset(headCenter.x - headR * 0.3f, headCenter.y - headR * 0.5f))
            drawCircle(TacticalEmerald, radius = headR * 0.22f, center = Offset(headCenter.x + headR * 0.3f, headCenter.y - headR * 0.5f))
            val sniperStart = Offset(footCenter.x - unitWidth * 0.32f * gunDir, shoulderY + unitHeight * 0.04f)
            val sniperEnd = Offset(footCenter.x + unitWidth * 0.72f * gunDir, shoulderY - unitHeight * 0.10f)
            drawModernRifle(sniperStart, sniperEnd, accent, hasScope = true, heavyBarrel = true)
            // Faint tactical laser sight beam
            drawLine(
                color = accent.copy(alpha = 0.45f),
                start = sniperEnd,
                end = Offset(sniperEnd.x + unitWidth * 0.35f * gunDir, sniperEnd.y - unitHeight * 0.04f),
                strokeWidth = 1.5f
            )
        }
        PieceType.BISHOP -> {
            // Railgun / Plasma Carbine + Floating Recon Micro-Drone
            val railStart = Offset(footCenter.x - unitWidth * 0.20f * gunDir, shoulderY + unitHeight * 0.06f)
            val railEnd = Offset(footCenter.x + unitWidth * 0.55f * gunDir, shoulderY - unitHeight * 0.08f)
            drawLine(Color(0xFF334155), railStart, railEnd, strokeWidth = unitWidth * 0.09f, cap = StrokeCap.Round)
            drawLine(accent, railStart, railEnd, strokeWidth = unitWidth * 0.035f)
            // Floating tactical drone
            val droneCenter = Offset(
                footCenter.x - unitWidth * 0.46f * gunDir,
                headCenter.y - headR * 1.15f + unitHeight * droneBob
            )
            drawOval(
                color = Color(0xFF1E293B),
                topLeft = Offset(droneCenter.x - unitWidth * 0.16f, droneCenter.y - unitWidth * 0.08f),
                size = Size(unitWidth * 0.32f, unitWidth * 0.16f)
            )
            drawCircle(accent, radius = unitWidth * 0.045f, center = droneCenter)
        }
        PieceType.QUEEN -> {
            // Cyber Valkyrie Halo Crest + Dual Tactical SMGs
            drawArc(
                color = accent,
                startAngle = 195f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(headCenter.x - headR * 1.45f, headCenter.y - headR * 1.6f),
                size = Size(headR * 2.9f, headR * 1.5f),
                style = Stroke(width = 2.4f)
            )
            for (arm in listOf(-1f, 1f)) {
                val gStart = Offset(footCenter.x + arm * torsoW * 0.45f, shoulderY + unitHeight * 0.04f)
                val gEnd = Offset(footCenter.x + arm * unitWidth * 0.52f, shoulderY - unitHeight * 0.08f)
                drawModernRifle(gStart, gEnd, accent, hasScope = false, heavyBarrel = false)
            }
        }
        PieceType.KING -> {
            // Commander Gold Crown Halo + Holographic Command Tablet + Tactical Sidearm
            val crownColor = Color(0xFFFFD166)
            val crownY = headCenter.y - headR * 1.25f
            val crownPath = Path().apply {
                moveTo(headCenter.x - headR * 0.75f, crownY + headR * 0.45f)
                lineTo(headCenter.x - headR * 0.55f, crownY - headR * 0.15f)
                lineTo(headCenter.x, crownY + headR * 0.2f)
                lineTo(headCenter.x + headR * 0.55f, crownY - headR * 0.15f)
                lineTo(headCenter.x + headR * 0.75f, crownY + headR * 0.45f)
                close()
            }
            drawPath(crownPath, color = crownColor)

            // Tactical sidearm
            val pistolStart = Offset(footCenter.x + unitWidth * 0.24f * gunDir, shoulderY + unitHeight * 0.04f)
            val pistolEnd = Offset(footCenter.x + unitWidth * 0.52f * gunDir, shoulderY - unitHeight * 0.04f)
            drawLine(Color(0xFF94A3B8), pistolStart, pistolEnd, strokeWidth = unitWidth * 0.06f, cap = StrokeCap.Round)

            // Holographic Command Display in opposite hand
            val holoCenter = Offset(footCenter.x - unitWidth * 0.36f * gunDir, shoulderY - unitHeight * 0.04f)
            drawRoundRect(
                color = accent.copy(alpha = 0.65f),
                topLeft = Offset(holoCenter.x - unitWidth * 0.13f, holoCenter.y - unitHeight * 0.06f),
                size = Size(unitWidth * 0.26f, unitHeight * 0.11f)
            )
        }
    }
}

private fun DrawScope.drawModernRifle(
    start: Offset,
    end: Offset,
    accent: Color,
    hasScope: Boolean,
    heavyBarrel: Boolean
) {
    val bodyWidth = if (heavyBarrel) 7.5f else 5.5f
    drawLine(
        color = Color(0xFF0F172A),
        start = start,
        end = end,
        strokeWidth = bodyWidth + 2f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFF94A3B8),
        start = start,
        end = end,
        strokeWidth = bodyWidth * 0.65f,
        cap = StrokeCap.Round
    )
    val mid = Offset((start.x + end.x) * 0.5f, (start.y + end.y) * 0.5f)
    if (hasScope) {
        drawCircle(accent, radius = 3.2f, center = Offset(mid.x, mid.y - 4f))
    }
    // Muzzle tip glow
    drawCircle(accent, radius = 2.6f, center = end)
}

private fun DrawScope.drawCombatTracerVfx(
    cam: Camera3D,
    effect: CombatEffect,
    progress: Float,
    flipped: Boolean
) {
    val (fx, fz) = squareToWorldCenter(effect.from, flipped)
    val (tx, tz) = squareToWorldCenter(effect.to, flipped)
    val startP = cam.project(fx, 0.55f, fz)
    val endP = cam.project(tx, 0.45f, tz)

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

    // Muzzle flash on firing
    if (progress < 0.35f) {
        val flashAlpha = (1f - progress / 0.35f).coerceIn(0f, 1f)
        drawCircle(
            color = OmegaAmber.copy(alpha = flashAlpha * 0.85f),
            radius = 22f * (1f - progress),
            center = Offset(startP.x, startP.y)
        )
    }

    // Glowing projectile tracer
    drawLine(
        color = beamColor,
        start = tailPos,
        end = headPos,
        strokeWidth = if (effect.isCapture) 6f else 3.5f,
        cap = StrokeCap.Round
    )

    // Impact shockwave on capture
    if (effect.isCapture && progress > 0.45f) {
        val impactProgress = ((progress - 0.45f) / 0.55f).coerceIn(0f, 1f)
        val radius = 14f + impactProgress * 46f
        val alpha = (1f - impactProgress).coerceIn(0f, 1f)
        drawCircle(
            color = OmegaAmber.copy(alpha = alpha * 0.9f),
            radius = radius,
            center = Offset(endP.x, endP.y),
            style = Stroke(width = 4f * (1f - impactProgress) + 1f)
        )
        drawCircle(
            color = OmegaCrimson.copy(alpha = alpha * 0.45f),
            radius = radius * 0.6f,
            center = Offset(endP.x, endP.y)
        )
    }
}
