package com.mindmatrix.parisara_cycle.ui.home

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindmatrix.parisara_cycle.data.repository.RideRepository
import com.mindmatrix.parisara_cycle.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    rideRepository : RideRepository,
    onNavigateMap  : () -> Unit,
    onNavigateEco  : () -> Unit,
    onNavigatePit  : () -> Unit,
    onNavigateBuddy: () -> Unit
) {
    val month    = SimpleDateFormat("MM/yyyy", Locale.getDefault()).format(Date())
    val monthlyCo2 by rideRepository.getMonthlyCo2(month)
        .collectAsState(initial = 0.0)
    val totalDistance by rideRepository.getTotalDistance()
        .collectAsState(initial = 0.0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundWhite)
            .verticalScroll(rememberScrollState())
    ) {
        // ── Header ──────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(GreenPrimary, AccentTeal)
                    )
                )
                .padding(24.dp)
        ) {
            Column {
                Text(
                    text       = "🚴 Parisara-Cycle",
                    fontSize   = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color      = Color.White
                )
                Text(
                    text  = "Your Green Commuter Guide",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
                Text(
                    text  = "ನಿಮ್ಮ ಹಸಿರು ಪ್ರಯಾಣ ಮಾರ್ಗದರ್ಶಿ",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
        }

        // ── Quick Stats ──────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                modifier    = Modifier.weight(1f),
                emoji       = "🌿",
                value       = "${((monthlyCo2 ?: 0.0) / 1000).let {
                    "%.2f".format(it) }} kg",
                label       = "CO₂ Saved\nThis Month",
                bgColor     = GreenContainer
            )
            StatCard(
                modifier    = Modifier.weight(1f),
                emoji       = "🛣️",
                value       = "${"%.1f".format(totalDistance ?: 0.0)} km",
                label       = "Total\nDistance",
                bgColor     = GreenContainer
            )
        }

        // ── Feature Cards ─────────────────────────────────────────────────
        Text(
            text       = "What do you need?",
            fontSize   = 18.sp,
            fontWeight = FontWeight.Bold,
            color      = TextDark,
            modifier   = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        Column(
            modifier            = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FeatureCard(
                emoji    = "🗺️",
                title    = "Safe Route Map",
                subtitle = "Find cycle-friendly routes\nAvoid highways — stay safe",
                subKn    = "ಸುರಕ್ಷಿತ ಮಾರ್ಗ ಹುಡುಕಿ",
                color    = GreenPrimary,
                onClick  = onNavigateMap
            )
            FeatureCard(
                emoji    = "🌱",
                title    = "Eco Stats",
                subtitle = "Track your CO₂ savings\nSee your monthly total",
                subKn    = "ನಿಮ್ಮ CO₂ ಉಳಿತಾಯ ನೋಡಿ",
                color    = AccentTeal,
                onClick  = onNavigateEco
            )
            FeatureCard(
                emoji    = "🔧",
                title    = "Pit Stop Finder",
                subtitle = "Nearby repair shops\nWater points on your route",
                subKn    = "ಹತ್ತಿರದ ದುರಸ್ತಿ ಅಂಗಡಿ",
                color    = AccentAmber,
                onClick  = onNavigatePit
            )
            FeatureCard(
                emoji    = "👥",
                title    = "Buddy System",
                subtitle = "Find cyclists on your route\nRide together — stay safe",
                subKn    = "ಒಟ್ಟಿಗೆ ಸೈಕಲ್ ಸವಾರಿ",
                color    = GreenDark,
                onClick  = onNavigateBuddy
            )
        }

        Spacer(Modifier.height(24.dp))

        // ── Safety Tip ────────────────────────────────────────────────────
        Card(
            modifier  = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors    = CardDefaults.cardColors(
                containerColor = GreenContainer
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier          = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("💡", fontSize = 28.sp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text       = "Safety Tip",
                        fontWeight = FontWeight.Bold,
                        color      = GreenDark,
                        fontSize   = 14.sp
                    )
                    Text(
                        text     = "Always use inner village roads. They are safer, quieter and more shaded than highways.",
                        fontSize = 13.sp,
                        color    = TextGray
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun StatCard(
    modifier: Modifier,
    emoji   : String,
    value   : String,
    label   : String,
    bgColor : Color
) {
    Card(
        modifier  = modifier,
        colors    = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(2.dp),
        shape     = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier            = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, fontSize = 28.sp)
            Spacer(Modifier.height(4.dp))
            Text(
                text       = value,
                fontSize   = 20.sp,
                fontWeight = FontWeight.Bold,
                color      = GreenDark
            )
            Text(
                text     = label,
                fontSize = 11.sp,
                color    = TextGray
            )
        }
    }
}

@Composable
fun FeatureCard(
    emoji   : String,
    title   : String,
    subtitle: String,
    subKn   : String,
    color   : Color,
    onClick : () -> Unit
) {
    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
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
                    .size(56.dp)
                    .background(
                        color.copy(alpha = 0.1f),
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emoji, fontSize = 28.sp)
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text       = title,
                    fontSize   = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color      = TextDark
                )
                Text(
                    text     = subtitle,
                    fontSize = 12.sp,
                    color    = TextGray
                )
                Text(
                    text     = subKn,
                    fontSize = 11.sp,
                    color    = color
                )
            }
            Icon(
                imageVector        = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint               = color
            )
        }
    }
}