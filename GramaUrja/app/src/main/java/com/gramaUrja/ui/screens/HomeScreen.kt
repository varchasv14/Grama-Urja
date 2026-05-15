package com.gramaUrja.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gramaUrja.data.PowerStatus
import com.gramaUrja.data.Zone
import com.gramaUrja.ui.theme.Green700
import com.gramaUrja.ui.theme.Green800
import com.gramaUrja.ui.theme.Green900
import com.gramaUrja.ui.theme.RedStrong
import com.gramaUrja.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: UiState,
    onZoneSelected: (String) -> Unit,
    onPowerOn: () -> Unit,
    onPowerOff: () -> Unit,
    onSignOut: () -> Unit
) {
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "GRAMA-URJA",
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.sp,
                            fontSize = 20.sp
                        )
                        Text(
                            "Community Smart Grid",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Green700,
                    titleContentColor = Color.White
                ),
                actions = {
                    IconButton(onClick = onSignOut) {
                        Icon(
                            Icons.Default.Logout,
                            contentDescription = "Sign out",
                            tint = Color.White
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Zone selector card
            ZoneSelectorCard(
                zones = uiState.zones,
                selectedZoneId = uiState.selectedZoneId,
                onZoneSelected = onZoneSelected
            )

            // Power status card
            PowerStatusCard(
                zone = uiState.selectedZone,
                isUpdating = uiState.isUpdating,
                onPowerOn = onPowerOn,
                onPowerOff = onPowerOff
            )

            // Error snackbar
            uiState.error?.let {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Warning, null, tint = MaterialTheme.colorScheme.error)
                        Text(it, color = MaterialTheme.colorScheme.onErrorContainer, fontSize = 14.sp)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZoneSelectorCard(
    zones: List<Zone>,
    selectedZoneId: String?,
    onZoneSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedZone = zones.find { it.id == selectedZoneId }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, null, tint = Green700, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    "YOUR ZONE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    letterSpacing = 1.sp
                )
            }
            Spacer(Modifier.height(12.dp))
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = selectedZone?.name ?: "Select Village",
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    textStyle = LocalTextStyle.current.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp)
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    zones.forEach { zone ->
                        DropdownMenuItem(
                            text = {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(zone.name, fontWeight = FontWeight.Bold)
                                    StatusPill(zone.status)
                                }
                            },
                            onClick = {
                                onZoneSelected(zone.id)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatusPill(status: PowerStatus) {
    val (color, label) = when (status) {
        PowerStatus.ON      -> Pair(Green700, "ON")
        PowerStatus.OFF     -> Pair(RedStrong, "OFF")
        PowerStatus.UNKNOWN -> Pair(Color.Gray, "?")
    }
    Surface(
        color = color.copy(alpha = 0.12f),
        shape = CircleShape
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
fun PowerStatusCard(
    zone: Zone?,
    isUpdating: Boolean,
    onPowerOn: () -> Unit,
    onPowerOff: () -> Unit
) {
    val isPowerOn = zone?.status == PowerStatus.ON

    // Pulse animation for ON state
    val pulse by rememberInfiniteTransition(label = "power").animateFloat(
        initialValue = 1f,
        targetValue = if (isPowerOn) 1.06f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Big status circle
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .scale(pulse)
                    .clip(CircleShape)
                    .background(
                        if (isPowerOn) Green700.copy(alpha = 0.1f)
                        else RedStrong.copy(alpha = 0.08f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Power,
                        contentDescription = null,
                        tint = if (isPowerOn) Green700 else RedStrong,
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = zone?.status?.name ?: "...",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isPowerOn) Green700 else RedStrong
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            AnimatedContent(targetState = isPowerOn, label = "status_text") { on ->
                Text(
                    text = if (on) "Power is Active" else "Power is Missing",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(Modifier.height(8.dp))

            // Freshness / last seen
            zone?.updatedAt?.let { ts ->
                val date = ts.toDate()
                val diff = (System.currentTimeMillis() - date.time) / 1000
                val freshness = when {
                    diff < 60  -> "just now"
                    diff < 3600 -> "${diff / 60} min ago"
                    else -> "${diff / 3600} hr ago"
                }
                val reporter = zone.updatedByEmail.substringBefore("@").ifEmpty { "a member" }
                Text(
                    text = "Last seen $freshness · by $reporter",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(32.dp))

            // Big report buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // POWER ON button
                Button(
                    onClick = onPowerOn,
                    enabled = !isUpdating,
                    colors = ButtonDefaults.buttonColors(containerColor = Green700),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(80.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.height(4.dp))
                        Text("I HAVE\nPOWER", fontWeight = FontWeight.Black, fontSize = 12.sp, textAlign = TextAlign.Center)
                    }
                }
                // NO POWER button
                OutlinedButton(
                    onClick = onPowerOff,
                    enabled = !isUpdating,
                    border = ButtonDefaults.outlinedButtonBorder.copy(width = 2.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RedStrong),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(80.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Warning, null, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.height(4.dp))
                        Text("NO\nPOWER", fontWeight = FontWeight.Black, fontSize = 12.sp, textAlign = TextAlign.Center)
                    }
                }
            }

            if (isUpdating) {
                Spacer(Modifier.height(16.dp))
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = Green700)
            }
        }
    }
}
