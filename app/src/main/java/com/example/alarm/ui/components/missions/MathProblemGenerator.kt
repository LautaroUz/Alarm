package com.example.alarm.ui.components.missions

import com.example.alarm.model.MissionDifficulty
import kotlin.random.Random

data class MathProblem(
    val expression: String,
    val answer: Int
)

/**
 * Generates arithmetic problems whose complexity grows with [MissionDifficulty].
 * Answers are always non-negative integers.
 */
object MathProblemGenerator {

    /** How many problems must be solved in a row to complete the mission. */
    fun problemCount(difficulty: MissionDifficulty): Int = when (difficulty) {
        MissionDifficulty.EASY -> 2
        MissionDifficulty.MEDIUM -> 3
        MissionDifficulty.HARD -> 4
    }

    fun generate(difficulty: MissionDifficulty, random: Random = Random.Default): MathProblem =
        when (difficulty) {
            MissionDifficulty.EASY -> easy(random)
            MissionDifficulty.MEDIUM -> medium(random)
            MissionDifficulty.HARD -> hard(random)
        }

    // Two-digit addition / subtraction and small times tables
    private fun easy(r: Random): MathProblem = when (r.nextInt(3)) {
        0 -> {
            val a = r.nextInt(10, 50)
            val b = r.nextInt(10, 50)
            MathProblem("$a + $b", a + b)
        }
        1 -> {
            val a = r.nextInt(20, 60)
            val b = r.nextInt(5, a)
            MathProblem("$a − $b", a - b)
        }
        else -> {
            val a = r.nextInt(3, 10)
            val b = r.nextInt(3, 10)
            MathProblem("$a × $b", a * b)
        }
    }

    // Larger operands and a bigger multiplication table
    private fun medium(r: Random): MathProblem = when (r.nextInt(3)) {
        0 -> {
            val a = r.nextInt(30, 100)
            val b = r.nextInt(30, 100)
            MathProblem("$a + $b", a + b)
        }
        1 -> {
            val a = r.nextInt(60, 160)
            val b = r.nextInt(20, a - 10)
            MathProblem("$a − $b", a - b)
        }
        else -> {
            val a = r.nextInt(6, 14)
            val b = r.nextInt(6, 14)
            MathProblem("$a × $b", a * b)
        }
    }

    // Multi-step expressions (standard operator precedence) and two-digit multiplication
    private fun hard(r: Random): MathProblem = when (r.nextInt(4)) {
        0 -> {
            val a = r.nextInt(6, 16)
            val b = r.nextInt(4, 13)
            val c = r.nextInt(10, 61)
            MathProblem("$a × $b + $c", a * b + c)
        }
        1 -> {
            val a = r.nextInt(6, 16)
            val b = r.nextInt(4, 13)
            val c = r.nextInt(5, minOf(60, a * b))
            MathProblem("$a × $b − $c", a * b - c)
        }
        2 -> {
            val a = r.nextInt(50, 200)
            val b = r.nextInt(50, 200)
            val c = r.nextInt(20, a + b - 20)
            MathProblem("$a + $b − $c", a + b - c)
        }
        else -> {
            val a = r.nextInt(12, 26)
            val b = r.nextInt(6, 13)
            MathProblem("$a × $b", a * b)
        }
    }
}
