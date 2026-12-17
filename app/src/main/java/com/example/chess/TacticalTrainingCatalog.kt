package com.example.chess

import com.example.data.LocalCommanderStats

data class TacticalPuzzle(
    val id: String,
    val title: String,
    val subtitle: String,
    val fen: String,
    val solutionUci: String,
    val hintText: String
)

data class EndgameScenario(
    val id: String,
    val title: String,
    val subtitle: String,
    val fen: String
)

data class CommanderAward(
    val id: String,
    val title: String,
    val description: String,
    val unlocked: Boolean
)

object TacticalTrainingCatalog {

    val verifiedPuzzles: List<TacticalPuzzle> = listOf(
        TacticalPuzzle(
            id = "p_backrank_rook",
            title = "ضربه موشکی به ردیف آخر",
            subtitle = "مات در ۱ حرکت با رخ (RPG-29)",
            fen = "6k1/5ppp/8/8/8/8/5PPP/3R2K1 w - - 0 1",
            solutionUci = "d1d8",
            hintText = "رخ را از ستون d مستقیم به خانه d8 بفرستید تا شاه امگا مات شود."
        ),
        TacticalPuzzle(
            id = "p_queen_f7",
            title = "یورش کماندویی به خانه f7",
            subtitle = "مات در ۱ حرکت با وزیر و پشتیبانی شاه",
            fen = "6k1/8/6K1/8/8/8/8/5Q2 w - - 0 1",
            solutionUci = "f1f7",
            hintText = "شاه آلفا خانه g6 را کنترل می‌کند؛ با حرکت وزیر به f7 شاه حریف کیش و مات می‌شود."
        ),
        TacticalPuzzle(
            id = "p_smothered_f7",
            title = "تک‌تیرانداز در قلب سنگر",
            subtitle = "مات خفه با اسب (Barrett)",
            fen = "6rk/6pp/8/4N3/8/8/8/6K1 w - - 0 1",
            solutionUci = "e5f7",
            hintText = "شاه امگا بین پیاده‌ها و رخ خودی محبوس است؛ جهش اسب به f7 کار را تمام می‌کند."
        ),
        TacticalPuzzle(
            id = "p_bishop_queen_f7",
            title = "آتش ترکیبی فیل و وزیر",
            subtitle = "کیش در خانه f7 با پشتیبانی لیزری",
            fen = "4k3/5ppp/8/8/2B5/5Q2/8/4K3 w - - 0 1",
            solutionUci = "f3f7",
            hintText = "فیل از c4 خانه f7 را پوشش می‌دهد؛ وزیر به f7 حمله کند."
        ),
        TacticalPuzzle(
            id = "p_knight_capture_queen",
            title = "شکار کماندوی بی‌دفاع",
            subtitle = "شکار وزیر حریف با اسب",
            fen = "4k3/8/8/3q4/8/2N5/8/4K3 w - - 0 1",
            solutionUci = "c3d5",
            hintText = "وزیر حریف در d5 بدون محافظ است؛ با اسب از c3 مستقیم شلیک کنید."
        )
    )

    val endgames: List<EndgameScenario> = listOf(
        EndgameScenario(
            id = "end_kq_vs_k",
            title = "آخر بازی وزیر و شاه مقابل شاه",
            subtitle = "محاصره شاه حریف در لبه میدان و مات با کماندو",
            fen = "4k3/8/8/8/8/8/4Q3/4K3 w - - 0 1"
        ),
        EndgameScenario(
            id = "end_kr_vs_k",
            title = "آخر بازی رخ و شاه مقابل شاه",
            subtitle = "بریدن مسیرهای فرار شاه با موشک‌انداز رخ",
            fen = "4k3/8/8/8/8/8/R7/4K3 w - - 0 1"
        ),
        EndgameScenario(
            id = "end_pawn_break",
            title = "نفوذ سرباز تا خانه ارتقا",
            subtitle = "تبدیل سرباز پیاده‌نظام به وزیر و پیروزی در آخر بازی",
            fen = "4k3/8/4K3/4P3/8/8/8/8 w - - 0 1"
        )
    )

    fun evaluateAwards(stats: LocalCommanderStats): List<CommanderAward> = listOf(
        CommanderAward(
            id = "first_win",
            title = "نخستین پیروزی",
            description = "کسب حداقل یک پیروزی در میدان شطرنج جنگی",
            unlocked = stats.wins >= 1
        ),
        CommanderAward(
            id = "puzzle_solver",
            title = "تحلیل‌گر تاکتیکی",
            description = "حل ۵ معمای تاکتیکی جنگی",
            unlocked = stats.puzzlesSolved >= 5
        ),
        CommanderAward(
            id = "sharp_eye",
            title = "دیده‌بان میدان (Vision)",
            description = "ثبت امتیاز ۱۰ یا بیشتر در تمرین بینش مختصات",
            unlocked = stats.visionBestScore >= 10
        ),
        CommanderAward(
            id = "veteran",
            title = "فرمانده کهنه‌کار",
            description = "کسب ۱۰ پیروزی در نبردهای رسمی",
            unlocked = stats.wins >= 10
        ),
        CommanderAward(
            id = "rating_1300",
            title = "نشان افتخار استراتژی",
            description = "رسیدن به امتیاز ۱۳۰۰ در هر یک از رده‌های نبرد",
            unlocked = maxOf(stats.rating, stats.rapidRating, stats.blitzRating, stats.bulletRating) >= 1300
        )
    )
}
