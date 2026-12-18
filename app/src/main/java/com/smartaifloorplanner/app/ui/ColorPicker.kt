package com.smartaifloorplanner.app.ui

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale

/** Converts HSV (h 0..360, s/v 0..1) to an opaque ARGB int. */
fun hsvToArgb(h: Float, s: Float, v: Float): Int =
    AndroidColor.HSVToColor(floatArrayOf(((h % 360f) + 360f) % 360f, s.coerceIn(0f, 1f), v.coerceIn(0f, 1f)))

/** Original offline HSV colour picker used by rooms, furniture, openings, walls and labels. */
@Composable
fun ColorPickerDialog(
    initial: Int,
    title: String = "🎨 Custom colour",
    onPick: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val hsv = remember(initial) {
        FloatArray(3).also { AndroidColor.colorToHSV(initial or 0xFF000000.toInt(), it) }
    }
    var hue by remember(initial) { mutableFloatStateOf(hsv[0]) }
    var sat by remember(initial) { mutableFloatStateOf(hsv[1]) }
    var value by remember(initial) { mutableFloatStateOf(hsv[2]) }
    val argb = hsvToArgb(hue, sat, value)
    val hex = String.format(Locale.US, "#%06X", argb and 0xFFFFFF)
    val presets = listOf(
        0xFFFFFFFF.toInt(), 0xFFF5EFE6.toInt(), 0xFFE8D5C4.toInt(), 0xFFFFCDD2.toInt(),
        0xFFFFE0B2.toInt(), 0xFFFFF9C4.toInt(), 0xFFC8E6C9.toInt(), 0xFFB2DFDB.toInt(),
        0xFFB3E5FC.toInt(), 0xFFD1C4E9.toInt(), 0xFFF8BBD0.toInt(), 0xFF90A4AE.toInt(),
        0xFF6D4C41.toInt(), 0xFF37474F.toInt(), 0xFF1B5E20.toInt(), 0xFF0D47A1.toInt()
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(argb))
                            .border(1.dp, Color(0x33000000), RoundedCornerShape(14.dp))
                    )
                    Spacer(Modifier.size(12.dp))
                    Column {
                        Text(hex, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Hue ${hue.toInt()}°  •  Saturation ${(sat * 100).toInt()}%  •  Brightness ${(value * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Hue", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Slider(value = hue, onValueChange = { hue = it }, valueRange = 0f..360f)
                Text("Saturation", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Slider(value = sat, onValueChange = { sat = it }, valueRange = 0f..1f)
                Text("Brightness", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Slider(value = value, onValueChange = { value = it }, valueRange = 0.05f..1f)
                Text("Quick shades", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    presets.forEach { p ->
                        Box(
                            modifier = Modifier
                                .padding(3.dp)
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(p))
                                .border(1.dp, Color(0x33000000), CircleShape)
                                .clickable {
                                    val h2 = FloatArray(3).also { AndroidColor.colorToHSV(p, it) }
                                    hue = h2[0]; sat = h2[1]; value = h2[2]
                                }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onPick(argb) }) { Text("Use colour") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
