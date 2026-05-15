package com.mindmatrix.parisara_cycle.ui.buddy

import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindmatrix.parisara_cycle.data.db.entities.BuddySession
import com.mindmatrix.parisara_cycle.data.repository.BuddyRepository
import com.mindmatrix.parisara_cycle.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuddyScreen(repository: BuddyRepository) {

    val context      = LocalContext.current
    val scope        = rememberCoroutineScope()
    val sessions     by repository.getActiveSessions()
        .collectAsState(initial = emptyList())

    var showJoinDialog by remember { mutableStateOf(false) }
    var userName       by remember { mutableStateOf("") }
    var destination    by remember { mutableStateOf("") }
    var isSharing      by remember { mutableStateOf(false) }
    var mySessionId    by remember { mutableStateOf<Int?>(null) }

    // Filter options
    var selectedFilter by remember { mutableStateOf("ALL") }
    val filteredSessions = when (selectedFilter) {
        "COLLEGE" -> sessions.filter {
            it.destination.contains("college", ignoreCase = true) ||
                    it.destination.contains("school",  ignoreCase = true)
        }
        "MARKET"  -> sessions.filter {
            it.destination.contains("market",  ignoreCase = true) ||
                    it.destination.contains("shop",    ignoreCase = true)
        }
        else -> sessions
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text       = "👥 Buddy System",
                            fontWeight = FontWeight.Bold,
                            fontSize   = 20.sp
                        )
                        Text(
                            text     = "ಸಾಥಿ ಸೈಕಲ್ ಸವಾರಿ",
                            fontSize = 12.sp,
                            color    = Color.White.copy(alpha = 0.8f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor    = GreenDark,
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
                .verticalScroll(rememberScrollState())
        ) {

            // ── How It Works ─────────────────────────────────────────
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors   = CardDefaults.cardColors(containerColor = GreenContainer),
                shape    = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text       = "🛡️ Ride Safe Together",
                        fontWeight = FontWeight.Bold,
                        color      = GreenDark,
                        fontSize   = 15.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text     = "Share your route and find other cyclists heading the same way. Riding in a group is safer — especially on roads without cycle lanes.",
                        fontSize = 13.sp,
                        color    = TextGray
                    )
                    Text(
                        text     = "ಒಟ್ಟಿಗೆ ಸೈಕಲ್ ಓಡಿಸಿ — ಸುರಕ್ಷಿತವಾಗಿ ಮನೆ ತಲುಪಿ",
                        fontSize = 12.sp,
                        color    = GreenPrimary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            // ── My Status Card ────────────────────────────────────────
            if (!isSharing) {
                Button(
                    onClick  = { showJoinDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(52.dp),
                    colors   = ButtonDefaults.buttonColors(
                        containerColor = GreenPrimary
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text       = "Share My Ride",
                        fontSize   = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors   = CardDefaults.cardColors(containerColor = GreenPrimary),
                    shape    = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(Color(0xFF00FF00), RoundedCornerShape(5.dp))
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text       = "You are sharing your ride!",
                                fontWeight = FontWeight.Bold,
                                color      = Color.White,
                                fontSize   = 15.sp
                            )
                        }
                        Text(
                            text     = "👤 $userName",
                            color    = Color.White.copy(alpha = 0.9f),
                            fontSize = 13.sp,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                        Text(
                            text     = "📍 Going to: $destination",
                            color    = Color.White.copy(alpha = 0.9f),
                            fontSize = 13.sp
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            // WhatsApp Share
                            OutlinedButton(
                                onClick = {
                                    val msg = "🚴 I'm cycling to $destination! " +
                                            "Join me using Parisara-Cycle app for safe riding!"
                                    val intent = Intent(Intent.ACTION_VIEW).apply {
                                        data = Uri.parse(
                                            "https://wa.me/?text=${Uri.encode(msg)}"
                                        )
                                    }
                                    context.startActivity(intent)
                                },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = Color.White
                                ),
                                border = BorderStroke(1.dp, Color.White),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("📱 Share via WhatsApp", fontSize = 11.sp)
                            }
                            OutlinedButton(
                                onClick = {
                                    mySessionId?.let { id ->
                                        scope.launch { repository.endSession(id) }
                                    }
                                    isSharing   = false
                                    userName    = ""
                                    destination = ""
                                },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = Color.White
                                ),
                                border = BorderStroke(1.dp, Color.White),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Filled.Stop,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Stop", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── Filter chips ──────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("ALL" to "All Cyclists",
                    "COLLEGE" to "🎓 College",
                    "MARKET" to "🛒 Market"
                ).forEach { (key, label) ->
                    FilterChip(
                        selected = selectedFilter == key,
                        onClick  = { selectedFilter = key },
                        label    = { Text(label, fontSize = 12.sp) },
                        colors   = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GreenPrimary,
                            selectedLabelColor     = Color.White
                        )
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // ── Nearby Cyclists ───────────────────────────────────────
            Text(
                text       = "Nearby Cyclists (${filteredSessions.size})",
                fontWeight = FontWeight.Bold,
                fontSize   = 16.sp,
                color      = TextDark,
                modifier   = Modifier.padding(
                    horizontal = 16.dp, vertical = 8.dp
                )
            )

            if (filteredSessions.isEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors   = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    shape    = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier            = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🔍", fontSize = 40.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text     = "No cyclists nearby right now",
                            fontSize = 15.sp,
                            color    = TextGray
                        )
                        Text(
                            text     = "Be the first to share your ride!",
                            fontSize = 13.sp,
                            color    = TextHint
                        )
                    }
                }
            } else {
                filteredSessions.forEach { session ->
                    BuddyCard(
                        session = session,
                        onJoin  = {
                            val msg = "Hi ${session.userName}! " +
                                    "I want to join your ride to ${session.destination}. " +
                                    "I'm also cycling that way — let's go together safely! 🚴"
                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                data = Uri.parse(
                                    "https://wa.me/?text=${Uri.encode(msg)}"
                                )
                            }
                            context.startActivity(intent)
                        }
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    // ── Join Dialog ───────────────────────────────────────────────────
    if (showJoinDialog) {
        AlertDialog(
            onDismissRequest = { showJoinDialog = false },
            title = {
                Text("👥 Share Your Ride", fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    Text(
                        text     = "Enter your details to find nearby cyclists:",
                        fontSize = 14.sp,
                        color    = TextGray
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value         = userName,
                        onValueChange = { userName = it },
                        label         = { Text("Your Name") },
                        modifier      = Modifier.fillMaxWidth(),
                        singleLine    = true
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value         = destination,
                        onValueChange = { destination = it },
                        label         = { Text("Your Destination") },
                        placeholder   = { Text("e.g. Government College") },
                        modifier      = Modifier.fillMaxWidth(),
                        singleLine    = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (userName.isNotBlank() && destination.isNotBlank()) {
                            scope.launch {
                                val session = BuddySession(
                                    userName    = userName,
                                    latitude    = 12.5241,
                                    longitude   = 76.8956,
                                    destination = destination,
                                    isActive    = true
                                )
                                repository.startSession(session)
                            }
                            isSharing      = true
                            showJoinDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GreenPrimary
                    )
                ) {
                    Text("Start Sharing")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showJoinDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun BuddyCard(session: BuddySession, onJoin: () -> Unit) {
    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors    = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(3.dp),
        shape     = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier          = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier         = Modifier
                    .size(52.dp)
                    .background(GreenContainer, RoundedCornerShape(26.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("🚴", fontSize = 24.sp)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text       = session.userName,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 15.sp,
                    color      = TextDark
                )
                Text(
                    text     = "📍 Going to: ${session.destination}",
                    fontSize = 12.sp,
                    color    = TextGray
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(SafeGreen, RoundedCornerShape(4.dp))
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text     = "Active now",
                        fontSize = 11.sp,
                        color    = SafeGreen
                    )
                }
            }
            Button(
                onClick        = onJoin,
                colors         = ButtonDefaults.buttonColors(
                    containerColor = GreenPrimary
                ),
                shape          = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text       = "Join",
                    fontSize   = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}