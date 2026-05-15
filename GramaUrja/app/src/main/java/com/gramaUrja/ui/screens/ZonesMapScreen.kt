package com.gramaUrja.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gramaUrja.data.PowerStatus
import com.gramaUrja.data.Zone
import com.gramaUrja.ui.theme.Green700
import com.gramaUrja.ui.theme.GreenLight
import com.gramaUrja.ui.theme.RedStrong

@Composable
fun ZonesMapScreen(zones: List<Zone>) {
    val onCount  = zones.count { it.status == PowerStatus.ON }
    val offCount = zones.count { it.status == PowerStatus.OFF }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("All Zones", fontSize = 28.sp, fontWeight = FontWeight.Black)
        Text(
            "Live community power map",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(0.55f)
        )

        // Summary row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SummaryChip(
                label = "ACTIVE",
                count = onCount,
                color = Green700,
                modifier = Modifier.weight(1f)
            )
            SummaryChip(
                label = "NO POWER",
                count = offCount,
                color = RedStrong,
                modifier = Modifier.weight(1f)
            )
            SummaryChip(
                label = "TOTAL",
                count = zones.size,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f)
            )
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(zones, key = { it.id }) { zone ->
                ZoneListItem(zone = zone)
            }
            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

@Composable
fun SummaryChip(label: String, count: Int, color: Color, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                count.toString(),
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = color
            )
            Text(
                label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = color.copy(0.8f),
                letterSpacing = 0.5.sp
            )
        }
    }
}

@Composable
fun ZoneListItem(zone: Zone) {
    val isPowerOn = zone.status == PowerStatus.ON
    val statusColor = if (isPowerOn) Green700 else RedStrong

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Status dot
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(statusColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPowerOn) Icons.Default.Power else Icons.Default.PowerOff,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(28.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    zone.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                zone.updatedAt?.let { ts ->
                    val diff = (System.currentTimeMillis() - ts.toDate().time) / 1000
                    val freshness = when {
                        diff < 60   -> "just now"
                        diff < 3600 -> "${diff / 60} min ago"
                        else        -> "${diff / 3600} hr ago"
                    }
                    Text(
                        "Updated $freshness",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(0.5f)
                    )
                }
            }

            Surface(
                color = statusColor.copy(alpha = 0.12f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    zone.status.name,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    color = statusColor,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp
                )
            }
        }
    }
}
