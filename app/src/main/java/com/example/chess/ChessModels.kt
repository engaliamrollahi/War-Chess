package com.example.chess

enum class PieceColor {
    ALPHA, // White / Player Allied Forces (Cyan)
    OMEGA; // Black / Opponent Legion (Crimson)

    fun opposite(): PieceColor = if (this == ALPHA) OMEGA else ALPHA
}

enum class PieceType(
    val fenChar: Char,
    val baseValue: Int,
    val persianName: String,
    val unitTitle: String,
    val weaponName: String,
    val weaponSummary: String
) {
    PAWN(
        fenChar = 'P',
        baseValue = 100,
        persianName = "سرباز",
        unitTitle = "پیاده‌نظام تهاجمی",
        weaponName = "تفنگ تهاجمی M4A1",
        weaponSummary = "واحد خط مقدم مسلح به کارابین تاکتیکی و کلاه زرهی"
    ),
    KNIGHT(
        fenChar = 'N',
        baseValue = 320,
        persianName = "اسب",
        unitTitle = "تک‌تیرانداز پیشرو",
        weaponName = "اسنایپر دوربرد Barrett",
        weaponSummary = "نفوذگر با قابلیت جهش از موانع و هدف‌گیری لیزری"
    ),
    BISHOP(
        fenChar = 'B',
        baseValue = 330,
        persianName = "فیل",
        unitTitle = "اپراتور پهپاد و لیزر",
        weaponName = "سلاح پلاسمای Railgun",
        weaponSummary = "پشتیبانی مورب با پهپاد شناسایی و شلیک لیزری"
    ),
    ROOK(
        fenChar = 'R',
        baseValue = 500,
        persianName = "رخ",
        unitTitle = "واحد ضدزره سنگین",
        weaponName = "موشک‌انداز RPG-29",
        weaponSummary = "آتش خطی پرقدرت با زره سنگین و راکت‌انداز دوشی"
    ),
    QUEEN(
        fenChar = 'Q',
        baseValue = 900,
        persianName = "وزیر",
        unitTitle = "کماندوی ویژه سایبری",
        weaponName = "دو قبضه مسلسل MP7 + پالس",
        weaponSummary = "قدرتمندترین نیروی میدان با تحرک همه‌جهته"
    ),
    KING(
        fenChar = 'K',
        baseValue = 20000,
        persianName = "شاه",
        unitTitle = "فرمانده کل میدان",
        weaponName = "تپانچه تاکتیکی + پنل هولوگرام",
        weaponSummary = "مرکز فرماندهی ارتش؛ حفاظت از او شرط پیروزی است"
    )
}

data class ChessPiece(
    val type: PieceType,
    val color: PieceColor
)

data class Square(val row: Int, val col: Int) {
    val index: Int get() = row * 8 + col

    fun isValid(): Boolean = row in 0..7 && col in 0..7

    fun toAlgebraic(): String = "${'a' + col}${8 - row}"

    companion object {
        fun fromIndex(index: Int): Square = Square(index / 8, index % 8)

        fun fromAlgebraic(notation: String): Square? {
            if (notation.length != 2) return null
            val col = notation[0].lowercaseChar() - 'a'
            val rank = notation[1].digitToIntOrNull() ?: return null
            val row = 8 - rank
            val sq = Square(row, col)
            return if (sq.isValid()) sq else null
        }
    }
}

data class CastlingRights(
    val alphaKingSide: Boolean = true,
    val alphaQueenSide: Boolean = true,
    val omegaKingSide: Boolean = true,
    val omegaQueenSide: Boolean = true
)

data class ChessMove(
    val from: Square,
    val to: Square,
    val piece: ChessPiece,
    val captured: ChessPiece? = null,
    val promotion: PieceType? = null,
    val isCastleKingSide: Boolean = false,
    val isCastleQueenSide: Boolean = false,
    val isEnPassant: Boolean = false
) {
    fun toUci(): String {
        val promo = when (promotion) {
            PieceType.QUEEN -> "q"
            PieceType.ROOK -> "r"
            PieceType.BISHOP -> "b"
            PieceType.KNIGHT -> "n"
            else -> ""
        }
        return "${from.toAlgebraic()}${to.toAlgebraic()}$promo"
    }

    fun toTacticalNotation(): String {
        val action = if (captured != null || isEnPassant) "×" else "→"
        val promoSuffix = promotion?.let { "=${it.fenChar}" } ?: ""
        return when {
            isCastleKingSide -> "O-O (قلعه کوچک)"
            isCastleQueenSide -> "O-O-O (قلعه بزرگ)"
            else -> "${piece.type.persianName} ${from.toAlgebraic()}$action${to.toAlgebraic()}$promoSuffix"
        }
    }
}

enum class GameMode(val persianLabel: String, val firestoreValue: String) {
    OFFLINE_AI("هوش مصنوعی آفلاین", "OFFLINE_AI"),
    GEMINI_AI("هوش مصنوعی جمنای", "GEMINI_AI"),
    LOCAL_PVP("دونفره آفلاین", "LOCAL_PVP");

    companion object {
        fun fromFirestore(raw: String?): GameMode =
            entries.firstOrNull { it.firestoreValue == raw } ?: OFFLINE_AI
    }
}

enum class BoardViewMode(val persianLabel: String, val shortLabel: String) {
    VIEW_3D("میدان سه‌بعدی", "3D"),
    VIEW_2D("صفحه دوبعدی", "2D");

    companion object {
        fun fromStorage(raw: String?): BoardViewMode =
            entries.firstOrNull { it.name == raw } ?: VIEW_3D
    }
}

enum class TimeControlMode(
    val persianLabel: String,
    val englishBadge: String,
    val initialSeconds: Int
) {
    NO_LIMIT("بدون زمان", "آزاد", 0),
    RAPID("سریع (۱۰ دقیقه)", "Rapid", 600),
    BLITZ("برق‌آسا (۳ دقیقه)", "Blitz", 180),
    BULLET("گلوله (۱ دقیقه)", "Bullet", 60);

    companion object {
        fun fromStorage(raw: String?): TimeControlMode =
            entries.firstOrNull { it.name == raw } ?: NO_LIMIT
    }
}

enum class BoardTheme(
    val persianLabel: String,
    val lightTileHex: Long,
    val darkTileHex: Long,
    val highlightHex: Long,
    val borderHex: Long
) {
    CLASSIC_GREEN("سبز کلاسیک", 0xFFEEEED2L, 0xFF769656L, 0xFFBACA44L, 0xFF4B6632L),
    STONE_ARENA("سنگی نبرد", 0xFFDCE2CEL, 0xFF7B8876L, 0xFFCDD498L, 0xFF4A5847L),
    WALNUT_WOOD("چوب گردو", 0xFFF0D9B5L, 0xFFB58863L, 0xFFCDD26AL, 0xFF5D3A22L);

    companion object {
        fun fromStorage(raw: String?): BoardTheme =
            entries.firstOrNull { it.name == raw } ?: CLASSIC_GREEN
    }
}

enum class AiDifficulty(val persianLabel: String, val firestoreValue: String, val searchDepth: Int) {
    RECRUIT("سرباز صفر", "RECRUIT", 1),
    TACTICAL("افسر تاکتیکی", "TACTICAL", 2),
    GENERAL("ژنرال", "GENERAL", 3);

    companion object {
        fun fromFirestore(raw: String?): AiDifficulty =
            entries.firstOrNull { it.firestoreValue == raw } ?: TACTICAL
    }
}

enum class GameOutcome {
    ONGOING,
    ALPHA_WIN,
    OMEGA_WIN,
    DRAW_STALEMATE,
    DRAW_INSUFFICIENT,
    DRAW_FIFTY_MOVE
}

data class GameBoardState(
    val board: List<ChessPiece?>,
    val turn: PieceColor = PieceColor.ALPHA,
    val castling: CastlingRights = CastlingRights(),
    val enPassantTarget: Square? = null,
    val halfMoveClock: Int = 0,
    val fullMoveNumber: Int = 1,
    val moveHistory: List<ChessMove> = emptyList(),
    val capturedByAlpha: List<ChessPiece> = emptyList(),
    val capturedByOmega: List<ChessPiece> = emptyList(),
    val isInCheck: Boolean = false,
    val outcome: GameOutcome = GameOutcome.ONGOING
)

data class CombatEffect(
    val id: Long,
    val from: Square,
    val to: Square,
    val attacker: ChessPiece,
    val isCapture: Boolean
)
