package com.mindmatrix.parisara_cycle.ui.map

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.mindmatrix.parisara_cycle.data.db.entities.Hazard
import com.mindmatrix.parisara_cycle.data.repository.HazardRepository
import com.mindmatrix.parisara_cycle.ui.theme.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(repository: HazardRepository) {

    val context  = LocalContext.current
    val scope    = rememberCoroutineScope()
    val hazards  by repository.getAllHazards()
        .collectAsState(initial = emptyList())

    var showReportDialog by remember { mutableStateOf(false) }
    var hazardType       by remember { mutableStateOf("POTHOLE") }
    var description      by remember { mutableStateOf("") }
    var reporterName     by remember { mutableStateOf("") }
    var selectedTab      by remember { mutableStateOf(0) }

    // ── Live Location State ──────────────────────────────────────────
    var userLocation     by remember { mutableStateOf<LatLng?>(null) }
    var locationGranted  by remember { mutableStateOf(false) }
    var isLoadingLocation by remember { mutableStateOf(false) }

    val defaultLocation  = LatLng(12.5241, 76.8956)

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            userLocation ?: defaultLocation, 15f
        )
    }

    // ── Permission Launcher ──────────────────────────────────────────
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        locationGranted = fineGranted || coarseGranted

        if (locationGranted) {
            isLoadingLocation = true
            scope.launch {
                try {
                    val fusedClient = LocationServices.getFusedLocationProviderClient(context)
                    val location = fusedClient.lastLocation.await()
                    if (location != null) {
                        val latLng = LatLng(location.latitude, location.longitude)
                        userLocation = latLng
                        cameraPositionState.position =
                            CameraPosition.fromLatLngZoom(latLng, 15f)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                } finally {
                    isLoadingLocation = false
                }
            }
        }
    }

    // ── Check Permission on Launch ───────────────────────────────────
    LaunchedEffect(Unit) {
        val fineLocation = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        )
        if (fineLocation == PackageManager.PERMISSION_GRANTED) {
            locationGranted = true
            isLoadingLocation = true
            try {
                val fusedClient = LocationServices.getFusedLocationProviderClient(context)
                val location = fusedClient.lastLocation.await()
                if (location != null) {
                    val latLng = LatLng(location.latitude, location.longitude)
                    userLocation = latLng
                    cameraPositionState.position =
                        CameraPosition.fromLatLngZoom(latLng, 15f)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoadingLocation = false
            }
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text       = "🗺️ Safe Route Map",
                            fontWeight = FontWeight.Bold,
                            fontSize   = 20.sp
                        )
                        Text(
                            text     = "ಸುರಕ್ಷಿತ ಮಾರ್ಗ ನಕ್ಷೆ",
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
                    // My Location Button
                    IconButton(onClick = {
                        userLocation?.let {
                            scope.launch {
                                cameraPositionState.position =
                                    CameraPosition.fromLatLngZoom(it, 16f)
                            }
                        } ?: locationPermissionLauncher.launch(
                            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
                        )
                    }) {
                        Icon(
                            Icons.Filled.MyLocation,
                            contentDescription = "My Location",
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = { showReportDialog = true }) {
                        Icon(
                            Icons.Filled.AddLocation,
                            contentDescription = "Report Hazard",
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
                .background(BackgroundWhite)
                .padding(padding)
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor   = GreenPrimary,
                contentColor     = Color.White
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick  = { selectedTab = 0 },
                    text     = { Text("Map View") },
                    icon     = {
                        Icon(Icons.Filled.Map, contentDescription = null)
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick  = { selectedTab = 1 },
                    text     = { Text("Hazards (${hazards.size})") },
                    icon     = {
                        Icon(Icons.Filled.Warning, contentDescription = null)
                    }
                )
            }

            when (selectedTab) {
                0 -> MapViewTab(
                    cameraPositionState = cameraPositionState,
                    userLocation        = userLocation,
                    hazards             = hazards,
                    isLoadingLocation   = isLoadingLocation,
                    onReportClick       = { showReportDialog = true }
                )
                1 -> HazardListTab(
                    hazards  = hazards,
                    onUpvote = { id ->
                        scope.launch { repository.upvote(id) }
                    }
                )
            }
        }
    }

    // ── Report Hazard Dialog ─────────────────────────────────────────
    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = {
                Text("📍 Report a Hazard", fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    Text(
                        text     = "Help other cyclists by reporting road problems:",
                        fontSize = 13.sp,
                        color    = TextGray
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text       = "Hazard Type:",
                        fontWeight = FontWeight.Medium,
                        fontSize   = 13.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            Triple("POTHOLE",            "🕳️ Pothole",  PotholeOrange),
                            Triple("DANGEROUS_JUNCTION", "⚠️ Junction", DangerRed),
                            Triple("BLOCKED",            "🚧 Blocked",  BlockedPurple)
                        ).forEach { (key, label, color) ->
                            FilterChip(
                                selected = hazardType == key,
                                onClick  = { hazardType = key },
                                label    = { Text(label, fontSize = 11.sp) },
                                colors   = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = color,
                                    selectedLabelColor     = Color.White
                                )
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value         = reporterName,
                        onValueChange = { reporterName = it },
                        label         = { Text("Your Name") },
                        modifier      = Modifier.fillMaxWidth(),
                        singleLine    = true
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value         = description,
                        onValueChange = { description = it },
                        label         = { Text("Description") },
                        placeholder   = { Text("e.g. Deep pothole near school gate") },
                        modifier      = Modifier.fillMaxWidth(),
                        maxLines      = 3
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text     = "📍 Location: ${
                            userLocation?.let {
                                "${"%.4f".format(it.latitude)}, ${"%.4f".format(it.longitude)}"
                            } ?: "Default location"
                        }",
                        fontSize = 11.sp,
                        color    = GreenPrimary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (description.isNotBlank() && reporterName.isNotBlank()) {
                            val reportLat = userLocation?.latitude ?: 12.5241
                            val reportLng = userLocation?.longitude ?: 76.8956
                            scope.launch {
                                repository.reportHazard(
                                    Hazard(
                                        latitude    = reportLat,
                                        longitude   = reportLng,
                                        type        = hazardType,
                                        description = description,
                                        reportedBy  = reporterName
                                    )
                                )
                            }
                            description      = ""
                            reporterName     = ""
                            hazardType       = "POTHOLE"
                            showReportDialog = false
                            selectedTab      = 1
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DangerRed
                    )
                ) {
                    Icon(Icons.Filled.Flag, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Report")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showReportDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// ── Map View Tab with Live Location ──────────────────────────────────
@Composable
fun MapViewTab(
    cameraPositionState : CameraPositionState,
    userLocation        : LatLng?,
    hazards             : List<Hazard>,
    isLoadingLocation   : Boolean,
    onReportClick       : () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // ── Google Map ───────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
            ) {
                GoogleMap(
                    modifier            = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState,
                    properties          = MapProperties(
                        mapType              = MapType.NORMAL,
                        isMyLocationEnabled  = false
                    ),
                    uiSettings = MapUiSettings(
                        zoomControlsEnabled     = true,
                        myLocationButtonEnabled = false,
                        compassEnabled          = true
                    )
                ) {
                    // ── User Live Location Marker ────────────────────
                    userLocation?.let { loc ->
                        Marker(
                            state   = MarkerState(position = loc),
                            title   = "📍 You are here!",
                            snippet = "Your current location",
                            icon    = BitmapDescriptorFactory.defaultMarker(
                                BitmapDescriptorFactory.HUE_AZURE
                            )
                        )

                        // Blue accuracy circle
                        Circle(
                            center      = loc,
                            radius      = 50.0,
                            fillColor   = Color(0x220000FF),
                            strokeColor = Color(0x880000FF),
                            strokeWidth = 2f
                        )
                    }

                    // ── Hazard Markers ON the Map ────────────────────
                    hazards.forEach { hazard ->
                        val (hue, title) = when (hazard.type) {
                            "POTHOLE"            ->
                                Pair(BitmapDescriptorFactory.HUE_ORANGE, "🕳️ Pothole")
                            "DANGEROUS_JUNCTION" ->
                                Pair(BitmapDescriptorFactory.HUE_RED, "⚠️ Danger")
                            "BLOCKED"            ->
                                Pair(BitmapDescriptorFactory.HUE_VIOLET, "🚧 Blocked")
                            else                 ->
                                Pair(BitmapDescriptorFactory.HUE_YELLOW, "⚠️ Hazard")
                        }
                        Marker(
                            state   = MarkerState(
                                position = LatLng(hazard.latitude, hazard.longitude)
                            ),
                            title   = title,
                            snippet = hazard.description,
                            icon    = BitmapDescriptorFactory.defaultMarker(hue)
                        )
                    }
                }

                // Loading indicator
                if (isLoadingLocation) {
                    Card(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 8.dp),
                        colors   = CardDefaults.cardColors(
                            containerColor = GreenPrimary
                        ),
                        shape    = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier          = Modifier.padding(
                                horizontal = 16.dp, vertical = 8.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier  = Modifier.size(16.dp),
                                color     = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text     = "Getting your location...",
                                color    = Color.White,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                // Location found badge
                if (userLocation != null && !isLoadingLocation) {
                    Card(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 8.dp),
                        colors   = CardDefaults.cardColors(
                            containerColor = GreenPrimary
                        ),
                        shape    = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier          = Modifier.padding(
                                horizontal = 16.dp, vertical = 8.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint     = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text     = "📍 Live location active",
                                color    = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // ── Hazard Legend ────────────────────────────────────────
            if (hazards.isNotEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors   = CardDefaults.cardColors(
                        containerColor = SurfaceWhite
                    ),
                    elevation = CardDefaults.cardElevation(2.dp),
                    shape     = RoundedCornerShape(10.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text       = "⚠️ ${hazards.size} hazards on this route",
                            fontWeight = FontWeight.Bold,
                            fontSize   = 13.sp,
                            color      = DangerRed
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            LegendItem("🟠", "Pothole")
                            LegendItem("🔴", "Junction")
                            LegendItem("🟣", "Blocked")
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            // ── Safe Route Tips ──────────────────────────────────────
            Text(
                text       = "Safe Route Tips",
                fontWeight = FontWeight.Bold,
                fontSize   = 16.sp,
                color      = TextDark,
                modifier   = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(Modifier.height(8.dp))

            listOf(
                Triple("🛤️", "Use inner village lanes",
                    "Avoid national and state highways"),
                Triple("🌳", "Prefer shaded routes",
                    "Tree-lined roads are cooler and safer"),
                Triple("⏰", "Cycle during off-peak hours",
                    "6–8 AM and 5–7 PM are best"),
                Triple("👥", "Use the Buddy System",
                    "Riding in a group is safer")
            ).forEach { (emoji, title, subtitle) ->
                Card(
                    modifier  = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    colors    = CardDefaults.cardColors(
                        containerColor = SurfaceWhite
                    ),
                    elevation = CardDefaults.cardElevation(2.dp),
                    shape     = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier          = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = emoji, fontSize = 24.sp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text       = title,
                                fontWeight = FontWeight.SemiBold,
                                fontSize   = 14.sp,
                                color      = TextDark
                            )
                            Text(
                                text     = subtitle,
                                fontSize = 12.sp,
                                color    = TextGray
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick  = onReportClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(52.dp),
                colors   = ButtonDefaults.buttonColors(
                    containerColor = DangerRed
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.AddLocation, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text       = "Report a Danger Zone",
                    fontSize   = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun LegendItem(emoji: String, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = emoji, fontSize = 14.sp)
        Spacer(Modifier.width(4.dp))
        Text(text = label, fontSize = 11.sp, color = TextGray)
    }
}

@Composable
fun HazardListTab(
    hazards : List<Hazard>,
    onUpvote: (Int) -> Unit
) {
    if (hazards.isEmpty()) {
        Box(
            modifier         = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("✅", fontSize = 48.sp)
                Spacer(Modifier.height(12.dp))
                Text(
                    text     = "No hazards reported yet!",
                    fontSize = 16.sp,
                    color    = TextGray
                )
                Text(
                    text     = "This area looks safe 🎉",
                    fontSize = 14.sp,
                    color    = SafeGreen
                )
            }
        }
    } else {
        LazyColumn(
            contentPadding      = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(hazards) { hazard ->
                HazardCard(
                    hazard   = hazard,
                    onUpvote = { onUpvote(hazard.id) }
                )
            }
        }
    }
}

@Composable
fun HazardCard(hazard: Hazard, onUpvote: () -> Unit) {
    val (emoji, color, label) = when (hazard.type) {
        "POTHOLE"            -> Triple("🕳️", PotholeOrange, "Pothole")
        "DANGEROUS_JUNCTION" -> Triple("⚠️", DangerRed,     "Dangerous Junction")
        "BLOCKED"            -> Triple("🚧", BlockedPurple,  "Path Blocked")
        else                 -> Triple("📍", TextGray,       "Hazard")
    }

    Card(
        modifier  = Modifier.fillMaxWidth(),
        colors    = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(4.dp),
        shape     = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier         = Modifier
                        .size(44.dp)
                        .background(
                            color.copy(alpha = 0.12f),
                            RoundedCornerShape(10.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emoji, fontSize = 22.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text       = label,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 15.sp,
                        color      = color
                    )
                    Text(
                        text     = "By: ${hazard.reportedBy}",
                        fontSize = 11.sp,
                        color    = TextHint
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text     = hazard.description,
                fontSize = 13.sp,
                color    = TextDark
            )
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onUpvote,
                border  = BorderStroke(1.dp, GreenPrimary)
            ) {
                Icon(
                    Icons.Filled.ThumbUp,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint     = GreenPrimary
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text     = "Confirm (${hazard.upvotes})",
                    fontSize = 12.sp,
                    color    = GreenPrimary
                )
            }
        }
    }
}