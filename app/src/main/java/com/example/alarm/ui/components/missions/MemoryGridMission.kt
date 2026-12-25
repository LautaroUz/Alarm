package com.example.alarm.ui.components.missions

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.alarm.model.MissionDifficulty
import kotlinx.coroutines.delay

@Composable
fun MemoryGridMission(
    difficulty: MissionDifficulty,
    onMissionComplete: () -> Unit
) {
    val (gridSize, targetCount) = remember(difficulty) {
        when (difficulty) {
            MissionDifficulty.EASY -> 3 to 3
            MissionDifficulty.MEDIUM -> 4 to 5
            MissionDifficulty.HARD -> 5 to 7
        }
    }
    val totalCells = gridSize * gridSize

    var round by remember { mutableIntStateOf(0) }
    var targetCells by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var selectedCells by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var wrongCell by remember { mutableStateOf<Int?>(null) }
    var isMemorizing by remember { mutableStateOf(true) }

    // Generate pattern and show preview whenever round or difficulty changes
    LaunchedEffect(round, difficulty) {
        isMemorizing = true
        selectedCells = emptySet()
        wrongCell = null
        targetCells = (0 until totalCells).shuffled().take(targetCount).toSet()

        delay(2000L)
        isMemorizing = false
    }

    // Handle wrong tap feedback and reset with a new pattern
    LaunchedEffect(wrongCell) {
        if (wrongCell != null) {
            delay(650L)
            round++
        }
    }

    // Handle completion
    LaunchedEffect(selectedCells, targetCells) {
        if (!isMemorizing && targetCells.isNotEmpty() && selectedCells == targetCells) {
            delay(300L)
            onMissionComplete()
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = when {
                wrongCell != null -> "Wrong square! Watch the new pattern..."
                isMemorizing -> "Memorize the lit squares"
                else -> "Tap the ${targetCount - selectedCells.size} remaining squares"
            },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (wrongCell != null) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Square Grid Container
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (row in 0 until gridSize) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (col in 0 until gridSize) {
                        val index = row * gridSize + col
                        val isLit = isMemorizing && targetCells.contains(index)
                        val isFound = !isMemorizing && selectedCells.contains(index)
                        val isWrong = wrongCell == index

                        val tileColor by animateColorAsState(
                            targetValue = when {
                                isWrong -> MaterialTheme.colorScheme.error
                                isLit || isFound -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            label = "tileColor"
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(12.dp))
                                .background(tileColor)
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable(
                                    enabled = !isMemorizing && wrongCell == null && !isFound
                                ) {
                                    if (targetCells.contains(index)) {
                                        selectedCells = selectedCells + index
                                    } else {
                                        wrongCell = index
                                    }
                                }
                        )
                    }
                }
            }
        }
    }
}