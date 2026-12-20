package com.smartaifloorplanner.app.ui

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartaifloorplanner.app.ai.AiPrefs
import com.smartaifloorplanner.app.ai.AiSettings
import com.smartaifloorplanner.app.data.AiDesigner
import com.smartaifloorplanner.app.data.Catalog
import com.smartaifloorplanner.app.data.Finishes
import com.smartaifloorplanner.app.data.Furnish
import com.smartaifloorplanner.app.data.Gallery
import com.smartaifloorplanner.app.data.GalleryDesign
import com.smartaifloorplanner.app.data.LengthUnit
import com.smartaifloorplanner.app.data.Project
import com.smartaifloorplanner.app.data.ProjectStore
import com.smartaifloorplanner.app.data.Room
import com.smartaifloorplanner.app.data.StylePreset
import com.smartaifloorplanner.app.data.TemplateInfo
import com.smartaifloorplanner.app.data.UnitPrefs
import com.smartaifloorplanner.app.data.areaM2
import com.smartaifloorplanner.app.data.formatArea
import com.smartaifloorplanner.app.data.formatLenShort
import com.smartaifloorplanner.app.data.templateProject
import com.smartaifloorplanner.app.data.usedFloorCount
import kotlinx.coroutines.launch
import kotlin.math.min
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import org.json.JSONObject

private val HERO_GRADIENT = listOf(Color(0xFF24337F), Color(0xFF6C4DFF), Color(0xFF00A6C7))

private val HOME_CARD_GRADIENTS = listOf(
    listOf(Color(0xFF3B6BFF), Color(0xFF6C5CE7)),
    listOf(Color(0xFF00897B), Color(0xFF26C6DA)),
    listOf(Color(0xFFF4511E), Color(0xFFFFB300)),
    listOf(Color(0xFF8E24AA), Color(0xFFEC407A)),
    listOf(Color(0xFF1565C0), Color(0xFF00ACC1)),
    listOf(Color(0xFF2E7D32), Color(0xFF9CCC65)),
    listOf(Color(0xFF6D4C41), Color(0xFFD7A86E))
)

private val HERO_SUGGESTIONS = listOf(
    "Modern 2BHK apartment",
    "Scandinavian living room",
    "Luxury master bedroom",
    "Japandi 2BHK",
    "Kids bedroom",
    "Café with terrace"
)

private val SURPRISE_IDEAS = listOf(
    "Modern 2BHK apartment",
    "Scandinavian living room",
    "Luxury master bedroom",
    "Japandi 2BHK",
    "Bohemian living room",
    "Kids bedroom",
    "Industrial 1BHK",
    "Terrace garden lounge",
    "Coastal 2BHK",
    "Indian dining room",
    "Mid-Century home office",
    "Minimalist 3BHK",
    "Café with terrace",
    "Two-storey duplex",
    "Terrace villa"
)

private fun styleAccent(style: String): Color = when (style) {
    "studio" -> Color(0xFF5C6BC0)
    "living" -> Color(0xFFEF6C00)
    "bedroom" -> Color(0xFF8E24AA)
    "office" -> Color(0xFF1565C0)
    "kitchen" -> Color(0xFF00897B)
    "bathroom" -> Color(0xFF0288D1)
    "corridor" -> Color(0xFF6D4C41)
    "kids" -> Color(0xFFD97706)
    "dining" -> Color(0xFFC2410C)
    "dressing" -> Color(0xFFBE185D)
    "terrace" -> Color(0xFF2E7D32)
    else -> Color(0xFF3B6BFF)
}

private fun templateEmoji(style: String): String = when (style) {
    "studio" -> "🏠"
    "living" -> "🛋️"
    "bedroom" -> "🛏️"
    "office" -> "💼"
    "kitchen" -> "🍳"
    "bathroom" -> "🛁"
    "corridor" -> "🚪"
    "kids" -> "🧸"
    "dining" -> "🍽️"
    "dressing" -> "👗"
    "terrace" -> "🌿"
    else -> "🏡"
}

private fun newBlankProject(): Project {
    val room = Room(name = "Room 1", x = 0f, y = 0f, w = 500f, h = 420f)
    return Project(
        name = "New project",
        rooms = listOf(room),
        openings = Furnish.defaultOpenings(room, "studio")
    )
}

// ====================================================================== home pieces

@Composable
private fun SectionHeader(title: String, subtitle: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(5.dp)
                .height(22.dp)
                .clip(RoundedCornerShape(50))
                .background(Brush.verticalGradient(listOf(Color(0xFF3B6BFF), Color(0xFF00B4D8))))
        )
        Spacer(Modifier.width(8.dp))
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            maxLines = 2
        )
    }
}

@Composable
private fun HeroPill(text: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) Color.White else Color.White.copy(alpha = 0.16f),
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
    ) {
        Text(
            text,
            color = if (selected) Color(0xFF1A2B6D) else Color.White,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun AiHeroCard(
    prompt: String,
    onPrompt: (String) -> Unit,
    styleId: String,
    onStyle: (String) -> Unit,
    onGenerate: () -> Unit,
    onSuggestion: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(HERO_GRADIENT))
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.18f)) {
                    Text(
                        "✨ AI DESIGN STUDIO",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                    )
                }
                Spacer(Modifier.weight(1f))
                Text(
                    "100% free · offline",
                    color = Color.White.copy(alpha = 0.86f),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "Describe it.\nAI designs it.",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                lineHeight = 30.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Type a room, full home or mood — get a furnished 2D & 3D plan with palette, doors, windows and a cost estimate in seconds. No account, no limits.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.90f)
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = prompt,
                onValueChange = onPrompt,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                maxLines = 3,
                placeholder = {
                    Text(
                        "e.g. Design a modern 2BHK with a wooden living room",
                        color = Color(0xFF71809A),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onGenerate() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedTextColor = Color(0xFF12203F),
                    unfocusedTextColor = Color(0xFF12203F),
                    focusedBorderColor = Color.White,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.72f),
                    cursorColor = Color(0xFF3B6BFF)
                )
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "STYLE",
                color = Color.White.copy(alpha = 0.82f),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(5.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HeroPill("🎲 Auto", styleId == "auto") { onStyle("auto") }
                AiDesigner.styles.forEach { st ->
                    HeroPill("${st.emoji} ${st.name}", styleId == st.id) {
                        onStyle(if (styleId == st.id) "auto" else st.id)
                    }
                }
            }
            Spacer(Modifier.height(9.dp))
            Text(
                "QUICK IDEAS — TAP TO GENERATE",
                color = Color.White.copy(alpha = 0.82f),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(5.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HERO_SUGGESTIONS.forEach { s -> HeroPill(s, false) { onSuggestion(s) } }
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onGenerate,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color(0xFF1A2B6D)
                )
            ) {
                Text("✨ Generate my design", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "2BHK • 3BHK • single room • duplex • villa • café • office — editable and undo-friendly",
                color = Color.White.copy(alpha = 0.78f),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun QuickTile(emoji: String, title: String, subtitle: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE1E8F7)),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFEEF3FF)),
                contentAlignment = Alignment.Center
            ) { Text(emoji, fontSize = 18.sp) }
            Spacer(Modifier.height(6.dp))
            Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun TemplateCard(info: TemplateInfo, unit: LengthUnit, onClick: () -> Unit) {
    val accent = styleAccent(info.style)
    val sample = remember(info.name) { templateProject(info) }
    Card(
        modifier = Modifier
            .width(212.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.24f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Box {
                PlanPreview(
                    project = sample,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(118.dp)
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                    shape = RoundedCornerShape(50),
                    color = accent.copy(alpha = 0.94f)
                ) {
                    Text(
                        info.roomName,
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Column(Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(templateEmoji(info.style), fontSize = 17.sp)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        info.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    info.description,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 15.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "📐 ${formatLenShort(info.width, unit)} × ${formatLenShort(info.height, unit)}  ·  Tap to open",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun GalleryCard(d: GalleryDesign, index: Int, unit: LengthUnit, onClick: () -> Unit) {
    val grad = HOME_CARD_GRADIENTS[index % HOME_CARD_GRADIENTS.size]
    val sample = remember(d.id) { d.builder() }
    Card(
        modifier = Modifier
            .width(252.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, grad.first().copy(alpha = 0.24f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Box {
                PlanPreview(
                    project = sample,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(142.dp)
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF101828).copy(alpha = 0.72f)
                ) {
                    Text(
                        "🏢 ${d.floorCount}F  •  🚪 ${d.roomCount} rooms",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Column(Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(grad)),
                        contentAlignment = Alignment.Center
                    ) { Text(d.emoji, fontSize = 17.sp) }
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            d.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            d.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${formatArea(d.areaM2, unit)}  •  Tap to load free",
                        style = MaterialTheme.typography.labelSmall,
                        color = grad.first(),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text("✨ Free", style = MaterialTheme.typography.labelSmall, color = grad.first(), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StyleCard(st: StylePreset, onClick: () -> Unit) {
    val accent = Color(st.accent)
    val bg = lerp(Color(st.wall), Color.White, 0.25f)
    Card(
        modifier = Modifier
            .width(176.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = bg),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) { Text(st.emoji, fontSize = 18.sp) }
                Spacer(Modifier.width(8.dp))
                Text(
                    st.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A2438),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                st.tagline,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF3E4A5C),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.height(32.dp)
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                st.palette.take(5).forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(17.dp)
                            .clip(CircleShape)
                            .background(Color(color))
                            .border(1.dp, Color.White, CircleShape)
                    )
                }
            }
            Spacer(Modifier.height(9.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${Finishes.label(st.floorType)} floor",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                    maxLines = 1
                )
                Text("Design →", style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun PlanPreview(project: Project, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawRect(brush = Brush.linearGradient(listOf(Color(0xFFF6F8FE), Color(0xFFE9EFFB))))
        val floor = project.rooms.minOfOrNull { it.floor } ?: 0
        val rooms = project.rooms.filter { it.floor == floor }
        val items = project.items.filter { it.floor == floor }
        if (rooms.isEmpty()) {
            drawRoundRect(
                color = Color(0xFFC9D5EC),
                style = Stroke(3f),
                topLeft = Offset(size.width * 0.3f, size.height * 0.24f),
                size = Size(size.width * 0.4f, size.height * 0.52f),
                cornerRadius = CornerRadius(14f, 14f)
            )
            return@Canvas
        }
        val minX = rooms.minOf { it.x }
        val minY = rooms.minOf { it.y }
        val maxX = rooms.maxOf { it.x + it.w }
        val maxY = rooms.maxOf { it.y + it.h }
        val pad = 14f
        val w = maxX - minX
        val h = maxY - minY
        if (w <= 0f || h <= 0f) return@Canvas
        val s = min((size.width - pad * 2) / w, (size.height - pad * 2) / h).coerceAtLeast(0.0001f)
        val ox = (size.width - w * s) / 2f - minX * s
        val oy = (size.height - h * s) / 2f - minY * s
        drawRoundRect(
            color = Color(0xFF0F1B33).copy(alpha = 0.08f),
            topLeft = Offset(ox + minX * s - 5f, oy + minY * s - 3f),
            size = Size(w * s + 10f, h * s + 10f),
            cornerRadius = CornerRadius(10f, 10f)
        )
        rooms.forEach { r ->
            val topLeft = Offset(ox + r.x * s, oy + r.y * s)
            val rs = Size(r.w * s, r.h * s)
            drawRect(color = Color(r.floorColor).copy(alpha = 0.55f), topLeft = topLeft, size = rs)
            drawRect(color = Color(r.wallColor).copy(alpha = 0.92f), topLeft = topLeft, size = rs, style = Stroke(width = 3f))
        }
        items.forEach { it ->
            val fallback = Catalog.find(it.catalogId)?.defaultColor ?: 0xFF8D6E63.toInt()
            val cx = ox + it.x * s
            val cy = oy + it.y * s
            val iw = (it.w * s).coerceAtLeast(3f)
            val id = (it.d * s).coerceAtLeast(3f)
            rotate(degrees = it.rotation, pivot = Offset(cx, cy)) {
                drawRoundRect(
                    color = Color(if (it.color != 0) it.color else fallback).copy(alpha = 0.85f),
                    topLeft = Offset(cx - iw / 2f, cy - id / 2f),
                    size = Size(iw, id),
                    cornerRadius = CornerRadius(2.5f, 2.5f)
                )
            }
        }
    }
}

@Composable
private fun ProjectCard(
    p: Project,
    unit: LengthUnit,
    index: Int,
    modifier: Modifier = Modifier,
    onOpen: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    val grad = HOME_CARD_GRADIENTS[index % HOME_CARD_GRADIENTS.size]
    val fmt = remember { SimpleDateFormat("d MMM, HH:mm", Locale.US) }
    Card(
        modifier = modifier
            .clickable(onClick = onOpen),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, grad.first().copy(alpha = 0.22f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            Box {
                PlanPreview(
                    project = p,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(108.dp)
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF101828).copy(alpha = 0.72f)
                ) {
                    Text(
                        "F${p.usedFloorCount()} • ${p.rooms.size} rm",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Column(Modifier.padding(start = 10.dp, end = 10.dp, top = 9.dp, bottom = 6.dp)) {
                Text(
                    p.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "${formatArea(p.areaM2(), unit)} • ${p.items.size} items",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Text(
                    "Edited ${fmt.format(Date(p.updatedAt))}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "⧉ Copy",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onDuplicate)
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                    Text(
                        "🗑",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFD32F2F),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onDelete)
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

// ====================================================================== Home screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    projects: List<Project>,
    onOpen: (Project) -> Unit,
    onCreate: (Project) -> Unit,
    onDelete: (Project) -> Unit
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var showSettings by remember { mutableStateOf(false) }
    var showHelp by remember { mutableStateOf(false) }
    var showNewSheet by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<Project?>(null) }
    var unit by remember { mutableStateOf(UnitPrefs.load(context)) }
    var query by remember { mutableStateOf("") }
    var prompt by remember { mutableStateOf("") }
    var heroStyle by remember { mutableStateOf("auto") }

    fun generateFromIdea(text: String, styleId: String = "auto") {
        val idea = text.trim().ifBlank { "Design a modern 2BHK apartment" }
        val generated = AiDesigner.design(idea, styleId.takeIf { it != "auto" })
        onCreate(generated)
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val imported: Project? = runCatching {
                val text = context.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }
                    ?: error("Empty file")
                val obj = JSONObject(text)
                if (!obj.has("rooms") && !obj.has("items")) error("Not a project file")
                Project.fromJson(obj)
            }.getOrNull()
            if (imported == null) {
                Toast.makeText(
                    context,
                    "Could not import — choose a Chettriz Smart AI Floor Planner project .json file",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                onCreate(
                    imported.copy(
                        id = UUID.randomUUID().toString(),
                        name = imported.name.ifBlank { "Imported plan" },
                        updatedAt = System.currentTimeMillis(),
                        template = imported.template ?: "imported",
                        tracePath = null
                    )
                )
            }
        }
    }

    val q = query.trim().lowercase(Locale.ROOT)
    val searching = q.isNotEmpty()
    val filteredTemplates = remember(q) {
        if (!searching) emptyList()
        else ProjectStore.templateKinds.filter {
            it.name.lowercase(Locale.ROOT).contains(q) ||
                it.description.lowercase(Locale.ROOT).contains(q) ||
                it.roomName.lowercase(Locale.ROOT).contains(q)
        }
    }
    val filteredGallery = remember(q) {
        if (!searching) emptyList()
        else Gallery.designs.filter {
            it.name.lowercase(Locale.ROOT).contains(q) || it.subtitle.lowercase(Locale.ROOT).contains(q)
        }
    }
    val filteredStyles = remember(q) {
        if (!searching) emptyList()
        else AiDesigner.styles.filter {
            it.name.lowercase(Locale.ROOT).contains(q) || it.tagline.lowercase(Locale.ROOT).contains(q)
        }
    }

    Scaffold(
        topBar = {
            Surface(
                color = Color.Transparent,
                tonalElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(Color(0xFF122A66), Color(0xFF2B4DDB), Color(0xFF00A6C7))),
                            RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp)
                        )
                        .statusBarsPadding()
                        .padding(start = 14.dp, end = 10.dp, top = 8.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) { Text("🏠", fontSize = 22.sp) }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Chettriz Smart AI Floor Planner",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "DESIGN  •  DECORATE  •  3D  •  AI",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFB9D4FF),
                            letterSpacing = 1.1.sp,
                            maxLines = 1
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.16f),
                        modifier = Modifier.clickable { showHelp = true }
                    ) {
                        Text("❓", modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp), fontSize = 15.sp)
                    }
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.16f),
                        modifier = Modifier.clickable { showSettings = true }
                    ) {
                        Text("⚙️", modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp), fontSize = 15.sp)
                    }
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showNewSheet = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                text = { Text("New project", fontWeight = FontWeight.Bold) },
                icon = { Text("＋", fontSize = 20.sp) }
            )
        }
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 0 — AI hero
            item {
                AiHeroCard(
                    prompt = prompt,
                    onPrompt = { prompt = it },
                    styleId = heroStyle,
                    onStyle = { heroStyle = it },
                    onGenerate = { generateFromIdea(prompt, heroStyle) },
                    onSuggestion = { s ->
                        prompt = s
                        heroStyle = "auto"
                        generateFromIdea(s, "auto")
                    }
                )
            }

            // 1 — quick actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickTile("📝", "Blank", "Start fresh", Modifier.weight(1f)) { onCreate(newBlankProject()) }
                    QuickTile("🎲", "Surprise", "AI random", Modifier.weight(1f)) {
                        generateFromIdea(SURPRISE_IDEAS.random(), "auto")
                    }
                    QuickTile("📥", "Import", ".json file", Modifier.weight(1f)) {
                        importLauncher.launch(arrayOf("application/json", "text/plain", "application/octet-stream", "*/*"))
                    }
                    QuickTile("🖼️", "Gallery", "Ready plans", Modifier.weight(1f)) {
                        if (query.isBlank()) {
                            scope.launch { listState.animateScrollToItem(8) }
                        } else {
                            query = ""
                        }
                    }
                }
            }

            // 2 — search
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    placeholder = { Text("Search templates, gallery designs & styles") },
                    leadingIcon = { Text("🔍", fontSize = 17.sp, modifier = Modifier.padding(start = 6.dp)) },
                    trailingIcon = if (query.isNotBlank()) {
                        {
                            TextButton(onClick = { query = "" }) { Text("Clear") }
                        }
                    } else null,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color(0xFFDCE4F2)
                    )
                )
            }

            if (searching) {
                item {
                    SectionHeader(
                        "🔎 Results for \"${query.trim()}\"",
                        "${filteredStyles.size + filteredTemplates.size + filteredGallery.size} match(es)"
                    )
                }
                if (filteredStyles.isNotEmpty()) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(filteredStyles, key = { it.id }) { st ->
                                StyleCard(st = st) {
                                    generateFromIdea("Design a ${st.defaultRoom} in ${st.name} style", st.id)
                                }
                            }
                        }
                    }
                }
                if (filteredTemplates.isNotEmpty()) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(filteredTemplates, key = { it.name }) { info ->
                                TemplateCard(info = info, unit = unit, onClick = { onCreate(templateProject(info)) })
                            }
                        }
                    }
                }
                if (filteredGallery.isNotEmpty()) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            itemsIndexed(filteredGallery, key = { _, d -> d.id }) { idx, d ->
                                GalleryCard(d = d, index = idx, unit = unit, onClick = { onCreate(Gallery.build(d)) })
                            }
                        }
                    }
                }
                if (filteredStyles.isEmpty() && filteredTemplates.isEmpty() && filteredGallery.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5FF))
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text("No ready-made match — let AI design it", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFF1A3C9E))
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Your words become a furnished plan with rooms, palette, doors, windows and a cost estimate.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF33415C)
                                )
                            }
                        }
                    }
                }
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EEFF))
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(
                                "✨ Want something made just for you?",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF3A1D8A)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Let the AI designer turn your search into a full 2D/3D plan — free and editable.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF483A6B)
                            )
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    val idea = query.trim()
                                    query = ""
                                    generateFromIdea(idea, "auto")
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("✨ Design it with AI", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                // 3-4 styles
                item {
                    SectionHeader("✨ Design styles", "${AiDesigner.styles.size} curated looks • tap to design")
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(AiDesigner.styles, key = { it.id }) { st ->
                            StyleCard(st = st) {
                                generateFromIdea("Design a ${st.defaultRoom} in ${st.name} style", st.id)
                            }
                        }
                    }
                }

                // 5-6 templates
                item {
                    SectionHeader("🏡 Room templates", "${ProjectStore.templateKinds.size} furnished starters • tap to open")
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(ProjectStore.templateKinds, key = { it.name }) { info ->
                            TemplateCard(info = info, unit = unit, onClick = { onCreate(templateProject(info)) })
                        }
                    }
                }

                // 7-8 gallery
                item {
                    SectionHeader("🖼️ Gallery designs", "${Gallery.designs.size} complete plans • free")
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        itemsIndexed(Gallery.designs, key = { _, d -> d.id }) { idx, d ->
                            GalleryCard(d = d, index = idx, unit = unit, onClick = { onCreate(Gallery.build(d)) })
                        }
                    }
                }

                // 9+ projects
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "📁 My projects (${projects.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = {
                            importLauncher.launch(arrayOf("application/json", "text/plain", "application/octet-stream", "*/*"))
                        }) { Text("📥 Import .json") }
                    }
                }

                if (projects.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(Modifier.padding(18.dp)) {
                                Text("Start your first design ✨", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "Type a prompt in the AI Studio above, tap a quick idea, or hit New project to draw from scratch. Every design is saved on this device only.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(
                        items = projects.chunked(2),
                        key = { row -> row.joinToString("|") { it.id } }
                    ) { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            row.forEachIndexed { idx, p ->
                                val flatIndex = projects.indexOf(p).takeIf { it >= 0 } ?: idx
                                ProjectCard(
                                    p = p,
                                    unit = unit,
                                    index = flatIndex,
                                    modifier = Modifier.weight(1f),
                                    onOpen = { onOpen(p) },
                                    onDuplicate = {
                                        onCreate(
                                            p.copy(
                                                id = UUID.randomUUID().toString(),
                                                name = "${p.name} copy",
                                                updatedAt = System.currentTimeMillis()
                                            )
                                        )
                                    },
                                    onDelete = { deleteTarget = p }
                                )
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5FF))
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("✨ Everything included, forever free", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFF1A3C9E))
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "• AI Design Studio: describe a room or 1–4 BHK home, get a furnished plan in 12 styles\n" +
                                "• AI Makeover, AI Plan Check (score + tips) and exportable AI Moodboard\n" +
                                "• ${Catalog.items.size} original furniture, rooftop & structure pieces across ${Catalog.categories.size - 1} categories\n" +
                                "• 8 procedural floor finishes, custom HSV colours, attach adjoining rooms & trace-image underlay\n" +
                                "• Unlimited 2D plans, multi-floor 3D with gabled roof, 360° tour and 5 lighting moods\n" +
                                "• Offline cost estimate (BOQ) with PNG & PDF exports\n" +
                                "• PDF, PNG, 3D OBJ, CSV & project JSON import/export\n" +
                                "• Built-in offline AI assistant + optional user-key cloud model — no ads, no paywalls",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF33415C)
                        )
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showHelp = true },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEEF7F1))
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("📖 Help & guide", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "New here? Open the step-by-step guide for AI design prompts, drawing rooms, resizing walls and furniture, doors & windows, 3D lighting, AI Studio makeovers, cost estimates and free exports.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF2E4A36)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "❓ Tap to open Help  →",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B5E20)
                        )
                    }
                }
            }
        }
    }

    if (showNewSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNewSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            NewProjectSheet(
                unit = unit,
                onCreate = { p ->
                    showNewSheet = false
                    onCreate(p)
                }
            )
        }
    }

    if (showSettings) {
        SettingsDialog(unit = unit, onUnit = { unit = it }, onDismiss = { showSettings = false })
    }

    if (showHelp) {
        ModalBottomSheet(
            onDismissRequest = { showHelp = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            HelpSheetContent()
        }
    }

    val toDelete = deleteTarget
    if (toDelete != null) {
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("🗑 Delete project?") },
            text = {
                Text("Delete \"${toDelete.name}\"? Its rooms, furniture and exports on this device will be removed. This cannot be undone.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete(toDelete)
                        deleteTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Cancel") }
            }
        )
    }
}

// ====================================================================== new project sheet

@Composable
private fun NewProjectSheet(unit: LengthUnit, onCreate: (Project) -> Unit) {
    val ideas = listOf(
        "Modern 2BHK apartment" to "🏙️",
        "Scandinavian 1BHK" to "🌿",
        "Luxury 3BHK" to "💎",
        "Japandi living room" to "🎋",
        "Two-storey duplex" to "🏢"
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 28.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF24337F), Color(0xFF6C4DFF)))),
                contentAlignment = Alignment.Center
            ) { Text("＋", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("Start a new project", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                Text("Pick a starting point — every option is free and editable", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(shape = RoundedCornerShape(50), color = Color(0xFFEEF3FF)) {
                Text("ALL FREE", modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF2447C9))
            }
        }
        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1.25f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF24337F), Color(0xFF3B6BFF), Color(0xFF00B4D8))))
                    .clickable { onCreate(newBlankProject()) }
                    .padding(16.dp)
            ) {
                Text("📝", fontSize = 26.sp)
                Spacer(Modifier.height(8.dp))
                Text("Blank canvas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Text("One empty room + grid — draw your own layout", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.86f))
                Spacer(Modifier.height(10.dp))
                Surface(shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.2f)) {
                    Text("Start drawing →", modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF7C3AED), Color(0xFFEC4899))))
                        .clickable { onCreate(AiDesigner.design("Design a modern 2BHK apartment", null)) }
                        .padding(14.dp)
                ) {
                    Text("✨", fontSize = 20.sp)
                    Text("AI quick home", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text("2BHK in one tap", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.86f))
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF0F766E), Color(0xFF22C55E))))
                        .clickable { onCreate(Gallery.build(Gallery.designs.random())) }
                        .padding(14.dp)
                ) {
                    Text("🎲", fontSize = 20.sp)
                    Text("Surprise me", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text("Random gallery plan", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.86f))
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Text("💡 Start with an AI idea", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ideas) { (text, emoji) ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFF1F5FF),
                    border = BorderStroke(1.dp, Color(0xFFD6E0FB)),
                    modifier = Modifier.clickable { onCreate(AiDesigner.design(text, null)) }
                ) {
                    Text("$emoji $text", modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = Color(0xFF1E3A8A))
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("🏡 One-room templates", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
            Text("${ProjectStore.templateKinds.size} starters", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(ProjectStore.templateKinds, key = { it.name }) { info ->
                TemplateCard(info = info, unit = unit, onClick = { onCreate(templateProject(info)) })
            }
        }
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("🖼️ Gallery designs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
            Text("${Gallery.designs.size} complete plans", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(
            "Multi-room & multi-floor plans with furniture, doors and stairs",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            itemsIndexed(Gallery.designs, key = { _, d -> d.id }) { idx, d ->
                GalleryCard(d = d, index = idx, unit = unit, onClick = { onCreate(Gallery.build(d)) })
            }
        }
        Spacer(Modifier.height(6.dp))
    }
}

// ====================================================================== settings

@Composable
private fun SettingsDialog(
    unit: LengthUnit,
    onUnit: (LengthUnit) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val initial = remember { AiPrefs.load(context) }
    var enabled by remember { mutableStateOf(initial.enabled) }
    var endpoint by remember { mutableStateOf(initial.endpoint) }
    var model by remember { mutableStateOf(initial.model) }
    var apiKey by remember { mutableStateOf(initial.apiKey) }
    var showKey by remember { mutableStateOf(false) }
    var showPrivacy by remember { mutableStateOf(false) }
    val openAiModels = listOf("gpt-4o-mini", "gpt-4.1-mini", "gpt-4o", "gpt-4.1", "o4-mini")
    var provider by remember {
        mutableStateOf(
            when {
                initial.endpoint.contains("openrouter") -> "OpenRouter"
                initial.endpoint.contains("groq") -> "Groq"
                initial.endpoint.contains("11434") || initial.endpoint.contains("localhost") -> "Ollama"
                initial.endpoint.contains("api.openai.com") || initial.endpoint.isBlank() -> "OpenAI"
                else -> "Custom"
            }
        )
    }
    fun applyProvider(name: String) {
        provider = name
        when (name) {
            "OpenAI" -> {
                endpoint = "https://api.openai.com/v1/chat/completions"
                if (model.isBlank() || !openAiModels.contains(model)) model = "gpt-4o-mini"
            }
            "OpenRouter" -> {
                endpoint = "https://openrouter.ai/api/v1/chat/completions"
                model = "openai/gpt-4o-mini"
            }
            "Groq" -> {
                endpoint = "https://api.groq.com/openai/v1/chat/completions"
                model = "llama-3.3-70b-versatile"
            }
            "Ollama" -> {
                endpoint = "http://127.0.0.1:11434/v1/chat/completions"
                model = "llama3.2"
                if (apiKey.isBlank()) apiKey = "ollama"
            }
            else -> { /* keep values for custom provider */ }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFFF4F7FF),
        shape = RoundedCornerShape(28.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF24337F), Color(0xFF6C4DFF)))),
                    contentAlignment = Alignment.Center
                ) { Text("⚙️", fontSize = 18.sp) }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Settings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    Text("Units, AI connection & privacy", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(shape = RoundedCornerShape(16.dp), color = Color.White, border = BorderStroke(1.dp, Color(0xFFE1E8F7))) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("📐 Measurement units", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LengthUnit.entries.forEach { u ->
                        FilterChip(
                            selected = unit == u,
                            onClick = {
                                UnitPrefs.save(context, u)
                                onUnit(u)
                            },
                            label = { Text("${u.label} (${u.short})") }
                        )
                    }
                }
                Text("Applies to every plan, 3D view and export on this device.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                }
                Spacer(Modifier.height(4.dp))
                Surface(shape = RoundedCornerShape(16.dp), color = Color.White, border = BorderStroke(1.dp, Color(0xFFE1E8F7))) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("✨ AI Assistant & AI Studio", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    "The built-in AI Studio works fully offline and for free. Try:\n" +
                        "• \"Design a modern 2BHK apartment\" / \"Scandinavian living room\"\n" +
                        "• \"Makeover in Japandi style\" / \"Analyze my plan\"\n" +
                        "• \"Switch to golden hour lighting\" / \"Add a roof for 3D\"\n" +
                        "• \"Add a sofa\", \"Add a window to the bedroom\", \"Add stairs\"\n" +
                        "• \"Flip the doors outward\" / \"Paint the walls blue\"\n" +
                        "• \"Change floor to oak wood\" / \"Add a partition wall\"\n" +
                        "• \"Make the room 5x4\" / \"Estimate my project cost\"\n\n" +
                        "Optionally connect any OpenAI-compatible chat model with your own API key for open-ended questions. It can also edit the plan.",
                    style = MaterialTheme.typography.bodySmall
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                    Spacer(Modifier.width(10.dp))
                    Text("Use OpenAI / cloud AI model", style = MaterialTheme.typography.bodyMedium)
                }
                Text("Provider", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("OpenAI", "OpenRouter", "Groq", "Ollama", "Custom").forEach { p ->
                        FilterChip(
                            selected = provider == p,
                            onClick = { applyProvider(p) },
                            label = { Text(p) }
                        )
                    }
                }
                Text(
                    "OpenAI uses your own key from platform.openai.com/api-keys. Chettriz Smart AI Floor Planner cannot supply or bundle an OpenAI key — usage is billed by OpenAI to your account. " +
                        "You can also use a free local Ollama model or any OpenAI-compatible provider.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = { Text("API key (sk-… for OpenAI)") },
                    singleLine = true,
                    visualTransformation = if (showKey) androidx.compose.ui.text.input.VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        TextButton(onClick = { showKey = !showKey }) { Text(if (showKey) "Hide" else "Show") }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                if (provider == "OpenAI") {
                    Text("OpenAI model", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        openAiModels.forEach { m ->
                            FilterChip(
                                selected = model == m,
                                onClick = { model = m },
                                label = { Text(m) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = model,
                    onValueChange = { model = it },
                    label = { Text("Model") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = endpoint,
                    onValueChange = { endpoint = it; provider = "Custom" },
                    label = { Text("API endpoint (base URL or full /chat/completions URL)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "The key is encrypted with Android Keystore and never leaves this device except in the Authorization header sent directly to the endpoint you choose. If the cloud call fails, the assistant shows the exact error and falls back to offline mode.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val ep = endpoint.trim().ifBlank {
                    if (provider == "OpenAI") "https://api.openai.com/v1/chat/completions" else ""
                }
                AiPrefs.save(
                    context,
                    AiSettings(
                        enabled = enabled && apiKey.isNotBlank(),
                        endpoint = ep,
                        apiKey = apiKey.trim(),
                        model = model.trim().ifBlank { "gpt-4o-mini" }
                    )
                )
                onDismiss()
            }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) { Text("Save") }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { showPrivacy = true }) { Text("🔒 Privacy") }
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        }
    )

    if (showPrivacy) {
        AlertDialog(
            onDismissRequest = { showPrivacy = false },
            title = { Text("🔒 Privacy & data safety") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Chettriz Smart AI Floor Planner keeps your floor plans, furniture layouts and settings on your device.\n\n" +
                            "• No account, no ads, no analytics, no tracking SDKs.\n" +
                            "• Only permission used: Internet, for the optional cloud AI feature.\n" +
                            "• Built-in AI Studio, makeovers, plan checks, moodboards and lighting work fully offline on your device.\n" +
                            "• Cloud AI is off by default. If you enable it, your prompt and a short project summary are sent directly to the endpoint/provider you configured (for example OpenAI, OpenRouter, Groq or a local Ollama server).\n" +
                            "• Your API key is encrypted with Android Keystore, stored only in this app, and excluded from cloud backup and device transfer.\n" +
                            "• Exported PDF, PNG, OBJ, CSV and JSON files are saved or shared only when you tap an export button.\n" +
                            "• Third-party AI providers handle data under their own privacy policies.\n" +
                            "• Uninstalling the app removes locally stored projects and settings.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "Support, comments & privacy questions: dethlive@gmail.com\n" +
                            "Full Privacy Policy: https://binoy6969.github.io/Binoy6969/",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showPrivacy = false }) { Text("Close") }
            }
        )
    }
}
