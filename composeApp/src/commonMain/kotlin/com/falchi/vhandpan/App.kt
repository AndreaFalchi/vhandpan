package com.falchi.vhandpan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.falchi.vhandpan.model.HandpanScale
import com.falchi.vhandpan.ui.HandpanView

@Composable
fun App() {
    val darkThemeColors = darkColorScheme(
        primary = Color(0xFFBB86FC),
        onPrimary = Color.Black,
        secondary = Color(0xFF03DAC6),
        onSecondary = Color.Black,
        background = Color(0xFF121212),
        onBackground = Color.White,
        surface = Color(0xFF1E1E1E),
        onSurface = Color.White
    )

    MaterialTheme(colorScheme = darkThemeColors) {
        var selectedScale by remember { mutableStateOf(HandpanScale.CELTIC_MINOR) }
        var vibrationEnabled by remember { mutableStateOf(true) }
        var vibrationLength by remember { mutableStateOf(0.5f) }
        var octaveOffset by remember { mutableStateOf(0) }
        var sustainEnabled by remember { mutableStateOf(false) }
        val soundPlayer = remember { getSoundPlayer() }

        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column {
                // Header Area
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(16.dp)
                ) {
                    Text(
                        "VHANDPAN",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 4.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text("MUSICAL SCALE", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    LazyRow(contentPadding = PaddingValues(vertical = 8.dp)) {
                        items(HandpanScale.entries) { scale ->
                            FilterChip(
                                selected = selectedScale == scale,
                                onClick = { selectedScale = scale },
                                label = { Text(scale.scaleName) },
                                modifier = Modifier.padding(end = 8.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }

                    Divider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFF333333))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Octave Controls
                        Column {
                            Text("OCTAVE", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                FilledTonalButton(
                                    onClick = { if (octaveOffset > -2) octaveOffset-- },
                                    modifier = Modifier.height(36.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp)
                                ) { Text("-") }
                                Text(
                                    octaveOffset.toString(),
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                FilledTonalButton(
                                    onClick = { if (octaveOffset < 2) octaveOffset++ },
                                    modifier = Modifier.height(36.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp)
                                ) { Text("+") }
                            }
                        }

                        // Sustain Toggle
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("SUSTAIN", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            Switch(
                                checked = sustainEnabled,
                                onCheckedChange = { sustainEnabled = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.primary)
                            )
                        }

                        // Vibration Controls
                        Column(horizontalAlignment = Alignment.End) {
                            Text("VIBRATION", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (vibrationEnabled) {
                                    Slider(
                                        value = vibrationLength,
                                        onValueChange = { vibrationLength = it },
                                        modifier = Modifier.width(80.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Checkbox(
                                    checked = vibrationEnabled,
                                    onCheckedChange = { vibrationEnabled = it!! }
                                )
                            }
                        }
                    }
                }

                // Play Area
                Box(modifier = Modifier.weight(1f)) {
                    HandpanView(
                        scale = selectedScale,
                        soundPlayer = soundPlayer,
                        vibrationEnabled = vibrationEnabled,
                        vibrationLength = vibrationLength,
                        octaveOffset = octaveOffset,
                        sustainEnabled = sustainEnabled
                    )
                }
            }
        }
    }
}
