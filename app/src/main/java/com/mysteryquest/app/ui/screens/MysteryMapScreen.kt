package com.mysteryquest.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mysteryquest.app.data.models.CaseStatus
import com.mysteryquest.app.data.models.MysteryCaseItem
import com.mysteryquest.app.data.models.PuzzleCategory
import com.mysteryquest.app.ui.components.CaseStatusBadge
import com.mysteryquest.app.ui.components.CategoryBadge
import com.mysteryquest.app.ui.components.DetectiveBackground
import com.mysteryquest.app.ui.components.DifficultyBadge
import com.mysteryquest.app.ui.components.StarRow
import com.mysteryquest.app.ui.theme.CharcoalSurface
import com.mysteryquest.app.ui.theme.ElectricBlue
import com.mysteryquest.app.ui.theme.ElevatedCardSurface
import com.mysteryquest.app.ui.theme.LockedGrey
import com.mysteryquest.app.ui.theme.SubtleBorder
import com.mysteryquest.app.ui.theme.SuccessGreen
import com.mysteryquest.app.ui.theme.WarmGold
import kotlinx.coroutines.launch

/**
 * Screen 3: Mystery Map showing all detective cases grouped/filterable by category,
 * with distinct locked, unlocked, in-progress, and completed visual states.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MysteryMapScreen(
    cases: List<MysteryCaseItem>,
    onCaseSelected: (String) -> Unit,
    onBack: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf<PuzzleCategory?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val filteredCases = remember(cases, selectedCategory) {
        if (selectedCategory == null) cases else cases.filter { it.puzzle.category == selectedCategory }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Mystery Map",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Select an unlocked case to investigate",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Home"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CharcoalSurface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = Color.Transparent
    ) { innerPadding ->
        DetectiveBackground(modifier = Modifier.padding(innerPadding)) {
            Column(modifier = Modifier.fillMaxSize()) {
                CategoryFilterRow(
                    selectedCategory = selectedCategory,
                    onSelectCategory = { selectedCategory = it }
                )

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredCases, key = { it.puzzle.id }) { caseItem ->
                        MysteryCaseCard(
                            caseItem = caseItem,
                            onClick = {
                                if (caseItem.status == CaseStatus.LOCKED) {
                                    coroutineScope.launch {
                                        snackbarHostState.currentSnackbarData?.dismiss()
                                        snackbarHostState.showSnackbar(
                                            "Case #${caseItem.puzzle.caseNumber} is locked. Solve earlier cases to unlock it."
                                        )
                                    }
                                } else {
                                    onCaseSelected(caseItem.puzzle.id)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryFilterRow(
    selectedCategory: PuzzleCategory?,
    onSelectCategory: (PuzzleCategory?) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = selectedCategory == null,
            onClick = { onSelectCategory(null) },
            label = { Text("All Cases") },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = ElectricBlue.copy(alpha = 0.22f),
                selectedLabelColor = ElectricBlue
            )
        )
        PuzzleCategory.entries.forEach { category ->
            FilterChip(
                selected = selectedCategory == category,
                onClick = { onSelectCategory(category) },
                label = { Text(category.displayName) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ElectricBlue.copy(alpha = 0.22f),
                    selectedLabelColor = ElectricBlue
                )
            )
        }
    }
}

@Composable
private fun MysteryCaseCard(
    caseItem: MysteryCaseItem,
    onClick: () -> Unit
) {
    val isLocked = caseItem.status == CaseStatus.LOCKED
    val borderColor = when (caseItem.status) {
        CaseStatus.LOCKED -> LockedGrey.copy(alpha = 0.4f)
        CaseStatus.UNLOCKED -> ElectricBlue.copy(alpha = 0.55f)
        CaseStatus.IN_PROGRESS -> WarmGold.copy(alpha = 0.7f)
        CaseStatus.COMPLETED -> SuccessGreen.copy(alpha = 0.6f)
    }

    val containerColor = if (isLocked) CharcoalSurface.copy(alpha = 0.75f) else ElevatedCardSurface

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CASE #${caseItem.puzzle.caseNumber}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isLocked) LockedGrey else WarmGold,
                    fontWeight = FontWeight.Bold
                )
                CaseStatusBadge(status = caseItem.status)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = caseItem.puzzle.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = if (isLocked) LockedGrey else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = when (caseItem.status) {
                        CaseStatus.LOCKED -> Icons.Filled.Lock
                        CaseStatus.COMPLETED -> Icons.Filled.CheckCircle
                        CaseStatus.UNLOCKED, CaseStatus.IN_PROGRESS -> Icons.Filled.PlayCircle
                    },
                    contentDescription = caseItem.status.label,
                    tint = when (caseItem.status) {
                        CaseStatus.LOCKED -> LockedGrey
                        CaseStatus.COMPLETED -> SuccessGreen
                        CaseStatus.UNLOCKED -> ElectricBlue
                        CaseStatus.IN_PROGRESS -> WarmGold
                    },
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CategoryBadge(category = caseItem.puzzle.category)
                    DifficultyBadge(difficulty = caseItem.puzzle.difficulty)
                }
                StarRow(earnedStars = caseItem.earnedStars)
            }
        }
    }
}
