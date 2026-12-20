package com.smartaifloorplanner.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartaifloorplanner.app.data.LengthUnit
import com.smartaifloorplanner.app.data.Project
import com.smartaifloorplanner.app.data.areaM2
import com.smartaifloorplanner.app.data.formatArea

/** One Pro Tool entry: [kind] matches a doExport case in the editor. */
private data class ProTool(
    val kind: String,
    val emoji: String,
    val title: String,
    val subtitle: String,
    val free: String = "Free • Offline"
)

private val PRO_TOOLS = listOf(
    ProTool("svc_editor", "🔌", "Service plan editor", "Open the editable Electrical / Plumbing / Lighting plan: tap ✎ Edit on any point, run or circuit, then export Sheet, Overlay, DXF or Share"),
    ProTool("svc_plan", "📑", "All service sheets (batch)", "Saves Sheet + Overlay PNGs for Electrical, Plumbing and Lighting on this floor in one tap"),
    ProTool("layers", "🧩", "Layer exports", "Base, walls, openings, furniture and labels as separate PNGs, plus a composite"),
    ProTool("dxf", "📐", "CAD export (DXF)", "ASCII DXF with WALLS / OPENINGS / FURNITURE / LABELS layers for CAD apps"),
    ProTool("glb", "🧊", "3D model (GLB)", "glTF 2.0 binary with positions, normals and vertex colours"),
    ProTool("blueprint", "📄", "Blueprint sheet", "Blueprint-style A4 sheet with title block and dimensions"),
    ProTool("listing", "🏠", "Real-estate listing", "Listing sheet with key stats and a full room schedule"),
    ProTool("gif", "🎞", "Animated plan GIF", "Looping turntable animation of the floor plan"),
    ProTool("gif3d", "🎥", "3D turntable GIF", "Captures the 3D view from 12 angles into a looping GIF — open 3D first")
)

/**
 * Pro Tools hub: exports that turn the current project into service plans,
 * layered images, CAD/3D files, presentation sheets and an animated GIF.
 */
@Composable
fun ProToolsSheet(
    project: Project,
    unit: LengthUnit,
    activeFloor: Int,
    onRun: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .imePadding()
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("🛠️ Pro Tools", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("All free", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
        }
        Text(
            "${project.name} • Floor ${activeFloor + 1} • ${formatArea(project.areaM2(activeFloor), unit)} — every tool is offline, original and free; files go to Pictures/Chettriz Smart AI Floor Planner or the share sheet.",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(6.dp))
        PRO_TOOLS.forEach { tool ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clickable { onRun(tool.kind) },
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(tool.emoji, fontSize = 30.sp, modifier = Modifier.padding(end = 12.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(tool.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(tool.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(tool.free, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    Text("Run", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
        Text(
            "Honest limits: DXF is ASCII (not binary DWG); GLB contains geometry and vertex colours (no textures); the GIF is a 2D plan turntable. All outputs are generated on this device.",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
