package com.smartaifloorplanner.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartaifloorplanner.app.data.LengthUnit
import com.smartaifloorplanner.app.data.Project
import com.smartaifloorplanner.app.data.areaM2
import com.smartaifloorplanner.app.data.usedFloorCount
import com.smartaifloorplanner.app.data.ServiceCircuit
import com.smartaifloorplanner.app.data.ServiceFixture
import com.smartaifloorplanner.app.data.ServiceKind
import com.smartaifloorplanner.app.data.ServicePlanData
import com.smartaifloorplanner.app.data.ServicePlans
import com.smartaifloorplanner.app.data.ServiceRun
import com.smartaifloorplanner.app.data.formatArea
import com.smartaifloorplanner.app.data.servicePlan
import com.smartaifloorplanner.app.data.withServicePlan

/**
 * Editable service-plan sheet: generate an electrical / plumbing / lighting plan,
 * then edit every fixture, run and circuit with real engineering data. Changes are
 * persisted in the project JSON.
 */
@Composable
fun ServicePlanSheet(
    project: Project,
    unit: LengthUnit,
    activeFloor: Int,
    onApply: (Project) -> Unit,
    onExport: (String) -> Unit
) {
    var kind by remember { mutableStateOf(ServiceKind.ELECTRICAL) }
    var floor by remember { mutableStateOf(activeFloor) }
    var plan by remember { mutableStateOf<ServicePlanData?>(null) }

    LaunchedEffect(kind, floor, project.id) {
        plan = project.servicePlan(kind, floor) ?: ServicePlans.buildData(project, kind, floor)
    }

    var editFixture by remember { mutableStateOf<ServiceFixture?>(null) }
    var editRun by remember { mutableStateOf<ServiceRun?>(null) }
    var editCircuit by remember { mutableStateOf<ServiceCircuit?>(null) }
    var noteDraft by remember { mutableStateOf("") }

    fun save(next: ServicePlanData) {
        plan = next
        onApply(project.withServicePlan(next))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .imePadding()
            .verticalScroll(rememberScrollState())
    ) {
        Row(modifier = Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("🛠️ Service Plans", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("Editable", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
        }
        Text(
            "${project.name} • ${formatArea(project.areaM2(floor), unit)} — engineering data is editable and saved with the project.",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ServiceKind.entries.forEach { k ->
                FilterChip(
                    selected = k == kind,
                    onClick = { kind = k },
                    label = { Text("${k.emoji} ${k.title}") }
                )
            }
        }
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Floor", style = MaterialTheme.typography.labelLarge)
            val floors = project.usedFloorCount()
            (0 until floors).forEach { f ->
                FilterChip(selected = f == floor, onClick = { floor = f }, label = { Text("F${f + 1}") })
            }
        }

        val current = plan
        if (current == null) {
            Text("Preparing plan…", modifier = Modifier.padding(16.dp))
        } else {
            Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp), shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${current.emoji()} ${current.name}", fontWeight = FontWeight.Bold)
                    Text(
                        "${current.fixtures.size} symbols • ${current.fixtureCount} points • ${current.runs.size} runs • ${current.circuits.size} circuits",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "Connected ${current.connectedLoadW} W  •  Diversified demand ${current.demandLoadW} W",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { save(ServicePlans.buildData(project, kind, floor)) }) { Text("↻ Regenerate") }
                        Button(onClick = { onExport("svc_sheet") }) { Text("📄 Sheet") }
                        OutlinedButton(onClick = { onExport("svc_overlay") }) { Text("🗺 Overlay") }
                        OutlinedButton(onClick = { onExport("svc_dxf") }) { Text("📐 DXF") }
                        OutlinedButton(onClick = { onExport("svc_share") }) { Text("📤 Share") }
                    }
                }
            }

            // ---------------- fixtures ----------------
            SectionTitle("📍 Points & fixtures (${current.fixtures.size})")
            current.fixtures.forEach { f ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 3.dp)
                        .clickable { editFixture = f },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(Modifier.padding(10.dp)) {
                        Text("${f.symbol} — ${f.label.ifBlank { f.room }}", fontWeight = FontWeight.SemiBold)
                        Text(f.spec, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "Qty ${f.qty} • ${f.loadW} W • circuit ${f.circuit.ifBlank { "—" }} • (${f.x.toInt()}, ${f.y.toInt()}) cm",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            OutlinedButton(
                onClick = {
                    editFixture = ServiceFixture(
                        x = project.rooms.firstOrNull { it.floor == floor }?.cx ?: 100f,
                        y = project.rooms.firstOrNull { it.floor == floor }?.cy ?: 100f,
                        room = project.rooms.firstOrNull { it.floor == floor }?.name ?: ""
                    )
                },
                modifier = Modifier.padding(horizontal = 16.dp)
            ) { Text("＋ Add point") }

            // ---------------- runs ----------------
            SectionTitle("➖ Runs (${current.runs.size})")
            current.runs.forEach { r ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 3.dp)
                        .clickable { editRun = r },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("${r.kind} • ${r.size}", modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                        Text("${r.lengthCm.toInt()} cm", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            OutlinedButton(onClick = { editRun = ServiceRun() }, modifier = Modifier.padding(horizontal = 16.dp)) { Text("＋ Add run") }

            // ---------------- circuits ----------------
            if (kind != ServiceKind.PLUMBING) {
                SectionTitle("🔌 Circuits (${current.circuits.size})")
                current.circuits.forEach { circuit ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 3.dp)
                            .clickable { editCircuit = circuit },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(Modifier.padding(10.dp)) {
                            Text("${circuit.name} — ${circuit.area.ifBlank { "—" }}", fontWeight = FontWeight.SemiBold)
                            Text(
                                "${circuit.points} pts • ${circuit.loadW} W • ${(circuit.diversity * 100).toInt()}% → ${circuit.demandW} W • ${circuit.cable} / ${circuit.breaker}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                OutlinedButton(onClick = { editCircuit = ServiceCircuit() }, modifier = Modifier.padding(horizontal = 16.dp)) { Text("＋ Add circuit") }
            }

            // ---------------- notes ----------------
            SectionTitle("📝 Notes (${current.notes.size})")
            current.notes.forEachIndexed { i, note ->
                Row(modifier = Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("• $note", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                    TextButton(onClick = { save(current.copy(notes = current.notes.filterIndexed { idx, _ -> idx != i })) }) { Text("✕") }
                }
            }
            Row(modifier = Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = noteDraft, onValueChange = { noteDraft = it }, label = { Text("Add a note") }, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(6.dp))
                Button(onClick = { if (noteDraft.isNotBlank()) { save(current.copy(notes = current.notes + noteDraft.trim())); noteDraft = "" } }) { Text("Add") }
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    // ---------------- edit dialogs ----------------
    editFixture?.let { f ->
        EditFixtureDialog(f, { editFixture = null }) { edited ->
            val next = plan ?: return@EditFixtureDialog
            val exists = next.fixtures.any { it.id == edited.id }
            val list = if (exists) next.fixtures.map { if (it.id == edited.id) edited else it } else next.fixtures + edited
            save(next.copy(fixtures = list))
            editFixture = null
        }
    }
    editRun?.let { r ->
        EditRunDialog(r, { editRun = null }) { edited ->
            val next = plan ?: return@EditRunDialog
            val exists = next.runs.any { it.id == edited.id }
            val list = if (exists) next.runs.map { if (it.id == edited.id) edited else it } else next.runs + edited
            save(next.copy(runs = list))
            editRun = null
        }
    }
    editCircuit?.let { circuit ->
        EditCircuitDialog(circuit, { editCircuit = null }) { edited ->
            val next = plan ?: return@EditCircuitDialog
            val exists = next.circuits.any { it.id == edited.id }
            val list = if (exists) next.circuits.map { if (it.id == edited.id) edited else it } else next.circuits + edited
            save(next.copy(circuits = list))
            editCircuit = null
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
    )
}

private fun ServicePlanData.emoji(): String = when (kind) {
    "electrical" -> "⚡"
    "plumbing" -> "🚰"
    else -> "💡"
}

@Composable
private fun EditFixtureDialog(initial: ServiceFixture, onCancel: () -> Unit, onSave: (ServiceFixture) -> Unit) {
    var symbol by remember { mutableStateOf(initial.symbol) }
    var label by remember { mutableStateOf(initial.label) }
    var room by remember { mutableStateOf(initial.room) }
    var spec by remember { mutableStateOf(initial.spec) }
    var circuit by remember { mutableStateOf(initial.circuit) }
    var x by remember { mutableStateOf(initial.x.toString()) }
    var y by remember { mutableStateOf(initial.y.toString()) }
    var qty by remember { mutableStateOf(initial.qty.toString()) }
    var load by remember { mutableStateOf(initial.loadW.toString()) }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Edit point") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(symbol, { symbol = it }, label = { Text("Symbol (L, S, WC…)") }, singleLine = true)
                OutlinedTextField(label, { label = it }, label = { Text("Description") }, singleLine = true)
                OutlinedTextField(spec, { spec = it }, label = { Text("Specification") }, singleLine = true)
                OutlinedTextField(room, { room = it }, label = { Text("Room") }, singleLine = true)
                OutlinedTextField(circuit, { circuit = it }, label = { Text("Circuit") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(x, { x = it }, label = { Text("X cm") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(y, { y = it }, label = { Text("Y cm") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(qty, { qty = it }, label = { Text("Qty") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(load, { load = it }, label = { Text("Load W each") }, modifier = Modifier.weight(1f), singleLine = true)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    initial.copy(
                        symbol = symbol.ifBlank { "L" }, label = label.trim(), spec = spec.trim(), room = room.trim(),
                        circuit = circuit.trim(), x = x.toFloatOrNull() ?: initial.x, y = y.toFloatOrNull() ?: initial.y,
                        qty = qty.toIntOrNull()?.coerceAtLeast(1) ?: 1, loadW = load.toIntOrNull()?.coerceAtLeast(0) ?: 0
                    )
                )
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onCancel) { Text("Cancel") } }
    )
}

@Composable
private fun EditRunDialog(initial: ServiceRun, onCancel: () -> Unit, onSave: (ServiceRun) -> Unit) {
    var kind by remember { mutableStateOf(initial.kind) }
    var size by remember { mutableStateOf(initial.size) }
    var x1 by remember { mutableStateOf(initial.x1.toString()) }
    var y1 by remember { mutableStateOf(initial.y1.toString()) }
    var x2 by remember { mutableStateOf(initial.x2.toString()) }
    var y2 by remember { mutableStateOf(initial.y2.toString()) }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Edit run") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(kind, { kind = it }, label = { Text("Kind (supply / drain / circuit / hot)") }, singleLine = true)
                OutlinedTextField(size, { size = it }, label = { Text("Size (2.5 mm² / 20 mm …)") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(x1, { x1 = it }, label = { Text("X1 cm") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(y1, { y1 = it }, label = { Text("Y1 cm") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(x2, { x2 = it }, label = { Text("X2 cm") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(y2, { y2 = it }, label = { Text("Y2 cm") }, modifier = Modifier.weight(1f), singleLine = true)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    initial.copy(
                        kind = kind.ifBlank { "supply" }, size = size.trim(),
                        x1 = x1.toFloatOrNull() ?: initial.x1, y1 = y1.toFloatOrNull() ?: initial.y1,
                        x2 = x2.toFloatOrNull() ?: initial.x2, y2 = y2.toFloatOrNull() ?: initial.y2
                    )
                )
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onCancel) { Text("Cancel") } }
    )
}

@Composable
private fun EditCircuitDialog(initial: ServiceCircuit, onCancel: () -> Unit, onSave: (ServiceCircuit) -> Unit) {
    var name by remember { mutableStateOf(initial.name) }
    var area by remember { mutableStateOf(initial.area) }
    var points by remember { mutableStateOf(initial.points.toString()) }
    var load by remember { mutableStateOf(initial.loadW.toString()) }
    var diversity by remember { mutableStateOf((initial.diversity * 100).toInt().toString()) }
    var cable by remember { mutableStateOf(initial.cable) }
    var breaker by remember { mutableStateOf(initial.breaker) }
    var notes by remember { mutableStateOf(initial.notes) }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Edit circuit") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Circuit name") }, singleLine = true)
                OutlinedTextField(area, { area = it }, label = { Text("Area / rooms") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(points, { points = it }, label = { Text("Points") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(load, { load = it }, label = { Text("Load W") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(diversity, { diversity = it }, label = { Text("Diversity %") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(cable, { cable = it }, label = { Text("Cable") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                OutlinedTextField(breaker, { breaker = it }, label = { Text("Breaker") }, singleLine = true)
                OutlinedTextField(notes, { notes = it }, label = { Text("Notes") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    initial.copy(
                        name = name.ifBlank { "C1" }, area = area.trim(),
                        points = points.toIntOrNull()?.coerceAtLeast(0) ?: 0,
                        loadW = load.toIntOrNull()?.coerceAtLeast(0) ?: 0,
                        diversity = (diversity.toFloatOrNull() ?: 100f).div(100f).coerceIn(0f, 1f),
                        cable = cable.trim(), breaker = breaker.trim(), notes = notes.trim()
                    )
                )
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onCancel) { Text("Cancel") } }
    )
}
