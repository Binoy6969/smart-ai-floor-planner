package com.smartaifloorplanner.app.ui

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartaifloorplanner.app.ai.AiPrefs
import com.smartaifloorplanner.app.ai.AiSettings
import com.smartaifloorplanner.app.data.Catalog
import com.smartaifloorplanner.app.data.Furnish
import com.smartaifloorplanner.app.data.Gallery
import com.smartaifloorplanner.app.data.GalleryDesign
import com.smartaifloorplanner.app.data.LengthUnit
import com.smartaifloorplanner.app.data.Project
import com.smartaifloorplanner.app.data.ProjectStore
import com.smartaifloorplanner.app.data.Room
import com.smartaifloorplanner.app.data.TemplateInfo
import com.smartaifloorplanner.app.data.UnitPrefs
import com.smartaifloorplanner.app.data.areaM2
import com.smartaifloorplanner.app.data.formatArea
import com.smartaifloorplanner.app.data.formatLenShort
import com.smartaifloorplanner.app.data.templateProject
import com.smartaifloorplanner.app.data.usedFloorCount
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import org.json.JSONObject

private val HERO_GRADIENT = listOf(Color(0xFF2F5BFF), Color(0xFF7B4DFF), Color(0xFF00B4D8))
private val HOME_CARD_GRADIENTS = listOf(
    listOf(Color(0xFF3B6BFF), Color(0xFF6C5CE7)),
    listOf(Color(0xFF00897B), Color(0xFF26C6DA)),
    listOf(Color(0xFFF4511E), Color(0xFFFFB300)),
    listOf(Color(0xFF8E24AA), Color(0xFFEC407A)),
    listOf(Color(0xFF1565C0), Color(0xFF00ACC1)),
    listOf(Color(0xFF2E7D32), Color(0xFF9CCC65)),
    listOf(Color(0xFF6D4C41), Color(0xFFD7A86E))
)

private fun styleAccent(style: String): Color = when (style) {
    "studio" -> Color(0xFF5C6BC0)
    "living" -> Color(0xFFEF6C00)
    "bedroom" -> Color(0xFF8E24AA)
    "office" -> Color(0xFF1565C0)
    "kitchen" -> Color(0xFF00897B)
    "bathroom" -> Color(0xFF0288D1)
    "corridor" -> Color(0xFF6D4C41)
    else -> Color(0xFF3B6BFF)
}

private fun newBlankProject(): Project {
    val room = Room(name = "Room 1", x = 0f, y = 0f, w = 500f, h = 420f)
    return Project(
        name = "New project",
        rooms = listOf(room),
        openings = Furnish.defaultOpenings(room, "studio")
    )
}

private fun templateEmoji(style: String): String = when (style) {
    "studio" -> "🏠"
    "living" -> "🛋️"
    "bedroom" -> "🛏️"
    "office" -> "💼"
    "kitchen" -> "🍳"
    "bathroom" -> "🛁"
    "corridor" -> "🚪"
    else -> "🏡"
}

@Composable
private fun TemplateCard(info: TemplateInfo, unit: LengthUnit, onClick: () -> Unit) {
    val accent = styleAccent(info.style)
    Card(
        modifier = Modifier
            .width(196.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.10f)),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) { Text(templateEmoji(info.style), fontSize = 23.sp) }
                Spacer(Modifier.width(8.dp))
                Text(
                    info.roomName,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(info.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(
                info.description,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "📐 ${formatLenShort(info.width, unit)} × ${formatLenShort(info.height, unit)}",
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun GalleryCard(d: GalleryDesign, index: Int, unit: LengthUnit, onClick: () -> Unit) {
    val grad = HOME_CARD_GRADIENTS[index % HOME_CARD_GRADIENTS.size]
    Card(
        modifier = Modifier
            .width(214.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, grad.first().copy(alpha = 0.25f))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(Brush.horizontalGradient(grad))
            )
            Column(Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(grad)),
                        contentAlignment = Alignment.Center
                    ) { Text(d.emoji, fontSize = 21.sp) }
                    Spacer(Modifier.width(9.dp))
                    Text(
                        d.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    d.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "🏢 ${d.floorCount} floor(s) • 🚪 ${d.roomCount} rooms • ${formatArea(d.areaM2, unit)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = grad.first(),
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "Tap to load for free ✨",
                    style = MaterialTheme.typography.labelSmall,
                    color = grad.first(),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    projects: List<Project>,
    onOpen: (Project) -> Unit,
    onCreate: (Project) -> Unit,
    onDelete: (Project) -> Unit
) {
    val context = LocalContext.current
    var showSettings by remember { mutableStateOf(false) }
    var showHelp by remember { mutableStateOf(false) }
    var showNewSheet by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<Project?>(null) }
    var unit by remember { mutableStateOf(UnitPrefs.load(context)) }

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
                    "Could not import — choose a Smart AI Floor Planner project .json file",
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

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                title = {
                    Column {
                        Text("Smart AI Floor Planner", fontWeight = FontWeight.ExtraBold, fontSize = 19.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            "Floor plans • CAD • 3D • AI designer — 100% free",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    TextButton(onClick = { showHelp = true }) { Text("❓ Help") }
                    TextButton(onClick = { showSettings = true }) { Text("⚙️ Settings") }
                }
            )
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
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // colourful hero banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(HERO_GRADIENT))
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Text(
                            "Design your dream home in 2D & 3D",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(
                            "Multi-floor plans, movable walls, doors & windows with swing direction, CAD partition walls, labels, stairs, corridors, bathrooms, ruler, floor finishes, trace images, gabled roof, 3D tour, cost estimate and a built-in AI assistant — all free, original and offline-first.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("✨ Free AI", "📐 CAD 2D", "🏢 Multi-floor", "🧊 3D + roof", "🧵 Trace image", "🎨 Floor finishes", "💰 Cost estimate", "🖼️ Gallery", "🪜 Stairs", "🚪 Corridors", "🛁 Bathroom", "📄 PDF export", "📤 OBJ & CSV", "📥 JSON import").forEach { tag ->
                                Surface(shape = RoundedCornerShape(12.dp), color = Color.White.copy(alpha = 0.18f)) {
                                    Text(
                                        tag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🎨 Templates", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text(
                        "Units: ${unit.label} (${unit.short})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(ProjectStore.templateKinds) { info ->
                        TemplateCard(info = info, unit = unit, onClick = { onCreate(templateProject(info)) })
                    }
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🖼️ Gallery designs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text(
                        "${Gallery.designs.size} ready-made plans • free",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    itemsIndexed(Gallery.designs, key = { _, d -> d.id }) { idx, d ->
                        GalleryCard(d = d, index = idx, unit = unit, onClick = { onCreate(Gallery.build(d)) })
                    }
                }
            }

            item {
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "📁 My projects (${projects.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { importLauncher.launch(arrayOf("application/json", "text/plain", "application/octet-stream", "*/*")) }) {
                        Text("📥 Import .json")
                    }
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
                                "Tap New project to open the colourful start sheet: choose a blank plan, a furnished template or a ready-made gallery design. Or ask the AI: \"Design my bedroom\".",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(projects, key = { _, p -> p.id }) { idx, p ->
                    val fmt = remember { SimpleDateFormat("d MMM, HH:mm", Locale.getDefault()) }
                    val grad = HOME_CARD_GRADIENTS[idx % HOME_CARD_GRADIENTS.size]
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpen(p) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, grad.first().copy(alpha = 0.22f))
                    ) {
                        Row {
                            Box(
                                modifier = Modifier
                                    .width(7.dp)
                                    .height(112.dp)
                                    .background(Brush.verticalGradient(grad))
                            )
                            Column(Modifier.padding(14.dp).weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(grad.last().copy(alpha = 0.18f)),
                                        contentAlignment = Alignment.Center
                                    ) { Text("🏠", fontSize = 20.sp) }
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(p.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            "${p.usedFloorCount()} floor(s) • ${p.rooms.size} room(s) • ${formatArea(p.areaM2(), unit)} • ${p.items.size} item(s) • ${p.openings.size} doors/windows",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            "Edited ${fmt.format(Date(p.updatedAt))}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(onClick = {
                                        onCreate(
                                            p.copy(
                                                id = UUID.randomUUID().toString(),
                                                name = "${p.name} copy",
                                                updatedAt = System.currentTimeMillis()
                                            )
                                        )
                                    }) { Text("⧉ Duplicate") }
                                    TextButton(onClick = { deleteTarget = p }) { Text("🗑 Delete", color = Color(0xFFD32F2F)) }
                                }
                            }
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
                            "• ${Catalog.items.size} furniture pieces, structures, stairs, doors, windows & outdoor items — all unlocked\n" +
                                "• Multi-floor plans, CAD partition walls, labels, ruler & wall/opening measurements\n" +
                                "• ${Gallery.designs.size} ready-made gallery designs and ${ProjectStore.templateKinds.size} templates\n" +
                                "• 8 procedural floor finishes, custom HSV colours, adjoining-room quick attach and trace-image underlay\n" +
                                "• Unlimited 2D plans, all-floor 3D views with gabled roof & auto-rotate tour, PNG renders\n" +
                                "• Offline cost estimate (BOQ) with PNG & PDF exports\n" +
                                "• Export PDF (all floors), PNG (one or all floors), 3D OBJ, CSV & project JSON — import JSON on Home\n" +
                                "• Built-in AI assistant (offline); optional cloud model with your own key",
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
                            "New here? Open the step-by-step guide for drawing rooms, resizing walls and furniture, doors & windows, multi-floor plans, AI commands, cloud AI setup, 3D view and free exports.",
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

@Composable
private fun NewProjectSheet(unit: LengthUnit, onCreate: (Project) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 24.dp)
    ) {
        Text("✨ New project", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
        Text(
            "Pick a colourful starting point — every option is free and fully editable.",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        // Blank project
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF3B6BFF), Color(0xFF00B4D8))))
                .clickable { onCreate(newBlankProject()) }
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) { Text("📝", fontSize = 24.sp) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Blank project", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(
                        "Start with one empty room and draw your own layout on the grid",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
                Text("→", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("🏡 One-room templates", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(ProjectStore.templateKinds) { info ->
                TemplateCard(info = info, unit = unit, onClick = { onCreate(templateProject(info)) })
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("🖼️ Gallery designs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(
            "Complete multi-room & multi-floor plans with furniture, doors and stairs",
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
        title = { Text("⚙️ Settings") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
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
                Spacer(Modifier.height(4.dp))
                Text("✨ AI Assistant", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    "The built-in assistant works fully offline and for free. Try:\n" +
                        "• \"Design my living room\" / \"Add a bathroom\" / \"Add a corridor\"\n" +
                        "• \"Add a sofa\", \"Add a window to the bedroom\", \"Add stairs\"\n" +
                        "• \"Flip the doors outward\" / \"Flip door hinge\"\n" +
                        "• \"Paint the walls blue\" / \"Change floor to oak wood\"\n" +
                        "• \"Add a partition wall\" / \"Add a label Living area\" / \"Add a floor\"\n" +
                        "• \"Make the room 5x4\" / \"What's in my project?\"\n\n" +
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
                    "OpenAI uses your own key from platform.openai.com/api-keys. Smart AI Floor Planner cannot supply or bundle an OpenAI key — usage is billed by OpenAI to your account. " +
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
                        "Smart AI Floor Planner keeps your floor plans, furniture layouts and settings on your device.\n\n" +
                            "• No account, no ads, no analytics, no tracking SDKs.\n" +
                            "• Only permission used: Internet, for the optional cloud AI feature.\n" +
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
