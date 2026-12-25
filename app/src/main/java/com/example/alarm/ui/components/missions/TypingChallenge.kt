package com.example.alarm.ui.components.missions

import com.example.alarm.model.MissionDifficulty
import kotlin.random.Random

/**
 * A string the user has to type, together with the rules for comparing it.
 * [hint] is a short, human-readable description of those rules.
 */
data class TypingChallenge(
    val text: String,
    val ignoreCase: Boolean,
    val hint: String
) {
    /** Trailing whitespace is ignored because keyboards sometimes append a space. */
    fun matches(input: String): Boolean = input.trimEnd().equals(text, ignoreCase = ignoreCase)
}

/**
 * Generates random codes for the typing mission.
 *
 * Look-alike characters (0/O, 1/l/I) are left out, since the user is typing half asleep and
 * couldn't tell which one is meant.
 */
object TypingChallengeGenerator {

    private const val UPPER = "ABCDEFGHJKLMNPQRSTUVWXYZ"
    private const val LOWER = "abcdefghijkmnpqrstuvwxyz"
    private const val DIGITS = "23456789"
    private const val SYMBOLS = "!@#\$%&*?"

    fun generate(difficulty: MissionDifficulty, random: Random = Random.Default): TypingChallenge =
        when (difficulty) {
            MissionDifficulty.EASY -> TypingChallenge(
                text = randomString(listOf(UPPER, DIGITS), length = 6, random = random),
                ignoreCase = true,
                hint = "Capitalization doesn't matter"
            )
            MissionDifficulty.MEDIUM -> TypingChallenge(
                text = randomString(listOf(UPPER, LOWER, DIGITS), length = 8, random = random),
                ignoreCase = false,
                hint = "Capitalization matters"
            )
            MissionDifficulty.HARD -> TypingChallenge(
                text = randomString(listOf(UPPER, LOWER, DIGITS, SYMBOLS), length = 10, random = random),
                ignoreCase = false,
                hint = "Capitalization and symbols matter"
            )
        }

    /** Builds a shuffled string that contains at least one character from every class in [classes]. */
    private fun randomString(classes: List<String>, length: Int, random: Random): String {
        val pool = classes.joinToString("")
        val guaranteed = classes.map { it.random(random) }
        val rest = List(length - guaranteed.size) { pool.random(random) }
        return (guaranteed + rest).shuffled(random).joinToString("")
    }
}