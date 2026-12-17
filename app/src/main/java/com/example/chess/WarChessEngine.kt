package com.example.chess

import kotlin.math.abs

object WarChessEngine {

    fun createInitialState(): GameBoardState {
        val board = MutableList<ChessPiece?>(64) { null }
        val backRank = listOf(
            PieceType.ROOK,
            PieceType.KNIGHT,
            PieceType.BISHOP,
            PieceType.QUEEN,
            PieceType.KING,
            PieceType.BISHOP,
            PieceType.KNIGHT,
            PieceType.ROOK
        )
        for (col in 0..7) {
            board[col] = ChessPiece(backRank[col], PieceColor.OMEGA)
            board[8 + col] = ChessPiece(PieceType.PAWN, PieceColor.OMEGA)
            board[48 + col] = ChessPiece(PieceType.PAWN, PieceColor.ALPHA)
            board[56 + col] = ChessPiece(backRank[col], PieceColor.ALPHA)
        }
        return GameBoardState(board = board)
    }

    fun getLegalMoves(state: GameBoardState): List<ChessMove> {
        if (state.outcome != GameOutcome.ONGOING) return emptyList()
        val pseudo = generatePseudoLegalMoves(state, state.turn)
        return pseudo.filter { move ->
            val next = applyMoveRaw(state, move)
            !isKingInCheck(next.board, state.turn)
        }
    }

    fun getLegalMovesFrom(state: GameBoardState, square: Square): List<ChessMove> {
        val piece = state.board[square.index] ?: return emptyList()
        if (piece.color != state.turn) return emptyList()
        return getLegalMoves(state).filter { it.from == square }
    }

    fun applyMove(state: GameBoardState, move: ChessMove): GameBoardState {
        val nextRaw = applyMoveRaw(state, move)
        val opponent = state.turn.opposite()
        val inCheck = isKingInCheck(nextRaw.board, opponent)
        val opponentMoves = generatePseudoLegalMoves(nextRaw, opponent).filter { candidate ->
            val testBoard = applyMoveRaw(nextRaw, candidate).board
            !isKingInCheck(testBoard, opponent)
        }

        val outcome = when {
            opponentMoves.isEmpty() && inCheck -> {
                if (state.turn == PieceColor.ALPHA) GameOutcome.ALPHA_WIN else GameOutcome.OMEGA_WIN
            }
            opponentMoves.isEmpty() -> GameOutcome.DRAW_STALEMATE
            nextRaw.halfMoveClock >= 100 -> GameOutcome.DRAW_FIFTY_MOVE
            hasInsufficientMaterial(nextRaw.board) -> GameOutcome.DRAW_INSUFFICIENT
            else -> GameOutcome.ONGOING
        }

        return nextRaw.copy(
            isInCheck = inCheck,
            outcome = outcome
        )
    }

    fun findMoveByUci(state: GameBoardState, uci: String): ChessMove? {
        val normalized = uci.trim().lowercase()
        if (normalized.length < 4) return null
        return getLegalMoves(state).firstOrNull { it.toUci().lowercase() == normalized }
            ?: getLegalMoves(state).firstOrNull {
                it.from.toAlgebraic() == normalized.take(2) &&
                    it.to.toAlgebraic() == normalized.substring(2, 4)
            }
    }

    fun toFen(state: GameBoardState): String {
        val sb = StringBuilder()
        for (row in 0..7) {
            var empty = 0
            for (col in 0..7) {
                val piece = state.board[row * 8 + col]
                if (piece == null) {
                    empty++
                } else {
                    if (empty > 0) {
                        sb.append(empty)
                        empty = 0
                    }
                    val c = piece.type.fenChar
                    sb.append(if (piece.color == PieceColor.ALPHA) c.uppercaseChar() else c.lowercaseChar())
                }
            }
            if (empty > 0) sb.append(empty)
            if (row < 7) sb.append('/')
        }

        sb.append(' ')
        sb.append(if (state.turn == PieceColor.ALPHA) 'w' else 'b')
        sb.append(' ')

        val castlingStr = buildString {
            if (state.castling.alphaKingSide) append('K')
            if (state.castling.alphaQueenSide) append('Q')
            if (state.castling.omegaKingSide) append('k')
            if (state.castling.omegaQueenSide) append('q')
        }
        sb.append(castlingStr.ifEmpty { "-" })
        sb.append(' ')
        sb.append(state.enPassantTarget?.toAlgebraic() ?: "-")
        sb.append(' ')
        sb.append(state.halfMoveClock)
        sb.append(' ')
        sb.append(state.fullMoveNumber)
        return sb.toString()
    }

    fun fromFen(fen: String): GameBoardState {
        val parts = fen.trim().split(Regex("\\s+"))
        val board = MutableList<ChessPiece?>(64) { null }
        val ranks = parts.getOrNull(0).orEmpty().split('/')
        for (row in 0..7) {
            val rankStr = ranks.getOrNull(row) ?: continue
            var col = 0
            for (ch in rankStr) {
                if (col > 7) break
                if (ch.isDigit()) {
                    col += ch.digitToInt()
                } else {
                    val color = if (ch.isUpperCase()) PieceColor.ALPHA else PieceColor.OMEGA
                    val type = when (ch.uppercaseChar()) {
                        'P' -> PieceType.PAWN
                        'N' -> PieceType.KNIGHT
                        'B' -> PieceType.BISHOP
                        'R' -> PieceType.ROOK
                        'Q' -> PieceType.QUEEN
                        'K' -> PieceType.KING
                        else -> null
                    }
                    if (type != null) {
                        board[row * 8 + col] = ChessPiece(type, color)
                    }
                    col++
                }
            }
        }
        val turn = if (parts.getOrNull(1) == "b") PieceColor.OMEGA else PieceColor.ALPHA
        val castleStr = parts.getOrNull(2).orEmpty()
        val castling = CastlingRights(
            alphaKingSide = 'K' in castleStr,
            alphaQueenSide = 'Q' in castleStr,
            omegaKingSide = 'k' in castleStr,
            omegaQueenSide = 'q' in castleStr
        )
        val ep = parts.getOrNull(3)?.takeIf { it != "-" }?.let { Square.fromAlgebraic(it) }
        val halfMove = parts.getOrNull(4)?.toIntOrNull() ?: 0
        val fullMove = parts.getOrNull(5)?.toIntOrNull() ?: 1
        val base = GameBoardState(
            board = board,
            turn = turn,
            castling = castling,
            enPassantTarget = ep,
            halfMoveClock = halfMove,
            fullMoveNumber = fullMove
        )
        val inCheck = isKingInCheck(base.board, turn)
        val legal = generatePseudoLegalMoves(base, turn).filter { candidate ->
            !isKingInCheck(applyMoveRaw(base, candidate).board, turn)
        }
        val outcome = when {
            legal.isEmpty() && inCheck -> if (turn == PieceColor.ALPHA) GameOutcome.OMEGA_WIN else GameOutcome.ALPHA_WIN
            legal.isEmpty() -> GameOutcome.DRAW_STALEMATE
            else -> GameOutcome.ONGOING
        }
        return base.copy(isInCheck = inCheck, outcome = outcome)
    }

    private fun applyMoveRaw(state: GameBoardState, move: ChessMove): GameBoardState {
        val nextBoard = state.board.toMutableList()
        nextBoard[move.from.index] = null

        var capturedPiece = move.captured
        if (move.isEnPassant) {
            val capturedPawnSq = Square(move.from.row, move.to.col)
            capturedPiece = nextBoard[capturedPawnSq.index]
            nextBoard[capturedPawnSq.index] = null
        }

        val placedType = move.promotion ?: move.piece.type
        nextBoard[move.to.index] = ChessPiece(placedType, move.piece.color)

        if (move.isCastleKingSide) {
            val rookFrom = Square(move.from.row, 7)
            val rookTo = Square(move.from.row, 5)
            nextBoard[rookTo.index] = nextBoard[rookFrom.index]
            nextBoard[rookFrom.index] = null
        } else if (move.isCastleQueenSide) {
            val rookFrom = Square(move.from.row, 0)
            val rookTo = Square(move.from.row, 3)
            nextBoard[rookTo.index] = nextBoard[rookFrom.index]
            nextBoard[rookFrom.index] = null
        }

        val newCastling = updateCastlingRights(state.castling, move)
        val newEnPassant = if (
            move.piece.type == PieceType.PAWN &&
            abs(move.to.row - move.from.row) == 2
        ) {
            Square((move.from.row + move.to.row) / 2, move.from.col)
        } else {
            null
        }

        val resetClock = move.piece.type == PieceType.PAWN || capturedPiece != null
        val nextHalfMove = if (resetClock) 0 else state.halfMoveClock + 1
        val nextFullMove = if (state.turn == PieceColor.OMEGA) state.fullMoveNumber + 1 else state.fullMoveNumber

        val nextCapturedAlpha = if (capturedPiece != null && state.turn == PieceColor.ALPHA) {
            state.capturedByAlpha + capturedPiece
        } else {
            state.capturedByAlpha
        }
        val nextCapturedOmega = if (capturedPiece != null && state.turn == PieceColor.OMEGA) {
            state.capturedByOmega + capturedPiece
        } else {
            state.capturedByOmega
        }

        return state.copy(
            board = nextBoard,
            turn = state.turn.opposite(),
            castling = newCastling,
            enPassantTarget = newEnPassant,
            halfMoveClock = nextHalfMove,
            fullMoveNumber = nextFullMove,
            moveHistory = state.moveHistory + move,
            capturedByAlpha = nextCapturedAlpha,
            capturedByOmega = nextCapturedOmega
        )
    }

    private fun updateCastlingRights(current: CastlingRights, move: ChessMove): CastlingRights {
        var ak = current.alphaKingSide
        var aq = current.alphaQueenSide
        var ok = current.omegaKingSide
        var oq = current.omegaQueenSide

        if (move.piece.type == PieceType.KING) {
            if (move.piece.color == PieceColor.ALPHA) {
                ak = false; aq = false
            } else {
                ok = false; oq = false
            }
        }
        if (move.from == Square(7, 7) || move.to == Square(7, 7)) ak = false
        if (move.from == Square(7, 0) || move.to == Square(7, 0)) aq = false
        if (move.from == Square(0, 7) || move.to == Square(0, 7)) ok = false
        if (move.from == Square(0, 0) || move.to == Square(0, 0)) oq = false

        return CastlingRights(ak, aq, ok, oq)
    }

    fun isKingInCheck(board: List<ChessPiece?>, kingColor: PieceColor): Boolean {
        var kingIndex = -1
        for (i in 0 until 64) {
            val p = board[i]
            if (p != null && p.color == kingColor && p.type == PieceType.KING) {
                kingIndex = i
                break
            }
        }
        if (kingIndex == -1) return true
        return isSquareAttacked(board, Square.fromIndex(kingIndex), kingColor.opposite())
    }

    fun isSquareAttacked(board: List<ChessPiece?>, square: Square, byColor: PieceColor): Boolean {
        // Pawn attacks
        val pawnSourceRow = if (byColor == PieceColor.ALPHA) square.row + 1 else square.row - 1
        if (pawnSourceRow in 0..7) {
            for (dc in listOf(-1, 1)) {
                val c = square.col + dc
                if (c in 0..7) {
                    val p = board[pawnSourceRow * 8 + c]
                    if (p != null && p.color == byColor && p.type == PieceType.PAWN) return true
                }
            }
        }

        // Knight attacks
        for ((dr, dc) in KNIGHT_OFFSETS) {
            val r = square.row + dr
            val c = square.col + dc
            if (r in 0..7 && c in 0..7) {
                val p = board[r * 8 + c]
                if (p != null && p.color == byColor && p.type == PieceType.KNIGHT) return true
            }
        }

        // King attacks
        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val r = square.row + dr
                val c = square.col + dc
                if (r in 0..7 && c in 0..7) {
                    val p = board[r * 8 + c]
                    if (p != null && p.color == byColor && p.type == PieceType.KING) return true
                }
            }
        }

        // Orthogonal rays (Rook / Queen)
        for ((dr, dc) in ORTHO_DIRS) {
            var r = square.row + dr
            var c = square.col + dc
            while (r in 0..7 && c in 0..7) {
                val p = board[r * 8 + c]
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.ROOK || p.type == PieceType.QUEEN)) {
                        return true
                    }
                    break
                }
                r += dr
                c += dc
            }
        }

        // Diagonal rays (Bishop / Queen)
        for ((dr, dc) in DIAG_DIRS) {
            var r = square.row + dr
            var c = square.col + dc
            while (r in 0..7 && c in 0..7) {
                val p = board[r * 8 + c]
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.BISHOP || p.type == PieceType.QUEEN)) {
                        return true
                    }
                    break
                }
                r += dr
                c += dc
            }
        }

        return false
    }

    private fun generatePseudoLegalMoves(state: GameBoardState, color: PieceColor): List<ChessMove> {
        val moves = ArrayList<ChessMove>(48)
        val board = state.board
        for (idx in 0 until 64) {
            val piece = board[idx] ?: continue
            if (piece.color != color) continue
            val from = Square.fromIndex(idx)
            when (piece.type) {
                PieceType.PAWN -> addPawnMoves(state, from, piece, moves)
                PieceType.KNIGHT -> addKnightMoves(board, from, piece, moves)
                PieceType.BISHOP -> addSlidingMoves(board, from, piece, DIAG_DIRS, moves)
                PieceType.ROOK -> addSlidingMoves(board, from, piece, ORTHO_DIRS, moves)
                PieceType.QUEEN -> {
                    addSlidingMoves(board, from, piece, ORTHO_DIRS, moves)
                    addSlidingMoves(board, from, piece, DIAG_DIRS, moves)
                }
                PieceType.KING -> addKingMoves(state, from, piece, moves)
            }
        }
        return moves
    }

    private fun addPawnMoves(
        state: GameBoardState,
        from: Square,
        piece: ChessPiece,
        out: MutableList<ChessMove>
    ) {
        val dir = if (piece.color == PieceColor.ALPHA) -1 else 1
        val startRow = if (piece.color == PieceColor.ALPHA) 6 else 1
        val promoRow = if (piece.color == PieceColor.ALPHA) 0 else 7
        val oneStepRow = from.row + dir

        if (oneStepRow in 0..7) {
            val oneSq = Square(oneStepRow, from.col)
            if (state.board[oneSq.index] == null) {
                if (oneStepRow == promoRow) {
                    addPromotionMoves(from, oneSq, piece, null, out)
                } else {
                    out.add(ChessMove(from, oneSq, piece))
                    if (from.row == startRow) {
                        val twoSq = Square(from.row + dir * 2, from.col)
                        if (state.board[twoSq.index] == null) {
                            out.add(ChessMove(from, twoSq, piece))
                        }
                    }
                }
            }

            for (dc in listOf(-1, 1)) {
                val nc = from.col + dc
                if (nc in 0..7) {
                    val targetSq = Square(oneStepRow, nc)
                    val targetPiece = state.board[targetSq.index]
                    if (targetPiece != null && targetPiece.color != piece.color) {
                        if (oneStepRow == promoRow) {
                            addPromotionMoves(from, targetSq, piece, targetPiece, out)
                        } else {
                            out.add(ChessMove(from, targetSq, piece, captured = targetPiece))
                        }
                    } else if (state.enPassantTarget == targetSq) {
                        val epCaptured = state.board[from.row * 8 + nc]
                        if (epCaptured != null && epCaptured.color != piece.color && epCaptured.type == PieceType.PAWN) {
                            out.add(
                                ChessMove(
                                    from = from,
                                    to = targetSq,
                                    piece = piece,
                                    captured = epCaptured,
                                    isEnPassant = true
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    private fun addPromotionMoves(
        from: Square,
        to: Square,
        piece: ChessPiece,
        captured: ChessPiece?,
        out: MutableList<ChessMove>
    ) {
        for (promo in listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)) {
            out.add(ChessMove(from, to, piece, captured = captured, promotion = promo))
        }
    }

    private fun addKnightMoves(
        board: List<ChessPiece?>,
        from: Square,
        piece: ChessPiece,
        out: MutableList<ChessMove>
    ) {
        for ((dr, dc) in KNIGHT_OFFSETS) {
            val r = from.row + dr
            val c = from.col + dc
            if (r in 0..7 && c in 0..7) {
                val targetSq = Square(r, c)
                val target = board[targetSq.index]
                if (target == null || target.color != piece.color) {
                    out.add(ChessMove(from, targetSq, piece, captured = target))
                }
            }
        }
    }

    private fun addSlidingMoves(
        board: List<ChessPiece?>,
        from: Square,
        piece: ChessPiece,
        dirs: List<Pair<Int, Int>>,
        out: MutableList<ChessMove>
    ) {
        for ((dr, dc) in dirs) {
            var r = from.row + dr
            var c = from.col + dc
            while (r in 0..7 && c in 0..7) {
                val targetSq = Square(r, c)
                val target = board[targetSq.index]
                if (target == null) {
                    out.add(ChessMove(from, targetSq, piece))
                } else {
                    if (target.color != piece.color) {
                        out.add(ChessMove(from, targetSq, piece, captured = target))
                    }
                    break
                }
                r += dr
                c += dc
            }
        }
    }

    private fun addKingMoves(
        state: GameBoardState,
        from: Square,
        piece: ChessPiece,
        out: MutableList<ChessMove>
    ) {
        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val r = from.row + dr
                val c = from.col + dc
                if (r in 0..7 && c in 0..7) {
                    val targetSq = Square(r, c)
                    val target = state.board[targetSq.index]
                    if (target == null || target.color != piece.color) {
                        out.add(ChessMove(from, targetSq, piece, captured = target))
                    }
                }
            }
        }

        val homeRow = if (piece.color == PieceColor.ALPHA) 7 else 0
        if (from == Square(homeRow, 4) && !isKingInCheck(state.board, piece.color)) {
            val enemy = piece.color.opposite()
            val canKingSide = if (piece.color == PieceColor.ALPHA) state.castling.alphaKingSide else state.castling.omegaKingSide
            val canQueenSide = if (piece.color == PieceColor.ALPHA) state.castling.alphaQueenSide else state.castling.omegaQueenSide

            if (canKingSide) {
                val rook = state.board[homeRow * 8 + 7]
                if (rook?.type == PieceType.ROOK && rook.color == piece.color &&
                    state.board[homeRow * 8 + 5] == null &&
                    state.board[homeRow * 8 + 6] == null &&
                    !isSquareAttacked(state.board, Square(homeRow, 5), enemy) &&
                    !isSquareAttacked(state.board, Square(homeRow, 6), enemy)
                ) {
                    out.add(
                        ChessMove(
                            from = from,
                            to = Square(homeRow, 6),
                            piece = piece,
                            isCastleKingSide = true
                        )
                    )
                }
            }

            if (canQueenSide) {
                val rook = state.board[homeRow * 8 + 0]
                if (rook?.type == PieceType.ROOK && rook.color == piece.color &&
                    state.board[homeRow * 8 + 1] == null &&
                    state.board[homeRow * 8 + 2] == null &&
                    state.board[homeRow * 8 + 3] == null &&
                    !isSquareAttacked(state.board, Square(homeRow, 3), enemy) &&
                    !isSquareAttacked(state.board, Square(homeRow, 2), enemy)
                ) {
                    out.add(
                        ChessMove(
                            from = from,
                            to = Square(homeRow, 2),
                            piece = piece,
                            isCastleQueenSide = true
                        )
                    )
                }
            }
        }
    }

    private fun hasInsufficientMaterial(board: List<ChessPiece?>): Boolean {
        val minors = mutableListOf<PieceType>()
        for (p in board) {
            if (p == null || p.type == PieceType.KING) continue
            if (p.type == PieceType.PAWN || p.type == PieceType.ROOK || p.type == PieceType.QUEEN) {
                return false
            }
            minors.add(p.type)
        }
        return minors.size <= 1
    }

    private val KNIGHT_OFFSETS = listOf(
        -2 to -1, -2 to 1, -1 to -2, -1 to 2,
        1 to -2, 1 to 2, 2 to -1, 2 to 1
    )
    private val ORTHO_DIRS = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
    private val DIAG_DIRS = listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1)
}
