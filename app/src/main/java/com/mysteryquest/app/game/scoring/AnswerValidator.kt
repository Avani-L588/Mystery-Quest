package com.mysteryquest.app.game.scoring

import com.mysteryquest.app.data.models.Puzzle
import com.mysteryquest.app.data.models.PuzzleCategory

/**
 * Outcome of validating a player's submitted answer against a [Puzzle].
 */
sealed class ValidationResult {
    data object Empty : ValidationResult()
    data class Invalid(val message: String) : ValidationResult()
    data object Correct : ValidationResult()
    data object Incorrect : ValidationResult()
}

/**
 * Validates and normalizes player answers without external dependencies.
 */
object AnswerValidator {

    private val leadingArticles = listOf("an ", "a ", "the ")
    private val whitespaceRegex = Regex("\\s+")
    private val alphanumericRegex = Regex("[a-zA-Z0-9]")

    fun validate(puzzle: Puzzle, rawInput: String): ValidationResult {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) {
            return ValidationResult.Empty
        }

        if (!alphanumericRegex.containsMatchIn(trimmed)) {
            return ValidationResult.Invalid("Please enter letters or numbers for your answer.")
        }

        if (puzzle.category == PuzzleCategory.NUMBER_PUZZLES) {
            val numericText = trimmed.replace(",", "").trim()
            if (numericText.toIntOrNull() == null) {
                return ValidationResult.Invalid("Enter a whole number for this number puzzle.")
            }
            val normalizedNumber = numericText.toInt().toString()
            return if (puzzle.acceptedAnswers.any { it == normalizedNumber }) {
                ValidationResult.Correct
            } else {
                ValidationResult.Incorrect
            }
        }

        val normalizedInput = normalizeText(trimmed)
        val matches = puzzle.acceptedAnswers.any { accepted ->
            normalizeText(accepted) == normalizedInput
        }
        return if (matches) ValidationResult.Correct else ValidationResult.Incorrect
    }

    internal fun normalizeText(input: String): String {
        var cleaned = input.trim()
            .lowercase()
            .trimEnd('.', '!', '?')
            .replace(whitespaceRegex, " ")
            .trim()

        for (article in leadingArticles) {
            if (cleaned.startsWith(article) && cleaned.length > article.length) {
                cleaned = cleaned.removePrefix(article).trim()
                break
            }
        }
        return cleaned
    }
}
