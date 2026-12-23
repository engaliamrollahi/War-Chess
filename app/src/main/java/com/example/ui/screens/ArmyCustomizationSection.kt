package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Sailing
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.ArmyCountry
import com.example.chess.ArmyMode
import com.example.chess.BattleEnvironment
import com.example.chess.ChessPiece
import com.example.chess.DomainLockState
import com.example.chess.FactionColorPreset
import com.example.chess.FactionCustomization
import com.example.chess.GameFranchise
import com.example.chess.HistoricalWar
import com.example.chess.MilitaryArsenalCatalog
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.ResolvedBattleEnvironment
import com.example.chess.UnitCategory
import com.example.ui.board.unitCategoryDrawableRes
import com.example.ui.theme.ChessGreen
import com.example.ui.viewmodel.WarChessViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ArmyCustomizationSection(
    viewModel: WarChessViewModel,
    alphaLoadout: FactionCustomization,
    omegaLoadout: FactionCustomization,
    preferredEnvironment: BattleEnvironment,
    resolvedEnvironment: ResolvedBattleEnvironment,
    modifier: Modifier = Modifier,
    showEnvironment: Boolean = true,
    showArmy: Boolean = true
) {
    var selectedSideName by rememberSaveable { mutableStateOf(PieceColor.ALPHA.name) }
    var targetPieceName by rememberSaveable { mutableStateOf("ALL") }

    val selectedSide = if (selectedSideName == PieceColor.OMEGA.name) PieceColor.OMEGA else PieceColor.ALPHA
    val targetPiece = PieceType.entries.firstOrNull { it.name == targetPieceName }
    val activeLoadout = if (selectedSide == PieceColor.ALPHA) alphaLoadout else omegaLoadout
    val sideColor = activeLoadout.colorPreset.primaryColor()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Battlefield Environment Customization + Domain Locks
        if (showEnvironment) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = when (resolvedEnvironment.domainLock) {
                            DomainLockState.SEA_LOCKED -> Icons.Filled.Sailing
                            DomainLockState.HIGH_ALTITUDE_AIR -> Icons.Filled.Flight
                            DomainLockState.GROUND -> Icons.Filled.Landscape
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "شخصی‌سازی زمینه نبرد (دریا، جنگل، صحرا، ساحل)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (resolvedEnvironment.lockReason != null) {
                    Surface(
                        color = Color(0xFF0E3A5A).copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFF38BDF8))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = Color(0xFF7DD3FC),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = resolvedEnvironment.lockReason,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White
                            )
                        }
                    }
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BattleEnvironment.entries.forEach { env ->
                        val isSeaLocked = resolvedEnvironment.domainLock == DomainLockState.SEA_LOCKED
                        val isAirLocked = resolvedEnvironment.domainLock == DomainLockState.HIGH_ALTITUDE_AIR
                        val enabled = when {
                            isSeaLocked -> env == BattleEnvironment.SEA
                            isAirLocked -> env != BattleEnvironment.SEA
                            else -> env != BattleEnvironment.SEA
                        }
                        val isSelected = when {
                            isSeaLocked -> env == BattleEnvironment.SEA
                            else -> resolvedEnvironment.environment == env
                        }
                        val labelText = when {
                            isAirLocked && env == BattleEnvironment.FOREST -> "آسمان جنگل (بالای درختان)"
                            isAirLocked && env != BattleEnvironment.SEA -> "ارتفاع بالا • ${env.persianLabel}"
                            else -> env.persianLabel
                        }

                        FilterChip(
                            selected = isSelected,
                            enabled = enabled,
                            onClick = { viewModel.setBattleEnvironment(env) },
                            leadingIcon = if (!enabled) {
                                {
                                    Icon(
                                        Icons.Filled.Lock,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else null,
                            label = { Text(labelText) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("env_chip_${env.name.lowercase()}")
                        )
                    }
                }

                if (resolvedEnvironment.domainLock != DomainLockState.SEA_LOCKED) {
                    Text(
                        text = "نکته: برای فعال‌سازی و قفل زمینه «دریا»، از بخش شخصی‌سازی ارتش حداقل یک کشتی جنگی انتخاب کنید.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        }

        // 2. Per-Side Piece, Color, Mode, Country, War, Game & Category Customization
        if (showArmy) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.MilitaryTech, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "شخصی‌سازی ارتش، رنگ و مهره‌های دو طرف",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    TextButton(
                        onClick = { viewModel.resetSideLoadout(selectedSide) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("reset_side_loadout_btn")
                    ) {
                        Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("پیش‌فرض")
                    }
                }

                // Side Toggle: White/Alpha vs Black/Omega
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedSide == PieceColor.ALPHA,
                        onClick = { selectedSideName = PieceColor.ALPHA.name },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("customize_side_alpha"),
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(alphaLoadout.colorPreset.primaryColor())
                                    .border(1.dp, Color.White, CircleShape)
                            )
                        },
                        label = { Text("نیروهای آلفا (سفید)") }
                    )
                    FilterChip(
                        selected = selectedSide == PieceColor.OMEGA,
                        onClick = { selectedSideName = PieceColor.OMEGA.name },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("customize_side_omega"),
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(omegaLoadout.colorPreset.primaryColor())
                                    .border(1.dp, Color.White, CircleShape)
                            )
                        },
                        label = { Text("لژیون امگا (مشکی)") }
                    )
                }

                // Color Customization Swatches for Selected Side
                Text(
                    text = "رنگ ${if (selectedSide == PieceColor.ALPHA) "نیروهای آلفا" else "لژیون امگا"}: ${activeLoadout.colorPreset.persianLabel}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FactionColorPreset.entries.forEach { preset ->
                        val isChosen = activeLoadout.colorPreset == preset
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(preset.primaryColor())
                                    .border(
                                        width = if (isChosen) 3.dp else 1.5.dp,
                                        color = if (isChosen) Color.White else MaterialTheme.colorScheme.outline,
                                        shape = CircleShape
                                    )
                                    .clickable { viewModel.updateFactionColor(selectedSide, preset) }
                                    .testTag("color_preset_${preset.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isChosen) {
                                    val checkTint = if (preset == FactionColorPreset.WHITE || preset == FactionColorPreset.GOLD) {
                                        Color.Black
                                    } else {
                                        Color.White
                                    }
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = preset.persianLabel,
                                        tint = checkTint,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Text(
                                text = preset.persianLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                // Arsenal Filter Mode ABOVE Categories (پیش‌فرض / بر اساس کشور / بر اساس جنگ / بر اساس بازی)
                Text(
                    text = "حالت فیلتر ادوات جنگی:",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ArmyMode.entries.forEach { mode ->
                        FilterChip(
                            selected = activeLoadout.mode == mode,
                            onClick = { viewModel.updateFactionMode(selectedSide, mode) },
                            label = { Text(mode.persianLabel) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("army_mode_${mode.name.lowercase()}")
                        )
                    }
                }

                // Dynamic Sub-selectors depending on Mode
                when (activeLoadout.mode) {
                    ArmyMode.DEFAULT -> Unit
                    ArmyMode.BY_COUNTRY -> {
                        Text(
                            text = "انتخاب کشور:",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ArmyCountry.entries.forEach { country ->
                                FilterChip(
                                    selected = activeLoadout.country == country,
                                    onClick = { viewModel.updateFactionCountry(selectedSide, country) },
                                    label = { Text(country.persianLabel) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("country_chip_${country.name.lowercase()}")
                                )
                            }
                        }
                    }
                    ArmyMode.BY_WAR -> {
                        Text(
                            text = "انتخاب نبرد تاریخی:",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            HistoricalWar.entries.forEach { war ->
                                FilterChip(
                                    selected = activeLoadout.war == war,
                                    onClick = { viewModel.updateFactionWar(selectedSide, war) },
                                    label = { Text(war.persianLabel) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("war_chip_${war.name.lowercase()}")
                                )
                            }
                        }
                        Text(
                            text = "کشورهای حاضر در ${activeLoadout.war.persianLabel}:",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            activeLoadout.war.factions.forEach { faction ->
                                FilterChip(
                                    selected = activeLoadout.warFaction == faction,
                                    onClick = { viewModel.updateFactionWarFaction(selectedSide, faction) },
                                    label = { Text(faction.persianLabel) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("war_faction_${faction.name.lowercase()}")
                                )
                            }
                        }
                    }
                    ArmyMode.BY_GAME -> {
                        Text(
                            text = "انتخاب سری بازی:",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            GameFranchise.entries.forEach { game ->
                                FilterChip(
                                    selected = activeLoadout.game == game,
                                    onClick = { viewModel.updateFactionGame(selectedSide, game) },
                                    label = { Text(game.persianLabel) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("game_chip_${game.name.lowercase()}")
                                )
                            }
                        }
                    }
                }

                // 5 Piece Categories: پیاده، خودرو زرهی، هلیکوپتر، هواپیما، کشتی
                val availableCats = MilitaryArsenalCatalog.availableCategoriesFor(activeLoadout)
                Text(
                    text = "دسته‌بندی مهره‌ها:",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    UnitCategory.entries.forEach { category ->
                        val isAvailable = category in availableCats
                        FilterChip(
                            selected = activeLoadout.activeCategory == category,
                            enabled = isAvailable,
                            onClick = { viewModel.updateFactionCategory(selectedSide, category) },
                            label = { Text(category.persianLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = sideColor.copy(alpha = 0.24f),
                                selectedLabelColor = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("cat_chip_${category.name.lowercase()}")
                        )
                    }
                }

                // Optional Target Piece Slot (Apply to Entire Army OR Specific Piece)
                Text(
                    text = "اعمال روی مهره:",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = targetPiece == null,
                        onClick = { targetPieceName = "ALL" },
                        label = { Text("کل ارتش") },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("target_piece_all")
                    )
                    PieceType.entries.forEach { pt ->
                        FilterChip(
                            selected = targetPiece == pt,
                            onClick = { targetPieceName = pt.name },
                            label = { Text(pt.persianName) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("target_piece_${pt.name.lowercase()}")
                        )
                    }
                }

                // Filtered Units List
                val filteredUnits = MilitaryArsenalCatalog.filterUnits(activeLoadout)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    filteredUnits.forEach { spec ->
                        val previewPiece = ChessPiece(
                            type = targetPiece ?: spec.suggestedRole ?: PieceType.ROOK,
                            color = selectedSide
                        )
                        val isEquipped = if (targetPiece == null) {
                            activeLoadout.activeCategory == spec.category &&
                                activeLoadout.unitIdsByPiece.values.contains(spec.id)
                        } else {
                            activeLoadout.unitIdsByPiece[targetPiece] == spec.id
                        }

                        Surface(
                            color = if (isEquipped) {
                                ChessGreen.copy(alpha = 0.16f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = if (isEquipped) 1.8.dp else 1.dp,
                                color = if (isEquipped) ChessGreen else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 64.dp)
                                .clickable { viewModel.equipUnitForSide(selectedSide, targetPiece, spec) }
                                .testTag("equip_unit_${spec.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(sideColor.copy(alpha = 0.22f))
                                        .border(1.dp, sideColor, RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(
                                            id = unitCategoryDrawableRes(spec.category, previewPiece, is3d = true)
                                        ),
                                        contentDescription = spec.name,
                                        contentScale = ContentScale.Fit,
                                        colorFilter = if (spec.category != UnitCategory.INFANTRY) {
                                            ColorFilter.tint(sideColor.copy(alpha = 0.20f), BlendMode.SrcAtop)
                                        } else {
                                            null
                                        },
                                        modifier = Modifier
                                            .size(40.dp)
                                            .padding(2.dp)
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = spec.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = spec.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                if (isEquipped) {
                                    Text(
                                        text = "انتخاب‌شده",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ChessGreen,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        }
    }
}
