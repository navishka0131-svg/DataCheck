package com.example.datacheck

import android.Manifest
import android.content.pm.PackageManager
import android.net.TrafficStats
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private val Navy = Color(0xFF0B1426)
private val Panel = Color(0xFF172640)
private val Green = Color(0xFF35C98A)
private val Muted = Color(0xFFB8C5D9)
private val White = Color(0xFFF7FAFF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                DataCheckScreen()
            }
        }
    }
}

@Composable
private fun DataCheckScreen() {
    val context = LocalContext.current
    val permissionGranted = remember {
        mutableStateOf(
            context.checkSelfPermission(Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED
        )
    }
    val sims = remember { mutableStateOf<List<SimInfo>>(emptyList()) }
    val usageBytes = remember { mutableLongStateOf(readTotalDataBytes()) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionGranted.value = granted
        sims.value = if (granted) getActiveSims(context) else emptyList()
    }

    LaunchedEffect(permissionGranted.value) {
        if (permissionGranted.value) {
            sims.value = getActiveSims(context)
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Navy
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "DataCheck",
                    color = White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "SMART DATA MANAGER",
                    color = Green,
                    fontSize = 12.sp,
                    letterSpacing = 2.sp
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Panel)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("TOTAL DEVICE DATA USAGE", color = Muted, fontSize = 12.sp)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = formatBytes(usageBytes.longValue),
                            color = White,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Received + sent since the phone last rebooted",
                            color = Muted,
                            fontSize = 12.sp
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = { usageBytes.longValue = readTotalDataBytes() },
                            colors = ButtonDefaults.buttonColors(containerColor = Green)
                        ) {
                            Text("Refresh usage", color = Navy)
                        }
                    }
                }
            }

            item {
                Text(
                    "MY SIM CARDS",
                    color = White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (!permissionGranted.value) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Panel),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text("SIM permission needed", color = White, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Allow phone-state access to show active SIM subscriptions and carrier names.",
                                color = Muted,
                                fontSize = 13.sp
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    permissionLauncher.launch(Manifest.permission.READ_PHONE_STATE)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Green)
                            ) {
                                Text("Allow SIM access", color = Navy)
                            }
                        }
                    }
                }
            } else if (sims.value.isEmpty()) {
                item {
                    Text(
                        "No active SIM information found. Check that a SIM is enabled, then refresh.",
                        color = Muted,
                        fontSize = 13.sp
                    )
                }
            } else {
                items(sims.value) { sim ->
                    SimCard(sim = sim)
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Panel),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("CARRIER DATA BALANCE", color = White, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Not connected yet",
                            color = Green,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Live remaining package balance requires an approved carrier API or a supported carrier balance flow. This version does not guess your balance.",
                            color = Muted,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            item {
                Text(
                    "DataCheck V1.0 • Hutch / Dialog / Mobitel-ready SIM detection",
                    color = Muted,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun SimCard(sim: SimInfo) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(sim.carrierName, color = White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Spacer(Modifier.height(4.dp))
                Text(sim.displayName, color = Muted, fontSize = 12.sp)
            }
            Text("SIM ${sim.slotNumber}", color = Green, fontWeight = FontWeight.Bold)
        }
    }
}

private fun readTotalDataBytes(): Long {
    val received = TrafficStats.getTotalRxBytes()
    val sent = TrafficStats.getTotalTxBytes()
    if (received < 0L || sent < 0L) return 0L
    return received + sent
}

private fun formatBytes(bytes: Long): String {
    val gigabytes = bytes / (1024.0 * 1024.0 * 1024.0)
    val megabytes = bytes / (1024.0 * 1024.0)
    return if (gigabytes >= 1.0) {
        String.format(Locale.US, "%.2f GB", gigabytes)
    } else {
        String.format(Locale.US, "%.1f MB", megabytes)
    }
}
