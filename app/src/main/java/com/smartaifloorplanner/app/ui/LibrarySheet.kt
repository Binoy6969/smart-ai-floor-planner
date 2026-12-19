package com.smartaifloorplanner.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartaifloorplanner.app.data.Catalog
import com.smartaifloorplanner.app.data.CustomFinish
import com.smartaifloorplanner.app.data.CustomLibrary
import com.smartaifloorplanner.app.data.CustomPiece
import com.smartaifloorplanner.app.data.Finishes
import com.smartaifloorplanner.app.data.Project
import com.smartaifloorplanner.app.data.formatDims
import com.smartaifloorplanner.app.data.LengthUnit

/**
 * "My Library" — original offline equivalents of Maket's bring-your-own-furniture
 * and bring-your-own-materials. Pieces are placed at real scale; finishes are applied
 * room by room. Everything is stored on-device.
 */
@Composable
fun LibrarySheet(
    project: Project,
    unit: LengthUnit,
    pieces: List<CustomPiece>,
    finishes: List<CustomFinish>,
    onSavePieces: (List<CustomPiece>) -> Unit,
    onSaveFinishes: (List<CustomFinish>) -> Unit,
    onPlace: (CustomPiece) -> Unit,
    onApplyFinish: (CustomFinish, String?) -> Unit,
    onRoomSelected: (String) -> Unit,
    selectedRoom: String?
) {
    var tab by remember { mutableStateOf(0) }
    var editPiece by remember { mutableStateOf<CustomPiece?>(null) }
    var editFinish by remember { mutableStateOf<CustomFinish?>(null) }
    var colorPiece by remember { mutableStateOf<CustomPiece?>(null) }
    var colorFinish by remember { mutableStateOf<CustomFinish?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .imePadding()
            .verticalScroll(rememberScrollState())
    ) {
        Row(modifier = Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("🧰 My Library", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("On-device", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
        }
        Text(
            "Create your own furniture and finishes, reuse them in every project, place pieces at real scale and apply finishes room by room. No uploads, no credits.",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(modifier = Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(selected = tab == 0, onClick = { tab = 0 }, label = { Text("🛋️ My furniture (${pieces.size})") })
            FilterChip(selected = tab == 1, onClick = { tab = 1 }, label = { Text("🎨 My finishes (${finishes.size})") })
        }

        if (tab == 0) {
            pieces.forEach { piece ->
                Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 3.dp), shape = RoundedCornerShape(12.dp)) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(piece.emoji, fontSize = 26.sp, modifier = Modifier.padding(end = 8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(piece.name, fontWeight = FontWeight.SemiBold)
                            Text(
                                "${piece.category} • ${formatDims(piece.w, piece.d, piece.h, unit)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.size(22.dp).clip(CircleShape).background(Color(piece.color)))
                        TextButton(onClick = { onPlace(piece) }) { Text("Place") }
                        TextButton(onClick = { editPiece = piece }) { Text("✎") }
                        TextButton(onClick = { onSavePieces(pieces.filterNot { it.id == piece.id }) }) { Text("✕") }
                    }
                }
            }
            OutlinedButton(onClick = { editPiece = CustomPiece() }, modifier = Modifier.padding(horizontal = 16.dp)) { Text("＋ Add furniture") }
        } else {
            // room chips for targeted finish application
            Text("Apply to:", modifier = Modifier.padding(start = 18.dp, top = 8.dp), style = MaterialTheme.typography.labelMedium)
            LazyRow(modifier = Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(selected = selectedRoom == null, onClick = { onRoomSelected("") }, label = { Text("All rooms") })
                }
                items(project.rooms.distinctBy { it.name }) { r ->
                    FilterChip(selected = selectedRoom == r.name, onClick = { onRoomSelected(r.name) }, label = { Text(r.name) })
                }
            }
            finishes.forEach { finish ->
                Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 3.dp), shape = RoundedCornerShape(12.dp)) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Spacer(Modifier.size(26.dp).clip(CircleShape).background(Color(finish.color)))
                        Column(Modifier.weight(1f).padding(start = 8.dp)) {
                            Text(finish.name, fontWeight = FontWeight.SemiBold)
                            Text(finish.floorType, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        TextButton(onClick = { onApplyFinish(finish, selectedRoom?.takeIf { it.isNotBlank() }) }) { Text("Apply") }
                        TextButton(onClick = { editFinish = finish }) { Text("✎") }
                        TextButton(onClick = { onSaveFinishes(finishes.filterNot { it.id == finish.id }) }) { Text("✕") }
                    }
                }
            }
            OutlinedButton(onClick = { editFinish = CustomFinish() }, modifier = Modifier.padding(horizontal = 16.dp)) { Text("＋ Add finish") }
        }
        Spacer(Modifier.height(8.dp))
    }

    editPiece?.let { initial ->
        var name by remember(initial.id) { mutableStateOf(initial.name) }
        var category by remember(initial.id) { mutableStateOf(initial.category) }
        var emoji by remember(initial.id) { mutableStateOf(initial.emoji) }
        var w by remember(initial.id) { mutableStateOf(initial.w.toString()) }
        var d by remember(initial.id) { mutableStateOf(initial.d.toString()) }
        var h by remember(initial.id) { mutableStateOf(initial.h.toString()) }
        AlertDialog(
            onDismissRequest = { editPiece = null },
            title = { Text("Custom furniture") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Name") }, singleLine = true)
                    OutlinedTextField(category, { category = it }, label = { Text("Category") }, singleLine = true)
                    OutlinedTextField(emoji, { emoji = it }, label = { Text("Emoji") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(w, { w = it }, label = { Text("Width cm") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(d, { d = it }, label = { Text("Depth cm") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    OutlinedTextField(h, { h = it }, label = { Text("Height cm") }, singleLine = true)
                    OutlinedButton(onClick = { colorPiece = initial }) { Text("🎨 Colour") }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val item = initial.copy(
                        name = name.ifBlank { "My piece" }, category = category.ifBlank { "Furniture" },
                        emoji = emoji.ifBlank { "🛋️" },
                        w = w.toFloatOrNull()?.coerceAtLeast(10f) ?: initial.w,
                        d = d.toFloatOrNull()?.coerceAtLeast(10f) ?: initial.d,
                        h = h.toFloatOrNull()?.coerceAtLeast(10f) ?: initial.h,
                        color = colorPiece?.color ?: initial.color
                    )
                    val list = if (pieces.any { it.id == item.id }) pieces.map { if (it.id == item.id) item else it } else pieces + item
                    onSavePieces(list)
                    editPiece = null
                    colorPiece = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editPiece = null; colorPiece = null }) { Text("Cancel") } }
        )
    }
    colorPiece?.let { piece ->
        ColorPickerDialog(piece.color, "🎨 Furniture colour", { c -> colorPiece = piece.copy(color = c); editPiece = piece.copy(color = c) }) { colorPiece = null }
    }

    editFinish?.let { initial ->
        var name by remember(initial.id) { mutableStateOf(initial.name) }
        var type by remember(initial.id) { mutableStateOf(initial.floorType) }
        AlertDialog(
            onDismissRequest = { editFinish = null },
            title = { Text("Custom finish") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Name") }, singleLine = true)
                    Text("Finish type", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(Finishes.floorTypes) { t -> FilterChip(selected = t == type, onClick = { type = t }, label = { Text(t) }) }
                    }
                    OutlinedButton(onClick = { colorFinish = initial }) { Text("🎨 Colour") }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val item = initial.copy(name = name.ifBlank { "My finish" }, floorType = type, color = colorFinish?.color ?: initial.color)
                    val list = if (finishes.any { it.id == item.id }) finishes.map { if (it.id == item.id) item else it } else finishes + item
                    onSaveFinishes(list)
                    editFinish = null
                    colorFinish = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editFinish = null; colorFinish = null }) { Text("Cancel") } }
        )
    }
    colorFinish?.let { finish ->
        ColorPickerDialog(finish.color, "🎨 Finish colour", { c -> colorFinish = finish.copy(color = c); editFinish = finish.copy(color = c) }) { colorFinish = null }
    }
}
