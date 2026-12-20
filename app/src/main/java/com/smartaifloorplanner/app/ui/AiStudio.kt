package com.smartaifloorplanner.app.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartaifloorplanner.app.data.AiDesigner
import com.smartaifloorplanner.app.data.Estimate
import com.smartaifloorplanner.app.data.Exporter
import com.smartaifloorplanner.app.data.Finishes
import com.smartaifloorplanner.app.data.Lighting
import com.smartaifloorplanner.app.data.Moodboard
import com.smartaifloorplanner.app.data.Project
import com.smartaifloorplanner.app.data.areaM2
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

private val STUDIO_PRESETS = listOf(
    "Modern 2BHK apartment",
    "Scandinavian 1BHK apartment",
    "Luxury 3BHK apartment",
    "Japandi studio apartment",
    "Bohemian living room",
    "Industrial 1BHK",
    "Minimalist 2BHK",
    "Coastal 2BHK",
    "Indian 3BHK",
    "Mid-Century home office",
    "Playful kids bedroom",
    "Terrace villa",
    "Two-storey duplex",
    "3BHK with pooja room & study",
    "Pet-friendly 2BHK for a family of 4"
)

@Composable
fun AiStudioTab(
    project: Project,
    onApply: (Project, String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val insight = remember(project) { AiDesigner.analyze(project) }
    var styleId by remember { mutableStateOf(AiDesigner.bestStyleFor(project).id) }
    var roomId by remember { mutableStateOf<String?>(null) }
    var exporting by remember { mutableStateOf(false) }
    var otherId by remember { mutableStateOf(if (AiDesigner.styles.first().id == "japandi") "industrial" else "japandi") }

    LaunchedEffect(project.rooms, roomId) {
        if (roomId != null && project.rooms.none { it.id == roomId }) roomId = null
    }
    val style = AiDesigner.style(styleId) ?: AiDesigner.styles.first()
    val otherStyle = AiDesigner.style(otherId)?.takeIf { it.id != style.id }
        ?: AiDesigner.styles.firstOrNull { it.id != style.id } ?: style
    val target = project.rooms.firstOrNull { it.id == roomId }

    fun export(kind: String) {
        if (exporting) return
        exporting = true
        scope.launch {
            try {
                val bmp = withContext(Dispatchers.Default) { Moodboard.bitmap(project, style.id) }
                when (kind) {
                    "png" -> {
                        val path = withContext(Dispatchers.IO) { Exporter.saveBitmapToPictures(context, bmp, project.name + "_moodboard") }
                        Toast.makeText(context, if (path.startsWith("Could not")) "⚠️ $path" else "✅ Moodboard saved: $path", Toast.LENGTH_LONG).show()
                    }
                    "share" -> {
                        val file = withContext(Dispatchers.IO) {
                            val safe = project.name.replace(Regex("[^A-Za-z0-9_-]"), "_").take(40).ifBlank { "design" }
                            Exporter.saveBitmapFile(context, bmp, safe + "_moodboard.png")
                        }
                        Exporter.shareFile(context, file, "image/png", "Share AI moodboard")
                    }
                    "pdf" -> {
                        val path = withContext(Dispatchers.IO) { Exporter.saveBitmapPdfToDownloads(context, bmp, project.name + "_moodboard") }
                        Toast.makeText(context, if (path.startsWith("Could not")) "⚠️ $path" else "✅ Moodboard PDF saved: $path", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Moodboard export failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
            exporting = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // ------------------------------------------------ Plan check
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFDCE4F2))
        ) {
            Column(Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Color(0xFF24337F), Color(0xFF6C4DFF), Color(0xFF00A6C7)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${insight.score}", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                            Text("/100", color = Color.White.copy(alpha = 0.82f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("🔍 AI Plan Check", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                        Text(insight.grade, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        Text(
                            insight.headline,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    insight.stats.forEach { (label, value) ->
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFF3F6FD))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                            Text(value, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (project.rooms.isNotEmpty()) {
                    insight.breakdown.forEach { (label, pct) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                label,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF33415C),
                                modifier = Modifier.width(112.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xFFE7ECF7))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth((pct / 100f).coerceIn(0f, 1f))
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(Brush.horizontalGradient(listOf(Color(0xFF6C4DFF), Color(0xFF00A6C7))))
                                )
                            }
                            Text(
                                "$pct%",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.End,
                                modifier = Modifier.width(40.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }
                insight.tips.forEach { tip ->
                    Text(
                        tip,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF33415C),
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "Rule-based design review calculated on this device — private, instant and free.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // ------------------------------------------------ Makeover
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFDCE4F2))
        ) {
            Column(Modifier.padding(14.dp)) {
                Text("🎨 AI Makeover", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                Text(
                    "Pick a look, choose rooms, then restyle walls, floors and furniture in one tap.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(AiDesigner.styles, key = { it.id }) { st ->
                        FilterChip(
                            selected = styleId == st.id,
                            onClick = { styleId = st.id },
                            label = { Text("${st.emoji} ${st.name}") }
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    "${style.emoji} ${style.name} — ${style.tagline}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1A2438)
                )
                Text(
                    style.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    style.palette.take(5).forEach { c ->
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(c))
                                .border(1.5.dp, Color.White, CircleShape)
                        )
                    }
                    Spacer(Modifier.width(2.dp))
                    Text(
                        "Walls · ${Finishes.label(style.floorType)} floor",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(8.dp))
                if (project.rooms.isNotEmpty()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = roomId == null,
                            onClick = { roomId = null },
                            label = { Text("🏠 All rooms") }
                        )
                        project.rooms.take(10).forEach { r ->
                            FilterChip(
                                selected = roomId == r.id,
                                onClick = { roomId = r.id },
                                label = {
                                    Text(
                                        "F${r.floor + 1} ${r.name}",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val styled = AiDesigner.restyle(project, style.id, replaceFurniture = false, roomId = roomId)
                            val scopeText = target?.let { "the ${it.name}" } ?: "all ${project.rooms.size} room(s)"
                            onApply(
                                styled.copy(updatedAt = System.currentTimeMillis()),
                                "🎨 Restyled $scopeText in ${style.name} — undo ↶ restores the previous look"
                            )
                        },
                        enabled = project.rooms.isNotEmpty(),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    ) { Text("🎨 Makeover", fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1) }
                    OutlinedButton(
                        onClick = {
                            val styled = AiDesigner.restyle(project, style.id, replaceFurniture = true, roomId = roomId)
                            val scopeText = target?.let { "the ${it.name}" } ?: "all ${project.rooms.size} room(s)"
                            onApply(
                                styled.copy(updatedAt = System.currentTimeMillis()),
                                "🛋️ Refurnished $scopeText in ${style.name} — undo ↶ restores the old plan"
                            )
                        },
                        enabled = project.rooms.isNotEmpty(),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    ) { Text("🛋️ Refurnish", fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1) }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "Makeover repaints walls & floors and recolours furniture in place. Refurnish also replaces loose furniture with a fresh layout (stairs, columns, pools & partitions are kept).",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // ------------------------------------------------ Style compare
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFDCE4F2))
        ) {
            Column(Modifier.padding(14.dp)) {
                Text("⚖️ Compare Two Looks", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                Text(
                    "Put ${style.emoji} ${style.name} head-to-head with another style, then apply either one to ${if (target != null) "the ${target.name}" else "all rooms"} in a tap.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(AiDesigner.styles.filter { it.id != style.id }, key = { it.id }) { st ->
                        FilterChip(
                            selected = otherStyle.id == st.id,
                            onClick = { otherId = st.id },
                            label = { Text("${st.emoji} ${st.name}") }
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(style, otherStyle).forEach { st ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFF4F7FE))
                                .padding(10.dp)
                        ) {
                            Text("${st.emoji} ${st.name}", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Color(0xFF1A2438))
                            Text(st.tagline, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, minLines = 2)
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                st.palette.take(5).forEach { c ->
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(Color(c))
                                            .border(1.dp, Color.White, CircleShape)
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text("Walls #${String.format(Locale.US, "%06X", st.wall and 0xFFFFFF)} · ${Finishes.label(st.floorType)} floor", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(style, otherStyle).forEach { st ->
                        OutlinedButton(
                            onClick = {
                                val styled = AiDesigner.restyle(project, st.id, replaceFurniture = false, roomId = roomId)
                                val scopeText = target?.let { "the ${it.name}" } ?: "all ${project.rooms.size} room(s)"
                                onApply(
                                    styled.copy(updatedAt = System.currentTimeMillis()),
                                    "🎨 Restyled $scopeText in ${st.name} — undo ↶ restores the previous look"
                                )
                            },
                            enabled = project.rooms.isNotEmpty(),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp)
                        ) { Text("🎨 ${st.name}", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1) }
                    }
                }
            }
        }

        // ------------------------------------------------ Lighting
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFDCE4F2))
        ) {
            Column(Modifier.padding(14.dp)) {
                Text("💡 3D Lighting Moods", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                Text(
                    "Change the sun angle, sky and ambient tint of the free 3D view — preview before your render.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Lighting.presets.forEach { lp ->
                        FilterChip(
                            selected = project.lighting.equals(lp.id, ignoreCase = true),
                            onClick = {
                                onApply(
                                    project.copy(lighting = lp.id, updatedAt = System.currentTimeMillis()),
                                    "💡 3D lighting: ${lp.emoji} ${lp.label} — open 3D view to preview"
                                )
                            },
                            label = { Text("${lp.emoji} ${lp.label}") },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(Color(lp.skyR, lp.skyG, lp.skyB))
                                )
                            }
                        )
                    }
                }
            }
        }

        // ------------------------------------------------ One-tap AI plans
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFDCE4F2))
        ) {
            Column(Modifier.padding(14.dp)) {
                Text("✨ One-tap AI Designs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                Text(
                    "Generate a complete furnished home or room — replaces the canvas, undo ↶ brings the old plan back.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                STUDIO_PRESETS.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        pair.forEach { prompt ->
                            OutlinedButton(
                                onClick = {
                                    val g = AiDesigner.design(prompt)
                                    val area = (g.rooms.sumOf { (it.w * it.h).toDouble() } / 10000.0)
                                    val areaText = String.format(Locale.US, "%.1f", area)
                                    onApply(
                                        AiDesigner.adoptDesign(project, g),
                                        "✨ ${g.name} — ${g.rooms.size} rooms, $areaText m² · undo ↶ restores the old plan"
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp)
                            ) {
                                Text(prompt, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                Text(
                    "Tip: in the 💬 Assistant tab try \"design a vastu 3BHK with pooja room, study, balcony & parking for a family of 5\", \"redesign the master bedroom in Japandi style\" or \"compare Modern and Coastal\".",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // ------------------------------------------------ Moodboard
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFDCE4F2))
        ) {
            Column(Modifier.padding(14.dp)) {
                Text("🖼️ AI Moodboard / Concept Board", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                Text(
                    "A shareable 1080×1440 board in ${style.emoji} ${style.name} style with palette, mini floor plan, design notes, key pieces and indicative cost — generated on this device, no watermark.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF24337F), Color(0xFF6C4DFF), Color(0xFF00A6C7))))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("${style.emoji} ${style.name}", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        Text(style.tagline, color = Color.White.copy(alpha = 0.88f), fontSize = 11.sp)
                        Text(
                            "${project.rooms.size} room(s) · ${String.format(Locale.US, "%.1f", project.areaM2())} m² · ${Estimate.money(Estimate.total(project))}",
                            color = Color.White.copy(alpha = 0.92f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        style.palette.take(5).forEach { c ->
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(Color(c))
                                    .border(1.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { export("png") },
                        enabled = !exporting,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp)
                    ) { Text(if (exporting) "⏳…" else "🖼️ Save PNG", fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1) }
                    OutlinedButton(
                        onClick = { export("share") },
                        enabled = !exporting,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp)
                    ) { Text("📤 Share", fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1) }
                    OutlinedButton(
                        onClick = { export("pdf") },
                        enabled = !exporting,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp)
                    ) { Text("📄 PDF", fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1) }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "The moodboard uses the makeover style selected above. PNG saves to Pictures/Chettriz Smart AI Floor Planner.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
