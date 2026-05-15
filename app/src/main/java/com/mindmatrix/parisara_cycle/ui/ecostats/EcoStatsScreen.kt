package com.mindmatrix.parisara_cycle.ui.ecostats

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindmatrix.parisara_cycle.data.db.entities.Ride
import com.mindmatrix.parisara_cycle.data.repository.RideRepository
import com.mindmatrix.parisara_cycle.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcoStatsScreen(repository: RideRepository) {

    val scope   = rememberCoroutineScope()
    val today   = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
    val month   = SimpleDateFormat("MM/yyyy", Locale.getDefault()).format(Date())

    val dailyCo2   by repository.getDailyCo2(today).collectAsState(initial = 0.0)
    val monthlyCo2 by repository.getMonthlyCo2(month).collectAsState(initial = 0.0)
    val totalCo2   by repository.getTotalCo2().collectAsState(initial = 0.0)
    val totalDist  by repository.getTotalDistance().collectAsState(initial = 0.0)
    val allRides   by repository.getAllRides().collectAsState(initial = emptyList())

    var showLogDialog by remember { mutableStateOf(false) }
    var distanceInput by remember { mutableStateOf("") }

    // Animation for CO2 counter
    val animatedCo2 by animateFloatAsState(
        targetValue   = (totalCo2 ?: 0.0).toFloat(),
        animationSpec = tween(1500, easing = EaseOutCubic),
        label         = "co2anim"
    )

    // Trees saved (1 tree absorbs ~21kg CO2 per year = 21000g)
    val treesSaved = ((totalCo2 ?: 0.0) / 21000.0)

    // Achievements
    val achievements = buildList {
        val rides  = allRides.size
        val co2    = totalCo2 ?: 0.0
        val dist   = totalDist ?: 0.0
        if (rides  >= 1)    add(Triple("🚴", "First Ride!", "You started cycling"))
        if (rides  >= 10)   add(Triple("⭐", "10 Rides!", "Cycling habit formed"))
        if (rides  >= 25)   add(Triple("🏆", "25 Rides!", "Cycling champion"))
        if (co2    >= 1000) add(Triple("🌱", "1 kg CO₂ Saved!", "Real impact"))
        if (co2    >= 5000) add(Triple("🌳", "5 kg CO₂ Saved!", "Tree saver"))
        if (dist   >= 10)   add(Triple("🛣️", "10 km Cycled!", "Distance achiever"))
        if (dist   >= 50)   add(Triple("🏅", "50 km Cycled!", "Long distance cyclist"))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text       = "🌱 Eco Stats",
                            fontWeight = FontWeight.Bold,
                            fontSize   = 20.sp
                        )
                        Text(
                            text     = "ಪರಿಸರ ಅಂಕಿಅಂಶ",
                            fontSize = 12.sp,
                            color    = Color.White.copy(alpha = 0.8f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor    = GreenPrimary,
                    titleContentColor = Color.White
                ),
                actions = {
                    IconButton(onClick = { showLogDialog = true }) {
                        Icon(Icons.Filled.Add, contentDescription = "Log Ride",
                            tint = Color.White)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundWhite)
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // ── Hero CO2 Banner ──────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(GreenPrimary, AccentTeal))
                    )
                    .padding(28.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🌍", fontSize = 52.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text       = "${"%.0f".format(animatedCo2)} g",
                        fontSize   = 52.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color      = Color.White
                    )
                    Text(
                        text      = "Total CO₂ Saved",
                        fontSize  = 16.sp,
                        color     = Color.White.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text      = "ಒಟ್ಟು CO₂ ಉಳಿತಾಯ",
                        fontSize  = 13.sp,
                        color     = Color.White.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(16.dp))

                    // Trees saved
                    Surface(
                        color  = Color.White.copy(alpha = 0.2f),
                        shape  = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier          = Modifier.padding(
                                horizontal = 20.dp, vertical = 8.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🌳", fontSize = 20.sp)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text       = "${"%.3f".format(treesSaved)} trees equivalent saved!",
                                color      = Color.White,
                                fontSize   = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── Stats Grid ───────────────────────────────────────────
            Row(
                modifier              = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EcoCard(
                    modifier = Modifier.weight(1f),
                    emoji    = "📅",
                    title    = "Today",
                    value    = "${"%.0f".format(dailyCo2 ?: 0.0)} g",
                    subtitle = "ಇಂದು"
                )
                EcoCard(
                    modifier = Modifier.weight(1f),
                    emoji    = "📆",
                    title    = "This Month",
                    value    = "${"%.2f".format((monthlyCo2 ?: 0.0) / 1000)} kg",
                    subtitle = "ಈ ತಿಂಗಳು"
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier              = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EcoCard(
                    modifier = Modifier.weight(1f),
                    emoji    = "🛣️",
                    title    = "Distance",
                    value    = "${"%.1f".format(totalDist ?: 0.0)} km",
                    subtitle = "ಒಟ್ಟು ದೂರ"
                )
                EcoCard(
                    modifier = Modifier.weight(1f),
                    emoji    = "🚴",
                    title    = "Total Rides",
                    value    = "${allRides.size}",
                    subtitle = "ಒಟ್ಟು ಸವಾರಿ"
                )
            }

            Spacer(Modifier.height(16.dp))

            // ── Weekly Bar Chart ─────────────────────────────────────
            if (allRides.isNotEmpty()) {
                Card(
                    modifier  = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors    = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    elevation = CardDefaults.cardElevation(3.dp),
                    shape     = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text       = "📊 This Week's CO₂ Savings",
                            fontWeight = FontWeight.Bold,
                            fontSize   = 14.sp,
                            color      = TextDark
                        )
                        Spacer(Modifier.height(12.dp))
                        WeeklyBarChart(rides = allRides)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            // ── Formula Info ─────────────────────────────────────────
            Card(
                modifier  = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors    = CardDefaults.cardColors(containerColor = GreenContainer),
                shape     = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text       = "⚡ How We Calculate",
                        fontWeight = FontWeight.Bold,
                        color      = GreenDark,
                        fontSize   = 14.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text       = "CO₂ Saved = Distance (km) × 120 grams",
                        fontSize   = 13.sp,
                        color      = GreenDark,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text     = "Every km cycled instead of a petrol scooter saves 120g CO₂ — the average emission of Indian two-wheelers.",
                        fontSize = 12.sp,
                        color    = TextGray,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── Achievements ──────────────────────────────────────────
            if (achievements.isNotEmpty()) {
                Text(
                    text       = "🏆 Your Achievements",
                    fontWeight = FontWeight.Bold,
                    fontSize   = 16.sp,
                    color      = TextDark,
                    modifier   = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(8.dp))
                achievements.forEach { (emoji, title, desc) ->
                    Card(
                        modifier  = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        colors    = CardDefaults.cardColors(
                            containerColor = GreenContainer
                        ),
                        shape     = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier          = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = emoji, fontSize = 28.sp)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text       = title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize   = 14.sp,
                                    color      = GreenDark
                                )
                                Text(
                                    text     = desc,
                                    fontSize = 12.sp,
                                    color    = TextGray
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            // ── Log Ride Button ───────────────────────────────────────
            Button(
                onClick  = { showLogDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(52.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                shape    = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text       = "Log a Ride",
                    fontSize   = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(16.dp))

            // ── Recent Rides ──────────────────────────────────────────
            if (allRides.isNotEmpty()) {
                Text(
                    text       = "Recent Rides",
                    fontWeight = FontWeight.Bold,
                    fontSize   = 16.sp,
                    color      = TextDark,
                    modifier   = Modifier.padding(
                        horizontal = 16.dp, vertical = 8.dp
                    )
                )
                allRides.take(5).forEach { ride ->
                    RideItem(ride = ride)
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    // ── Log Ride Dialog ───────────────────────────────────────────────
    if (showLogDialog) {
        AlertDialog(
            onDismissRequest = { showLogDialog = false },
            title = {
                Text("🚴 Log a Ride", fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    Text(
                        text     = "Enter the distance you cycled today:",
                        fontSize = 14.sp,
                        color    = TextGray
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value         = distanceInput,
                        onValueChange = { distanceInput = it },
                        label         = { Text("Distance (km)") },
                        placeholder   = { Text("e.g. 3.5") },
                        modifier      = Modifier.fillMaxWidth(),
                        singleLine    = true
                    )
                    Spacer(Modifier.height(8.dp))
                    val dist = distanceInput.toDoubleOrNull() ?: 0.0
                    if (dist > 0) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = GreenContainer
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    "You will save:",
                                    fontSize = 12.sp,
                                    color    = TextGray
                                )
                                Text(
                                    "${"%.0f".format(dist * 120)} grams of CO₂",
                                    fontSize   = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color      = GreenPrimary
                                )
                                Text(
                                    "= ${"%.4f".format(dist * 120 / 21000)} trees equivalent",
                                    fontSize = 11.sp,
                                    color    = TextGray
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val dist = distanceInput.toDoubleOrNull()
                        if (dist != null && dist > 0) {
                            scope.launch {
                                repository.saveRide(
                                    Ride(
                                        distanceKm    = dist,
                                        co2SavedGrams = dist * 120,
                                        date  = SimpleDateFormat(
                                            "dd/MM/yyyy",
                                            Locale.getDefault()
                                        ).format(Date()),
                                        month = SimpleDateFormat(
                                            "MM/yyyy",
                                            Locale.getDefault()
                                        ).format(Date())
                                    )
                                )
                            }
                            distanceInput = ""
                            showLogDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GreenPrimary
                    )
                ) {
                    Text("Save Ride")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = {
                    showLogDialog = false
                    distanceInput = ""
                }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// ── Weekly Bar Chart ──────────────────────────────────────────────────
@Composable
fun WeeklyBarChart(rides: List<Ride>) {
    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val sdf  = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val cal  = Calendar.getInstance()

    val weekData = days.mapIndexed { index, day ->
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY + index)
        val dateStr = sdf.format(cal.time)
        val co2 = rides
            .filter { it.date == dateStr }
            .sumOf { it.co2SavedGrams }
        Pair(day, co2)
    }

    val maxCo2 = weekData.maxOfOrNull { it.second } ?: 1.0
    val maxBar = if (maxCo2 == 0.0) 1.0 else maxCo2

    Row(
        modifier              = Modifier
            .fillMaxWidth()
            .height(100.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment     = Alignment.Bottom
    ) {
        weekData.forEach { (day, co2) ->
            val fraction = (co2 / maxBar).toFloat()
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                modifier            = Modifier.weight(1f)
            ) {
                if (co2 > 0) {
                    Text(
                        text     = "${co2.toInt()}g",
                        fontSize = 8.sp,
                        color    = GreenPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height((fraction * 70).dp.coerceAtLeast(4.dp))
                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                        .background(
                            if (co2 > 0) GreenPrimary
                            else DividerGray
                        )
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text     = day,
                    fontSize = 10.sp,
                    color    = TextGray
                )
            }
        }
    }
}

@Composable
fun EcoCard(
    modifier : Modifier,
    emoji    : String,
    title    : String,
    value    : String,
    subtitle : String
) {
    Card(
        modifier  = modifier,
        colors    = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(3.dp),
        shape     = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier            = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, fontSize = 24.sp)
            Spacer(Modifier.height(4.dp))
            Text(
                text       = value,
                fontSize   = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color      = GreenPrimary
            )
            Text(
                text       = title,
                fontSize   = 12.sp,
                color      = TextDark,
                fontWeight = FontWeight.Medium
            )
            Text(
                text     = subtitle,
                fontSize = 11.sp,
                color    = TextGray
            )
        }
    }
}

@Composable
fun RideItem(ride: Ride) {
    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors    = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(2.dp),
        shape     = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier          = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("🚴", fontSize = 24.sp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text       = "${"%.1f".format(ride.distanceKm)} km",
                    fontWeight = FontWeight.Bold,
                    color      = TextDark,
                    fontSize   = 15.sp
                )
                Text(
                    text     = ride.date,
                    fontSize = 12.sp,
                    color    = TextGray
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text       = "${"%.0f".format(ride.co2SavedGrams)}g CO₂",
                    fontSize   = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color      = GreenPrimary
                )
                Text(
                    text     = "saved",
                    fontSize = 10.sp,
                    color    = TextGray
                )
            }
        }
    }
}