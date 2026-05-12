package com.falchi.vhandpan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
        var vibrationLength by remember { mutableStateOf(2f) }
        var octaveOffset by remember { mutableStateOf(0) }
        var sustainEnabled by remember { mutableStateOf(false) }
        val soundPlayer = remember { getSoundPlayer() }

        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            BoxWithConstraints {
                val isLandscape = maxWidth > maxHeight

                if (isLandscape) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        // Left Column: Controls
                        Surface(
                            modifier = Modifier
                                .width(300.dp)
                                .fillMaxHeight(),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 4.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(16.dp)
                            ) {
                                Text(
                                    "VHANDPAN",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 2.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                )
                                
                                Spacer(modifier = Modifier.height(24.dp))
                                
                                ControlPanel(
                                    selectedScale = selectedScale,
                                    onScaleChange = { selectedScale = it },
                                    octaveOffset = octaveOffset,
                                    onOctaveChange = { octaveOffset = it },
                                    sustainEnabled = sustainEnabled,
                                    onSustainChange = { sustainEnabled = it },
                                    vibrationEnabled = vibrationEnabled,
                                    onVibrationToggle = { vibrationEnabled = it },
                                    vibrationLength = vibrationLength,
                                    onVibrationLengthChange = { vibrationLength = it },
                                    isLandscape = true
                                )
                            }
                        }

                        // Right Box: Play Area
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
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Top Area: Controls
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 4.dp
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "VHANDPAN",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 4.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                ControlPanel(
                                    selectedScale = selectedScale,
                                    onScaleChange = { selectedScale = it },
                                    octaveOffset = octaveOffset,
                                    onOctaveChange = { octaveOffset = it },
                                    sustainEnabled = sustainEnabled,
                                    onSustainChange = { sustainEnabled = it },
                                    vibrationEnabled = vibrationEnabled,
                                    onVibrationToggle = { vibrationEnabled = it },
                                    vibrationLength = vibrationLength,
                                    onVibrationLengthChange = { vibrationLength = it },
                                    isLandscape = false
                                )
                            }
                        }

                        // Bottom Area: Play Area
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
    }
}

@Composable
fun ControlPanel(
    selectedScale: HandpanScale,
    onScaleChange: (HandpanScale) -> Unit,
    octaveOffset: Int,
    onOctaveChange: (Int) -> Unit,
    sustainEnabled: Boolean,
    onSustainChange: (Boolean) -> Unit,
    vibrationEnabled: Boolean,
    onVibrationToggle: (Boolean) -> Unit,
    vibrationLength: Float,
    onVibrationLengthChange: (Float) -> Unit,
    isLandscape: Boolean
) {
    Column {
        Text("MUSICAL SCALE", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        if (isLandscape) {
            // Vertical list for landscape
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                HandpanScale.entries.chunked(2).forEach { rowScales ->
                    Row {
                        rowScales.forEach { scale ->
                            FilterChip(
                                selected = selectedScale == scale,
                                onClick = { onScaleChange(scale) },
                                label = { Text(scale.scaleName, fontSize = 10.sp) },
                                modifier = Modifier.padding(end = 4.dp, bottom = 4.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }
            }
        } else {
            // Horizontal lazy row for portrait
            LazyRow(contentPadding = PaddingValues(vertical = 8.dp)) {
                items(HandpanScale.entries) { scale ->
                    FilterChip(
                        selected = selectedScale == scale,
                        onClick = { onScaleChange(scale) },
                        label = { Text(scale.scaleName) },
                        modifier = Modifier.padding(end = 8.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFF333333))

        val controlsModifier = if (isLandscape) Modifier.fillMaxWidth() else Modifier.fillMaxWidth()
        
        if (isLandscape) {
            // Stacked controls for landscape sidebar
            ControlItem("OCTAVE") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalButton(
                        onClick = { if (octaveOffset > -2) onOctaveChange(octaveOffset - 1) },
                        modifier = Modifier.height(32.dp).weight(1f),
                        contentPadding = PaddingValues(0.dp)
                    ) { Text("-") }
                    Text(
                        octaveOffset.toString(),
                        modifier = Modifier.padding(horizontal = 12.dp),
                        style = MaterialTheme.typography.titleMedium
                    )
                    FilledTonalButton(
                        onClick = { if (octaveOffset < 2) onOctaveChange(octaveOffset + 1) },
                        modifier = Modifier.height(32.dp).weight(1f),
                        contentPadding = PaddingValues(0.dp)
                    ) { Text("+") }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            ControlItem("SUSTAIN") {
                Switch(
                    checked = sustainEnabled,
                    onCheckedChange = onSustainChange,
                    colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.primary)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            ControlItem("VIBRATION LENGTH") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Slider(
                        value = vibrationLength,
                        onValueChange = onVibrationLengthChange,
                        valueRange = 0f..10f,
                        steps = 4,
                        modifier = Modifier.weight(1f),
                        enabled = vibrationEnabled
                    )
                    Text(
                        text = "${vibrationLength.toInt()}s",
                        modifier = Modifier.padding(start = 8.dp),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Checkbox(
                        checked = vibrationEnabled,
                        onCheckedChange = { onVibrationToggle(it) }
                    )
                }
            }
        } else {
            // Side-by-side controls for portrait: Octave and Sustain
            Row(
                modifier = controlsModifier,
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("OCTAVE", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FilledTonalButton(
                            onClick = { if (octaveOffset > -2) onOctaveChange(octaveOffset - 1) },
                            modifier = Modifier.height(36.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) { Text("-") }
                        Text(
                            octaveOffset.toString(),
                            modifier = Modifier.padding(horizontal = 16.dp),
                            style = MaterialTheme.typography.titleMedium
                        )
                        FilledTonalButton(
                            onClick = { if (octaveOffset < 2) onOctaveChange(octaveOffset + 1) },
                            modifier = Modifier.height(36.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) { Text("+") }
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("SUSTAIN", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Switch(
                        checked = sustainEnabled,
                        onCheckedChange = onSustainChange,
                        colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.primary)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Vibration on a new line for portrait
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("VIBRATION LENGTH (sec)", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Spacer(modifier = Modifier.weight(1f))
                    Checkbox(
                        checked = vibrationEnabled,
                        onCheckedChange = { onVibrationToggle(it) }
                    )
                }
                if (vibrationEnabled) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Slider(
                            value = vibrationLength,
                            onValueChange = onVibrationLengthChange,
                            valueRange = 0f..10f,
                            steps = 4,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = vibrationLength.toInt().toString(),
                            modifier = Modifier.padding(start = 12.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ControlItem(label: String, content: @Composable () -> Unit) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        Spacer(modifier = Modifier.height(4.dp))
        content()
    }
}
