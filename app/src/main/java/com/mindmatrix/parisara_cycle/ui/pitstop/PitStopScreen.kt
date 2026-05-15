package com.mindmatrix.parisara_cycle.ui.pitstop

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindmatrix.parisara_cycle.data.db.entities.PitStop
import com.mindmatrix.parisara_cycle.data.repository.PitStopRepository
import com.mindmatrix.parisara_cycle.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PitStopScreen(repository: PitStopRepository) {

    val allPitStops by repository.getAllPitStops()
        .collectAsState(initial = emptyList())

    var selectedFilter by remember { mutableStateOf("ALL") }

    val filtered = when (selectedFilter) {
        "REPAIR" -> allPitStops.filter { it.type == "REPAIR" }
        "WATER"  -> allPitStops.filter { it.type == "WATER" }
        else     -> allPitStops
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text       = "🔧 Pit Stop Finder",
                            fontWeight = FontWeight.Bold,
                            fontSize   = 20.sp
                        )
                        Text(
                            text     = "ಹತ್ತಿರದ ಸೇವಾ ಕೇಂದ್ರ",
                            fontSize = 12.sp,
                            color    = Color.White.copy(alpha = 0.8f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor    = GreenPrimary,
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundWhite)
                .padding(padding)
        ) {

            // ── Filter Chips ─────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Triple("ALL",    "All",          "🗺️"),
                    Triple("REPAIR", "Repair Shops", "🔧"),
                    Triple("WATER",  "Water Points", "💧")
                ).forEach { (key, label, emoji) ->
                    FilterChip(
                        selected = selectedFilter == key,
                        onClick  = { selectedFilter = key },
                        label    = { Text("$emoji $label", fontSize = 13.sp) },
                        colors   = FilterChipDefaults.filterChipColors(
                            selectedContainerColor    = GreenPrimary,
                            selectedLabelColor        = Color.White
                        )
                    )
                }
            }

            // ── Info Banner ──────────────────────────────────────────────
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                colors   = CardDefaults.cardColors(containerColor = GreenContainer),
                shape    = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier          = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("ℹ️", fontSize = 20.sp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text     = "Showing ${filtered.size} pit stops near your area. Tap any to see details.",
                        fontSize = 12.sp,
                        color    = TextGray
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // ── Pit Stop List ────────────────────────────────────────────
            if (filtered.isEmpty()) {
                Box(
                    modifier         = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🔍", fontSize = 48.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text     = "No pit stops found",
                            fontSize = 16.sp,
                            color    = TextGray
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding      = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered) { pitStop ->
                        PitStopCard(pitStop = pitStop)
                    }
                }
            }
        }
    }
}

@Composable
fun PitStopCard(pitStop: PitStop) {
    val (emoji, color) = when (pitStop.type) {
        "REPAIR" -> Pair("🔧", AccentAmber)
        "WATER"  -> Pair("💧", AccentTeal)
        else     -> Pair("📍", GreenPrimary)
    }

    Card(
        modifier  = Modifier.fillMaxWidth(),
        colors    = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(4.dp),
        shape     = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier          = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier         = Modifier
                    .size(52.dp)
                    .background(
                        color.copy(alpha = 0.12f),
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emoji, fontSize = 26.sp)
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text       = pitStop.name,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 15.sp,
                    color      = TextDark
                )
                Text(
                    text     = pitStop.address,
                    fontSize = 12.sp,
                    color    = TextGray
                )
                if (pitStop.phone.isNotEmpty()) {
                    Text(
                        text     = "📞 ${pitStop.phone}",
                        fontSize = 12.sp,
                        color    = GreenPrimary
                    )
                }
                Surface(
                    color  = color.copy(alpha = 0.15f),
                    shape  = RoundedCornerShape(4.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        text     = pitStop.type,
                        fontSize = 10.sp,
                        color    = color,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}