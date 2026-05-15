package com.gramaUrja.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gramaUrja.data.CROP_PUMP_TIMES
import com.gramaUrja.data.CropPumpTime
import com.gramaUrja.ui.theme.Green700
import com.gramaUrja.ui.theme.Green800
import com.gramaUrja.viewmodel.UiState
import kotlinx.coroutines.delay

@Composable
fun PumpTimerScreen(
    uiState: UiState,
    onCropSelected: (CropPumpTime) -> Unit,
    onAcresChanged: (Int) -> Unit
) {
    var timerRunning by remember { mutableStateOf(false) }
    var secondsRemaining by remember { mutableStateOf(0L) }
    var totalSeconds by remember { mutableStateOf(0L) }

    // Countdown timer logic
    LaunchedEffect(timerRunning) {
        if (timerRunning) {
            while (secondsRemaining > 0) {
                delay(1000L)
                secondsRemaining--
            }
            timerRunning = false
        }
    }

    fun startTimer() {
        totalSeconds = (uiState.pumpHours * 3600).toLong()
        secondsRemaining = totalSeconds
        timerRunning = true
    }

    fun stopTimer() {
        timerRunning = false
        secondsRemaining = 0
        totalSeconds = 0
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Text(
            "Pump Timer",
            fontSize = 28.sp,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            "Calculate optimal pump run time based on crop & acreage",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )

        // Crop selector
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Grass, null, tint = Green700, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "CROP TYPE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        letterSpacing = 1.sp
                    )
                }
                Spacer(Modifier.height(14.dp))
                CROP_PUMP_TIMES.chunked(2).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        row.forEach { crop ->
                            val isSelected = uiState.selectedCrop.crop == crop.crop
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isSelected) Green700 else Color.Transparent)
                                    .border(
                                        width = 2.dp,
                                        color = if (isSelected) Green700 else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable { onCropSelected(crop) }
                                    .padding(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        crop.crop,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        "${crop.hoursPerAcre} hrs/acre",
                                        fontSize = 11.sp,
                                        color = if (isSelected) Color.White.copy(0.8f) else MaterialTheme.colorScheme.onSurface.copy(0.5f)
                                    )
                                }
                            }
                        }
                        // Fill last row if odd number
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
        }

        // Acres selector
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Straighten, null, tint = Green700, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "LAND AREA",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        letterSpacing = 1.sp
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FilledIconButton(
                        onClick = { onAcresChanged(uiState.acres - 1) },
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = Green700)
                    ) {
                        Icon(Icons.Default.Remove, null, tint = Color.White)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "${uiState.acres}",
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Black,
                            color = Green700
                        )
                        Text(
                            "acres",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(0.5f)
                        )
                    }
                    FilledIconButton(
                        onClick = { onAcresChanged(uiState.acres + 1) },
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = Green700)
                    ) {
                        Icon(Icons.Default.Add, null, tint = Color.White)
                    }
                }
            }
        }

        // Result + timer card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Green800
            ),
            elevation = CardDefaults.cardElevation(6.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "RECOMMENDED RUNTIME",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(0.65f),
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(12.dp))

                AnimatedContent(
                    targetState = if (timerRunning) secondsRemaining else (uiState.pumpHours * 3600).toLong(),
                    label = "timer"
                ) { secs ->
                    val h = secs / 3600
                    val m = (secs % 3600) / 60
                    val s = secs % 60
                    val display = if (timerRunning)
                        "%02d:%02d:%02d".format(h, m, s)
                    else
                        "%02d:00:00".format(h)
                    Text(
                        display,
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }

                Text(
                    "${uiState.selectedCrop.crop} · ${uiState.acres} acre${if (uiState.acres > 1) "s" else ""}",
                    fontSize = 14.sp,
                    color = Color.White.copy(0.7f)
                )

                if (timerRunning && totalSeconds > 0) {
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { secondsRemaining.toFloat() / totalSeconds.toFloat() },
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)),
                        color = Color.White,
                        trackColor = Color.White.copy(0.2f)
                    )
                }

                Spacer(Modifier.height(20.dp))

                if (!timerRunning) {
                    Button(
                        onClick = { startTimer() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Green800
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, null)
                        Spacer(Modifier.width(8.dp))
                        Text("START PUMP TIMER", fontWeight = FontWeight.Black, fontSize = 15.sp)
                    }
                } else {
                    OutlinedButton(
                        onClick = { stopTimer() },
                        border = ButtonDefaults.outlinedButtonBorder.copy(width = 2.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    ) {
                        Icon(Icons.Default.Stop, null)
                        Spacer(Modifier.width(8.dp))
                        Text("STOP TIMER", fontWeight = FontWeight.Black, fontSize = 15.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(80.dp)) // nav bar clearance
    }
}
