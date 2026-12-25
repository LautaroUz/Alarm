package com.example.alarm.ui.components.missions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alarm.model.MissionDifficulty

private const val MAX_ANSWER_LENGTH = 6

/**
 * Math mission: solve [MathProblemGenerator.problemCount] problems in a row.
 * A wrong answer only clears the input; the current problem stays the same.
 */
@Composable
fun MathMission(
    difficulty: MissionDifficulty,
    onMissionComplete: () -> Unit
) {
    val totalProblems = remember(difficulty) { MathProblemGenerator.problemCount(difficulty) }
    var problemIndex by remember(difficulty) { mutableIntStateOf(0) }
    var problem by remember(difficulty) { mutableStateOf(MathProblemGenerator.generate(difficulty)) }
    var userAnswer by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    fun submit() {
        when {
            userAnswer.trim().toIntOrNull() != problem.answer -> {
                showError = true
                userAnswer = ""
            }
            problemIndex + 1 >= totalProblems -> onMissionComplete()
            else -> {
                problemIndex++
                problem = MathProblemGenerator.generate(difficulty)
                userAnswer = ""
                showError = false
            }
        }
    }

    Text(
        text = "Problem ${problemIndex + 1} of $totalProblems",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(modifier = Modifier.height(12.dp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${problem.expression} = ?",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(20.dp))

            AnswerDisplay(answer = userAnswer, isError = showError)

            if (showError) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Incorrect — try again",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            NumPad(
                onKey = { key ->
                    showError = false
                    userAnswer = when (key) {
                        "C" -> ""
                        "⌫" -> userAnswer.dropLast(1)
                        else -> if (userAnswer.length < MAX_ANSWER_LENGTH) userAnswer + key else userAnswer
                    }
                }
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = ::submit,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text("Submit Answer", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun AnswerDisplay(answer: String, isError: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = answer.ifEmpty { "_" },
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = if (isError) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.onSurface
        )
    }
}

private val NUMPAD_ROWS = listOf(
    listOf("1", "2", "3"),
    listOf("4", "5", "6"),
    listOf("7", "8", "9"),
    listOf("C", "0", "⌫")
)

@Composable
private fun NumPad(onKey: (String) -> Unit) {
    NUMPAD_ROWS.forEach { row ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            row.forEach { label ->
                Button(
                    onClick = { onKey(label) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Text(text = label, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
