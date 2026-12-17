package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.chess.BoardTheme
import com.example.chess.ChessMove
import com.example.chess.ChessPiece
import com.example.chess.EndgameScenario
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.chess.TacticalTrainingCatalog
import com.example.chess.UnitCategory
import com.example.chess.WarChessEngine
import com.example.ui.board.Unit3DPreviewCanvas
import com.example.ui.board.WarChessBoard2D
import com.example.ui.board.piece2dDrawableRes
import com.example.ui.board.unitCategoryDrawableRes
import com.example.ui.theme.ChessGreen
import com.example.ui.theme.OmegaCrimson
import com.example.ui.theme.RoyalGold
import com.example.ui.viewmodel.WarChessViewModel
import kotlinx.coroutines.delay

enum class GuideSubTab(val label: String, val icon: ImageVector) {
    UNITS("راهنما", Icons.Filled.MenuBook),
    PUZZLES("معماها", Icons.Filled.Extension),
    ENDGAMES("آخر بازی", Icons.Filled.Flag),
    VISION("بینش مختصات", Icons.Filled.GpsFixed)
}

@Composable
fun GuideScreen(
    viewModel: WarChessViewModel? = null,
    initialSubTab: GuideSubTab = GuideSubTab.UNITS,
    onLaunchEndgame: (EndgameScenario) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedSubTab by rememberSaveable(initialSubTab) { mutableStateOf(initialSubTab) }
    val localStats = viewModel?.localStats?.collectAsStateWithLifecycle()?.value

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Sub-tab selector (Learn + Guide)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                items(GuideSubTab.entries) { subTab ->
                    FilterChip(
                        selected = selectedSubTab == subTab,
                        onClick = { selectedSubTab = subTab },
                        leadingIcon = {
                            Icon(subTab.icon, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        label = { Text(subTab.label, style = MaterialTheme.typography.labelLarge) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("guide_subtab_${subTab.name.lowercase()}")
                    )
                }
            }

            when (selectedSubTab) {
                GuideSubTab.UNITS -> UnitsAndRulesGuideSection()
                GuideSubTab.PUZZLES -> TacticalPuzzlesSection(
                    boardTheme = localStats?.boardTheme ?: BoardTheme.CLASSIC_GREEN,
                    puzzleRating = localStats?.puzzleRating ?: 400,
                    puzzleStreak = localStats?.puzzleStreak ?: 0,
                    onPuzzleResult = { solved -> viewModel?.recordPuzzleAttempt(solved) }
                )
                GuideSubTab.ENDGAMES -> EndgamesSection(onLaunchEndgame = onLaunchEndgame)
                GuideSubTab.VISION -> VisionDrillSection(
                    boardTheme = localStats?.boardTheme ?: BoardTheme.CLASSIC_GREEN,
                    bestScore = localStats?.visionBestScore ?: 0,
                    onScoreRecorded = { score -> viewModel?.recordVisionScore(score) }
                )
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun TacticalPuzzlesSection(
    boardTheme: BoardTheme,
    puzzleRating: Int,
    puzzleStreak: Int,
    onPuzzleResult: (Boolean) -> Unit
) {
    val puzzles = TacticalTrainingCatalog.verifiedPuzzles
    var puzzleIndex by rememberSaveable { mutableIntStateOf(0) }
    val currentPuzzle = puzzles[puzzleIndex % puzzles.size]

    var boardState by remember(currentPuzzle.id) {
        mutableStateOf(WarChessEngine.fromFen(currentPuzzle.fen))
    }
    var selectedSquare by remember(currentPuzzle.id) { mutableStateOf<Square?>(null) }
    var legalMoves by remember(currentPuzzle.id) { mutableStateOf<List<ChessMove>>(emptyList()) }
    var solvedState by remember(currentPuzzle.id) { mutableStateOf<Boolean?>(null) }
    var showHint by remember(currentPuzzle.id) { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = currentPuzzle.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = currentPuzzle.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = ChessGreen.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "امتیاز $puzzleRating • پیاپی $puzzleStreak",
                        style = MaterialTheme.typography.labelLarge,
                        color = ChessGreen,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            WarChessBoard2D(
                boardState = boardState,
                selectedSquare = selectedSquare,
                legalMoves = legalMoves,
                lastMove = boardState.moveHistory.lastOrNull(),
                combatEffect = null,
                combatVfxEnabled = false,
                flipped = false,
                contentDescriptionText = "تخته معمای تاکتیکی",
                boardTheme = boardTheme,
                onSquareTapped = { sq ->
                    if (solvedState == true) return@WarChessBoard2D
                    val selected = selectedSquare
                    val matching = legalMoves.filter { it.to == sq }
                    if (selected != null && matching.isNotEmpty()) {
                        val chosen = matching.first()
                        if (chosen.toUci().equals(currentPuzzle.solutionUci, ignoreCase = true)) {
                            boardState = WarChessEngine.applyMove(boardState, chosen)
                            solvedState = true
                            onPuzzleResult(true)
                        } else {
                            solvedState = false
                            onPuzzleResult(false)
                        }
                        selectedSquare = null
                        legalMoves = emptyList()
                    } else {
                        val piece = boardState.board[sq.index]
                        if (piece != null && piece.color == boardState.turn) {
                            selectedSquare = sq
                            legalMoves = WarChessEngine.getLegalMovesFrom(boardState, sq)
                        } else {
                            selectedSquare = null
                            legalMoves = emptyList()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .testTag("puzzle_board_2d")
            )

            when (solvedState) {
                true -> Text(
                    text = "آفرین فرمانده! ضربه تاکتیکی کاملاً دقیق بود.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = ChessGreen,
                    fontWeight = FontWeight.Bold
                )
                false -> Text(
                    text = "این حرکت پاسخ بهینه نیست؛ دوباره آرایش دشمن را بررسی کنید!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OmegaCrimson
                )
                null -> Text(
                    text = "بهترین حرکت برای نیروهای آلفا را روی صفحه اجرا کنید.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (showHint) {
                Surface(
                    color = RoyalGold.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = currentPuzzle.hintText,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { showHint = !showHint },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Filled.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("راهنمایی")
                }
                Button(
                    onClick = { puzzleIndex = (puzzleIndex + 1) % puzzles.size },
                    colors = ButtonDefaults.buttonColors(containerColor = ChessGreen, contentColor = Color.White),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("next_puzzle_button")
                ) {
                    Text("معمای بعدی")
                }
            }
        }
    }
}

@Composable
private fun EndgamesSection(onLaunchEndgame: (EndgameScenario) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "تمرین‌های آخر بازی (Endgames)",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "تکنیک‌های کلاسیک کیش و مات و پیشروی پیاده را مستقیماً در میدان نبرد برابر هوش مصنوعی تمرین کنید:",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        TacticalTrainingCatalog.endgames.forEach { scenario ->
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
                    Text(scenario.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        scenario.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { onLaunchEndgame(scenario) },
                        colors = ButtonDefaults.buttonColors(containerColor = ChessGreen, contentColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("launch_${scenario.id}")
                    ) {
                        Text("شروع تمرین در میدان")
                    }
                }
            }
        }
    }
}

@Composable
private fun VisionDrillSection(
    boardTheme: BoardTheme,
    bestScore: Int,
    onScoreRecorded: (Int) -> Unit
) {
    var running by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableIntStateOf(30) }
    var score by remember { mutableIntStateOf(0) }
    var targetSquare by remember { mutableStateOf(Square.fromAlgebraic("e4")!!) }
    var feedback by remember { mutableStateOf("روی خانه خواسته‌شده در صفحه کلیک کنید تا سرعت دید شما سنجیده شود.") }
    val emptyBoard = remember {
        WarChessEngine.fromFen("8/8/8/8/8/8/8/8 w - - 0 1")
    }

    LaunchedEffect(running) {
        if (running) {
            timeLeft = 30
            score = 0
            while (running && timeLeft > 0) {
                delay(1000L)
                timeLeft -= 1
            }
            if (running && timeLeft == 0) {
                running = false
                onScoreRecorded(score)
                feedback = "پایان زمان! امتیاز نهایی شما: $score"
            }
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("بینش مختصات صفحه (Vision)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    "رکورد: $bestScore",
                    style = MaterialTheme.typography.labelLarge,
                    color = RoyalGold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = ChessGreen.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (running) "هدف: ${targetSquare.toAlgebraic().uppercase()}" else "آماده شروع",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = ChessGreen,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
                Text(
                    text = "زمان: ${timeLeft}s  |  امتیاز: $score",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            WarChessBoard2D(
                boardState = emptyBoard,
                selectedSquare = if (!running) targetSquare else null,
                legalMoves = emptyList(),
                lastMove = null,
                combatEffect = null,
                combatVfxEnabled = false,
                flipped = false,
                contentDescriptionText = "تخته تمرین بینش مختصات",
                boardTheme = boardTheme,
                onSquareTapped = { sq ->
                    if (!running) return@WarChessBoard2D
                    if (sq == targetSquare) {
                        score += 1
                        feedback = "عالی! (${targetSquare.toAlgebraic()})"
                        targetSquare = Square((0..7).random(), (0..7).random())
                    } else {
                        feedback = "اشتباه! شما ${sq.toAlgebraic()} را لمس کردید."
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            )

            Text(feedback, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Button(
                onClick = {
                    targetSquare = Square((0..7).random(), (0..7).random())
                    feedback = "خانه ${targetSquare.toAlgebraic().uppercase()} را پیدا کنید!"
                    running = !running
                },
                colors = ButtonDefaults.buttonColors(containerColor = ChessGreen, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("vision_start_button")
            ) {
                Text(if (running) "توقف تمرین" else "شروع چالش ۳۰ ثانیه‌ای")
            }
        }
    }
}

@Composable
private fun UnitsAndRulesGuideSection() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(172.dp)
                .clip(RoundedCornerShape(18.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_warchess_hero),
                contentDescription = stringResource(R.string.cd_hero_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                color = MaterialTheme.colorScheme.background.copy(alpha = 0.78f),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "دفترچه تاکتیکی شطرنج جنگی",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "معرفی کاراکترهای ۳D و ۲D، ساعت‌های نبرد، معماها و تم‌های تخته",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        Text(
            text = "یگان‌های رزمی (نمای ۳D و نشان ۲D)",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        PieceType.entries.forEachIndexed { index, unit ->
            val factionColor = if (index % 2 == 0) PieceColor.ALPHA else PieceColor.OMEGA
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.background,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.size(72.dp)
                    ) {
                        Unit3DPreviewCanvas(
                            pieceType = unit,
                            color = factionColor,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.size(58.dp)
                    ) {
                        Image(
                            painter = painterResource(
                                id = piece2dDrawableRes(ChessPiece(unit, factionColor))
                            ),
                            contentDescription = "${unit.persianName} دوبعدی",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${unit.persianName} • ${unit.unitTitle}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (factionColor == PieceColor.ALPHA) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.secondary
                            }
                        )
                        Text(
                            text = "سلاح: ${unit.weaponName}",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = unit.weaponSummary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

            Text(
                text = "۵ دسته ادوات و مهره‌های قابل شخصی‌سازی",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            UnitCategory.entries.forEach { category ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.background,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.size(56.dp)
                        ) {
                            Image(
                                painter = painterResource(
                                    id = unitCategoryDrawableRes(
                                        category,
                                        ChessPiece(PieceType.ROOK, PieceColor.ALPHA),
                                        is3d = true
                                    )
                                ),
                                contentDescription = category.persianLabel,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(4.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = category.persianLabel,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when (category) {
                                    UnitCategory.INFANTRY -> "نیروهای پیاده مسلح با قابلیت نمایش ۳D و ۲D و سفارشی‌سازی بر اساس کشور، جنگ و بازی."
                                    UnitCategory.ARMORED -> "تانک‌ها و نفربرهای سنگین نبردهای زمینی در صحرا، جنگل و ساحل."
                                    UnitCategory.HELICOPTER -> "بالگردهای تهاجمی؛ با انتخاب این رده زمین نبرد به‌طور خودکار به ارتفاع بالا و فراز درختان قفل می‌شود."
                                    UnitCategory.AIRCRAFT -> "جنگنده‌ها و بمب‌افکن‌ها با پرواز در ارتفاع بالا بالای ابرها و تاج جنگل."
                                    UnitCategory.SHIP -> "ناوشکن‌ها و نبردناوهای اقیانوسی؛ با انتخاب کشتی زمینه بازی به‌طور خودکار روی دریا قفل می‌شود."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Text(
            text = "قابلیت‌ها و قوانین ویژه",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        GuideRuleCard(
            icon = Icons.Filled.ViewInAr,
            title = "شخصی‌سازی کامل دو طرف، رنگ‌ها و زمینه نبرد",
            body = "در تب تنظیمات می‌توانید رنگ، دسته مهره (پیاده، خودرو زرهی، هلیکوپتر، هواپیما، کشتی) و فیلترهای پیش‌فرض، کشورها (ایران، روسیه، آمریکا، چین)، جنگ‌های تاریخی با تفکیک کشورها (WWI، WWII، ایران و عراق) و بازی‌های Call of Duty و Battlefield را برای هر دو طرف سفید و مشکی تعیین کنید."
        )
        GuideRuleCard(
            icon = Icons.Filled.Security,
            title = "قفل هوشمند زمینه (دریا و ارتفاع بالا)",
            body = "با تجهیز کشتی، زمین نبرد روی دریا قفل می‌شود و در حضور هواپیما یا هلیکوپتر، میدان در ارتفاع بالا (مثلاً بالای درختان جنگل و ابرها) نمایش داده می‌شود."
        )
        GuideRuleCard(
            icon = Icons.Filled.Timer,
            title = "ساعت شطرنج واقعی (Rapid / Blitz / Bullet)",
            body = "از تب خانه یا تنظیمات می‌توانید بازی‌های زمان‌دار ۱۰ دقیقه‌ای، ۳ دقیقه‌ای یا ۱ دقیقه‌ای را با رتبه‌بندی مجزا تجربه کنید."
        )
        GuideRuleCard(
            icon = Icons.Filled.HelpOutline,
            title = "بخش تمرین، معما و بینش صفحه",
            body = "در بالای همین تب می‌توانید معماهای تاکتیکی، سناریوهای آخر بازی و چالش ۳۰ ثانیه‌ای شناخت مختصات صفحه را تمرین کنید."
        )
        GuideRuleCard(
            icon = Icons.Filled.AutoAwesome,
            title = "هوش مصنوعی آفلاین + جمنای آنلاین",
            body = "موتور Alpha-Beta برای بازی بدون اینترنت و Gemini 4 Hydrogen (با پشتیبان Gemini 3.5 Flash Lite) برای حریف آنلاین و مشاور فارسی فعال است."
        )
        GuideRuleCard(
            icon = Icons.Filled.CloudDone,
            title = "ورود کاملاً اختیاری گوگل",
            body = "برای استفاده از بازی آفلاین، جمنای آنلاین و معماها نیازی به لاگین نیست؛ ورود گوگل صرفاً برای ذخیره ابری در Firestore است."
        )
    }
}

@Composable
private fun GuideRuleCard(
    icon: ImageVector,
    title: String,
    body: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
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
                    body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
