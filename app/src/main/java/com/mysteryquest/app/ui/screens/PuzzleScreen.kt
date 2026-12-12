package com.mysteryquest.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.mysteryquest.app.data.models.MysteryCaseItem
import com.mysteryquest.app.ui.components.CategoryBadge
import com.mysteryquest.app.ui.components.DetectiveBackground
import com.mysteryquest.app.ui.components.DetectiveCardContainer
import com.mysteryquest.app.ui.components.DifficultyBadge
import com.mysteryquest.app.ui.theme.CharcoalSurface
import com.mysteryquest.app.ui.theme.ElectricBlue
import com.mysteryquest.app.ui.theme.ElevatedCardSurface
import com.mysteryquest.app.ui.theme.ErrorCoral
import com.mysteryquest.app.ui.theme.LockedGrey
import com.mysteryquest.app.ui.theme.MidnightBackground
import com.mysteryquest.app.ui.theme.MutedPurple
import com.mysteryquest.app.ui.theme.SubtleBorder
import com.mysteryquest.app.ui.theme.SuccessGreen
import com.mysteryquest.app.ui.theme.WarmGold

enum class AnswerFeedbackType {
    NONE,
    EMPTY,
    INCORRECT,
    CORRECT,
    ALREADY_COMPLETED
}

/**
 * Screen 4 & Screen 5: Puzzle Screen + Integrated Progressive Hint Interface.
 * Milestone 2 implements the complete layout, input validation, and progressive hint reveal;
 * Milestones 3–5 will plug in the 15-puzzle catalog, scoring, and threshold-driven engines.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PuzzleScreen(
    caseItem: MysteryCaseItem,
    currentScore: Int,
    alreadyCompleted: Boolean,
    onBack: () -> Unit,
    onPuzzleSolved: (String) -> Unit
) {
    val puzzle = caseItem.puzzle
    var answerText by remember(puzzle.id) { mutableStateOf("") }
    var attempts by remember(puzzle.id) { mutableIntStateOf(0) }
    var unlockedHintCount by remember(puzzle.id) { mutableIntStateOf(0) }
    var feedbackType by remember(puzzle.id) {
        mutableStateOf(if (alreadyCompleted) AnswerFeedbackType.ALREADY_COMPLETED else AnswerFeedbackType.NONE)
    }
    var feedbackMessage by remember(puzzle.id) {
        mutableStateOf(
            if (alreadyCompleted) {
                "Case already solved! You may review or replay it without earning duplicate points."
            } else {
                ""
            }
        )
    }

    val submitAction = {
        val trimmed = answerText.trim()
        if (trimmed.isEmpty()) {
            feedbackType = AnswerFeedbackType.EMPTY
            feedbackMessage = "Please enter your detective answer before submitting."
        } else {
            attempts += 1
            val isCorrect = puzzle.acceptedAnswers.any { it.equals(trimmed, ignoreCase = true) }
            if (isCorrect) {
                feedbackType = AnswerFeedbackType.CORRECT
                feedbackMessage = "Case cracked!"
                onPuzzleSolved(puzzle.id)
            } else {
                feedbackType = AnswerFeedbackType.INCORRECT
                feedbackMessage = "Not quite right. Review the clue carefully or request a hint."
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Case #${puzzle.caseNumber}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Mystery Map"
                        )
                    }
                },
                actions = {
                    Surface(
                        modifier = Modifier.padding(end = 12.dp),
                        shape = RoundedCornerShape(50),
                        color = ElevatedCardSurface,
                        border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "$currentScore pts",
                            style = MaterialTheme.typography.labelLarge,
                            color = WarmGold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CharcoalSurface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        DetectiveBackground(modifier = Modifier.padding(innerPadding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header metadata row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CategoryBadge(category = puzzle.category)
                        DifficultyBadge(difficulty = puzzle.difficulty)
                    }
                    Text(
                        text = "Attempts: $attempts",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Puzzle prompt card
                DetectiveCardContainer(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = ElectricBlue.copy(alpha = 0.45f),
                    containerColor = ElevatedCardSurface
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = puzzle.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = puzzle.prompt,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Feedback banner
                if (feedbackType != AnswerFeedbackType.NONE) {
                    FeedbackBanner(type = feedbackType, message = feedbackMessage)
                }

                // Answer input & actions
                OutlinedTextField(
                    value = answerText,
                    onValueChange = { answerText = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Your Answer") },
                    placeholder = { Text("Type your deduction...") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submitAction() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricBlue,
                        unfocusedBorderColor = SubtleBorder,
                        focusedLabelColor = ElectricBlue
                    ),
                    shape = RoundedCornerShape(14.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = submitAction,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricBlue,
                            contentColor = MidnightBackground
                        )
                    ) {
                        Text("Submit Answer", style = MaterialTheme.typography.labelLarge)
                    }

                    OutlinedButton(
                        onClick = {
                            if (unlockedHintCount < puzzle.hints.size) {
                                unlockedHintCount += 1
                            }
                        },
                        enabled = unlockedHintCount < puzzle.hints.size,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (unlockedHintCount < puzzle.hints.size) WarmGold else LockedGrey
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lightbulb,
                            contentDescription = null,
                            tint = if (unlockedHintCount < puzzle.hints.size) WarmGold else LockedGrey,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (unlockedHintCount < puzzle.hints.size) {
                                "Hint (${unlockedHintCount}/${puzzle.hints.size})"
                            } else {
                                "All Hints Shown"
                            },
                            color = if (unlockedHintCount < puzzle.hints.size) WarmGold else LockedGrey,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                // Screen 5: Progressive Hint Interface
                HintInterfacePanel(
                    hints = puzzle.hints,
                    unlockedCount = unlockedHintCount
                )
            }
        }
    }
}

@Composable
private fun FeedbackBanner(
    type: AnswerFeedbackType,
    message: String
) {
    val accent = when (type) {
        AnswerFeedbackType.EMPTY -> WarmGold
        AnswerFeedbackType.INCORRECT -> ErrorCoral
        AnswerFeedbackType.CORRECT -> SuccessGreen
        AnswerFeedbackType.ALREADY_COMPLETED -> ElectricBlue
        AnswerFeedbackType.NONE -> SubtleBorder
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.14f)),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (type == AnswerFeedbackType.CORRECT || type == AnswerFeedbackType.ALREADY_COMPLETED) {
                    Icons.Filled.CheckCircle
                } else {
                    Icons.Filled.ErrorOutline
                },
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun HintInterfacePanel(
    hints: List<String>,
    unlockedCount: Int
) {
    DetectiveCardContainer(
        modifier = Modifier.fillMaxWidth(),
        borderColor = MutedPurple.copy(alpha = 0.5f),
        containerColor = CharcoalSurface
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Lightbulb,
                    contentDescription = null,
                    tint = WarmGold,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Detective Clue Notebook",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (unlockedCount == 0) {
                Text(
                    text = "No clues revealed yet. Tap Request Hint if you get stuck—hints unlock progressively from gentle to strong.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                hints.forEachIndexed { index, hintText ->
                    val level = index + 1
                    val isUnlocked = level <= unlockedCount
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = if (isUnlocked) ElevatedCardSurface else MidnightBackground.copy(alpha = 0.5f),
                        border = BorderStroke(
                            1.dp,
                            if (isUnlocked) WarmGold.copy(alpha = 0.45f) else LockedGrey.copy(alpha = 0.35f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!isUnlocked) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "Locked hint",
                                    tint = LockedGrey,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Column {
                                Text(
                                    text = "Hint Level $level",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isUnlocked) WarmGold else LockedGrey,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (isUnlocked) hintText else "Locked — unlock previous clues first",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isUnlocked) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        LockedGrey
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
