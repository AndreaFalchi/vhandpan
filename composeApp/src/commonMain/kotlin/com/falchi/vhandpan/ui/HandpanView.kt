package com.falchi.vhandpan.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.falchi.vhandpan.SoundPlayer
import com.falchi.vhandpan.model.HandpanScale
import androidx.compose.ui.unit.min

private val MetallicGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF424242), Color(0xFF212121), Color(0xFF000000))
)

private val ActiveMetallicGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF757575), Color(0xFF424242), Color(0xFF212121))
)

@Composable
fun HandpanView(
    scale: HandpanScale,
    soundPlayer: SoundPlayer,
    vibrationEnabled: Boolean,
    vibrationLength: Float,
    octaveOffset: Int,
    sustainEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val notes = scale.notes
    val ding = scale.ding

    BoxWithConstraints(
        modifier = modifier.fillMaxSize().background(Color(0xFF121212)),
        contentAlignment = Alignment.Center
    ) {
        val size = min(maxWidth, maxHeight) - 32.dp
        
        Column(
            modifier = Modifier
                .size(size)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            for (row in 0..2) {
                val rowWeight = if (row == 1) 1.4f else 1f
                Row(
                    modifier = Modifier.weight(rowWeight),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    for (col in 0..2) {
                        val colWeight = if (col == 1) 1.4f else 1f
                        
                        val index = when {
                            row == 0 -> col
                            row == 1 && col == 0 -> 3
                            row == 1 && col == 1 -> -1 
                            row == 1 && col == 2 -> 4
                            row == 2 -> 5 + col
                            else -> -2
                        }

                        val note = when (index) {
                            -1 -> ding
                            in notes.indices -> notes[index]
                            else -> null
                        }

                        NotePad(
                            note = note,
                            isDing = index == -1,
                            modifier = Modifier.weight(colWeight),
                            onPress = {
                                note?.let {
                                    startNote(
                                        it, 
                                        soundPlayer, 
                                        haptic, 
                                        vibrationEnabled, 
                                        vibrationLength, 
                                        octaveOffset * 12, 
                                        sustainEnabled
                                    )
                                }
                            },
                            onRelease = {
                                if (sustainEnabled) {
                                    note?.let {
                                        soundPlayer.stopNote(it)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NotePad(
    note: String?,
    isDing: Boolean,
    onPress: () -> Unit,
    onRelease: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    
    // Fix: Use rememberUpdatedState to ensure pointerInput uses the latest lambdas
    val currentOnPress by rememberUpdatedState(onPress)
    val currentOnRelease by rememberUpdatedState(onRelease)

    val borderColor = if (isPressed) Color(0xFFBB86FC) else Color(0xFF333333)
    val elevation = if (isPressed) 0.dp else 8.dp

    Box(
        modifier = modifier
            .fillMaxHeight()
            .shadow(elevation, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(if (isPressed) ActiveMetallicGradient else MetallicGradient)
            .border(2.dp, borderColor, RoundedCornerShape(24.dp))
            .pointerInput(note) {
                if (note == null) return@pointerInput
                awaitEachGesture {
                    awaitFirstDown()
                    isPressed = true
                    currentOnPress()
                    waitForUpOrCancellation()
                    isPressed = false
                    currentOnRelease()
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (note != null) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (isDing) {
                    Text(
                        text = "DING",
                        color = Color(0xFFBB86FC),
                        fontSize = 10.sp,
                        letterSpacing = 2.sp,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                Text(
                    text = note,
                    color = if (isPressed) Color.White else Color(0xFFE0E0E0),
                    fontSize = if (isDing) 32.sp else 22.sp,
                    style = MaterialTheme.typography.headlineMedium
                )
                Box(
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .size(if (isDing) 12.dp else 8.dp)
                        .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(50))
                )
            }
        }
    }
}

private fun startNote(
    note: String,
    soundPlayer: SoundPlayer,
    haptic: androidx.compose.ui.hapticfeedback.HapticFeedback,
    vibrationEnabled: Boolean,
    vibrationLength: Float,
    transposition: Int,
    sustained: Boolean
) {
    // Pass vibrationLength as resonance to the sound player
    soundPlayer.playNote(note, transposition, sustained, if (vibrationEnabled) vibrationLength else 0f)

    if (vibrationEnabled) {
        if (vibrationLength > 0.5f) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        } else {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }
}
