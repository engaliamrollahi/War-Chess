package com.example.ui.board

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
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
import com.example.chess.BattleEnvironment
import com.example.chess.BoardTheme
import com.example.chess.ChessMove
import com.example.chess.ChessPiece
import com.example.chess.CombatEffect
import com.example.chess.DomainLockState
import com.example.chess.FactionColorPreset
import com.example.chess.FactionCustomization
import com.example.chess.GameBoardState
import com.example.chess.MilitaryArsenalCatalog
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.ResolvedBattleEnvironment
import com.example.chess.Square
import com.example.chess.UnitCategory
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

fun unitCategoryDrawableRes(
    category: UnitCategory,
    piece: ChessPiece,
    is3d: Boolean
): Int = when (category) {
    UnitCategory.INFANTRY -> if (is3d) piece3dDrawableRes(piece) else piece2dDrawableRes(piece)
    UnitCategory.ARMORED -> R.drawable.unit_veh_armored
    UnitCategory.HELICOPTER -> R.drawable.unit_veh_heli
    UnitCategory.AIRCRAFT -> R.drawable.unit_veh_aircraft
    UnitCategory.SHIP -> R.drawable.unit_veh_ship
}

fun PieceType.chessGlyph(): String = when (this) {
    PieceType.KING -> "♔"
    PieceType.QUEEN -> "♕"
    PieceType.ROOK -> "♖"
    PieceType.BISHOP -> "♗"
    PieceType.KNIGHT -> "♘"
    PieceType.PAWN -> "♙"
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

@Composable
private fun rememberVehicleSpriteMap(): Map<UnitCategory, ImageBitmap> {
    val armored = ImageBitmap.imageResource(R.drawable.unit_veh_armored)
    val heli = ImageBitmap.imageResource(R.drawable.unit_veh_heli)
    val aircraft = ImageBitmap.imageResource(R.drawable.unit_veh_aircraft)
    val ship = ImageBitmap.imageResource(R.drawable.unit_veh_ship)
    return remember {
        mapOf(
            UnitCategory.ARMORED to armored,
            UnitCategory.HELICOPTER to heli,
            UnitCategory.AIRCRAFT to aircraft,
            UnitCategory.SHIP to ship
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
    boardTheme: BoardTheme = BoardTheme.CLASSIC_GREEN,
    alphaLoadout: FactionCustomization = FactionCustomization(FactionColorPreset.BLUE),
    omegaLoadout: FactionCustomization = FactionCustomization(FactionColorPreset.RED),
    resolvedEnvironment: ResolvedBattleEnvironment = ResolvedBattleEnvironment(
        environment = BattleEnvironment.DESERT,
        domainLock = DomainLockState.GROUND,
        lockReason = null
    )
) {
    val infantrySprites = remember3dSpriteMap()
    val vehicleSprites = rememberVehicleSpriteMap()

    val desertBg = ImageBitmap.imageResource(R.drawable.bg_arena_3d)
    val forestBg = ImageBitmap.imageResource(R.drawable.bg_forest_3d)
    val skyForestBg = ImageBitmap.imageResource(R.drawable.bg_sky_forest_3d)
    val beachBg = ImageBitmap.imageResource(R.drawable.bg_beach_3d)
    val seaBg = ImageBitmap.imageResource(R.drawable.bg_sea_3d)

    val activeBackdrop = when {
        resolvedEnvironment.domainLock == DomainLockState.SEA_LOCKED ||
            resolvedEnvironment.environment == BattleEnvironment.SEA -> seaBg
        resolvedEnvironment.domainLock == DomainLockState.HIGH_ALTITUDE_AIR &&
            resolvedEnvironment.environment == BattleEnvironment.FOREST -> skyForestBg
        resolvedEnvironment.environment == BattleEnvironment.FOREST -> forestBg
        resolvedEnvironment.environment == BattleEnvironment.BEACH -> beachBg
        else -> desertBg
    }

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
    val alphaPrimary = alphaLoadout.colorPreset.primaryColor()
    val alphaAccent = alphaLoadout.colorPreset.accentColor()
    val omegaPrimary = omegaLoadout.colorPreset.primaryColor()
    val omegaAccent = omegaLoadout.colorPreset.accentColor()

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
            // 1. Environment Battlefield Backdrop (Desert / Forest / Beach / Sea / High-Altitude Air)
            val bgScale = maxOf(size.width / activeBackdrop.width, size.height / activeBackdrop.height)
            val drawnW = (activeBackdrop.width * bgScale).roundToInt()
            val drawnH = (activeBackdrop.height * bgScale).roundToInt()
            val offX = ((size.width - drawnW) * 0.5f).roundToInt()
            val offY = ((size.height - drawnH) * 0.35f).roundToInt()
            drawImage(
                image = activeBackdrop,
                dstOffset = IntOffset(offX, offY),
                dstSize = IntSize(drawnW, drawnH)
            )

            // High-altitude atmospheric sky & drifting cloud cover when flying above Desert / Beach / Forest
            if (resolvedEnvironment.domainLock == DomainLockState.HIGH_ALTITUDE_AIR) {
                drawHighAltitudeCloudsOverlay(
                    isDedicatedSkyCanopy = resolvedEnvironment.environment == BattleEnvironment.FOREST,
                    pulse = pulse
                )
            } else if (resolvedEnvironment.domainLock == DomainLockState.SEA_LOCKED) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0x2804243D),
                            Color(0x16073B5E),
                            Color(0x55031729)
                        )
                    )
                )
            } else {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0x22080D17),
                            Color(0x11080D17),
                            Color(0x66080D17)
                        )
                    )
                )
            }

            val cam = Camera3D(size.width, size.height, cameraTiltDegrees)
            drawStoneBoardBase3D(cam, resolvedEnvironment.domainLock)
            drawStoneTiles3D(
                cam = cam,
                boardState = boardState,
                selectedSquare = selectedSquare,
                legalTargets = legalTargets,
                lastMove = lastMove,
                flipped = flipped,
                pulse = pulse,
                boardTheme = boardTheme,
                domainLock = resolvedEnvironment.domainLock,
                alphaAccent = alphaAccent
            )

            // Depth-sort 3D soldiers, armored vehicles, helicopters, jets & ships back-to-front
            data class RenderUnit(
                val square: Square,
                val piece: ChessPiece,
                val wx: Float,
                val wz: Float,
                val depth: Float,
                val category: UnitCategory,
                val factionPrimary: Color,
                val factionAccent: Color
            )

            val units = buildList {
                for (idx in 0 until 64) {
                    val piece = boardState.board[idx] ?: continue
                    val sq = Square.fromIndex(idx)
                    val (wx, wz) = squareToWorldCenter(sq, flipped)
                    val projected = cam.project(wx, 0f, wz)
                    val loadout = if (piece.color == PieceColor.ALPHA) alphaLoadout else omegaLoadout
                    val cat = loadout.effectiveCategoryFor(piece.type, MilitaryArsenalCatalog.allUnits)
                    val pColor = if (piece.color == PieceColor.ALPHA) alphaPrimary else omegaPrimary
                    val aColor = if (piece.color == PieceColor.ALPHA) alphaAccent else omegaAccent
                    add(RenderUnit(sq, piece, wx, wz, projected.depth, cat, pColor, aColor))
                }
            }.sortedByDescending { it.depth }

            for (unit in units) {
                val isSelected = unit.square == selectedSquare
                val isKingInCheck = boardState.isInCheck &&
                    unit.piece.type == PieceType.KING &&
                    unit.piece.color == boardState.turn

                val sprite = if (unit.category == UnitCategory.INFANTRY) {
                    infantrySprites[unit.piece.color to unit.piece.type]
                } else {
                    vehicleSprites[unit.category]
                } ?: continue

                val isAirUnit = unit.category == UnitCategory.AIRCRAFT ||
                    unit.category == UnitCategory.HELICOPTER
                val hoverBob = if (isAirUnit) 0.36f + (pulse - 0.8f) * 0.14f else 0f
                val lift = (if (isSelected) 0.16f else 0f) + hoverBob

                val baseP = cam.project(unit.wx, lift, unit.wz)
                val heightRef = when (unit.category) {
                    UnitCategory.INFANTRY -> when (unit.piece.type) {
                        PieceType.KING, PieceType.QUEEN -> 1.72f
                        PieceType.ROOK, PieceType.BISHOP -> 1.56f
                        PieceType.KNIGHT -> 1.52f
                        PieceType.PAWN -> 1.38f
                    }
                    UnitCategory.ARMORED -> 1.18f
                    UnitCategory.HELICOPTER -> 1.24f
                    UnitCategory.AIRCRAFT -> 1.22f
                    UnitCategory.SHIP -> 1.28f
                }
                val topP = cam.project(unit.wx, lift + heightRef, unit.wz)
                val shadowP = cam.project(unit.wx + 0.08f, 0.01f, unit.wz - 0.06f)

                val drawH = (baseP.y - topP.y).coerceAtLeast(24f)
                val drawW = drawH * (sprite.width.toFloat() / sprite.height.toFloat())

                // Ground / Cloud / Water shadow on deck
                drawOval(
                    color = Color.Black.copy(alpha = if (isAirUnit) 0.28f else if (isSelected) 0.62f else 0.46f),
                    topLeft = Offset(shadowP.x - drawW * 0.28f, shadowP.y - drawW * 0.11f),
                    size = Size(drawW * 0.56f, drawW * 0.22f)
                )

                // Sea-wake shimmer beneath ships
                if (unit.category == UnitCategory.SHIP) {
                    drawOval(
                        color = Color(0x88B3E5FC).copy(alpha = 0.55f * pulse),
                        topLeft = Offset(baseP.x - drawW * 0.34f, baseP.y - drawW * 0.12f),
                        size = Size(drawW * 0.68f, drawW * 0.24f),
                        style = Stroke(width = 2.2f)
                    )
                }

                // Always draw faction-colored tactical identification ring around base
                val ringColor = when {
                    isKingInCheck -> OmegaCrimson
                    isSelected -> unit.factionAccent
                    else -> unit.factionPrimary
                }
                drawOval(
                    color = ringColor.copy(alpha = if (isSelected || isKingInCheck) 0.95f * pulse else 0.72f),
                    topLeft = Offset(baseP.x - drawW * 0.30f, baseP.y - drawW * 0.11f),
                    size = Size(drawW * 0.60f, drawW * 0.22f),
                    style = Stroke(width = if (isSelected || isKingInCheck) 3.4f else 2.2f)
                )

                // Subtle faction tint overlay for shared armored/air/ship models so custom side colors pop clearly
                val tintFilter = if (unit.category != UnitCategory.INFANTRY) {
                    ColorFilter.tint(unit.factionPrimary.copy(alpha = 0.24f), BlendMode.SrcAtop)
                } else {
                    null
                }

                drawImage(
                    image = sprite,
                    dstOffset = IntOffset(
                        (baseP.x - drawW * 0.5f).roundToInt(),
                        (baseP.y - drawH * 0.94f).roundToInt()
                    ),
                    dstSize = IntSize(drawW.roundToInt(), drawH.roundToInt()),
                    colorFilter = tintFilter
                )

                // Faction color indicator dot near unit crown so vehicle/air/ship sides are unmistakable
                if (unit.category != UnitCategory.INFANTRY) {
                    val dotRadius = (drawW * 0.10f).coerceIn(5f, 10f)
                    val dotCenter = Offset(baseP.x + drawW * 0.24f, baseP.y - drawH * 0.72f)
                    drawCircle(
                        color = unit.factionPrimary,
                        radius = dotRadius,
                        center = dotCenter
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.9f),
                        radius = dotRadius,
                        center = dotCenter,
                        style = Stroke(width = 1.6f)
                    )
                }
            }

            if (combatEffect != null && combatVfxEnabled && effectProgress.value < 1f) {
                val beamColor = if (combatEffect.attacker.color == PieceColor.ALPHA) alphaAccent else omegaAccent
                drawCombatTracerVfx(
                    cam = cam,
                    effect = combatEffect,
                    progress = effectProgress.value,
                    flipped = flipped,
                    beamColor = beamColor
                )
            }
        }

        // Domain badge top-left when Sea or High-Altitude Air lock is active
        if (resolvedEnvironment.domainLock != DomainLockState.GROUND) {
            val badgeLabel = when (resolvedEnvironment.domainLock) {
                DomainLockState.SEA_LOCKED -> "ناوگان دریایی • دریا قفل شد"
                DomainLockState.HIGH_ALTITUDE_AIR -> "ارتفاع بالا • فراز ${resolvedEnvironment.environment.persianLabel}"
                DomainLockState.GROUND -> ""
            }
            Text(
                text = badgeLabel,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xCC0D1B2A))
                    .border(1.dp, Color(0x9938BDF8), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        // Compact Top-Right Tactical 2D Mini-Map Overlay with customized side colors
        TacticalMiniMap(
            boardState = boardState,
            selectedSquare = selectedSquare,
            flipped = flipped,
            alphaDotColor = alphaPrimary,
            omegaDotColor = omegaPrimary,
            selectionColor = alphaAccent,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
        )
    }
}

private fun DrawScope.drawHighAltitudeCloudsOverlay(
    isDedicatedSkyCanopy: Boolean,
    pulse: Float
) {
    if (!isDedicatedSkyCanopy) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xBB163A5F),
                    Color(0x773A6EA5),
                    Color(0x448ECAE6)
                )
            )
        )
    } else {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0x440B2545),
                    Color(0x18134074),
                    Color(0x330B2545)
                )
            )
        )
    }

    // Soft drifting cloud silhouettes at high altitude
    val cloudAlpha = if (isDedicatedSkyCanopy) 0.20f else 0.34f
    val drift = (pulse - 0.6f) * size.width * 0.04f
    drawOval(
        color = Color.White.copy(alpha = cloudAlpha),
        topLeft = Offset(size.width * 0.06f + drift, size.height * 0.14f),
        size = Size(size.width * 0.34f, size.height * 0.11f)
    )
    drawOval(
        color = Color.White.copy(alpha = cloudAlpha * 0.85f),
        topLeft = Offset(size.width * 0.56f - drift, size.height * 0.20f),
        size = Size(size.width * 0.38f, size.height * 0.12f)
    )
    drawOval(
        color = Color.White.copy(alpha = cloudAlpha * 0.65f),
        topLeft = Offset(size.width * 0.22f + drift * 0.6f, size.height * 0.33f),
        size = Size(size.width * 0.44f, size.height * 0.09f)
    )
}

@Composable
private fun TacticalMiniMap(
    boardState: GameBoardState,
    selectedSquare: Square?,
    flipped: Boolean,
    alphaDotColor: Color,
    omegaDotColor: Color,
    selectionColor: Color,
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
                    sq == selectedSquare -> selectionColor.copy(alpha = 0.7f)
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
                    val dotColor = if (piece.color == PieceColor.ALPHA) alphaDotColor else omegaDotColor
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
    boardTheme: BoardTheme = BoardTheme.CLASSIC_GREEN,
    alphaLoadout: FactionCustomization = FactionCustomization(FactionColorPreset.BLUE),
    omegaLoadout: FactionCustomization = FactionCustomization(FactionColorPreset.RED),
    resolvedEnvironment: ResolvedBattleEnvironment = ResolvedBattleEnvironment(
        environment = BattleEnvironment.DESERT,
        domainLock = DomainLockState.GROUND,
        lockReason = null
    )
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

    val envBorderColor = when (resolvedEnvironment.domainLock) {
        DomainLockState.SEA_LOCKED -> Color(0xFF0284C7)
        DomainLockState.HIGH_ALTITUDE_AIR -> Color(0xFF38BDF8)
        DomainLockState.GROUND -> when (resolvedEnvironment.environment) {
            BattleEnvironment.FOREST -> Color(0xFF4F772D)
            BattleEnvironment.BEACH -> Color(0xFFD4A373)
            BattleEnvironment.SEA -> Color(0xFF0284C7)
            BattleEnvironment.DESERT -> Color(boardTheme.borderHex)
        }
    }

    val lightTileColor = when (resolvedEnvironment.domainLock) {
        DomainLockState.SEA_LOCKED -> Color(0xFF90C2D8)
        DomainLockState.HIGH_ALTITUDE_AIR -> Color(boardTheme.lightTileHex).copy(alpha = 0.84f)
        DomainLockState.GROUND -> Color(boardTheme.lightTileHex)
    }
    val darkTileColor = when (resolvedEnvironment.domainLock) {
        DomainLockState.SEA_LOCKED -> Color(0xFF1F4E6E)
        DomainLockState.HIGH_ALTITUDE_AIR -> Color(boardTheme.darkTileHex).copy(alpha = 0.84f)
        DomainLockState.GROUND -> Color(boardTheme.darkTileHex)
    }
    val highlightTileColor = Color(boardTheme.highlightHex)
    val alphaPrimary = alphaLoadout.colorPreset.primaryColor()
    val alphaAccent = alphaLoadout.colorPreset.accentColor()
    val omegaPrimary = omegaLoadout.colorPreset.primaryColor()
    val omegaAccent = omegaLoadout.colorPreset.accentColor()

    val envBgRes = when {
        resolvedEnvironment.domainLock == DomainLockState.SEA_LOCKED -> R.drawable.bg_sea_3d
        resolvedEnvironment.domainLock == DomainLockState.HIGH_ALTITUDE_AIR &&
            resolvedEnvironment.environment == BattleEnvironment.FOREST -> R.drawable.bg_sky_forest_3d
        resolvedEnvironment.environment == BattleEnvironment.FOREST -> R.drawable.bg_forest_3d
        resolvedEnvironment.environment == BattleEnvironment.BEACH -> R.drawable.bg_beach_3d
        resolvedEnvironment.environment == BattleEnvironment.SEA -> R.drawable.bg_sea_3d
        else -> R.drawable.bg_arena_3d
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(10.dp))
            .border(2.5.dp, envBorderColor, RoundedCornerShape(10.dp))
            .semantics { contentDescription = contentDescriptionText }
    ) {
        val boardPx = constraints.maxWidth.toFloat()
        val cellPx = boardPx / 8f

        // Subtle battlefield backdrop visible under translucent air/sea boards
        Image(
            painter = painterResource(id = envBgRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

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
                            isSelected -> alphaPrimary.copy(alpha = 0.65f)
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
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                if ((row * 7 + col * 3) % 3 == 0) {
                                    drawLine(
                                        color = Color.Black.copy(alpha = 0.06f),
                                        start = Offset(size.width * 0.15f, size.height * 0.25f),
                                        end = Offset(size.width * 0.72f, size.height * 0.68f),
                                        strokeWidth = 1f
                                    )
                                }
                            }

                            if (visCol == 0) {
                                val rankText = if (flipped) (row + 1).toString() else (8 - row).toString()
                                Text(
                                    text = rankText,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isLight) Color(0xFF283226) else Color(0xFFE7ECE0),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(start = 2.dp, top = 1.dp)
                                )
                            }

                            if (visRow == 7) {
                                val fileChar = if (flipped) ('h' - col) else ('a' + col)
                                Text(
                                    text = fileChar.toString(),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isLight) Color(0xFF283226) else Color(0xFFE7ECE0),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(end = 2.dp, bottom = 1.dp)
                                )
                            }

                            if (piece != null) {
                                val loadout = if (piece.color == PieceColor.ALPHA) alphaLoadout else omegaLoadout
                                val cat = loadout.effectiveCategoryFor(piece.type, MilitaryArsenalCatalog.allUnits)
                                val pColor = if (piece.color == PieceColor.ALPHA) alphaPrimary else omegaPrimary
                                val drawable = unitCategoryDrawableRes(cat, piece, is3d = false)

                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    // Faction color base halo
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize(0.86f)
                                            .clip(CircleShape)
                                            .background(pColor.copy(alpha = 0.28f))
                                            .border(1.4.dp, pColor, CircleShape)
                                    )
                                    Image(
                                        painter = painterResource(id = drawable),
                                        contentDescription = "${piece.type.persianName} ${if (piece.color == PieceColor.ALPHA) "آلفا" else "امگا"}",
                                        contentScale = ContentScale.Fit,
                                        colorFilter = if (cat != UnitCategory.INFANTRY) {
                                            ColorFilter.tint(pColor.copy(alpha = 0.20f), BlendMode.SrcAtop)
                                        } else {
                                            null
                                        },
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(2.dp)
                                    )
                                    if (cat != UnitCategory.INFANTRY) {
                                        Text(
                                            text = piece.type.chessGlyph(),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .clip(CircleShape)
                                                .background(pColor.copy(alpha = 0.92f))
                                                .padding(horizontal = 3.dp)
                                        )
                                    }
                                }
                            }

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
                val color = if (combatEffect.attacker.color == PieceColor.ALPHA) alphaAccent else omegaAccent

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
    modifier: Modifier = Modifier,
    category: UnitCategory = UnitCategory.INFANTRY
) {
    val piece = ChessPiece(pieceType, color)
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = unitCategoryDrawableRes(category, piece, is3d = true)),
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

private fun DrawScope.drawStoneBoardBase3D(
    cam: Camera3D,
    domainLock: DomainLockState
) {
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
    drawPath(
        shadowPath,
        color = Color.Black.copy(alpha = if (domainLock == DomainLockState.HIGH_ALTITUDE_AIR) 0.20f else 0.45f)
    )

    val frontFace = Path().apply {
        moveTo(topCorners[3].x, topCorners[3].y)
        lineTo(topCorners[2].x, topCorners[2].y)
        lineTo(botCorners[2].x, botCorners[2].y)
        lineTo(botCorners[3].x, botCorners[3].y)
        close()
    }
    val bevelGradient = when (domainLock) {
        DomainLockState.SEA_LOCKED -> listOf(Color(0xFF154E73), Color(0xFF07253B))
        DomainLockState.HIGH_ALTITUDE_AIR -> listOf(Color(0x9938BDF8), Color(0x660EA5E9))
        DomainLockState.GROUND -> listOf(Color(0xFF4A4235), Color(0xFF211C16))
    }
    drawPath(frontFace, brush = Brush.verticalGradient(bevelGradient))

    val deck = Path().apply {
        moveTo(topCorners[0].x, topCorners[0].y)
        lineTo(topCorners[1].x, topCorners[1].y)
        lineTo(topCorners[2].x, topCorners[2].y)
        lineTo(topCorners[3].x, topCorners[3].y)
        close()
    }
    val deckFill = when (domainLock) {
        DomainLockState.SEA_LOCKED -> Color(0xCC0A2E47)
        DomainLockState.HIGH_ALTITUDE_AIR -> Color(0x660B2545)
        DomainLockState.GROUND -> Color(0xFF2A2520)
    }
    val borderStroke = when (domainLock) {
        DomainLockState.SEA_LOCKED -> Color(0xFF38BDF8)
        DomainLockState.HIGH_ALTITUDE_AIR -> Color(0xFF7DD3FC)
        DomainLockState.GROUND -> Color(0xFFB59B62)
    }
    drawPath(deck, color = deckFill)
    drawPath(deck, color = borderStroke.copy(alpha = 0.72f), style = Stroke(width = 2.5f))
}

private fun DrawScope.drawStoneTiles3D(
    cam: Camera3D,
    boardState: GameBoardState,
    selectedSquare: Square?,
    legalTargets: Map<Square, ChessMove>,
    lastMove: ChessMove?,
    flipped: Boolean,
    pulse: Float,
    boardTheme: BoardTheme,
    domainLock: DomainLockState,
    alphaAccent: Color
) {
    val themeLight = when (domainLock) {
        DomainLockState.SEA_LOCKED -> Color(0xFF64A6BD)
        DomainLockState.HIGH_ALTITUDE_AIR -> Color(boardTheme.lightTileHex)
        DomainLockState.GROUND -> Color(boardTheme.lightTileHex)
    }
    val themeDark = when (domainLock) {
        DomainLockState.SEA_LOCKED -> Color(0xFF154261)
        DomainLockState.HIGH_ALTITUDE_AIR -> Color(boardTheme.darkTileHex)
        DomainLockState.GROUND -> Color(boardTheme.darkTileHex)
    }
    val themeHighlight = Color(boardTheme.highlightHex)
    val tileAlphaLight = if (domainLock == DomainLockState.HIGH_ALTITUDE_AIR) 0.56f else 0.90f
    val tileAlphaDark = if (domainLock == DomainLockState.HIGH_ALTITUDE_AIR) 0.62f else 0.92f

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
                isSelected -> alphaAccent.copy(alpha = 0.72f)
                isLastMove -> themeHighlight.copy(alpha = 0.72f)
                isLight -> themeLight.copy(alpha = tileAlphaLight)
                else -> themeDark.copy(alpha = tileAlphaDark)
            }
            drawPath(path, color = baseColor)
            drawPath(
                path,
                color = if (isSelected) alphaAccent else Color(0xFF1F242D).copy(alpha = 0.55f),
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
    flipped: Boolean,
    beamColor: Color
) {
    val (fx, fz) = squareToWorldCenter(effect.from, flipped)
    val (tx, tz) = squareToWorldCenter(effect.to, flipped)
    val startP = cam.project(fx, 0.72f, fz)
    val endP = cam.project(tx, 0.55f, tz)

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
