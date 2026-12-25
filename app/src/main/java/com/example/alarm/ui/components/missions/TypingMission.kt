package com.example.alarm.ui.components.missions

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alarm.model.MissionDifficulty

/**
 * Typing mission: copy a random code exactly. The code shows live feedback, with matched
 * characters in the primary color and mistyped ones in the error color.
 */
@Composable
fun TypingMission(
    difficulty: MissionDifficulty,
    onMissionComplete: () -> Unit
) {
    val challenge = remember(difficulty) { TypingChallengeGenerator.generate(difficulty) }
    var input by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    fun submit() {
        if (challenge.matches(input)) onMissionComplete() else showError = true
    }

    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    val defaultColor = MaterialTheme.colorScheme.onSurface
    val matchedColor = MaterialTheme.colorScheme.primary
    val wrongColor = MaterialTheme.colorScheme.error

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
                text = "Type this exactly",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = buildAnnotatedString {
                    challenge.text.forEachIndexed { index, char ->
                        val color = when {
                            index >= input.length -> defaultColor
                            input[index].equals(char, ignoreCase = challenge.ignoreCase) -> matchedColor
                            else -> wrongColor
                        }
                        withStyle(SpanStyle(color = color)) { append(char) }
                    }
                },
                fontFamily = FontFamily.Monospace,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = challenge.hint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = input,
                onValueChange = {
                    input = it
                    showError = false
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                singleLine = true,
                isError = showError,
                textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 20.sp),
                supportingText = if (showError) {
                    { Text("That doesn't match — check the red characters") }
                } else null,
                // VisiblePassword turns off suggestions/autocomplete on most keyboards;
                // capitalization = None stops the keyboard from capitalizing the first letter.
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.None,
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { submit() })
            )
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = ::submit,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text("Confirm", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}