package com.example.alarm.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.launch

@Composable
fun FourDigitTimeWheelDialog(
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    var totalMinutes by remember { mutableStateOf(initialHour * 60 + initialMinute) }

    val currentHour = (totalMinutes / 60).mod(24)
    val currentMinute = totalMinutes.mod(60)

    val h1 = currentHour / 10
    val h2 = currentHour % 10
    val m1 = currentMinute / 10
    val m2 = currentMinute % 10

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Select Time",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Tens of hours (0..2)
                    CyclicalDigitWheel(
                        value = h1,
                        rangeSize = 3,
                        onStep = { delta ->
                            val targetH1 = (h1 + delta).mod(3)
                            var newHour = targetH1 * 10 + h2
                            if (newHour >= 24) newHour = targetH1 * 10 // Clamp 24-29 -> 20
                            totalMinutes = newHour * 60 + currentMinute
                        }
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    // Units of hours (0..9, wraps 23 <-> 00 cleanly)
                    CyclicalDigitWheel(
                        value = h2,
                        rangeSize = 10,
                        onStep = { delta ->
                            totalMinutes = (totalMinutes + delta * 60).mod(1440)
                        }
                    )

                    Text(
                        text = ":",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    // Tens of minutes (0..5, carries +/- 10 mins into hours)
                    CyclicalDigitWheel(
                        value = m1,
                        rangeSize = 6,
                        onStep = { delta ->
                            totalMinutes = (totalMinutes + delta * 10).mod(1440)
                        }
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    // Units of minutes (0..9, carries +/- 1 min into tens of minutes and hours)
                    CyclicalDigitWheel(
                        value = m2,
                        rangeSize = 10,
                        onStep = { delta ->
                            totalMinutes = (totalMinutes + delta).mod(1440)
                        }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = { onConfirm(currentHour, currentMinute) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("OK", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CyclicalDigitWheel(
    value: Int,
    rangeSize: Int,
    onStep: (Int) -> Unit
) {
    val itemHeight = 44.dp
    // Large virtual list centered in the middle so user can scroll infinitely either way
    val totalVirtualItems = rangeSize * 1000
    val middleBase = (totalVirtualItems / 2) - ((totalVirtualItems / 2) % rangeSize)

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = middleBase + value)
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val coroutineScope = rememberCoroutineScope()

    var lastIndex by remember { mutableIntStateOf(middleBase + value) }
    var isProgrammaticScroll by remember { mutableStateOf(false) }

    // Detect user scroll steps and emit delta (+1 or -1, etc.)
    LaunchedEffect(listState.firstVisibleItemIndex) {
        val currentIdx = listState.firstVisibleItemIndex
        if (!isProgrammaticScroll && currentIdx != lastIndex) {
            val delta = currentIdx - lastIndex
            lastIndex = currentIdx
            onStep(delta)
        }
    }

    // Sync wheel position if another wheel caused a carryover update to `value`
    LaunchedEffect(value) {
        val currentDigit = listState.firstVisibleItemIndex.mod(rangeSize)
        if (currentDigit != value) {
            var diff = (value - currentDigit).mod(rangeSize)
            if (diff > rangeSize / 2) diff -= rangeSize
            val targetIdx = listState.firstVisibleItemIndex + diff

            isProgrammaticScroll = true
            lastIndex = targetIdx
            listState.animateScrollToItem(targetIdx)
            isProgrammaticScroll = false
        }
    }

    Box(
        modifier = Modifier
            .width(52.dp)
            .height(itemHeight * 3),
        contentAlignment = Alignment.Center
    ) {
        // Highlight bar for center row
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(itemHeight)
                .background(
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    RoundedCornerShape(10.dp)
                )
        )

        LazyColumn(
            state = listState,
            flingBehavior = flingBehavior,
            contentPadding = PaddingValues(vertical = itemHeight),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize()
        ) {
            items(totalVirtualItems) { index ->
                val digit = index.mod(rangeSize)
                val isCenter = index == listState.firstVisibleItemIndex
                Box(
                    modifier = Modifier.height(itemHeight),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = digit.toString(),
                        fontSize = if (isCenter) 30.sp else 20.sp,
                        fontWeight = if (isCenter) FontWeight.Bold else FontWeight.Normal,
                        color = if (isCenter) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}