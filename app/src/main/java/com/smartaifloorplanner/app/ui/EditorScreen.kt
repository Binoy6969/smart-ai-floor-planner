package com.smartaifloorplanner.app.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfRenderer
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import com.smartaifloorplanner.app.ai.Assistant
import com.smartaifloorplanner.app.ai.AssistantMessage
import com.smartaifloorplanner.app.ai.AssistantReply
import com.smartaifloorplanner.app.data.AiDesigner
import com.smartaifloorplanner.app.data.Catalog
import com.smartaifloorplanner.app.data.CatalogItem
import com.smartaifloorplanner.app.data.CatalogPrefs
import com.smartaifloorplanner.app.data.DimensionLine
import com.smartaifloorplanner.app.data.curveLength
import com.smartaifloorplanner.app.data.Estimate
import com.smartaifloorplanner.app.data.Exporter
import com.smartaifloorplanner.app.data.Finishes
import com.smartaifloorplanner.app.data.FLOOR_COLORS
import com.smartaifloorplanner.app.data.Furnish
import com.smartaifloorplanner.app.data.usedFloorCount
import com.smartaifloorplanner.app.data.PlanLabel
import com.smartaifloorplanner.app.data.Partition
import com.smartaifloorplanner.app.data.GalleryDesign
import com.smartaifloorplanner.app.data.Gallery
import com.smartaifloorplanner.app.data.LengthUnit
import com.smartaifloorplanner.app.data.Lighting
import com.smartaifloorplanner.app.data.Opening
import com.smartaifloorplanner.app.data.PhotoPalette
import com.smartaifloorplanner.app.data.PlacedItem
import com.smartaifloorplanner.app.data.AnimatedGif
import com.smartaifloorplanner.app.data.BlueprintSheet
import com.smartaifloorplanner.app.data.CadExporter
import com.smartaifloorplanner.app.data.GlbExporter
import com.smartaifloorplanner.app.data.LayerExporter
import com.smartaifloorplanner.app.data.ListingSheet
import com.smartaifloorplanner.app.data.PlanLayer
import com.smartaifloorplanner.app.data.ServiceKind
import com.smartaifloorplanner.app.data.ServicePlanRenderer
import com.smartaifloorplanner.app.data.ServicePlans
import com.smartaifloorplanner.app.data.CustomLibrary
import com.smartaifloorplanner.app.data.CustomPiece
import com.smartaifloorplanner.app.data.CustomFinish
import com.smartaifloorplanner.app.data.DesignVariations
import com.smartaifloorplanner.app.data.ServicePlanSheet as ServiceSheetRenderer
import com.smartaifloorplanner.app.data.servicePlan
import com.smartaifloorplanner.app.data.withServicePlan
import com.smartaifloorplanner.app.data.Project
import com.smartaifloorplanner.app.data.ProjectStore
import com.smartaifloorplanner.app.data.RoofStyles
import com.smartaifloorplanner.app.data.Room
import com.smartaifloorplanner.app.data.UnitPrefs
import com.smartaifloorplanner.app.data.WALL_COLORS
import com.smartaifloorplanner.app.data.areaM2
import com.smartaifloorplanner.app.data.clampPos
import com.smartaifloorplanner.app.data.fitContentsToRoom
import com.smartaifloorplanner.app.data.floorRooms
import com.smartaifloorplanner.app.data.floorPartitions
import com.smartaifloorplanner.app.data.floorItems
import com.smartaifloorplanner.app.data.formatArea
import com.smartaifloorplanner.app.data.formatDims
import com.smartaifloorplanner.app.data.formatFootprint
import com.smartaifloorplanner.app.data.formatLen
import com.smartaifloorplanner.app.data.formatLenShort
import com.smartaifloorplanner.app.data.formatWH
import com.smartaifloorplanner.app.data.nearestWallAnywhere
import com.smartaifloorplanner.app.data.openingsInRoom
import com.smartaifloorplanner.app.data.parseLenToCm
import com.smartaifloorplanner.app.data.roomOf
import com.smartaifloorplanner.app.gl.SceneView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.UUID
import kotlin.math.abs
import kotlin.math.round
import kotlin.math.roundToInt

private val FLOOR_TYPES = Finishes.floorTypes
private val OPENING_COLORS = listOf(
    0xFF8D6E63.toInt(), 0xFFECEFF1.toInt(), 0xFF546E7A.toInt(),
    0xFF37474F.toInt(), 0xFFB3E5FC.toInt(), 0xFFFFF9C4.toInt(), 0xFF81C784.toInt(),
    0xFFEF5350.toInt(), 0xFFFFB74D.toInt(), 0xFFFFD54F.toInt(), 0xFF4DB6AC.toInt(),
    0xFF64B5F6.toInt(), 0xFF9575CD.toInt(), 0xFFF06292.toInt(), 0xFFA1887F.toInt()
)

/** An in-progress drag of a catalog card onto the 2D plan. [window] is in window pixels. */
private data class CatalogDrag(val item: CatalogItem, val window: Offset, val overPlan: Boolean)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    initialProject: Project,
    store: ProjectStore,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var project by remember { mutableStateOf(initialProject) }
    var undoStack by remember { mutableStateOf(listOf<Project>()) }
    var redoStack by remember { mutableStateOf(listOf<Project>()) }
    var lastCoalesce by remember { mutableStateOf<String?>(null) }
    var is3D by remember { mutableStateOf(false) }
    var mode by remember { mutableStateOf(EditorMode.Select) }
    var activeFloor by remember { mutableStateOf(0) }
    var fitTick by remember { mutableStateOf(0) }
    var pendingOpening by remember { mutableStateOf<CatalogItem?>(null) }
    var selectedItemId by remember { mutableStateOf<String?>(null) }
    var selectedRoomId by remember { mutableStateOf<String?>(null) }
    var selectedOpeningId by remember { mutableStateOf<String?>(null) }
    var selectedPartitionId by remember { mutableStateOf<String?>(null) }
    var selectedLabelId by remember { mutableStateOf<String?>(null) }
    var selectedDimensionId by remember { mutableStateOf<String?>(null) }
    var panoBusy by remember { mutableStateOf(false) }
    var paletteOpen by remember { mutableStateOf(false) }
    var paletteColors by remember { mutableStateOf(listOf<Int>()) }
    var paletteBusy by remember { mutableStateOf(false) }
    var catalogOpen by remember { mutableStateOf(false) }
    var catalogCategory by remember { mutableStateOf("All") }
    var galleryOpen by remember { mutableStateOf(false) }
    var floorSheetOpen by remember { mutableStateOf(false) }
    var aiOpen by remember { mutableStateOf(false) }
    var roomEditOpen by remember { mutableStateOf(false) }
    var itemEditOpen by remember { mutableStateOf(false) }
    var openingEditOpen by remember { mutableStateOf(false) }
    var partitionEditOpen by remember { mutableStateOf(false) }
    var labelEditOpen by remember { mutableStateOf(false) }
    var settingsOpen by remember { mutableStateOf(false) }
    var helpOpen by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    var messages by remember { mutableStateOf(listOf<AssistantMessage>()) }
    var aiBusy by remember { mutableStateOf(false) }
    var aiInput by remember { mutableStateOf("") }
    var sceneView by remember { mutableStateOf<SceneView?>(null) }
    var unit by remember { mutableStateOf(UnitPrefs.load(context)) }
    var autoRender by remember { mutableStateOf(false) }
    var autoRotate3D by remember { mutableStateOf(false) }
    var traceOpen by remember { mutableStateOf(false) }
    var estimateOpen by remember { mutableStateOf(false) }
    var proToolsOpen by remember { mutableStateOf(false) }
    var serviceOpen by remember { mutableStateOf(false) }
    var serviceKind by remember { mutableStateOf(ServiceKind.ELECTRICAL) }
    var serviceFloor by remember { mutableStateOf(0) }
    var libraryOpen by remember { mutableStateOf(false) }
    var variationsOpen by remember { mutableStateOf(false) }
    var customPieces by remember { mutableStateOf(CustomLibrary.pieces(context)) }
    var customFinishes by remember { mutableStateOf(CustomLibrary.finishes(context)) }
    var libraryRoomId by remember { mutableStateOf("") }
    var variants by remember { mutableStateOf(emptyList<Pair<String, Project>>()) }
    var variantsBusy by remember { mutableStateOf(false) }
    var viewport by remember { mutableStateOf<PlanViewport?>(null) }
    var catalogDrag by remember { mutableStateOf<CatalogDrag?>(null) }
    var catalogPanelTopWindow by remember { mutableFloatStateOf(0f) }
    var rootWindowOrigin by remember { mutableStateOf(Offset.Zero) }
    var composeRootWindowOrigin by remember { mutableStateOf(Offset.Zero) }
    val catalogPrefs = remember { CatalogPrefs(context.applicationContext) }
    var catalogFavorites by remember { mutableStateOf(catalogPrefs.favorites()) }
    var catalogRecents by remember { mutableStateOf(catalogPrefs.recents()) }
    val focusManager = LocalFocusManager.current

    /** Closes the catalog and drops search-field focus so the keyboard hides cleanly. */
    fun closeCatalog() {
        catalogOpen = false
        catalogDrag = null
        focusManager.clearFocus(force = true)
    }

    val assistant = remember { Assistant(context.applicationContext) }

    fun toast(msg: String) = Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

    /** Persists the latest project synchronously before leaving so an edit made just before closing is never lost. */
    fun closeEditor() {
        try { store.upsert(project) } catch (_: Exception) { }
        onClose()
    }

    fun commit(p: Project, coalesce: String? = null) {
        val stamped = p.copy(updatedAt = System.currentTimeMillis())
        if (coalesce == null || coalesce != lastCoalesce) {
            undoStack = (undoStack + project).takeLast(80)
            redoStack = emptyList()
        }
        lastCoalesce = coalesce
        project = stamped
    }

    fun undo() {
        val prev = undoStack.lastOrNull() ?: return
        undoStack = undoStack.dropLast(1)
        redoStack = redoStack + project
        lastCoalesce = null
        project = prev
        fitTick++
    }

    fun redo() {
        val next = redoStack.lastOrNull() ?: return
        redoStack = redoStack.dropLast(1)
        undoStack = undoStack + project
        lastCoalesce = null
        project = next
        fitTick++
    }

    fun clearSelection() {
        selectedItemId = null
        selectedRoomId = null
        selectedOpeningId = null
        selectedPartitionId = null
        selectedLabelId = null
        selectedDimensionId = null
    }

    fun setUnit(u: LengthUnit) {
        unit = u
        UnitPrefs.save(context, u)
    }

    // Trace reference picker: copies an image OR renders the first page of a PDF plan into app-private storage.
    val tracePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            scope.launch {
                val info = withContext(Dispatchers.IO) {
                    try {
                        val resolver = context.contentResolver
                        val mime = resolver.getType(uri) ?: ""
                        val pathHint = (uri.lastPathSegment ?: "").lowercase(Locale.ROOT)
                        val looksPdf = mime.contains("pdf") || pathHint.endsWith(".pdf")
                        if (looksPdf) {
                            val pfd = resolver.openFileDescriptor(uri, "r") ?: return@withContext null
                            var renderer: PdfRenderer? = null
                            try {
                                renderer = PdfRenderer(pfd)
                                if (renderer.pageCount <= 0) return@withContext null
                                val page = renderer.openPage(0)
                                val scale = minOf(1f, 1800f / maxOf(page.width, page.height))
                                val bw = maxOf(64, (page.width * scale).toInt())
                                val bh = maxOf(64, (page.height * scale).toInt())
                                val bmp = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888)
                                bmp.eraseColor(android.graphics.Color.WHITE)
                                page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                page.close()
                                val outName = "trace_${project.id.take(8)}_${System.currentTimeMillis()}.png"
                                val outFile = File(context.filesDir, outName)
                                FileOutputStream(outFile).use { out ->
                                    bmp.compress(Bitmap.CompressFormat.PNG, 95, out)
                                }
                                bmp.recycle()
                                Pair(outName, bw to bh)
                            } finally {
                                runCatching { renderer?.close() }
                                runCatching { pfd.close() }
                            }
                        } else {
                            val name = "trace_${project.id.take(8)}_${System.currentTimeMillis()}.img"
                            val outFile = File(context.filesDir, name)
                            resolver.openInputStream(uri)?.use { input ->
                                outFile.outputStream().use { input.copyTo(it) }
                            } ?: return@withContext null
                            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                            BitmapFactory.decodeFile(outFile.absolutePath, opts)
                            if (opts.outWidth <= 0 || opts.outHeight <= 0) {
                                outFile.delete()
                                null
                            } else Pair(name, opts.outWidth to opts.outHeight)
                        }
                    } catch (e: Exception) {
                        null
                    }
                }
                if (info == null) {
                    toast("⚠️ Could not read that image or PDF — try JPG, PNG or a single-page PDF plan")
                } else {
                    val (name, dims) = info
                    val wcm = 600f
                    val hcm = (wcm * dims.second / dims.first).coerceIn(100f, 3000f)
                    val onFloor = project.rooms.filter { it.floor == activeFloor }
                    val cx = if (onFloor.isEmpty()) 300f else onFloor.map { it.cx }.average().toFloat()
                    val cy = if (onFloor.isEmpty()) 225f else onFloor.map { it.cy }.average().toFloat()
                    val old = project.tracePath
                    if (old != null) {
                        withContext(Dispatchers.IO) { runCatching { File(context.filesDir, old).delete() } }
                    }
                    commit(
                        project.copy(
                            tracePath = name, traceFloor = activeFloor,
                            traceX = cx - wcm / 2f, traceY = cy - hcm / 2f,
                            traceW = wcm, traceH = hcm, traceOpacity = 0.45f
                        )
                    )
                    traceOpen = true
                    toast("🧵 Trace underlay added on Floor ${activeFloor + 1} — adjust opacity, size & position")
                }
            }
        }
    }

    val palettePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            scope.launch {
                paletteBusy = true
                val colors = withContext(Dispatchers.IO) {
                    try {
                        val bmp = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                        if (bmp != null) {
                            val sw = PhotoPalette.extract(bmp, 6).map { it.color }
                            runCatching { bmp.recycle() }
                            sw
                        } else emptyList()
                    } catch (e: Exception) {
                        emptyList()
                    }
                }
                paletteBusy = false
                if (colors.isEmpty()) {
                    toast("⚠️ Could not read a palette from that photo — try another JPG or PNG")
                } else {
                    paletteColors = colors
                    paletteOpen = true
                }
            }
        }
    }

    LaunchedEffect(project) {
        withContext(Dispatchers.IO) { store.upsert(project) }
        val maxFloor = project.usedFloorCount() - 1
        if (activeFloor > maxFloor) {
            activeFloor = maxFloor.coerceAtLeast(0)
            clearSelection()
            pendingOpening = null
            fitTick++
        }
        if (selectedItemId != null && project.items.none { it.id == selectedItemId }) {
            selectedItemId = null
            itemEditOpen = false
        }
        if (selectedRoomId != null && project.rooms.none { it.id == selectedRoomId }) selectedRoomId = null
        if (selectedOpeningId != null && project.openings.none { it.id == selectedOpeningId }) selectedOpeningId = null
        if (selectedPartitionId != null && project.partitions.none { it.id == selectedPartitionId }) {
            selectedPartitionId = null
            partitionEditOpen = false
        }
        if (selectedLabelId != null && project.labels.none { it.id == selectedLabelId }) {
            selectedLabelId = null
            labelEditOpen = false
        }
        if (selectedDimensionId != null && project.dimensions.none { it.id == selectedDimensionId }) {
            selectedDimensionId = null
        }
    }

    BackHandler {
        when {
            catalogDrag != null -> catalogDrag = null
            catalogOpen -> closeCatalog()
            pendingOpening != null -> pendingOpening = null
            mode != EditorMode.Select -> {
                mode = EditorMode.Select
                clearSelection()
            }
            else -> closeEditor()
        }
    }

    val selectedItem = project.items.firstOrNull { it.id == selectedItemId }
    val selectedRoom = project.rooms.firstOrNull { it.id == selectedRoomId }
    val selectedOpening = project.openings.firstOrNull { it.id == selectedOpeningId }
    val selectedPartition = project.partitions.firstOrNull { it.id == selectedPartitionId }
    val selectedLabel = project.labels.firstOrNull { it.id == selectedLabelId }
    val selectedDimension = project.dimensions.firstOrNull { it.id == selectedDimensionId }
    val floorsN = project.usedFloorCount()
    val floorRooms = project.rooms.filter { it.floor == activeFloor }

    fun addFromCatalog(c: CatalogItem) {
        if (c.isOpening) {
            pendingOpening = c
            mode = EditorMode.Select
            clearSelection()
            closeCatalog()
            is3D = false
            toast("Tap a wall on Floor ${activeFloor + 1} to place ${c.name}")
            return
        }
        var p = project
        var room: Room? = selectedRoomId?.let { id -> p.rooms.firstOrNull { it.id == id && it.floor == activeFloor } }
            ?: p.rooms.lastOrNull { it.floor == activeFloor }
        if (room == null) {
            val nr = Room(name = "Room 1", x = 0f, y = 0f, w = 460f, h = 420f, floor = activeFloor)
            p = p.copy(
                rooms = p.rooms + nr,
                openings = p.openings + Furnish.defaultOpenings(nr, "living"),
                floorCount = maxOf(p.floorCount, activeFloor + 1)
            )
            room = nr
        }
        val r = room
        val nearby = p.items.count { it.floor == activeFloor && abs(it.x - r.cx) < 60f && abs(it.y - r.cy) < 60f }
        val shift = nearby * 25f
        val made = Furnish.makeItem(c.id, r.cx + shift, r.cy + shift, 0f) ?: return
        val item = made.copy(floor = activeFloor)
        commit(p.copy(items = p.items + item))
        catalogRecents = catalogPrefs.markRecent(c.id)
        selectedItemId = item.id
        selectedRoomId = null
        selectedOpeningId = null
        selectedPartitionId = null
        selectedLabelId = null
        closeCatalog()
        is3D = false
        mode = EditorMode.Select
        pendingOpening = null
        toast("Placed ${c.name} on Floor ${activeFloor + 1}")
    }

    /** Drop a catalog item at a world (cm) point — used by drag-and-drop from the catalog panel. */
    fun addFromCatalogAt(c: CatalogItem, wx: Float, wy: Float): Boolean {
        if (c.isOpening) {
            val near = project.nearestWallAnywhere(wx, wy, 170f, activeFloor) ?: return false
            val (room, wall, pos) = near
            val o = Furnish.makeOpening(room, c.id, wall, clampPos(room, wall, c.w, pos)) ?: return false
            commit(project.copy(openings = project.openings + o))
            catalogRecents = catalogPrefs.markRecent(c.id)
            selectedOpeningId = o.id
            selectedRoomId = null; selectedItemId = null; selectedPartitionId = null; selectedLabelId = null
            closeCatalog(); is3D = false; mode = EditorMode.Select; pendingOpening = null
            toast("Placed ${c.name} on the ${Exporter.wallName(wall)} wall — drag to slide")
            return true
        }
        var p = project
        var rooms = p.rooms.filter { it.floor == activeFloor }
        if (rooms.isEmpty()) {
            val nr = Room(name = "Room 1", x = 0f, y = 0f, w = 460f, h = 420f, floor = activeFloor)
            p = p.copy(
                rooms = p.rooms + nr,
                openings = p.openings + Furnish.defaultOpenings(nr, "living"),
                floorCount = maxOf(p.floorCount, activeFloor + 1)
            )
            rooms = listOf(nr)
        }
        val target: Room = rooms.lastOrNull { it.contains(wx, wy) }
            ?: rooms.minByOrNull { val dx = it.cx - wx; val dy = it.cy - wy; dx * dx + dy * dy } ?: return false
        val halfW = minOf(c.w / 2f + 4f, target.w / 2f)
        val halfD = minOf(c.d / 2f + 4f, target.h / 2f)
        val x = wx.coerceIn(target.x + halfW, target.x + target.w - halfW)
        val y = wy.coerceIn(target.y + halfD, target.y + target.h - halfD)
        val item = Furnish.makeItem(c.id, x, y, 0f)?.copy(floor = activeFloor) ?: return false
        commit(p.copy(items = p.items + item))
        catalogRecents = catalogPrefs.markRecent(c.id)
        selectedItemId = item.id
        selectedRoomId = null; selectedOpeningId = null; selectedPartitionId = null; selectedLabelId = null
        closeCatalog(); is3D = false; mode = EditorMode.Select; pendingOpening = null
        toast("Dropped ${c.name} on Floor ${activeFloor + 1} — drag to fine-tune")
        return true
    }

    fun placeOpening(roomId: String, wall: Int, pos: Float) {
        val c = pendingOpening ?: return
        val room = project.rooms.firstOrNull { it.id == roomId } ?: return
        val o = Furnish.makeOpening(room, c.id, wall, pos) ?: return
        if (room.floor != activeFloor) activeFloor = room.floor
        commit(project.copy(openings = project.openings + o))
        catalogRecents = catalogPrefs.markRecent(c.id)
        selectedOpeningId = o.id
        selectedRoomId = null
        selectedItemId = null
        selectedPartitionId = null
        selectedLabelId = null
    }

    fun deleteRoom(room: Room) {
        commit(
            project.copy(
                rooms = project.rooms.filterNot { it.id == room.id },
                items = project.items.filterNot {
                    it.floor == room.floor && it.x >= room.x && it.x <= room.x + room.w && it.y >= room.y && it.y <= room.y + room.h
                },
                openings = project.openings.filterNot { it.roomId == room.id }
            )
        )
        selectedRoomId = null
        roomEditOpen = false
    }

    fun duplicateRoom(room: Room): Room {
        val copy = room.copy(
            id = UUID.randomUUID().toString(),
            name = "${room.name} copy",
            x = room.x + room.w + 60f,
            y = room.y
        )
        val newItems = project.items.filter {
            it.floor == room.floor && it.x >= room.x && it.x <= room.x + room.w && it.y >= room.y && it.y <= room.y + room.h
        }.map { it.copy(id = UUID.randomUUID().toString(), x = it.x + copy.x - room.x, y = it.y + copy.y - room.y, floor = copy.floor) }
        val newOpenings = project.openings.filter { it.roomId == room.id }
            .map { it.copy(id = UUID.randomUUID().toString(), roomId = copy.id) }
        commit(project.copy(rooms = project.rooms + copy, items = project.items + newItems, openings = project.openings + newOpenings))
        selectedRoomId = copy.id
        selectedItemId = null
        selectedOpeningId = null
        selectedPartitionId = null
        selectedLabelId = null
        return copy
    }

    fun autoFurnish(room: Room) {
        val insideIds = project.items.filter {
            it.floor == room.floor && it.x >= room.x && it.x <= room.x + room.w && it.y >= room.y && it.y <= room.y + room.h
        }.map { it.id }.toSet()
        val style = Furnish.styleForName(room.name)
        val added = Furnish.designRoom(room, style).map { it.copy(floor = room.floor) }
        var p = project.copy(items = project.items.filterNot { it.id in insideIds } + added)
        if (project.openings.none { it.roomId == room.id }) {
            p = p.copy(openings = p.openings + Furnish.defaultOpenings(room, style))
        }
        commit(p)
        toast("✨ Furnished ${room.name} with ${added.size} pieces")
    }

    /** Attaches a new adjoining room on one side and connects both rooms with doors. side: 0=right, 1=left, 2=below, 3=above. */
    fun attachRoom(room: Room, side: Int) {
        val newW = room.w
        val newH = room.h
        val (nx, ny) = when (side) {
            0 -> room.x + room.w to room.y
            1 -> room.x - newW to room.y
            2 -> room.x to room.y + room.h
            else -> room.x to room.y - newH
        }
        var idx = project.rooms.size + 1
        while (project.rooms.any { it.name == "Room $idx" }) idx++
        val oldWall = when (side) { 0 -> 1; 1 -> 3; 2 -> 2; else -> 0 }
        val newWall = when (side) { 0 -> 3; 1 -> 1; 2 -> 0; else -> 2 }
        val attached = Room(
            name = "Room $idx", x = nx, y = ny, w = newW, h = newH,
            wallColor = room.wallColor, floorColor = room.floorColor,
            floorType = room.floorType, floor = room.floor
        )
        val doorOld = Furnish.makeOpening(room, "door", oldWall, room.wallLength(oldWall) / 2f)
        val doorNew = Furnish.makeOpening(attached, "door", newWall, attached.wallLength(newWall) / 2f)
        val connectors = listOfNotNull(doorOld, doorNew)
        commit(
            project.copy(
                rooms = project.rooms + attached,
                openings = project.openings + connectors,
                floorCount = maxOf(project.floorCount, room.floor + 1)
            )
        )
        selectedRoomId = attached.id
        selectedItemId = null
        selectedOpeningId = null
        selectedPartitionId = null
        selectedLabelId = null
        mode = EditorMode.Select
        fitTick++
        toast("🔗 Attached ${attached.name} — doorway added between ${room.name} and ${attached.name}")
    }

    // ---------------------------------------------------------------- floors

    fun setFloor(f: Int) {
        activeFloor = f.coerceIn(0, project.usedFloorCount() - 1)
        clearSelection()
        pendingOpening = null
        mode = EditorMode.Select
        floorSheetOpen = false
        fitTick++
        if (is3D) sceneView = null
    }

    fun addFloor() {
        val nf = project.usedFloorCount()
        commit(project.copy(floorCount = nf + 1))
        activeFloor = nf
        mode = EditorMode.Select
        pendingOpening = null
        clearSelection()
        floorSheetOpen = false
        fitTick++
        toast("Added Floor ${nf + 1} — draw rooms or copy the floor below")
    }

    fun duplicateFloor() {
        val from = activeFloor
        val nf = project.usedFloorCount()
        val idMap = mutableMapOf<String, String>()
        val newRooms = project.rooms.filter { it.floor == from }.map { r ->
            val nid = UUID.randomUUID().toString()
            idMap[r.id] = nid
            r.copy(id = nid, floor = nf)
        }
        val newItems = project.items.filter { it.floor == from }.map { it.copy(id = UUID.randomUUID().toString(), floor = nf) }
        val newOpenings = project.openings.filter { idMap.containsKey(it.roomId) }
            .map { it.copy(id = UUID.randomUUID().toString(), roomId = idMap[it.roomId]!!) }
        val newParts = project.partitions.filter { it.floor == from }.map { it.copy(id = UUID.randomUUID().toString(), floor = nf) }
        val newLabels = project.labels.filter { it.floor == from }.map { it.copy(id = UUID.randomUUID().toString(), floor = nf) }
        val newDims = project.dimensions.filter { it.floor == from }.map { it.copy(id = UUID.randomUUID().toString(), floor = nf) }
        commit(
            project.copy(
                floorCount = nf + 1,
                rooms = project.rooms + newRooms,
                items = project.items + newItems,
                openings = project.openings + newOpenings,
                partitions = project.partitions + newParts,
                labels = project.labels + newLabels,
                dimensions = project.dimensions + newDims
            )
        )
        activeFloor = nf
        mode = EditorMode.Select
        pendingOpening = null
        clearSelection()
        floorSheetOpen = false
        fitTick++
        toast("Copied Floor ${from + 1} → Floor ${nf + 1}")
    }

    fun deleteFloor() {
        val target = activeFloor
        if (project.usedFloorCount() <= 1) {
            toast("A project needs at least one floor")
            return
        }
        val roomIds = project.rooms.filter { it.floor == target }.map { it.id }.toSet()
        val updated = project.copy(
            rooms = project.rooms.filterNot { it.floor == target }.map { if (it.floor > target) it.copy(floor = it.floor - 1) else it },
            items = project.items.filterNot { it.floor == target }.map { if (it.floor > target) it.copy(floor = it.floor - 1) else it },
            openings = project.openings.filterNot { it.roomId in roomIds },
            partitions = project.partitions.filterNot { it.floor == target }.map { if (it.floor > target) it.copy(floor = it.floor - 1) else it },
            labels = project.labels.filterNot { it.floor == target }.map { if (it.floor > target) it.copy(floor = it.floor - 1) else it },
            dimensions = project.dimensions.filterNot { it.floor == target }.map { if (it.floor > target) it.copy(floor = it.floor - 1) else it },
            floorCount = maxOf(1, project.usedFloorCount() - 1)
        )
        commit(updated)
        activeFloor = (target - 1).coerceAtLeast(0).coerceAtMost(updated.floorCount - 1)
        clearSelection()
        floorSheetOpen = false
        fitTick++
        toast("Deleted Floor ${target + 1}")
    }

    // ---------------------------------------------------------------- CAD tools

    fun addPartition(part: Partition) {
        commit(project.copy(partitions = project.partitions + part))
        val len = kotlin.math.hypot((part.x2 - part.x1).toDouble(), (part.y2 - part.y1).toDouble()).toFloat()
        toast("🧱 Wall added (${formatLenShort(len, unit)}) — keep drawing or switch to Select")
    }

    fun movePartition(id: String, x1: Float, y1: Float, x2: Float, y2: Float) {
        commit(
            project.copy(partitions = project.partitions.map {
                if (it.id == id) it.copy(x1 = x1, y1 = y1, x2 = x2, y2 = y2) else it
            }),
            coalesce = "move-partition:$id"
        )
    }

    fun bendPartition(id: String, bulge: Float) {
        commit(
            project.copy(partitions = project.partitions.map {
                if (it.id == id) it.copy(bulge = bulge.coerceIn(-160f, 160f)) else it
            }),
            coalesce = "bend-partition:$id"
        )
    }

    fun addLabel(label: PlanLabel) {
        commit(project.copy(labels = project.labels + label))
        selectedLabelId = label.id
        selectedRoomId = null
        selectedItemId = null
        selectedOpeningId = null
        selectedPartitionId = null
        mode = EditorMode.Select
        labelEditOpen = true
    }

    fun moveLabel(id: String, x: Float, y: Float) {
        commit(
            project.copy(labels = project.labels.map { if (it.id == id) it.copy(x = x, y = y) else it }),
            coalesce = "move-label:$id"
        )
    }

    fun addDimension(dim: DimensionLine) {
        commit(project.copy(dimensions = project.dimensions + dim))
        selectedDimensionId = dim.id
        selectedLabelId = null
        selectedRoomId = null
        selectedItemId = null
        selectedOpeningId = null
        selectedPartitionId = null
        mode = EditorMode.Select
    }

    fun moveDimension(id: String, x1: Float, y1: Float, x2: Float, y2: Float) {
        commit(
            project.copy(dimensions = project.dimensions.map {
                if (it.id == id) it.copy(x1 = x1, y1 = y1, x2 = x2, y2 = y2) else it
            }),
            coalesce = "move-dimension:$id"
        )
    }

    fun deleteDimension(id: String) {
        commit(project.copy(dimensions = project.dimensions.filterNot { it.id == id }))
        selectedDimensionId = null
    }

    fun rotatePartition90(p: Partition) {
        val mx = (p.x1 + p.x2) / 2f
        val my = (p.y1 + p.y2) / 2f
        val dx = p.x2 - p.x1
        val dy = p.y2 - p.y1
        val n = p.copy(x1 = mx - dy / 2f, y1 = my + dx / 2f, x2 = mx + dy / 2f, y2 = my - dx / 2f)
        commit(project.copy(partitions = project.partitions.map { if (it.id == p.id) n else it }))
    }

    fun deletePartition(id: String) {
        commit(project.copy(partitions = project.partitions.filterNot { it.id == id }))
        selectedPartitionId = null
        partitionEditOpen = false
    }

    fun deleteLabel(id: String) {
        commit(project.copy(labels = project.labels.filterNot { it.id == id }))
        selectedLabelId = null
        labelEditOpen = false
    }

    // ---------------------------------------------------------------- gallery

    fun loadGallery(design: GalleryDesign) {
        val built = Gallery.build(design)
        commit(AiDesigner.adoptDesign(project, built))
        activeFloor = 0
        clearSelection()
        pendingOpening = null
        mode = EditorMode.Select
        is3D = false
        sceneView = null
        galleryOpen = false
        menuOpen = false
        fitTick++
        toast("🖼️ Loaded ${design.name} (${built.usedFloorCount()} floor(s)) — undo ↶ restores your plan")
    }

    // ---------------------------------------------------------------- AI

    fun sendAi(raw: String) {
        val text = raw.trim()
        if (text.isEmpty() || aiBusy) return
        val history = messages
        val base = project
        messages = messages + AssistantMessage(true, text)
        aiInput = ""
        aiBusy = true
        scope.launch {
            val reply: AssistantReply = try {
                withContext(Dispatchers.Default) { assistant.respond(base, history, text) }
            } catch (e: Exception) {
                AssistantReply("Something went wrong: ${e.message}", base)
            }
            messages = messages + AssistantMessage(false, reply.text)
            if (reply.project != base) {
                if (project == base) {
                    commit(reply.project)
                    clearSelection()
                    pendingOpening = null
                    fitTick++
                } else {
                    messages = messages + AssistantMessage(
                        false,
                        "⚠️ Your plan changed while I was working, so I did not apply those plan edits. Please send the command again."
                    )
                }
            }
            aiBusy = false
        }
    }

    // ---------------------------------------------------------------- exports

    suspend fun grabOrbit(view: SceneView, yawDeg: Float, pitchDeg: Float): Bitmap? =
        suspendCancellableCoroutine { cont ->
            view.renderer.yaw = yawDeg
            view.renderer.pitch = pitchDeg
            view.renderer.requestScreenshot { bmp -> if (cont.isActive) cont.resume(bmp) }
            view.requestRender()
        }

    fun doExport(kind: String) {
        menuOpen = false
        if (kind == "svc_editor") {
            proToolsOpen = false
            serviceFloor = activeFloor
            serviceOpen = true
            return
        }
        proToolsOpen = false
        estimateOpen = false
        serviceOpen = false
        scope.launch {
            try {
                fun saved(path: String, ok: String) {
                    if (path.startsWith("Could not")) toast("⚠️ $path") else toast("✅ $ok: $path")
                }
                when (kind) {
                    "plan_png" -> {
                        val fl = activeFloor
                        val bmp = withContext(Dispatchers.Default) { Exporter.planBitmap(project, unit, fl) }
                        val path = withContext(Dispatchers.IO) {
                            Exporter.saveBitmapToPictures(context, bmp, project.name + "_F" + (fl + 1))
                        }
                        saved(path, "Floor ${fl + 1} plan saved for free")
                    }
                    "plan_png_all" -> {
                        val count = project.usedFloorCount()
                        var lastPath = ""
                        withContext(Dispatchers.Default) {
                            for (fl in 0 until count) {
                                val bmp = Exporter.planBitmap(project, unit, fl)
                                lastPath = Exporter.saveBitmapToPictures(context, bmp, project.name + "_F" + (fl + 1))
                            }
                        }
                        saved(lastPath, "Saved $count floor plan(s) for free")
                    }
                    "plan_share" -> {
                        val fl = activeFloor
                        val bmp = withContext(Dispatchers.Default) { Exporter.planBitmap(project, unit, fl) }
                        val file = withContext(Dispatchers.IO) {
                            Exporter.saveBitmapFile(context, bmp, safeFile(project.name) + "_Floor" + (fl + 1) + "_plan.png")
                        }
                        Exporter.shareFile(context, file, "image/png", "Share floor plan")
                    }
                    "plan_sheet" -> {
                        val fl = activeFloor
                        val bmp = withContext(Dispatchers.Default) { Exporter.planSheetBitmap(project, unit, fl) }
                        val path = withContext(Dispatchers.IO) {
                            Exporter.saveBitmapToPictures(context, bmp, project.name + "_F" + (fl + 1) + "_sheet")
                        }
                        saved(path, "Plan sheet with title block saved for free")
                    }
                    "plan_sheet_share" -> {
                        val fl = activeFloor
                        val bmp = withContext(Dispatchers.Default) { Exporter.planSheetBitmap(project, unit, fl) }
                        val file = withContext(Dispatchers.IO) {
                            Exporter.saveBitmapFile(context, bmp, safeFile(project.name) + "_Floor" + (fl + 1) + "_sheet.png")
                        }
                        Exporter.shareFile(context, file, "image/png", "Share plan sheet")
                    }
                    "obj" -> {
                        val file = withContext(Dispatchers.IO) {
                            Exporter.writeExportFile(context, safeFile(project.name) + "_3d.obj", Exporter.toObj(project))
                        }
                        Exporter.shareFile(context, file, "text/plain", "Share 3D OBJ model")
                    }
                    "csv" -> {
                        val file = withContext(Dispatchers.IO) {
                            Exporter.writeExportFile(context, safeFile(project.name) + ".csv", Exporter.toCsv(project, unit))
                        }
                        Exporter.shareFile(context, file, "text/csv", "Share CSV")
                    }
                    "project" -> {
                        val file = withContext(Dispatchers.IO) {
                            Exporter.writeExportFile(context, safeFile(project.name) + ".smartaifloorplanner.json", Exporter.projectFileJson(project))
                        }
                        Exporter.shareFile(context, file, "application/json", "Share Chettriz Smart AI Floor Planner project")
                    }
                    "pdf_save" -> {
                        val path = withContext(Dispatchers.IO) {
                            Exporter.savePdfToDownloads(context, project, unit, project.name)
                        }
                        if (path.startsWith("Could not")) toast("⚠️ $path") else toast("✅ PDF saved (all floors): $path")
                    }
                    "pdf_share" -> {
                        val file = withContext(Dispatchers.IO) {
                            Exporter.pdfFile(context, project, unit, project.name)
                        }
                        Exporter.shareFile(context, file, "application/pdf", "Share floor plan PDF")
                    }
                    "estimate_png" -> {
                        val bmp = withContext(Dispatchers.Default) { Estimate.bitmap(project) }
                        val path = withContext(Dispatchers.IO) {
                            Exporter.saveBitmapToPictures(context, bmp, project.name + "_estimate")
                        }
                        saved(path, "Cost estimate PNG saved for free")
                    }
                    "estimate_pdf" -> {
                        val path = withContext(Dispatchers.IO) {
                            val bmp = Estimate.bitmap(project)
                            Exporter.saveBitmapPdfToDownloads(context, bmp, project.name + "_estimate")
                        }
                        if (path.startsWith("Could not")) toast("⚠️ $path") else toast("✅ Cost estimate PDF saved: $path")
                    }
                    "estimate_share" -> {
                        val bmp = withContext(Dispatchers.Default) { Estimate.bitmap(project) }
                        val file = withContext(Dispatchers.IO) {
                            Exporter.saveBitmapFile(context, bmp, safeFile(project.name) + "_estimate.png")
                        }
                        Exporter.shareFile(context, file, "image/png", "Share cost estimate")
                    }
                    "svc_plan" -> {
                        val fl = activeFloor
                        val firstFail = withContext(Dispatchers.Default) {
                            var fail = ""
                            for (kind in ServiceKind.entries) {
                                val data = project.servicePlan(kind, fl) ?: ServicePlans.buildData(project, kind, fl)
                                val a = Exporter.saveBitmapToPictures(context, ServiceSheetRenderer.sheet(project, unit, data), project.name + "_" + kind.id + "_sheet")
                                val b = Exporter.saveBitmapToPictures(context, ServiceSheetRenderer.overlay(project, unit, data), project.name + "_" + kind.id + "_overlay")
                                if (fail.isEmpty() && a.startsWith("Could not")) fail = a
                                if (fail.isEmpty() && b.startsWith("Could not")) fail = b
                            }
                            fail
                        }
                        if (firstFail.isNotEmpty()) toast("⚠️ $firstFail")
                        else toast("✅ Service sheets + overlays (Electrical / Plumbing / Lighting) saved for floor ${fl + 1}")
                    }
                    "svc_sheet", "svc_overlay", "svc_dxf", "svc_share" -> {
                        val fl = serviceFloor
                        val data = project.servicePlan(serviceKind, fl) ?: ServicePlans.buildData(project, serviceKind, fl)
                        when (kind) {
                            "svc_sheet" -> {
                                val bmp = withContext(Dispatchers.Default) { ServiceSheetRenderer.sheet(project, unit, data) }
                                val path = withContext(Dispatchers.IO) { Exporter.saveBitmapToPictures(context, bmp, project.name + "_" + serviceKind.id + "_sheet") }
                                saved(path, "Service sheet saved")
                            }
                            "svc_overlay" -> {
                                val bmp = withContext(Dispatchers.Default) { ServiceSheetRenderer.overlay(project, unit, data) }
                                val path = withContext(Dispatchers.IO) { Exporter.saveBitmapToPictures(context, bmp, project.name + "_" + serviceKind.id + "_overlay") }
                                saved(path, "Service overlay saved")
                            }
                            "svc_dxf" -> {
                                val text = withContext(Dispatchers.Default) { CadExporter.buildService(data) }
                                val file = withContext(Dispatchers.IO) { Exporter.writeExportFile(context, safeFile(project.name) + "_" + serviceKind.id + ".dxf", text) }
                                Exporter.shareFile(context, file, "text/plain", "Share service plan DXF")
                            }
                            "svc_share" -> {
                                val bmp = withContext(Dispatchers.Default) { ServiceSheetRenderer.sheet(project, unit, data) }
                                val file = withContext(Dispatchers.IO) { Exporter.saveBitmapFile(context, bmp, safeFile(project.name) + "_" + serviceKind.id + "_sheet.png") }
                                Exporter.shareFile(context, file, "image/png", "Share service sheet")
                            }
                        }
                    }
                    "layers" -> {
                        val fl = activeFloor
                        val firstFail = withContext(Dispatchers.Default) {
                            var fail = ""
                            for (layer in PlanLayer.entries) {
                                val bmp = LayerExporter.renderLayer(project, unit, fl, layer)
                                val r = Exporter.saveBitmapToPictures(context, bmp, project.name + "_" + layer.name.lowercase())
                                if (fail.isEmpty() && r.startsWith("Could not")) fail = r
                            }
                            val all = LayerExporter.renderAllLayers(project, unit, fl)
                            val r = Exporter.saveBitmapToPictures(context, all, project.name + "_all_layers")
                            if (fail.isEmpty() && r.startsWith("Could not")) fail = r
                            fail
                        }
                        if (firstFail.isNotEmpty()) toast("⚠️ $firstFail")
                        else toast("✅ Layer exports (base/walls/openings/furniture/labels + all) saved")
                    }
                    "dxf" -> {
                        val fl = activeFloor
                        val text = withContext(Dispatchers.Default) { CadExporter.build(project, fl) }
                        val file = withContext(Dispatchers.IO) { Exporter.writeExportFile(context, safeFile(project.name) + "_cad.dxf", text) }
                        Exporter.shareFile(context, file, "text/plain", "Share DXF")
                    }
                    "glb" -> {
                        val bytes = withContext(Dispatchers.Default) { GlbExporter.build(project) }
                        val file = withContext(Dispatchers.IO) { Exporter.writeExportBytes(context, "model.glb", bytes) }
                        Exporter.shareFile(context, file, "model/gltf-binary", "Share 3D GLB model")
                    }
                    "blueprint" -> {
                        val fl = activeFloor
                        val bmp = withContext(Dispatchers.Default) { BlueprintSheet.render(project, unit, fl) }
                        val path = withContext(Dispatchers.IO) { Exporter.saveBitmapToPictures(context, bmp, project.name + "_blueprint") }
                        saved(path, "Blueprint sheet saved for free")
                    }
                    "listing" -> {
                        val bmp = withContext(Dispatchers.Default) { ListingSheet.render(project, unit) }
                        val path = withContext(Dispatchers.IO) { Exporter.saveBitmapToPictures(context, bmp, project.name + "_listing") }
                        saved(path, "Real-estate listing saved for free")
                    }
                    "gif" -> {
                        val fl = activeFloor
                        val frames = withContext(Dispatchers.Default) { AnimatedGif.planFrames(project, unit, fl, 4) }
                        val bytes = withContext(Dispatchers.Default) { AnimatedGif.encode(frames, delayMs = 120) }
                        val path = withContext(Dispatchers.IO) { Exporter.saveGifToPictures(context, bytes, project.name + "_turntable") }
                        saved(path, "Animated plan GIF saved for free")
                    }
                    "gif3d" -> {
                        val view = sceneView
                        if (view == null) {
                            toast("Open the 3D view first (3D button), then run the 3D GIF again")
                        } else {
                            val baseYaw = view.renderer.yaw
                            val pitch = view.renderer.pitch
                            val frames = mutableListOf<Bitmap>()
                            for (k in 0 until 12) {
                                val bmp = grabOrbit(view, baseYaw + k * 30f, pitch)
                                if (bmp != null) frames.add(bmp)
                            }
                            view.renderer.yaw = baseYaw
                            view.requestRender()
                            if (frames.size < 2) {
                                toast("Could not capture 3D frames, try again")
                            } else {
                                val bytes = withContext(Dispatchers.Default) { AnimatedGif.encode(frames, delayMs = 100, maxSize = 420) }
                                val path = withContext(Dispatchers.IO) { Exporter.saveGifToPictures(context, bytes, project.name + "_3d_turntable") }
                                saved(path, "3D turntable GIF (${frames.size} frames) saved")
                            }
                        }
                    }
                    "clear" -> {
                        commit(
                            project.copy(
                                rooms = emptyList(), items = emptyList(), openings = emptyList(),
                                partitions = emptyList(), labels = emptyList(), dimensions = emptyList(),
                                servicePlans = emptyList(), floorCount = 1
                            )
                        )
                        activeFloor = 0
                        clearSelection()
                        pendingOpening = null
                        fitTick++
                        toast("Cleared the plan")
                    }
                }
            } catch (e: Exception) {
                toast("Export failed: ${e.message}")
            }
        }
    }

    fun renderNow() {
        val view = sceneView
        if (view == null) {
            autoRender = true
            is3D = true
            toast("Opening 3D view — the render will save automatically")
            return
        }
        view.renderer.requestScreenshot { bmp ->
            if (bmp == null) {
                toast("Render failed, try again")
            } else {
                scope.launch {
                    val path = withContext(Dispatchers.IO) { Exporter.saveBitmapToPictures(context, bmp, project.name + "_3d") }
                    if (path.startsWith("Could not")) toast("⚠️ $path") else toast("✅ 3D render saved for free: $path")
                }
            }
        }
        view.requestRender()
    }

    fun capturePanorama() {
        val view = sceneView
        menuOpen = false
        if (view == null || !is3D) {
            toast("Open the 3D view first, then use ⋮ → 360° panorama")
            return
        }
        if (panoBusy) return
        panoBusy = true
        view.renderer.autoRotate = false
        val oldYaw = view.renderer.yaw
        val oldPitch = view.renderer.pitch
        val oldDist = view.renderer.distance
        scope.launch {
            try {
                view.renderer.distance = oldDist * 0.92f
                val views = mutableListOf<Bitmap>()
                for (angle in listOf(0f, 90f, 180f, 270f)) {
                    val bmp = withContext(Dispatchers.Main) { grabOrbit(view, angle + oldYaw, 16f) }
                    if (bmp != null) views.add(bmp)
                }
                if (views.isEmpty()) {
                    toast("⚠️ Panorama capture failed — try again")
                } else {
                    val combined = withContext(Dispatchers.Default) {
                        val w = views[0].width
                        val h = views[0].height
                        val strip = Bitmap.createBitmap(w * views.size, h, Bitmap.Config.ARGB_8888)
                        val canvas = android.graphics.Canvas(strip)
                        views.forEachIndexed { i, b ->
                            canvas.drawBitmap(Bitmap.createScaledBitmap(b, w, h, true), (i * w).toFloat(), 0f, null)
                        }
                        strip
                    }
                    val path = withContext(Dispatchers.IO) {
                        Exporter.saveBitmapToPictures(context, combined, project.name + "_360_strip")
                    }
                    if (path.startsWith("Could not")) toast("⚠️ $path") else toast("✅ 360° four-view panorama saved: $path")
                }
            } catch (e: Exception) {
                toast("⚠️ Panorama failed: ${e.message}")
            } finally {
                view.renderer.yaw = oldYaw
                view.renderer.pitch = oldPitch
                view.renderer.distance = oldDist
                view.renderer.autoRotate = autoRotate3D
                view.requestRender()
                panoBusy = false
            }
        }
    }

    LaunchedEffect(is3D) {
        if (is3D) closeCatalog()
    }

    LaunchedEffect(is3D, sceneView, autoRender) {
        if (autoRender && is3D && sceneView != null) {
            autoRender = false
            renderNow()
        }
    }

    LaunchedEffect(is3D, sceneView, autoRotate3D) {
        val v = sceneView
        if (is3D && v != null) {
            v.renderer.autoRotate = autoRotate3D
            while (autoRotate3D && isActive) {
                v.requestRender()
                delay(33)
            }
            v.requestRender()
        }
    }

    Scaffold(
        containerColor = Color(0xFFF3F6FF),
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF0F1B3D), Color(0xFF1E3A8A), Color(0xFF2563EB))
                        ),
                        RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                    )
            ) {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                title = {
                    Column {
                        Text(
                            "DESIGN STUDIO  •  ${if (is3D) "3D VIEW" else "2D FLOOR " + (activeFloor + 1)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF9FC0FF),
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp,
                            maxLines = 1
                        )
                        Text(
                            project.name,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                        Text(
                            "$floorsN floor${if (floorsN == 1) "" else "s"}  ·  ${project.rooms.size} rooms  ·  ${formatArea(project.areaM2(), unit)}  ·  ${project.items.size} items",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFC7D9FF),
                            maxLines = 1
                        )
                    }
                },
                navigationIcon = {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .clickable { closeEditor() }
                    ) {
                        Text("←", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                    }
                },
                actions = {
                    if (!is3D) {
                        TextButton(onClick = { undo() }, enabled = undoStack.isNotEmpty()) { Text("↶", fontSize = 18.sp, color = if (undoStack.isNotEmpty()) Color.White else Color(0xFF7F91BE)) }
                        TextButton(onClick = { redo() }, enabled = redoStack.isNotEmpty()) { Text("↷", fontSize = 18.sp, color = if (redoStack.isNotEmpty()) Color.White else Color(0xFF7F91BE)) }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF2F6BFF),
                        modifier = Modifier.clickable {
                            is3D = !is3D
                            sceneView = null
                            pendingOpening = null
                            autoRender = false
                            closeCatalog()
                            clearSelection()
                        }
                    ) {
                        Text(
                            if (is3D) "2D" else "3D",
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            fontSize = 13.sp
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .clickable { aiOpen = true }
                    ) {
                        Text("✨ AI", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF7C3AED),
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .clickable { serviceFloor = activeFloor; serviceOpen = true }
                    ) {
                        Text("⚡ Services", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
                    }
                    Box {
                        TextButton(onClick = { menuOpen = true }) { Text("⋮", fontSize = 20.sp, color = Color.White) }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            MenuHeader("🎨 Design & planning")
                            DropdownMenuItem(
                                text = { Text("🖼️ Gallery designs") },
                                onClick = { menuOpen = false; galleryOpen = true }
                            )
                            DropdownMenuItem(
                                text = { Text("🧬 Design variations (compare options)") },
                                onClick = { menuOpen = false; variationsOpen = true }
                            )
                            DropdownMenuItem(
                                text = { Text("🧰 My library (furniture & finishes)") },
                                onClick = { menuOpen = false; libraryOpen = true }
                            )
                            DropdownMenuItem(
                                text = { Text("🏢 Floors & storey height") },
                                onClick = { menuOpen = false; floorSheetOpen = true }
                            )
                            DropdownMenuItem(
                                text = { Text("🚶 Add passageway") },
                                onClick = {
                                    menuOpen = false
                                    val c = Catalog.find("passageway")
                                    if (c != null) addFromCatalog(c) else toast("Passageway unavailable")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(if (project.tracePath != null) "🧵 Trace underlay settings" else "🧵 Trace image / PDF plan") },
                                onClick = {
                                    menuOpen = false
                                    if (project.tracePath != null) traceOpen = true else tracePicker.launch("*/*")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(if (paletteBusy) "🎨 Reading photo palette…" else "🎨 Style palette from photo") },
                                onClick = { menuOpen = false; palettePicker.launch("image/*") }
                            )
                            DropdownMenuItem(
                                text = { Text("💰 Cost estimate (BOQ)") },
                                onClick = { menuOpen = false; estimateOpen = true }
                            )
                            DropdownMenuItem(
                                text = { Text("🛠️ Pro Tools — service plans, DXF, GLB, layers…") },
                                onClick = { menuOpen = false; proToolsOpen = true }
                            )
                            DropdownMenuItem(
                                text = { Text("⚙️ Project settings & units") },
                                onClick = { menuOpen = false; settingsOpen = true }
                            )
                            MenuHeader("📄 Save PDF")
                            DropdownMenuItem(
                                text = { Text("📄 Save PDF — all floors (free)") },
                                onClick = { doExport("pdf_save") }
                            )
                            DropdownMenuItem(
                                text = { Text("📤 Share PDF — all floors (free)") },
                                onClick = { doExport("pdf_share") }
                            )
                            DropdownMenuItem(
                                text = { Text(if (panoBusy) "🌐 Capturing 360° panorama…" else "🌐 Save 360° four-view panorama") },
                                onClick = {
                                    menuOpen = false
                                    if (is3D) capturePanorama() else {
                                        sceneView = null
                                        is3D = true
                                        autoRender = false
                                        toast("3D view opened — tap ⋮ again → 360° panorama once it loads")
                                    }
                                }
                            )
                            MenuHeader("🖼️ Images & 3D render")
                            DropdownMenuItem(
                                text = { Text("🖼 Save Floor ${activeFloor + 1} plan PNG (free)") },
                                onClick = { doExport("plan_png") }
                            )
                            DropdownMenuItem(
                                text = { Text("🗂 Save all floors PNG (free)") },
                                onClick = { doExport("plan_png_all") }
                            )
                            DropdownMenuItem(
                                text = { Text("📤 Share floor plan PNG") },
                                onClick = { doExport("plan_share") }
                            )
                            DropdownMenuItem(
                                text = { Text("📋 Save plan sheet with title block") },
                                onClick = { doExport("plan_sheet") }
                            )
                            DropdownMenuItem(
                                text = { Text("📤 Share plan sheet") },
                                onClick = { doExport("plan_sheet_share") }
                            )
                            DropdownMenuItem(
                                text = { Text("📷 Save 3D render PNG (free)") },
                                onClick = {
                                    menuOpen = false
                                    sceneView = null
                                    is3D = true
                                    autoRender = true
                                    clearSelection()
                                    pendingOpening = null
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("📄 Import PDF / image plan as trace") },
                                onClick = { menuOpen = false; tracePicker.launch("*/*") }
                            )
                            MenuHeader("📦 Data exports & project")
                            DropdownMenuItem(
                                text = { Text("🧊 Export 3D model (.obj, all floors)") },
                                onClick = { doExport("obj") }
                            )
                            DropdownMenuItem(
                                text = { Text("📊 Export CSV (rooms, walls, openings, items)") },
                                onClick = { doExport("csv") }
                            )
                            DropdownMenuItem(
                                text = { Text("📁 Share project file (.json)") },
                                onClick = { doExport("project") }
                            )
                            DropdownMenuItem(
                                text = { Text("🧹 Clear plan") },
                                onClick = { menuOpen = false; confirmClear = true }
                            )
                            DropdownMenuItem(
                                text = { Text("❓ Help & guide") },
                                onClick = { menuOpen = false; helpOpen = true }
                            )
                        }
                    }
                }
            )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .onGloballyPositioned {
                    rootWindowOrigin = it.positionInWindow()
                    composeRootWindowOrigin = it.positionInWindow() - it.positionInRoot()
                }
        ) {
            if (is3D) {
                Scene3D(
                    project = project,
                    onViewReady = { sceneView = it },
                    modifier = Modifier.fillMaxSize()
                )

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                    shape = RoundedCornerShape(14.dp),
                    tonalElevation = 4.dp,
                    shadowElevation = 4.dp
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = {
                            autoRotate3D = !autoRotate3D
                            toast(if (autoRotate3D) "🔄 360° auto-rotate tour on" else "Auto-rotate tour paused")
                        }) { Text(if (autoRotate3D) "⏸ Tour" else "🔄 Tour") }
                        TextButton(onClick = { renderNow() }) { Text("📷 Render 3D") }
                    }
                }

                if (floorsN > 1) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp),
                        shape = RoundedCornerShape(12.dp),
                        tonalElevation = 3.dp
                    ) {
                        Text(
                            "🏢 $floorsN floors • ${formatLenShort(project.floorHeight, unit)} storey",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        tonalElevation = 3.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "💡 Mood",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                            Lighting.presets.forEach { lp ->
                                val selected = project.lighting.equals(lp.id, ignoreCase = true)
                                Text(
                                    "${lp.emoji} ${lp.label}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier
                                        .padding(horizontal = 2.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                        .clickable {
                                            if (!selected) {
                                                commit(project.copy(lighting = lp.id))
                                                toast("💡 ${lp.emoji} ${lp.label} lighting")
                                            }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        tonalElevation = 3.dp
                    ) {
                        Text(
                            "Drag to orbit  •  Pinch to zoom  •  🔄 Tour auto-rotates  •  All floors 3D${if (project.roofEnabled) " + roof" else ""}  •  💡 ${Lighting.byId(project.lighting).label} mood  •  Render saves a free PNG",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            } else {
                PlanCanvas(
                    project = project,
                    unit = unit,
                    activeFloor = activeFloor,
                    mode = mode,
                    pendingOpening = pendingOpening,
                    selectedItemId = selectedItemId,
                    selectedRoomId = selectedRoomId,
                    selectedOpeningId = selectedOpeningId,
                    selectedPartitionId = selectedPartitionId,
                    selectedLabelId = selectedLabelId,
                    selectedDimensionId = selectedDimensionId,
                    onViewport = { viewport = it },
                    onSelectItem = { selectedItemId = it },
                    onSelectRoom = { selectedRoomId = it },
                    onSelectOpening = { selectedOpeningId = it },
                    onSelectPartition = { selectedPartitionId = it },
                    onSelectLabel = { selectedLabelId = it },
                    onSelectDimension = { selectedDimensionId = it },
                    onAddRoom = { room ->
                        val r = room.copy(floor = activeFloor)
                        val openings = Furnish.defaultOpenings(r, Furnish.styleForName(r.name))
                        commit(
                            project.copy(
                                rooms = project.rooms + r,
                                openings = project.openings + openings,
                                floorCount = maxOf(project.floorCount, activeFloor + 1)
                            )
                        )
                        selectedRoomId = r.id
                        selectedItemId = null
                        selectedOpeningId = null
                        selectedPartitionId = null
                        selectedLabelId = null
                        mode = EditorMode.Select
                    },
                    onMoveItem = { id, x, y ->
                        commit(
                            project.copy(items = project.items.map { if (it.id == id) it.copy(x = x, y = y) else it }),
                            coalesce = "move-item:$id"
                        )
                    },
                    onResizeItem = { id, x, y, w, d ->
                        commit(
                            project.copy(items = project.items.map {
                                if (it.id == id) it.copy(x = x, y = y, w = w, d = d) else it
                            }),
                            coalesce = "resize-item:$id"
                        )
                    },
                    onRotateItem = { id, rot ->
                        commit(
                            project.copy(items = project.items.map {
                                if (it.id == id) it.copy(rotation = rot) else it
                            }),
                            coalesce = "rotate-item:$id"
                        )
                    },
                    onMoveRoom = { id, newX, newY ->
                        val room = project.rooms.firstOrNull { it.id == id }
                        if (room != null) {
                            val dx = newX - room.x
                            val dy = newY - room.y
                            if (dx != 0f || dy != 0f) {
                                val movedItems = project.items.map { it0 ->
                                    val inside = it0.floor == room.floor &&
                                        it0.x >= room.x && it0.x <= room.x + room.w &&
                                        it0.y >= room.y && it0.y <= room.y + room.h
                                    if (inside) it0.copy(x = it0.x + dx, y = it0.y + dy) else it0
                                }
                                commit(
                                    project.copy(
                                        rooms = project.rooms.map { if (it.id == id) it.copy(x = newX, y = newY) else it },
                                        items = movedItems
                                    ),
                                    coalesce = "move-room:$id"
                                )
                            }
                        }
                    },
                    onResizeRoom = { id, newRoom ->
                        val old = project.rooms.firstOrNull { it.id == id }
                        if (old != null) {
                            val base = project.copy(rooms = project.rooms.map { if (it.id == id) newRoom else it })
                            commit(base.fitContentsToRoom(id, old, newRoom), coalesce = "resize-room:$id")
                        }
                    },
                    onMoveOpening = { id, wall, pos ->
                        val room = project.rooms.firstOrNull { r -> r.id == project.openings.firstOrNull { it.id == id }?.roomId }
                            ?: return@PlanCanvas
                        commit(
                            project.copy(openings = project.openings.map {
                                if (it.id == id) it.copy(wall = wall, pos = clampPos(room, wall, it.width, pos)) else it
                            }),
                            coalesce = "move-opening:$id"
                        )
                    },
                    onResizeOpening = { id, w, pos ->
                        val op = project.openings.firstOrNull { it.id == id }
                        val room = op?.let { project.roomOf(it) }
                        if (op != null && room != null) {
                            val nw = w.coerceIn(30f, maxOf(30f, room.wallLength(op.wall)))
                            commit(
                                project.copy(openings = project.openings.map {
                                    if (it.id == id) it.copy(width = nw, pos = clampPos(room, op.wall, nw, pos)) else it
                                }),
                                coalesce = "resize-opening:$id"
                            )
                        }
                    },
                    onPlaceOpening = { roomId, wall, pos -> placeOpening(roomId, wall, pos) },
                    onAddPartition = { addPartition(it) },
                    onMovePartition = { id, x1, y1, x2, y2 -> movePartition(id, x1, y1, x2, y2) },
                    onBendPartition = { id, bulge -> bendPartition(id, bulge) },
                    onAddLabel = { addLabel(it) },
                    onMoveLabel = { id, x, y -> moveLabel(id, x, y) },
                    onAddDimension = { addDimension(it) },
                    onMoveDimension = { id, x1, y1, x2, y2 -> moveDimension(id, x1, y1, x2, y2) },
                    fitKey = fitTick,
                    onInteract = { /* reserved for haptics */ },
                    modifier = Modifier.fillMaxSize()
                )

                // top-left chips: measurement unit + floor switcher
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        modifier = Modifier.clickable {
                            val next = LengthUnit.entries[(LengthUnit.entries.indexOf(unit) + 1) % LengthUnit.entries.size]
                            setUnit(next)
                            toast("Units: ${next.label} (${next.short})")
                        },
                        shape = RoundedCornerShape(12.dp),
                        tonalElevation = 3.dp,
                        shadowElevation = 2.dp
                    ) {
                        Text(
                            "📏 ${unit.short}",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Surface(
                        modifier = Modifier.clickable { floorSheetOpen = true },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        tonalElevation = 3.dp,
                        shadowElevation = 2.dp
                    ) {
                        Text(
                            "🏢 F${activeFloor + 1}/$floorsN ▾",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                if (pendingOpening != null) {
                    val po = pendingOpening!!
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 10.dp, start = 92.dp, end = 10.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        tonalElevation = 3.dp,
                        shadowElevation = 3.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${po.emoji} Tap a wall to place ${po.name}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            TextButton(onClick = { pendingOpening = null }) { Text("Done") }
                        }
                    }
                }

                if (mode == EditorMode.Room) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 10.dp, start = 92.dp, end = 10.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            "✏️ Drag to draw a room on Floor ${activeFloor + 1} • two fingers pan/zoom",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                if (mode == EditorMode.Wall) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 10.dp, start = 92.dp, end = 10.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            "🧱 CAD wall: drag to draw a partition • snaps to 15° & 5 cm",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                if (mode == EditorMode.Label) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 10.dp, start = 92.dp, end = 10.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            "🏷️ Tap anywhere on the plan to add a text label",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                if (mode == EditorMode.Dimension) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 10.dp, start = 92.dp, end = 10.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            "📐 Dimension: drag between two points to pin a permanent measurement on the plan",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                if (mode == EditorMode.Measure) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 10.dp, start = 92.dp, end = 10.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            "📏 Ruler: drag between two points to measure distance in ${unit.short}",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                if (floorRooms.isEmpty() && mode == EditorMode.Select && pendingOpening == null) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 104.dp, start = 16.dp, end = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        tonalElevation = 3.dp
                    ) {
                        Text(
                            if (floorsN > 1)
                                "Floor ${activeFloor + 1} is empty — tap ✏️ Room to draw rooms, 🧱 Wall for partitions, 📏 to measure, or open 🏢 to copy another floor."
                            else
                                "Tap ✏️ Room and drag on the grid to draw a room, 🧱 Wall for CAD partition walls, or open 🖼️ Gallery to load a ready-made home.",
                            modifier = Modifier.padding(14.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                ) {
                    if (mode == EditorMode.Select && pendingOpening == null) {
                        when {
                            selectedOpening != null -> {
                                val room = project.roomOf(selectedOpening)
                                OpeningPropertyBar(
                                    opening = selectedOpening,
                                    unit = unit,
                                    wallName = Exporter.wallName(selectedOpening.wall),
                                    roomName = (room?.name ?: "") + " · F" + ((room?.floor ?: 0) + 1),
                                    onFlip = {
                                        val flipped = !selectedOpening.flip
                                        commit(project.copy(openings = project.openings.map {
                                            if (it.id == selectedOpening.id) it.copy(flip = flipped) else it
                                        }))
                                        toast(if (flipped) "↔ Door now swings outward" else "↔ Door now swings inward")
                                    },
                                    onHingeFlip = {
                                        val hinged = !selectedOpening.hingeFlip
                                        commit(project.copy(openings = project.openings.map {
                                            if (it.id == selectedOpening.id) it.copy(hingeFlip = hinged) else it
                                        }))
                                        toast("⇄ Moved the door hinge to the other side")
                                    },
                                    onEdit = { openingEditOpen = true },
                                    onDelete = {
                                        commit(project.copy(openings = project.openings.filterNot { it.id == selectedOpening.id }))
                                        selectedOpeningId = null
                                    }
                                )
                            }
                            selectedItem != null -> {
                                ItemPropertyBar(
                                    item = selectedItem,
                                    unit = unit,
                                    onRotate = {
                                        commit(project.copy(items = project.items.map {
                                            if (it.id == selectedItem.id) it.copy(rotation = (it.rotation + 90f) % 360f) else it
                                        }))
                                    },
                                    onDuplicate = {
                                        val copy = selectedItem.copy(
                                            id = UUID.randomUUID().toString(),
                                            x = selectedItem.x + 30f,
                                            y = selectedItem.y + 30f
                                        )
                                        commit(project.copy(items = project.items + copy))
                                        selectedItemId = copy.id
                                    },
                                    onDelete = {
                                        commit(project.copy(items = project.items.filterNot { it.id == selectedItem.id }))
                                        selectedItemId = null
                                    },
                                    onColor = { c ->
                                        commit(project.copy(items = project.items.map {
                                            if (it.id == selectedItem.id) it.copy(color = c) else it
                                        }))
                                    },
                                    onEdit = { itemEditOpen = true },
                                    onScale = { f ->
                                        val cur = project.items.firstOrNull { it.id == selectedItem.id } ?: selectedItem
                                        val nw = (round(cur.w * f / 5f) * 5f).coerceIn(10f, 2000f)
                                        val nd = (round(cur.d * f / 5f) * 5f).coerceIn(10f, 2000f)
                                        val nh = (round(cur.h * f / 5f) * 5f).coerceIn(10f, 1000f)
                                        commit(project.copy(items = project.items.map {
                                            if (it.id == selectedItem.id) it.copy(w = nw, d = nd, h = nh) else it
                                        }), coalesce = "scale-item:${selectedItem.id}")
                                    }
                                )
                            }
                            selectedPartition != null -> {
                                PartitionPropertyBar(
                                    partition = selectedPartition,
                                    unit = unit,
                                    onBend = { bulge -> bendPartition(selectedPartition.id, bulge) },
                                    onRotate = { rotatePartition90(selectedPartition) },
                                    onEdit = { partitionEditOpen = true },
                                    onDelete = { deletePartition(selectedPartition.id) }
                                )
                            }
                            selectedLabel != null -> {
                                LabelPropertyBar(
                                    label = selectedLabel,
                                    unit = unit,
                                    onEdit = { labelEditOpen = true },
                                    onDelete = { deleteLabel(selectedLabel.id) }
                                )
                            }
                            selectedDimension != null -> {
                                DimensionPropertyBar(
                                    dimension = selectedDimension,
                                    unit = unit,
                                    onDelete = { deleteDimension(selectedDimension.id) }
                                )
                            }
                            selectedRoom != null -> {
                                RoomPropertyBar(
                                    room = selectedRoom,
                                    unit = unit,
                                    openingsCount = project.openingsInRoom(selectedRoom).size,
                                    onWall = { c ->
                                        commit(project.copy(rooms = project.rooms.map {
                                            if (it.id == selectedRoom.id) it.copy(wallColor = c) else it
                                        }))
                                    },
                                    onFloor = { c ->
                                        commit(project.copy(rooms = project.rooms.map {
                                            if (it.id == selectedRoom.id) it.copy(floorColor = c) else it
                                        }))
                                    },
                                    onEdit = { roomEditOpen = true },
                                    onDelete = { deleteRoom(selectedRoom) }
                                )
                            }
                        }
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
                        color = Color(0xFF0E1838),
                        shadowElevation = 10.dp
                    ) {
                      Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .padding(top = 7.dp)
                                .align(Alignment.CenterHorizontally)
                                .width(38.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFF3A4B7A))
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ModeButton("☝\nSelect", mode == EditorMode.Select && pendingOpening == null, Modifier.width(62.dp)) {
                                mode = EditorMode.Select
                                pendingOpening = null
                            }
                            ModeButton("✏️\nRoom", mode == EditorMode.Room, Modifier.width(62.dp)) {
                                mode = EditorMode.Room
                                pendingOpening = null
                                clearSelection()
                            }
                            ModeButton("🧱\nWall", mode == EditorMode.Wall, Modifier.width(62.dp)) {
                                mode = EditorMode.Wall
                                pendingOpening = null
                                clearSelection()
                                toast("Drag to draw a CAD partition wall")
                            }
                            ModeButton("🏷️\nLabel", mode == EditorMode.Label, Modifier.width(62.dp)) {
                                mode = EditorMode.Label
                                pendingOpening = null
                                clearSelection()
                                toast("Tap the plan to add a text label")
                            }
                            ModeButton("📐\nDim", mode == EditorMode.Dimension, Modifier.width(62.dp)) {
                                mode = EditorMode.Dimension
                                pendingOpening = null
                                clearSelection()
                                toast("Drag between two points to pin a permanent dimension")
                            }
                            ModeButton("📏\nMeasure", mode == EditorMode.Measure, Modifier.width(62.dp)) {
                                mode = EditorMode.Measure
                                pendingOpening = null
                                clearSelection()
                                toast("Drag between two points to measure")
                            }
                            ModeButton("⚡\nServices", false, Modifier.width(66.dp)) {
                                serviceFloor = activeFloor
                                serviceOpen = true
                            }
                            ModeButton("🚪\nDoor", pendingOpening?.openingKind == "door" || pendingOpening?.openingKind == "double" || pendingOpening?.openingKind == "sliding", Modifier.width(62.dp)) {
                                pendingOpening = Catalog.find("door")
                                mode = EditorMode.Select
                                clearSelection()
                                toast("Tap a wall to place a door")
                            }
                            ModeButton("🪟\nWindow", pendingOpening?.openingKind == "window", Modifier.width(62.dp)) {
                                pendingOpening = Catalog.find("window")
                                mode = EditorMode.Select
                                clearSelection()
                                toast("Tap a wall to place a window")
                            }
                            ModeButton("🪜\nStairs", false, Modifier.width(62.dp)) {
                                val c = Catalog.find("stairs")
                                if (c != null) addFromCatalog(c) else toast("Stairs unavailable")
                            }
                            ModeButton("🚶\nPassage", false, Modifier.width(66.dp)) {
                                val c = Catalog.find("passageway")
                                if (c != null) addFromCatalog(c) else toast("Passageway unavailable")
                            }
                            ModeButton("🛋️\nCatalog", catalogOpen, Modifier.width(62.dp)) {
                                catalogCategory = "All"
                                if (is3D) {
                                    sceneView = null
                                    is3D = false
                                    autoRender = false
                                    pendingOpening = null
                                    clearSelection()
                                }
                                catalogOpen = true
                            }
                            ModeButton("🖼️\nGallery", galleryOpen, Modifier.width(62.dp)) {
                                galleryOpen = true
                            }
                        }
                      }
                    }
                }
            }
            if (catalogOpen && !is3D) {
                // Tapping the dimmed plan behind the catalog closes it.
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(1f)
                        .background(Color.Black.copy(alpha = 0.32f))
                        .pointerInput(Unit) { detectTapGestures { closeCatalog() } }
                )
                CatalogPanel(
                    unit = unit,
                    initialCategory = catalogCategory,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .zIndex(2f),
                    favorites = catalogFavorites,
                    recents = catalogRecents,
                    rootWindowOrigin = composeRootWindowOrigin,
                    onTopChanged = { y -> if (abs(y - catalogPanelTopWindow) > 1f) catalogPanelTopWindow = y },
                    onClose = { closeCatalog() },
                    onToggleFavorite = { id -> catalogFavorites = catalogPrefs.toggleFavorite(id) },
                    onPick = { addFromCatalog(it) },
                    onDragStart = { item, windowPos ->
                        catalogDrag = CatalogDrag(item, windowPos, catalogPanelTopWindow > 0f && windowPos.y < catalogPanelTopWindow)
                    },
                    onDragMove = { windowPos ->
                        catalogDrag = catalogDrag?.let {
                            it.copy(window = windowPos, overPlan = catalogPanelTopWindow > 0f && windowPos.y < catalogPanelTopWindow)
                        }
                    },
                    onDragEnd = { item, windowPos ->
                        catalogDrag = null
                        val vp = viewport
                        val overPlan = catalogPanelTopWindow > 0f && windowPos.y < catalogPanelTopWindow
                        var placed = false
                        if (overPlan && vp != null) {
                            val w = vp.toWorld(windowPos)
                            placed = addFromCatalogAt(item, w.x, w.y)
                        }
                        if (!placed && overPlan) {
                            if (item.isOpening) {
                                // Dropped on the plan but not near a wall: fall back to tap-to-place.
                                pendingOpening = item
                                mode = EditorMode.Select
                                clearSelection()
                                closeCatalog()
                                is3D = false
                                toast("Drop wasn't near a wall — tap a wall on Floor ${activeFloor + 1} to place ${item.name}")
                            } else {
                                addFromCatalog(item)
                            }
                        }
                    },
                    onDragCancel = { catalogDrag = null }
                )
            }
            catalogDrag?.let { drag ->
                val local = drag.window - rootWindowOrigin
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset { IntOffset((local.x - 52f).roundToInt(), (local.y - 96f).roundToInt()) }
                        .zIndex(20f),
                    shape = RoundedCornerShape(18.dp),
                    color = if (drag.overPlan) Color(0xFFE3F2FD) else MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp,
                    shadowElevation = 10.dp,
                    border = if (drag.overPlan) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(drag.item.emoji, fontSize = 30.sp)
                        Text(
                            if (drag.overPlan) "Drop to place" else drag.item.name,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (drag.item.isOpening) formatWH(drag.item.w, drag.item.h, unit)
                            else formatDims(drag.item.w, drag.item.d, drag.item.h, unit),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (galleryOpen) {
        ModalBottomSheet(
            onDismissRequest = { galleryOpen = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            GallerySheet(designs = Gallery.designs, unit = unit, onPick = { loadGallery(it) })
        }
    }

    if (floorSheetOpen) {
        ModalBottomSheet(
            onDismissRequest = { floorSheetOpen = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            FloorManagerSheet(
                project = project,
                unit = unit,
                activeFloor = activeFloor,
                floorHeight = project.floorHeight,
                onSelect = { setFloor(it) },
                onAdd = { addFloor() },
                onDuplicate = { duplicateFloor() },
                onDelete = { deleteFloor() },
                onFloorHeight = { h ->
                    if (h != project.floorHeight) {
                        commit(project.copy(floorHeight = h))
                        toast("Storey height: ${formatLenShort(h, unit)}")
                    }
                }
            )
        }
    }

    if (aiOpen) {
        ModalBottomSheet(
            onDismissRequest = { if (!aiBusy) aiOpen = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            AiSheet(
                project = project,
                messages = messages,
                busy = aiBusy,
                input = aiInput,
                onInput = { aiInput = it },
                onSend = { sendAi(it) },
                onApplyProject = { updated, msg ->
                    commit(updated)
                    clearSelection()
                    pendingOpening = null
                    fitTick++
                    toast(msg)
                }
            )
        }
    }

    if (roomEditOpen && selectedRoom != null) {
        val roomNow = project.rooms.firstOrNull { it.id == selectedRoom.id }
        if (roomNow == null) {
            LaunchedEffect(Unit) { roomEditOpen = false }
        } else {
            ModalBottomSheet(
                onDismissRequest = { roomEditOpen = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ) {
                RoomEditSheet(
                    room = roomNow,
                    unit = unit,
                    openingsCount = project.openingsInRoom(roomNow).size,
                    onApply = { edited ->
                        val p = project.copy(rooms = project.rooms.map { if (it.id == roomNow.id) edited else it })
                        commit(p.fitContentsToRoom(roomNow.id, roomNow, edited))
                        roomEditOpen = false
                    },
                    onDesign = {
                        autoFurnish(roomNow)
                        roomEditOpen = false
                    },
                    onAttach = { side ->
                        attachRoom(roomNow, side)
                        roomEditOpen = false
                    },
                    onDuplicate = {
                        duplicateRoom(project.rooms.firstOrNull { it.id == roomNow.id } ?: roomNow)
                        roomEditOpen = false
                    },
                    onDelete = {
                        val target = project.rooms.firstOrNull { it.id == roomNow.id } ?: roomNow
                        deleteRoom(target)
                    }
                )
            }
        }
    }

    if (itemEditOpen && selectedItem != null) {
        val itemNow = project.items.firstOrNull { it.id == selectedItem.id }
        if (itemNow == null) {
            LaunchedEffect(Unit) { itemEditOpen = false }
        } else {
            ModalBottomSheet(
                onDismissRequest = { itemEditOpen = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ) {
                ItemEditSheet(
                    item = itemNow,
                    unit = unit,
                    onApply = { edited ->
                        commit(project.copy(items = project.items.map { if (it.id == itemNow.id) edited else it }))
                        itemEditOpen = false
                    },
                    onDelete = {
                        commit(project.copy(items = project.items.filterNot { it.id == itemNow.id }))
                        selectedItemId = null
                        itemEditOpen = false
                    }
                )
            }
        }
    }

    if (openingEditOpen && selectedOpening != null) {
        val opNow = project.openings.firstOrNull { it.id == selectedOpening.id }
        val room = opNow?.let { project.roomOf(it) }
        if (opNow == null || room == null) {
            LaunchedEffect(Unit) { openingEditOpen = false }
        } else {
            ModalBottomSheet(
                onDismissRequest = { openingEditOpen = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ) {
                OpeningEditSheet(
                    opening = opNow,
                    room = room,
                    unit = unit,
                    onApply = { edited ->
                        val len = room.wallLength(edited.wall)
                        val wallChanged = edited.wall != opNow.wall
                        val pos = clampPos(room, edited.wall, edited.width, if (wallChanged) len / 2f else edited.pos)
                        val final = edited.copy(pos = pos)
                        commit(project.copy(openings = project.openings.map { if (it.id == opNow.id) final else it }))
                        openingEditOpen = false
                    },
                    onDelete = {
                        commit(project.copy(openings = project.openings.filterNot { it.id == opNow.id }))
                        selectedOpeningId = null
                        openingEditOpen = false
                    }
                )
            }
        }
    }

    if (partitionEditOpen && selectedPartition != null) {
        val partNow = project.partitions.firstOrNull { it.id == selectedPartition.id }
        if (partNow == null) {
            LaunchedEffect(Unit) { partitionEditOpen = false }
        } else {
            ModalBottomSheet(
                onDismissRequest = { partitionEditOpen = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ) {
                PartitionEditSheet(
                    partition = partNow,
                    unit = unit,
                    onApply = { edited ->
                        commit(project.copy(partitions = project.partitions.map { if (it.id == partNow.id) edited else it }))
                        partitionEditOpen = false
                    },
                    onDelete = { deletePartition(partNow.id) }
                )
            }
        }
    }

    if (labelEditOpen && selectedLabel != null) {
        val labelNow = project.labels.firstOrNull { it.id == selectedLabel.id }
        if (labelNow == null) {
            LaunchedEffect(Unit) { labelEditOpen = false }
        } else {
            ModalBottomSheet(
                onDismissRequest = { labelEditOpen = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ) {
                LabelEditSheet(
                    label = labelNow,
                    unit = unit,
                    onApply = { edited ->
                        commit(project.copy(labels = project.labels.map { if (it.id == labelNow.id) edited else it }))
                        labelEditOpen = false
                    },
                    onDelete = { deleteLabel(labelNow.id) }
                )
            }
        }
    }

    if (helpOpen) {
        ModalBottomSheet(
            onDismissRequest = { helpOpen = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            HelpSheetContent()
        }
    }

    if (traceOpen && project.tracePath != null) {
        ModalBottomSheet(
            onDismissRequest = { traceOpen = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            TraceImageSheet(
                project = project,
                activeFloor = activeFloor,
                unit = unit,
                onApply = { updated, coalesce ->
                    commit(updated, coalesce = coalesce)
                },
                onReplace = {
                    traceOpen = false
                    tracePicker.launch("*/*")
                },
                onRemove = {
                    val old = project.tracePath
                    if (old != null) scope.launch(Dispatchers.IO) { runCatching { File(context.filesDir, old).delete() } }
                    commit(project.copy(tracePath = null))
                    traceOpen = false
                    toast("Trace image removed from the plan")
                },
                onClose = { traceOpen = false }
            )
        }
    }

    if (paletteOpen) {
        ModalBottomSheet(
            onDismissRequest = { paletteOpen = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            PaletteSheet(
                colors = paletteColors,
                onApplyWalls = { c ->
                    if (project.rooms.isEmpty()) {
                        toast("Add rooms first, then palette colours can be applied")
                    } else {
                        commit(project.copy(rooms = project.rooms.map { it.copy(wallColor = c) }))
                        paletteOpen = false
                        toast("🎨 Walls recoloured from your photo palette")
                    }
                },
                onApplyFloors = { c ->
                    if (project.rooms.isEmpty()) {
                        toast("Add rooms first, then palette colours can be applied")
                    } else {
                        commit(project.copy(rooms = project.rooms.map { it.copy(floorColor = c) }))
                        paletteOpen = false
                        toast("🎨 Floors recoloured from your photo palette")
                    }
                },
                onApplyAccent = { c ->
                    val accentCats = setOf("Seating", "Beds", "Decor", "Outdoor")
                    val targets = project.items.filter { Catalog.find(it.catalogId)?.category in accentCats }
                    if (targets.isEmpty()) {
                        toast("Place some furniture first — then the accent colour can be applied")
                    } else {
                        commit(project.copy(items = project.items.map {
                            if (Catalog.find(it.catalogId)?.category in accentCats) it.copy(color = c) else it
                        }))
                        paletteOpen = false
                        toast("🎨 ${targets.size} furniture piece(s) restyled from your photo palette")
                    }
                },
                onApplyAuto = {
                    if (project.rooms.isEmpty()) {
                        toast("Add rooms first, then palette colours can be applied")
                    } else {
                        val msg = applyPhotoPalette(project, paletteColors)
                        commit(msg.first)
                        paletteOpen = false
                        toast(msg.second)
                    }
                }
            )
        }
    }

    if (variationsOpen) {
        ModalBottomSheet(
            onDismissRequest = { variationsOpen = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            VariationsSheet(
                unit = unit,
                variants = variants,
                busy = variantsBusy,
                onGenerate = { brief ->
                    if (!variantsBusy) {
                        variantsBusy = true
                        scope.launch {
                            variants = withContext(Dispatchers.Default) { DesignVariations.generate(brief) }
                            variantsBusy = false
                        }
                    }
                },
                onPick = { picked ->
                    variationsOpen = false
                    commit(picked)
                    activeFloor = 0
                    clearSelection()
                    pendingOpening = null
                    fitTick++
                    toast("Variation loaded — Undo restores your previous plan")
                }
            )
        }
    }

    if (libraryOpen) {
        ModalBottomSheet(
            onDismissRequest = { libraryOpen = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            LibrarySheet(
                project = project,
                unit = unit,
                pieces = customPieces,
                finishes = customFinishes,
                onSavePieces = { list ->
                    customPieces = list
                    CustomLibrary.savePieces(context, list)
                    CustomLibrary.syncCatalog(context)
                },
                onSaveFinishes = { list -> customFinishes = list; CustomLibrary.saveFinishes(context, list) },
                onPlace = { piece ->
                    libraryOpen = false
                    addFromCatalog(piece.asCatalogItem())
                },
                onApplyFinish = { finish, roomId ->
                    val target = roomId?.let { id -> project.rooms.firstOrNull { it.id == id } }
                    if (roomId != null && target == null) {
                        libraryRoomId = ""
                        toast("⚠️ That room no longer exists — choose a room again")
                    } else {
                        commit(project.copy(rooms = project.rooms.map { r ->
                            if (target == null || r.id == target.id) r.copy(floorType = finish.floorType, floorColor = finish.color) else r
                        }))
                        toast("✅ ${finish.name} applied to ${target?.let { "${it.name} (Floor ${it.floor + 1})" } ?: "all rooms"} — see it in the 2D plan, 3D and exports")
                    }
                },
                onRoomSelected = { libraryRoomId = it },
                selectedRoom = project.rooms.firstOrNull { it.id == libraryRoomId }?.id ?: ""
            )
        }
    }

    if (serviceOpen) {
        ModalBottomSheet(
            onDismissRequest = { serviceOpen = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            ServicePlanSheet(
                project = project,
                unit = unit,
                activeFloor = serviceFloor,
                onApply = { planData -> commit(project.withServicePlan(planData)) },
                onExport = { doExport(it) },
                onSelection = { k, f -> serviceKind = k; serviceFloor = f },
                onMessage = { toast(it) }
            )
        }
    }

    if (proToolsOpen) {
        ModalBottomSheet(
            onDismissRequest = { proToolsOpen = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            ProToolsSheet(
                project = project,
                unit = unit,
                activeFloor = activeFloor,
                onRun = { doExport(it) }
            )
        }
    }

    if (estimateOpen) {
        ModalBottomSheet(
            onDismissRequest = { estimateOpen = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            EstimateSheet(
                project = project,
                onPng = { doExport("estimate_png") },
                onPdf = { doExport("estimate_pdf") },
                onShare = { doExport("estimate_share") }
            )
        }
    }

    if (confirmClear) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("🧹 Clear the whole plan?") },
            text = {
                Text("This removes all rooms, furniture, doors, windows, partition walls, labels and extra floors in this project. You can still restore it with Undo ↶ right after.")
            },
            confirmButton = {
                Button(
                    onClick = { confirmClear = false; doExport("clear") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                ) { Text("Clear plan") }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("Cancel") }
            }
        )
    }

    if (settingsOpen) {
        ProjectSettingsDialog(
            name = project.name,
            unit = unit,
            wallHeight = project.wallHeight,
            wallThickness = project.wallThickness,
            roofEnabled = project.roofEnabled,
            roofType = project.roofType,
            roofColor = project.roofColor,
            roofPitch = project.roofPitch,
            roofOverhang = project.roofOverhang,
            lighting = project.lighting,
            onApply = { r ->
                setUnit(r.unit)
                val moodNow = Lighting.byId(project.lighting).id
                val roofNow = RoofStyles.type(project.roofType).id
                val changed = r.name != project.name || r.wallHeight != project.wallHeight || r.wallThickness != project.wallThickness ||
                    r.roofEnabled != project.roofEnabled || r.roofType != roofNow || r.roofColor != project.roofColor ||
                    r.roofPitch != project.roofPitch || r.roofOverhang != project.roofOverhang || r.lighting != moodNow
                if (changed) {
                    commit(
                        project.copy(
                            name = r.name.ifBlank { project.name },
                            wallHeight = r.wallHeight,
                            wallThickness = r.wallThickness,
                            roofEnabled = r.roofEnabled,
                            roofType = r.roofType,
                            roofColor = r.roofColor,
                            roofPitch = r.roofPitch,
                            roofOverhang = r.roofOverhang,
                            lighting = r.lighting
                        )
                    )
                    if (r.roofEnabled != project.roofEnabled) toast(if (r.roofEnabled) "🏠 ${RoofStyles.label(r.roofType)} roof enabled in 3D view" else "Roof hidden in 3D view")
                    else if (r.roofEnabled) toast("🏠 Roof updated: ${RoofStyles.label(r.roofType)} • ${r.roofPitch.toInt()}°")
                    if (r.lighting != moodNow) toast("💡 3D lighting: ${Lighting.byId(r.lighting).label} mood")
                }
                settingsOpen = false
            },
            onDismiss = { settingsOpen = false }
        )
    }
}


private fun applyPhotoPalette(project: Project, colors: List<Int>): Pair<Project, String> {
    if (colors.isEmpty()) return project to "No palette colours"
    val wall = PhotoPalette.wallColor(colors)
    val floor = PhotoPalette.floorColor(colors)
    val accent = PhotoPalette.accentColor(colors)
    val accentCats = setOf("Seating", "Beds", "Decor", "Outdoor")
    val styled = project.copy(
        rooms = project.rooms.map { it.copy(wallColor = wall, floorColor = floor) },
        items = project.items.map { item ->
            if (Catalog.find(item.catalogId)?.category in accentCats) item.copy(color = accent) else item
        }
    )
    return styled to "🎨 Palette applied: walls, floors and furniture accents recoloured (undo ↶ to revert)"
}

private fun safeFile(name: String): String =
    name.replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "smartaifloorplanner" }

@Composable
private fun MenuHeader(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(14.dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0xFF3B6BFF))
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text.uppercase(Locale.ROOT),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.8.sp,
            color = Color(0xFF2447C9)
        )
    }
}

@Composable
private fun ModeButton(text: String, active: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(15.dp),
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 7.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (active) Color(0xFF3B6BFF) else Color(0xFF1B2A52),
            contentColor = if (active) Color.White else Color(0xFFC9D8FF)
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = if (active) 5.dp else 0.dp)
    ) {
        Text(text, maxLines = 2, fontSize = 12.sp, textAlign = TextAlign.Center, lineHeight = 15.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
    }
}

@Composable
private fun Swatch(color: Int, selected: Boolean, onClick: () -> Unit, size: Int = 30) {
    Box(
        modifier = Modifier
            .padding(3.dp)
            .size(size.dp)
            .clip(CircleShape)
            .background(Color(color))
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else Color(0x33000000),
                shape = CircleShape
            )
            .clickable { onClick() }
    )
}

@Composable
private fun ItemPropertyBar(
    item: PlacedItem,
    unit: LengthUnit,
    onRotate: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onColor: (Int) -> Unit,
    onEdit: () -> Unit,
    onScale: (Float) -> Unit
) {
    val catalogItem = Catalog.find(item.catalogId)
    val emoji = catalogItem?.emoji ?: "🪑"
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 3.dp
    ) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("$emoji ${item.name}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                TextButton(onClick = onEdit) { Text("✏️ Edit") }
                TextButton(onClick = onRotate) { Text("⟳ Rotate") }
                TextButton(onClick = onDuplicate) { Text("⧉ Copy") }
                TextButton(onClick = onDelete) { Text("🗑") }
            }
            Text(
                "📐 ${formatDims(item.w, item.d, item.h, unit)} • footprint ${formatFootprint(item.w, item.d, unit)} • ${item.rotation.toInt()}°",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                buildString {
                    append("Drag to move • blue corners resize • orange dot rotates")
                    if (catalogItem != null && (abs(item.w - catalogItem.w) > 0.5f || abs(item.d - catalogItem.d) > 0.5f || abs(item.h - catalogItem.h) > 0.5f)) {
                        append(" • catalog size ${formatDims(catalogItem.w, catalogItem.d, catalogItem.h, unit)}")
                    }
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(selected = false, onClick = { onScale(0.9f) }, label = { Text("− Smaller") })
                FilterChip(selected = false, onClick = { onScale(1.1f) }, label = { Text("＋ Bigger") })
                FilterChip(selected = false, onClick = onEdit, label = { Text("✏️ Size & colour") })
            }
            if (catalogItem != null && catalogItem.colors.size > 1) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    catalogItem.colors.forEachIndexed { idx, c ->
                        Swatch(color = c, selected = item.color == c || (idx == 0 && catalogItem.colors.none { it == item.color }), onClick = { onColor(c) })
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemEditSheet(
    item: PlacedItem,
    unit: LengthUnit,
    onApply: (PlacedItem) -> Unit,
    onDelete: () -> Unit
) {
    val catalogItem = Catalog.find(item.catalogId)
    val emoji = catalogItem?.emoji ?: "🪑"
    var widthText by remember(item.id, unit) { mutableStateOf(unitInput(item.w, unit)) }
    var depthText by remember(item.id, unit) { mutableStateOf(unitInput(item.d, unit)) }
    var heightText by remember(item.id, unit) { mutableStateOf(unitInput(item.h, unit)) }
    var rotation by remember(item.id) { mutableStateOf(((item.rotation % 360f) + 360f) % 360f) }
    var itemColor by remember(item.id) { mutableStateOf(item.color) }
    var showPicker by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 20.dp)
    ) {
        Text("$emoji Resize & rotate ${item.name}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(
            "Every catalog item can be resized and rotated. Type exact values or drag the blue corner handles / orange rotate handle on the plan.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (catalogItem != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Catalog default: ${formatDims(catalogItem.w, catalogItem.d, catalogItem.h, unit)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = {
                    widthText = unitInput(catalogItem.w, unit)
                    depthText = unitInput(catalogItem.d, unit)
                    heightText = unitInput(catalogItem.h, unit)
                    rotation = 0f
                    error = null
                }) { Text("↺ Reset size") }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = widthText,
                onValueChange = { widthText = it },
                label = { Text("Width (${unit.short})") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = depthText,
                onValueChange = { depthText = it },
                label = { Text("Depth (${unit.short})") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = heightText,
            onValueChange = { heightText = it },
            label = { Text("Height (${unit.short})") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        Text("Rotation: ${rotation.toInt()}°", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(0f, 45f, 90f, 135f, 180f, 225f, 270f, 315f).forEach { a ->
                FilterChip(
                    selected = rotation == a,
                    onClick = { rotation = a },
                    label = { Text("${a.toInt()}°") }
                )
            }
        }
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(selected = false, onClick = { rotation = ((rotation - 15f) % 360f + 360f) % 360f }, label = { Text("↺ −15°") })
            FilterChip(selected = false, onClick = { rotation = (rotation + 15f) % 360f }, label = { Text("↻ +15°") })
            FilterChip(selected = false, onClick = { rotation = ((rotation - 45f) % 360f + 360f) % 360f }, label = { Text("↺ −45°") })
            FilterChip(selected = false, onClick = { rotation = (rotation + 45f) % 360f }, label = { Text("↻ +45°") })
            FilterChip(selected = false, onClick = { rotation = (rotation + 90f) % 360f }, label = { Text("⟳ +90°") })
        }
        Spacer(Modifier.height(8.dp))
        Text("Colour", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            (catalogItem?.colors ?: listOf(item.color)).forEach { c ->
                Swatch(color = c, selected = itemColor == c, onClick = { itemColor = c })
            }
            FilterChip(
                selected = false,
                onClick = { showPicker = true },
                label = { Text("🎨 Custom ${Integer.toHexString(itemColor and 0xFFFFFF).uppercase()}") }
            )
        }
        Spacer(Modifier.height(8.dp))
        Text("Quick presets", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(0.75f to "Small", 1f to "Standard", 1.25f to "Large", 1.5f to "XL").forEach { (f, label) ->
                FilterChip(
                    selected = false,
                    onClick = {
                        widthText = unitInput(item.w * f, unit)
                        depthText = unitInput(item.d * f, unit)
                        heightText = unitInput(item.h * f, unit)
                    },
                    label = { Text(label) }
                )
            }
        }
        if (error != null) {
            Spacer(Modifier.height(4.dp))
            Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(onClick = onDelete, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                Text("🗑 Remove")
            }
            Button(
                onClick = {
                    val w = parseLenToCm(widthText, unit)
                    val d = parseLenToCm(depthText, unit)
                    val h = parseLenToCm(heightText, unit)
                    if (w == null || d == null || h == null) {
                        error = "Enter valid numbers"
                    } else if (w < 10f || d < 10f || h < 10f) {
                        error = "Minimum size is 10 ${unit.short}"
                    } else if (w > 3000f || d > 3000f || h > 1500f) {
                        error = "Size is too large"
                    } else {
                        onApply(item.copy(w = w, d = d, h = h, rotation = rotation, color = itemColor))
                    }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) { Text("Apply changes") }
        }
    }
    if (showPicker) {
        ColorPickerDialog(
            initial = itemColor,
            title = "🎨 Custom colour for ${item.name}",
            onPick = { itemColor = it; showPicker = false },
            onDismiss = { showPicker = false }
        )
    }
}

@Composable
private fun RoomPropertyBar(
    room: Room,
    unit: LengthUnit,
    openingsCount: Int,
    onWall: (Int) -> Unit,
    onFloor: (Int) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 3.dp
    ) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "🏠 ${room.name}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${formatLen(room.w, unit)} × ${formatLen(room.h, unit)} • ${formatArea(room.w * room.h / 10000f, unit)} • $openingsCount openings",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = onEdit) { Text("✏️ Edit") }
                TextButton(onClick = onDelete) { Text("🗑") }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Walls", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(44.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WALL_COLORS.forEach { (_, c) ->
                        Swatch(color = c, selected = room.wallColor == c, onClick = { onWall(c) }, size = 26)
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Floor", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(44.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FLOOR_COLORS.forEach { (_, c) ->
                        Swatch(color = c, selected = room.floorColor == c, onClick = { onFloor(c) }, size = 26)
                    }
                }
            }
            Text(
                "Drag the blue handles on the room to move walls & resize. Drag inside a selected room to move it.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun OpeningPropertyBar(
    opening: Opening,
    unit: LengthUnit,
    wallName: String,
    roomName: String,
    onFlip: () -> Unit,
    onHingeFlip: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val emoji = if (opening.kind == "window") "🪟" else "🚪"
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 3.dp
    ) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "$emoji ${opening.name}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "$roomName • $wallName wall • ${formatLen(opening.width, unit)} wide × ${formatLen(opening.height, unit)} high" +
                            (if (opening.kind == "window") " • sill ${formatLen(opening.sill, unit)}" else ""),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = onEdit) { Text("✏️ Edit") }
                TextButton(onClick = onDelete) { Text("🗑") }
            }
            if (opening.kind != "window") {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = false,
                        onClick = onFlip,
                        label = { Text(if (opening.flip) "↔ Outward — tap for inward" else "↔ Inward — tap for outward") }
                    )
                    if (opening.kind != "double" && opening.kind != "sliding") {
                        FilterChip(
                            selected = false,
                            onClick = onHingeFlip,
                            label = { Text(if (opening.hingeFlip) "⇄ Hinge on right" else "⇄ Hinge on left") }
                        )
                    }
                }
            }
            Text(
                "Drag along the wall to slide the ${if (opening.kind == "window") "window" else "door"}. The plan shows its width.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CatalogPanel(
    unit: LengthUnit,
    initialCategory: String,
    favorites: Set<String>,
    recents: List<String>,
    rootWindowOrigin: Offset,
    modifier: Modifier = Modifier,
    onTopChanged: (Float) -> Unit,
    onClose: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onPick: (CatalogItem) -> Unit,
    onDragStart: (CatalogItem, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: (CatalogItem, Offset) -> Unit,
    onDragCancel: () -> Unit
) {
    val density = LocalDensity.current
    val focusManager = LocalFocusManager.current
    val dismissThreshold = with(density) { 88.dp.toPx() }
    val dismissVelocity = with(density) { 720.dp.toPx() }
    val dismissDistance = with(density) { 760.dp.toPx() }
    var sheetOffset by remember { mutableFloatStateOf(0f) }
    val dragState = rememberDraggableState { delta ->
        sheetOffset = (sheetOffset + delta).coerceIn(0f, dismissDistance)
    }
    val chipCategories = remember { listOf("All", "★ Favorites", "Recent") + Catalog.categories.filter { it != "All" } }
    var category by remember(initialCategory) { mutableStateOf(if (initialCategory in chipCategories) initialCategory else "All") }
    var query by remember { mutableStateOf("") }
    val filtered = remember(category, query, favorites, recents) {
        val q = query.trim().lowercase(Locale.ROOT)
        val base = when (category) {
            "★ Favorites" -> Catalog.items.filter { it.id in favorites }
            "Recent" -> recents.mapNotNull { Catalog.find(it) }
            "All" -> Catalog.items
            else -> Catalog.items.filter { it.category == category }
        }
        if (q.isEmpty()) base else base.filter {
            it.name.lowercase(Locale.ROOT).contains(q) || it.category.lowercase(Locale.ROOT).contains(q)
        }
    }
    Surface(
        modifier = modifier
            .graphicsLayer { translationY = sheetOffset }
            .imePadding()
            .fillMaxWidth()
            .fillMaxHeight(0.60f)
            .onGloballyPositioned { onTopChanged(it.positionInWindow().y) },
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        tonalElevation = 6.dp,
        shadowElevation = 14.dp
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Draggable sheet header: swipe down anywhere on the handle/title/hint to close.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .draggable(
                        state = dragState,
                        orientation = Orientation.Vertical,
                        onDragStopped = { velocity ->
                            if (sheetOffset > dismissThreshold || velocity > dismissVelocity) {
                                Animatable(sheetOffset).animateTo(dismissDistance, tween(160)) { sheetOffset = value }
                                sheetOffset = 0f
                                onClose()
                            } else {
                                Animatable(sheetOffset).animateTo(0f, spring()) { sheetOffset = value }
                            }
                        }
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        Modifier
                            .width(42.dp)
                            .height(5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.outlineVariant)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🛋️ Catalog", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                    Text(
                        "${filtered.size} of ${Catalog.items.size} • all free",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    TextButton(onClick = onClose) { Text("Done") }
                }
                Text(
                    "⌄ Swipe down here to close  •  Tap a card to auto-place, or long-press a card and drag it onto the plan. Doors & windows snap to the nearest wall.",
                    modifier = Modifier.padding(horizontal = 16.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                placeholder = { Text("Search items — sofa, lamp, rooftop, solar…", style = MaterialTheme.typography.bodySmall) },
                leadingIcon = { Text("🔍", modifier = Modifier.padding(start = 10.dp)) },
                trailingIcon = if (query.isNotEmpty()) {
                    { TextButton(onClick = { query = "" }) { Text("✕") } }
                } else null,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp),
                shape = RoundedCornerShape(16.dp),
                textStyle = MaterialTheme.typography.bodyMedium
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(chipCategories) { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = {
                            Text(
                                cat,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    )
                }
            }
            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        when (category) {
                            "★ Favorites" -> "No favourites yet — tap ☆ on any item to save it here."
                            "Recent" -> "Items you place will show up here for quick reuse."
                            else -> if (query.isNotBlank()) "No item matches \"$query\"." else "No items in this category."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(filtered, key = { it.id }) { c ->
                        CatalogCard(
                            c = c,
                            unit = unit,
                            favorite = c.id in favorites,
                            rootWindowOrigin = rootWindowOrigin,
                            onPick = { onPick(c) },
                            onToggleFavorite = { onToggleFavorite(c.id) },
                            onDragStart = onDragStart,
                            onDragMove = onDragMove,
                            onDragEnd = onDragEnd,
                            onDragCancel = onDragCancel
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogCard(
    c: CatalogItem,
    unit: LengthUnit,
    favorite: Boolean,
    rootWindowOrigin: Offset,
    onPick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDragStart: (CatalogItem, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: (CatalogItem, Offset) -> Unit,
    onDragCancel: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    var cardPosInRoot by remember { mutableStateOf(Offset.Zero) }
    val curRootWindowOrigin by rememberUpdatedState(rootWindowOrigin)
    val curOnDragStart by rememberUpdatedState(onDragStart)
    val curOnDragMove by rememberUpdatedState(onDragMove)
    val curOnDragEnd by rememberUpdatedState(onDragEnd)
    val curOnDragCancel by rememberUpdatedState(onDragCancel)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { cardPosInRoot = it.positionInRoot() }
            .pointerInput(c.id) {
                var dragWindow = Offset.Zero
                detectDragGesturesAfterLongPress(
                    onDragStart = { offset ->
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        dragWindow = curRootWindowOrigin + cardPosInRoot + offset
                        curOnDragStart(c, dragWindow)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        dragWindow += dragAmount
                        curOnDragMove(dragWindow)
                    },
                    onDragEnd = { curOnDragEnd(c, dragWindow) },
                    onDragCancel = { curOnDragCancel() }
                )
            }
            .clickable { onPick() },
        shape = RoundedCornerShape(14.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, end = 4.dp, top = 22.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(c.emoji, fontSize = 26.sp)
                Text(
                    c.name,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    if (c.isOpening) formatWH(c.w, c.h, unit) else formatDims(c.w, c.d, c.h, unit),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    fontSize = 10.sp
                )
                Text(
                    if (c.isOpening) "sill ${formatLenShort(c.sill, unit)}" else "⌂ ${formatFootprint(c.w, c.d, unit)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    fontSize = 9.sp
                )
            }
            Text(
                if (favorite) "★" else "☆",
                color = if (favorite) Color(0xFFF5A623) else MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 18.sp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .clickable(onClick = onToggleFavorite)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun AiSheet(
    project: Project,
    messages: List<AssistantMessage>,
    busy: Boolean,
    input: String,
    onInput: (String) -> Unit,
    onSend: (String) -> Unit,
    onApplyProject: (Project, String) -> Unit
) {
    var tab by remember { mutableStateOf(0) }
    val suggestions = listOf(
        "Design a modern 2BHK apartment",
        "Design a Scandinavian living room",
        "Makeover in Japandi style",
        "Analyze my plan",
        "Switch to golden hour lighting",
        "Design a 12x14 luxury bedroom",
        "Add a sofa to the living room",
        "Add a rooftop lounge",
        "Add a window to the bedroom",
        "Add a door to the kitchen",
        "Paint the walls blue",
        "Make the room 5x4",
        "Add a roof for 3D",
        "Estimate my project cost",
        "What's in my project?"
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.86f)
            .padding(horizontal = 16.dp)
            .imePadding()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("✨ AI Studio", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("100% free", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
        Text(
            "Offline AI designer • assistant, makeovers, plan check, moodboards & lighting",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = tab == 0,
                onClick = { tab = 0 },
                label = { Text("💬 Assistant") },
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = tab == 1,
                onClick = { tab = 1 },
                label = { Text("🎨 AI Studio") },
                modifier = Modifier.weight(1f)
            )
        }
        if (tab == 1) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                AiStudioTab(project = project, onApply = onApplyProject)
            }
            Spacer(Modifier.height(12.dp))
            return@Column
        }
        Spacer(Modifier.height(4.dp))
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 6.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Tell me what to design — I can generate a full 1–4 BHK home or single room, restyle your plan in any look, run a plan check, change 3D lighting, furnish rooms, add doors, windows and furniture, change colors and resize rooms.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        suggestions.forEach { s ->
                            OutlinedButton(
                                onClick = { onSend(s) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) { Text(s, textAlign = TextAlign.Start, modifier = Modifier.fillMaxWidth()) }
                        }
                    }
                }
            }
            items(messages) { m -> MessageBubble(m) }
            if (busy) {
                item { MessageBubble(AssistantMessage(false, "Thinking…")) }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = input,
                onValueChange = onInput,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Ask or command…") },
                maxLines = 3
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = { onSend(input) }, enabled = !busy && input.isNotBlank()) { Text("Send") }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun MessageBubble(m: AssistantMessage) {
    val isUser = m.fromUser
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Text(
                m.text,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RoomEditSheet(
    room: Room,
    unit: LengthUnit,
    openingsCount: Int,
    onApply: (Room) -> Unit,
    onDesign: () -> Unit,
    onAttach: (Int) -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    var name by remember { mutableStateOf(room.name) }
    var widthText by remember { mutableStateOf(unitInput(room.w, unit)) }
    var heightText by remember { mutableStateOf(unitInput(room.h, unit)) }
    var floorType by remember { mutableStateOf(room.floorType) }
    var wallColor by remember { mutableStateOf(room.wallColor) }
    var floorColor by remember { mutableStateOf(room.floorColor) }
    var picker by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 18.dp)
    ) {
        Text("✏️ Edit room", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(
            "Drag the room's blue handles on the plan to move walls. You can also type exact sizes below.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Room name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = widthText,
                onValueChange = { widthText = it },
                label = { Text("Width (${unit.short})") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = heightText,
                onValueChange = { heightText = it },
                label = { Text("Depth (${unit.short})") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
        }
        if (error != null) {
            Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
        } else {
            Text(
                "= ${formatLen(room.w, unit)} × ${formatLen(room.h, unit)} • ${formatArea(room.w * room.h / 10000f, unit)} • $openingsCount doors/windows",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(10.dp))
        Text("Floor material", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FLOOR_TYPES.forEach { ft ->
                FilterChip(
                    selected = floorType == ft,
                    onClick = {
                        floorType = ft
                        floorColor = Finishes.defaultColor(ft)
                    },
                    label = { Text(if (ft == "Herringbone") "Herringbone" else ft) }
                )
            }
        }
        Text(
            "Procedural floor finishes draw in 2D and in PNG exports — wood, herringbone, tile, marble, terrazzo, concrete, carpet & checker.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(6.dp))
        Text("Wall paint", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WALL_COLORS.forEach { (_, c) ->
                Swatch(color = c, selected = wallColor == c, onClick = { wallColor = c })
            }
            FilterChip(
                selected = picker == "wall",
                onClick = { picker = "wall" },
                label = { Text("🎨 Custom") }
            )
        }
        Text("Floor color", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FLOOR_COLORS.forEach { (_, c) ->
                Swatch(color = c, selected = floorColor == c, onClick = { floorColor = c })
            }
            FilterChip(
                selected = picker == "floor",
                onClick = { picker = "floor" },
                label = { Text("🎨 Custom") }
            )
        }
        Text(
            "Floor colour tints ${floorType.lowercase()} pattern: ${Integer.toHexString(floorColor and 0xFFFFFF).uppercase()}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))
        Text("🔗 Attach adjoining room", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Text(
            "Adds a matching room on that side and cuts a connecting doorway between both rooms — great for L-shaped plans.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("Right ➡", "Left ⬅", "Below ⬇", "Above ⬆").forEachIndexed { idx, label ->
                FilterChip(selected = false, onClick = { onAttach(idx) }, label = { Text(label) })
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(onClick = onDesign, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                Text("✨ Auto-furnish", fontSize = 12.sp, maxLines = 1)
            }
            OutlinedButton(onClick = onDuplicate, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                Text("⧉ Duplicate", fontSize = 12.sp, maxLines = 1)
            }
            OutlinedButton(onClick = onDelete, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                Text("🗑 Delete", fontSize = 12.sp, maxLines = 1)
            }
        }
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                val w = parseLenToCm(widthText, unit)
                val h = parseLenToCm(heightText, unit)
                if (w == null || h == null) {
                    error = "Enter valid numbers for width and depth"
                } else if (w < 60f || h < 60f) {
                    error = "Minimum room size is ${formatLenShort(60f, unit)}"
                } else if (w > 3000f || h > 3000f) {
                    error = "Maximum room size is ${formatLenShort(3000f, unit)}"
                } else {
                    onApply(
                        room.copy(
                            name = name.trim().ifBlank { room.name },
                            w = w, h = h,
                            floorType = floorType,
                            wallColor = wallColor,
                            floorColor = floorColor
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) { Text("Apply changes") }
    }
    if (picker != null) {
        ColorPickerDialog(
            initial = if (picker == "wall") wallColor else floorColor,
            title = if (picker == "wall") "🎨 Custom wall paint" else "🎨 Custom floor colour",
            onPick = { c ->
                if (picker == "wall") wallColor = c else floorColor = c
                picker = null
            },
            onDismiss = { picker = null }
        )
    }
}

@Composable
private fun OpeningEditSheet(
    opening: Opening,
    room: Room,
    unit: LengthUnit,
    onApply: (Opening) -> Unit,
    onDelete: () -> Unit
) {
    var wall by remember { mutableStateOf(opening.wall) }
    var widthText by remember { mutableStateOf(unitInput(opening.width, unit)) }
    var heightText by remember { mutableStateOf(unitInput(opening.height, unit)) }
    var sillText by remember { mutableStateOf(unitInput(opening.sill, unit)) }
    var posText by remember { mutableStateOf(unitInput(opening.pos, unit)) }
    var color by remember { mutableStateOf(opening.color) }
    var flip by remember { mutableStateOf(opening.flip) }
    var hingeFlip by remember { mutableStateOf(opening.hingeFlip) }
    var showPicker by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val isWindow = opening.kind == "window"
    val wallLen = room.wallLength(wall)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 18.dp)
    ) {
        Text(
            "${if (isWindow) "🪟" else "🚪"} Edit ${opening.name.lowercase()}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            "${room.name} • ${Exporter.wallName(wall)} wall length ${formatLen(wallLen, unit)}. Drag on the plan to slide it.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Text("Wall", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("Top", "Right", "Bottom", "Left").forEachIndexed { idx, label ->
                FilterChip(
                    selected = wall == idx,
                    onClick = { wall = idx; posText = unitInput(room.wallLength(idx) / 2f, unit) },
                    label = { Text(label) }
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = widthText,
                onValueChange = { widthText = it },
                label = { Text("Width (${unit.short})") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = heightText,
                onValueChange = { heightText = it },
                label = { Text("Height (${unit.short})") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (isWindow) {
                OutlinedTextField(
                    value = sillText,
                    onValueChange = { sillText = it },
                    label = { Text("Sill (${unit.short})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = posText,
                onValueChange = { posText = it },
                label = { Text("Along wall (${unit.short})") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
        }
        if (error != null) {
            Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
        }
        if (!isWindow) {
            Spacer(Modifier.height(6.dp))
            Text("Door swing (rotate opening inside / outside)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = !flip,
                    onClick = { flip = false },
                    label = { Text("↔ Swings inward") }
                )
                FilterChip(
                    selected = flip,
                    onClick = { flip = true },
                    label = { Text("↔ Swings outward") }
                )
                if (opening.kind != "double" && opening.kind != "sliding") {
                    FilterChip(
                        selected = !hingeFlip,
                        onClick = { hingeFlip = false },
                        label = { Text("⇄ Hinge start") }
                    )
                    FilterChip(
                        selected = hingeFlip,
                        onClick = { hingeFlip = true },
                        label = { Text("⇄ Hinge end") }
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text("Frame / glass color", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OPENING_COLORS.forEach { c ->
                Swatch(color = c, selected = color == c, onClick = { color = c })
            }
            FilterChip(
                selected = false,
                onClick = { showPicker = true },
                label = { Text("🎨 Custom") }
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(onClick = onDelete, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                Text("🗑 Remove")
            }
            Button(
                onClick = {
                    val w = parseLenToCm(widthText, unit)
                    val h = parseLenToCm(heightText, unit)
                    val sill = if (isWindow) parseLenToCm(sillText, unit) else 0f
                    val pos = parseLenToCm(posText, unit)
                    if (w == null || h == null || sill == null || pos == null) {
                        error = "Enter valid numbers"
                    } else if (w < 30f || h < 30f) {
                        error = "Opening must be at least 30 ${unit.short}"
                    } else if (w > room.wallLength(wall) - 10f) {
                        error = "Too wide for the ${Exporter.wallName(wall).lowercase()} wall (${formatLen(room.wallLength(wall), unit)})"
                    } else {
                        onApply(opening.copy(
                            wall = wall,
                            width = w,
                            height = h,
                            sill = if (isWindow) sill.coerceAtLeast(0f) else 0f,
                            pos = pos,
                            color = color,
                            flip = if (isWindow) false else flip,
                            hingeFlip = if (isWindow || opening.kind == "double" || opening.kind == "sliding") false else hingeFlip
                        ))
                    }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) { Text("Apply changes") }
        }
    }
    if (showPicker) {
        ColorPickerDialog(
            initial = color,
            title = if (isWindow) "🎨 Custom window frame colour" else "🎨 Custom door colour",
            onPick = { color = it; showPicker = false },
            onDismiss = { showPicker = false }
        )
    }
}

private data class ProjectSettingsResult(
    val name: String,
    val unit: LengthUnit,
    val wallHeight: Float,
    val wallThickness: Float,
    val roofEnabled: Boolean,
    val roofType: String,
    val roofColor: Int,
    val roofPitch: Float,
    val roofOverhang: Float,
    val lighting: String
)

@Composable
private fun ProjectSettingsDialog(
    name: String,
    unit: LengthUnit,
    wallHeight: Float,
    wallThickness: Float,
    roofEnabled: Boolean,
    roofType: String,
    roofColor: Int,
    roofPitch: Float,
    roofOverhang: Float,
    lighting: String,
    onApply: (ProjectSettingsResult) -> Unit,
    onDismiss: () -> Unit
) {
    var nameText by remember { mutableStateOf(name) }
    var selectedUnit by remember { mutableStateOf(unit) }
    var heightText by remember { mutableStateOf(unitInput(wallHeight, selectedUnit)) }
    var thickText by remember { mutableStateOf(unitInput(wallThickness, selectedUnit)) }
    var roof by remember { mutableStateOf(roofEnabled) }
    var rType by remember { mutableStateOf(RoofStyles.type(roofType).id) }
    var rColor by remember { mutableStateOf(roofColor) }
    var rPitch by remember { mutableFloatStateOf(roofPitch) }
    var rOverhang by remember { mutableFloatStateOf(roofOverhang) }
    var lightMood by remember { mutableStateOf(Lighting.byId(lighting).id) }
    var error by remember { mutableStateOf<String?>(null) }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("⚙️ Project settings") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nameText,
                    onValueChange = { nameText = it },
                    label = { Text("Project name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Measurement units", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LengthUnit.entries.forEach { u ->
                        FilterChip(
                            selected = selectedUnit == u,
                            onClick = {
                                val h = parseLenToCm(heightText, selectedUnit)
                                val t = parseLenToCm(thickText, selectedUnit)
                                selectedUnit = u
                                if (h != null) heightText = unitInput(h, u)
                                if (t != null) thickText = unitInput(t, u)
                            },
                            label = { Text("${u.label} (${u.short})") }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = heightText,
                        onValueChange = { heightText = it },
                        label = { Text("Wall height (${selectedUnit.short})") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = thickText,
                        onValueChange = { thickText = it },
                        label = { Text("Wall thickness (${selectedUnit.short})") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                }
                Text("🏠 Roof (3D view & exports)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = roof,
                        onClick = { roof = !roof },
                        label = { Text(if (roof) "🏠 Roof: On" else "🏠 Roof: Off") }
                    )
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RoofStyles.types.forEach { rt ->
                        FilterChip(
                            selected = roof && rType == rt.id,
                            enabled = roof,
                            onClick = { rType = rt.id },
                            label = { Text("${rt.emoji} ${rt.label}") }
                        )
                    }
                }
                Text("Roof colour", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RoofStyles.colors.forEach { (colorName, c) ->
                        Swatch(color = c, selected = rColor == c, onClick = { rColor = c; roof = true })
                    }
                }
                Text(
                    "Roof colour: ${RoofStyles.colors.firstOrNull { it.second == rColor }?.first ?: "Custom"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text("Pitch: ${rPitch.toInt()}°", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Slider(value = rPitch, onValueChange = { rPitch = it; roof = true }, valueRange = 10f..60f, enabled = roof)
                Text("Eave overhang: ${formatLenShort(rOverhang, selectedUnit)}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Slider(value = rOverhang, onValueChange = { rOverhang = it; roof = true }, valueRange = 0f..150f, enabled = roof)
                Text("💡 3D lighting mood", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Lighting.presets.forEach { lp ->
                        FilterChip(
                            selected = lightMood == lp.id,
                            onClick = { lightMood = lp.id },
                            label = { Text("${lp.emoji} ${lp.label}") }
                        )
                    }
                }
                Text(
                    "Roof shape, colour, pitch and overhang shape the 3D view and 3D renders. Lighting mood sets the sun angle, sky colour and warm/cool tint. Everything is free: no subscriptions, no ads, unlimited 3D renders and exports.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val h = parseLenToCm(heightText, selectedUnit)
                val t = parseLenToCm(thickText, selectedUnit)
                if (h == null || t == null || h < 150f || h > 600f || t < 5f || t > 60f) {
                    error = "Wall height must be ${formatLenShort(150f, selectedUnit)}–${formatLenShort(600f, selectedUnit)}, thickness ${formatLenShort(5f, selectedUnit)}–${formatLenShort(60f, selectedUnit)}"
                } else {
                    onApply(
                        ProjectSettingsResult(
                            name = nameText.trim(),
                            unit = selectedUnit,
                            wallHeight = h,
                            wallThickness = t,
                            roofEnabled = roof,
                            roofType = rType,
                            roofColor = rColor,
                            roofPitch = rPitch,
                            roofOverhang = rOverhang,
                            lighting = lightMood
                        )
                    )
                }
            }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun unitInput(cm: Float, unit: LengthUnit): String = when (unit) {
    LengthUnit.M -> String.format(java.util.Locale.US, "%.2f", cm / 100f).trimEnd('0').trimEnd('.')
    LengthUnit.CM -> String.format(java.util.Locale.US, "%.0f", cm)
    LengthUnit.FT -> String.format(java.util.Locale.US, "%.2f", cm / 30.48f).trimEnd('0').trimEnd('.')
    LengthUnit.IN -> String.format(java.util.Locale.US, "%.1f", cm / 2.54f).trimEnd('0').trimEnd('.')
}

@Composable
private fun PartitionPropertyBar(
    partition: Partition,
    unit: LengthUnit,
    onBend: (Float) -> Unit,
    onRotate: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 3.dp
    ) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "🧱 Partition wall · Floor ${partition.floor + 1}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "Length ${formatLen(partition.length, unit)} • ${formatLen(partition.thickness, unit)} thick • ${formatLen(partition.height, unit)} high",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = onRotate) { Text("⟳ 90°") }
                TextButton(onClick = onEdit) { Text("✏️") }
                TextButton(onClick = onDelete) { Text("🗑") }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🌙 Curve", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Slider(
                    value = partition.bulge,
                    onValueChange = { onBend(it) },
                    valueRange = -120f..120f,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 6.dp)
                )
                Text(
                    if (abs(partition.bulge) < 1f) "Straight" else formatLenShort(abs(partition.bulge), unit),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "Drag the ◉ midpoint handle on the plan to bend this wall into a curve • arc ${formatLenShort(partition.curveLength(), unit)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                if (abs(partition.bulge) >= 1f) {
                    TextButton(onClick = { onBend(0f) }) { Text("Straighten") }
                }
            }
        }
    }
}

@Composable
private fun LabelPropertyBar(
    label: PlanLabel,
    unit: LengthUnit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 3.dp
    ) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "🏷️ ${label.text}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "Floor ${label.floor + 1} • font ${label.fontSize.toInt()} • at ${formatLen(label.x, unit)}, ${formatLen(label.y, unit)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = onEdit) { Text("✏️ Edit") }
                TextButton(onClick = onDelete) { Text("🗑") }
            }
            Text(
                "Drag the label to move it anywhere on the plan.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DimensionPropertyBar(
    dimension: DimensionLine,
    unit: LengthUnit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 3.dp
    ) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "📐 Dimension · ${formatLen(dimension.length, unit)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "Floor ${dimension.floor + 1} • Δx ${formatLenShort(abs(dimension.x2 - dimension.x1), unit)} × Δy ${formatLenShort(abs(dimension.y2 - dimension.y1), unit)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = onDelete) { Text("🗑") }
            }
            Text(
                "Drag the line to move it, or drag an end point to change what it measures. Stays in every export.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PaletteSheet(
    colors: List<Int>,
    onApplyWalls: (Int) -> Unit,
    onApplyFloors: (Int) -> Unit,
    onApplyAccent: (Int) -> Unit,
    onApplyAuto: () -> Unit
) {
    if (colors.isEmpty()) return
    var chosen by remember(colors) { mutableStateOf(colors.first()) }
    val hex = String.format(Locale.US, "#%06X", chosen and 0xFFFFFF)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 22.dp)
            .imePadding()
            .verticalScroll(rememberScrollState())
    ) {
        Text("🎨 Style palette from photo", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(
            "Dominant colours extracted on-device — no upload, no account. Tap a swatch, then apply it to walls, floors or furniture accents.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            colors.forEach { c ->
                val sel = c == chosen
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(if (sel) 64.dp else 54.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(c))
                            .border(
                                width = if (sel) 3.dp else 1.dp,
                                color = if (sel) MaterialTheme.colorScheme.primary else Color(0x33000000),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable { chosen = c }
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        String.format(Locale.US, "#%06X", c and 0xFFFFFF),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "Selected $hex • lightest swatch → walls, deep warm swatch → floors, most vivid → accents",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onApplyAuto,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) { Text("✨ Apply whole palette (walls + floors + accents)", fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { onApplyWalls(chosen) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                Text("🧱 Walls", maxLines = 1)
            }
            OutlinedButton(onClick = { onApplyFloors(chosen) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                Text("🪵 Floors", maxLines = 1)
            }
            OutlinedButton(onClick = { onApplyAccent(chosen) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                Text("🛋️ Accent", maxLines = 1)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Tip: combine with ✨ Makeover or 🖼️ Gallery for a full room refresh. Everything stays editable and offline.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun GallerySheet(
    designs: List<GalleryDesign>,
    unit: LengthUnit,
    onPick: (GalleryDesign) -> Unit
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
            Text("🖼️ Gallery", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("${designs.size} designs • all free", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
        }
        Text(
            "Load a ready-made plan with rooms, furniture and openings. Undo (↶) brings your current project back.",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(6.dp))
        designs.forEach { d ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clickable { onPick(d) },
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(d.emoji, fontSize = 34.sp, modifier = Modifier.padding(end = 12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(d.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(d.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "🏢 ${d.floorCount} floor(s) • 🚪 ${d.roomCount} rooms • ${formatArea(d.areaM2, unit)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    Text("Load", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
    }
}

@Composable
private fun FloorManagerSheet(
    project: Project,
    unit: LengthUnit,
    activeFloor: Int,
    floorHeight: Float,
    onSelect: (Int) -> Unit,
    onAdd: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onFloorHeight: (Float) -> Unit
) {
    val floors = project.usedFloorCount()
    var heightText by remember(floorHeight, unit) { mutableStateOf(unitInput(floorHeight, unit)) }
    var heightError by remember { mutableStateOf<String?>(null) }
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
            Text("🏢 Floors & storeys", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("$floors floor(s)", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
        }
        Text(
            "Every floor has its own rooms, furniture, partition walls and labels. 3D view stacks all floors.",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(6.dp))

        for (fl in 0 until floors) {
            val rooms = project.floorRooms(fl)
            val items = project.floorItems(fl)
            val parts = project.floorPartitions(fl)
            val selected = fl == activeFloor
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .clickable { onSelect(fl) },
                shape = RoundedCornerShape(14.dp),
                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = if (selected) 3.dp else 1.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (selected) "📍" else "🏢", fontSize = 20.sp, modifier = Modifier.padding(end = 10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Floor ${fl + 1}" + if (selected) " · editing" else "",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "${rooms.size} room(s) • ${items.size} item(s) • ${parts.size} wall(s) • ${formatArea(project.areaM2(fl), unit)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (selected) Text("Active", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(onClick = onAdd, modifier = Modifier.weight(1f)) { Text("＋ Add floor", maxLines = 1) }
            OutlinedButton(onClick = onDuplicate, modifier = Modifier.weight(1f)) { Text("⧉ Copy F${activeFloor + 1} up", maxLines = 1) }
        }
        OutlinedButton(
            onClick = onDelete,
            enabled = floors > 1,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
        ) { Text("🗑 Delete Floor ${activeFloor + 1}") }

        Spacer(Modifier.height(10.dp))
        Text("Storey height (floor to floor)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 16.dp))
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = heightText,
                onValueChange = { heightText = it; heightError = null },
                label = { Text("Height (${unit.short})") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
            Button(onClick = {
                val cm = parseLenToCm(heightText, unit)
                if (cm == null || cm < 200f || cm > 500f) {
                    heightError = "Storey height must be ${formatLenShort(200f, unit)}–${formatLenShort(500f, unit)}"
                } else {
                    onFloorHeight(cm)
                    heightError = null
                }
            }) { Text("Apply") }
        }
        if (heightError != null) {
            Text(
                heightError!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        Text(
            "Storey height is used to stack floors in the 3D view and OBJ export. Wall height is set in ⚙️ Project settings.",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PartitionEditSheet(
    partition: Partition,
    unit: LengthUnit,
    onApply: (Partition) -> Unit,
    onDelete: () -> Unit
) {
    val deg = Math.toDegrees(kotlin.math.atan2((partition.y2 - partition.y1).toDouble(), (partition.x2 - partition.x1).toDouble())).toFloat()
    val normDeg = ((deg % 360f) + 360f) % 360f
    var lengthText by remember(partition.id, unit) { mutableStateOf(unitInput(partition.length, unit)) }
    var angleText by remember(partition.id) { mutableStateOf(String.format(java.util.Locale.US, "%.0f", normDeg)) }
    var thickText by remember(partition.id, unit) { mutableStateOf(unitInput(partition.thickness, unit)) }
    var heightText by remember(partition.id, unit) { mutableStateOf(unitInput(partition.height, unit)) }
    var color by remember(partition.id) { mutableStateOf(partition.color) }
    var bulge by remember(partition.id) { mutableStateOf(partition.bulge) }
    var showPicker by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val palette = listOf(
        0xFF546E7A.toInt(), 0xFF37474F.toInt(), 0xFF8D6E63.toInt(),
        0xFFECEFF1.toInt(), 0xFFB0BEC5.toInt(), 0xFF90A4AE.toInt()
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 20.dp)
            .imePadding()
            .verticalScroll(rememberScrollState())
    ) {
        Text("🧱 Partition wall properties", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(
            "Floor ${partition.floor + 1} • starts at ${formatLen(partition.x1, unit)}, ${formatLen(partition.y1, unit)}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = lengthText,
                onValueChange = { lengthText = it },
                label = { Text("Length (${unit.short})") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = angleText,
                onValueChange = { angleText = it },
                label = { Text("Angle (°)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = thickText,
                onValueChange = { thickText = it },
                label = { Text("Thickness (${unit.short})") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = heightText,
                onValueChange = { heightText = it },
                label = { Text("Height (${unit.short})") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(10.dp))
        Text("Quick length", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(100f, 200f, 300f, 400f, 500f, 600f).forEach { cm ->
                FilterChip(
                    selected = false,
                    onClick = { lengthText = unitInput(cm, unit) },
                    label = { Text(formatLenShort(cm, unit)) }
                )
            }
        }
        Text("Quick angle", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(0f, 45f, 90f, 135f, 180f, 225f, 270f, 315f).forEach { a ->
                FilterChip(
                    selected = angleText.toFloatOrNull() != null && kotlin.math.abs((angleText.toFloatOrNull() ?: -999f) - a) < 0.5f,
                    onClick = { angleText = a.toInt().toString() },
                    label = { Text("${a.toInt()}°") }
                )
            }
        }
        Text("Wall colour", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            palette.forEach { c -> Swatch(color = c, selected = color == c, onClick = { color = c }) }
            FilterChip(selected = false, onClick = { showPicker = true }, label = { Text("🎨 Custom") })
        }
        Spacer(Modifier.height(6.dp))
        Text("Curved wall (bend at midpoint)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Slider(
                value = bulge,
                onValueChange = { bulge = it },
                valueRange = -160f..160f,
                modifier = Modifier.weight(1f)
            )
            Text(
                if (abs(bulge) < 1f) "Straight" else "${if (bulge > 0) "+" else "−"}${formatLenShort(abs(bulge), unit)}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(selected = abs(bulge) < 1f, onClick = { bulge = 0f }, label = { Text("Straight") })
            FilterChip(selected = bulge > 40f, onClick = { bulge = 60f }, label = { Text("◜ Gentle left") })
            FilterChip(selected = bulge < -40f, onClick = { bulge = -60f }, label = { Text("◝ Gentle right") })
            FilterChip(selected = abs(bulge) > 100f, onClick = { bulge = if (bulge < 0) -110f else 110f }, label = { Text("Deep arc") })
        }
        if (error != null) {
            Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(vertical = 4.dp))
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onDelete, modifier = Modifier.weight(1f)) { Text("🗑 Delete") }
            Button(
                onClick = {
                    val len = parseLenToCm(lengthText, unit)
                    val th = parseLenToCm(thickText, unit)
                    val h = parseLenToCm(heightText, unit)
                    val ang = angleText.trim().replace(',', '.').toFloatOrNull()
                    if (len == null || th == null || h == null || ang == null) {
                        error = "Enter valid numbers for length, angle, thickness and height"
                    } else if (len < 20f || len > 3000f) {
                        error = "Length must be ${formatLenShort(20f, unit)}–${formatLenShort(3000f, unit)}"
                    } else if (th < 4f || th > 60f) {
                        error = "Thickness must be ${formatLenShort(4f, unit)}–${formatLenShort(60f, unit)}"
                    } else if (h < 80f || h > 450f) {
                        error = "Height must be ${formatLenShort(80f, unit)}–${formatLenShort(450f, unit)}"
                    } else {
                        val rad = Math.toRadians(ang.toDouble())
                        onApply(
                            partition.copy(
                                x2 = partition.x1 + kotlin.math.cos(rad).toFloat() * len,
                                y2 = partition.y1 + kotlin.math.sin(rad).toFloat() * len,
                                thickness = th,
                                height = h,
                                color = color,
                                bulge = bulge.coerceIn(-160f, 160f)
                            )
                        )
                    }
                },
                modifier = Modifier.weight(1f)
            ) { Text("Apply") }
        }
    }
    if (showPicker) {
        ColorPickerDialog(
            initial = color,
            title = "🎨 Custom partition wall colour",
            onPick = { color = it; showPicker = false },
            onDismiss = { showPicker = false }
        )
    }
}

@Composable
private fun LabelEditSheet(
    label: PlanLabel,
    unit: LengthUnit,
    onApply: (PlanLabel) -> Unit,
    onDelete: () -> Unit
) {
    var text by remember(label.id) { mutableStateOf(label.text) }
    var fontSize by remember(label.id) { mutableStateOf(label.fontSize) }
    var color by remember(label.id) { mutableStateOf(label.color) }
    var showPicker by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val sizes = listOf(10f, 12f, 14f, 18f, 22f, 28f, 36f)
    val palette = listOf(
        0xFF1F2A3C.toInt(), 0xFF3B6BFF.toInt(), 0xFFD32F2F.toInt(),
        0xFF2E7D32.toInt(), 0xFFEF6C00.toInt(), 0xFF6A1B9A.toInt(), 0xFF00838F.toInt()
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 20.dp)
            .imePadding()
            .verticalScroll(rememberScrollState())
    ) {
        Text("🏷️ Text label", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(
            "Floor ${label.floor + 1} • at ${formatLen(label.x, unit)}, ${formatLen(label.y, unit)}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = text,
            onValueChange = { text = it; error = null },
            label = { Text("Label text") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Text("Font size", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            sizes.forEach { s ->
                FilterChip(selected = fontSize == s, onClick = { fontSize = s }, label = { Text("${s.toInt()}") })
            }
        }
        Text("Colour", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            palette.forEach { c -> Swatch(color = c, selected = color == c, onClick = { color = c }) }
            FilterChip(selected = false, onClick = { showPicker = true }, label = { Text("🎨 Custom") })
        }
        if (error != null) {
            Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(vertical = 4.dp))
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onDelete, modifier = Modifier.weight(1f)) { Text("🗑 Delete") }
            Button(
                onClick = {
                    val t = text.trim()
                    if (t.isEmpty()) error = "Label text cannot be empty"
                    else onApply(label.copy(text = t.take(80), fontSize = fontSize, color = color))
                },
                modifier = Modifier.weight(1f)
            ) { Text("Apply") }
        }
    }
    if (showPicker) {
        ColorPickerDialog(
            initial = color,
            title = "🎨 Custom label colour",
            onPick = { color = it; showPicker = false },
            onDismiss = { showPicker = false }
        )
    }
}

@Composable
private fun TraceImageSheet(
    project: Project,
    activeFloor: Int,
    unit: LengthUnit,
    onApply: (Project, String?) -> Unit,
    onReplace: () -> Unit,
    onRemove: () -> Unit,
    onClose: () -> Unit
) {
    val key = project.tracePath
    val aspect = remember(key) { project.traceH / project.traceW.coerceAtLeast(1f) }
    var opacity by remember(key) { mutableFloatStateOf(project.traceOpacity) }
    var widthCm by remember(key) { mutableFloatStateOf(project.traceW) }
    var posX by remember(key) { mutableFloatStateOf(project.traceX) }
    var posY by remember(key) { mutableFloatStateOf(project.traceY) }

    fun push(newOpacity: Float = opacity, newW: Float = widthCm, newX: Float = posX, newY: Float = posY) {
        opacity = newOpacity.coerceIn(0.05f, 1f)
        widthCm = newW
        posX = newX
        posY = newY
        onApply(
            project.copy(
                traceOpacity = opacity,
                traceW = newW,
                traceH = (newW * aspect).coerceIn(20f, 6000f),
                traceX = newX,
                traceY = newY,
                traceFloor = activeFloor
            ),
            "trace"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 18.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("🧵 Trace image", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            TextButton(onClick = onClose) { Text("Done") }
        }
        Text(
            "An underlay picture on Floor ${activeFloor + 1} shown beneath rooms and walls, so you can trace a real floor plan. It stays on this device and is not included in PNG/PDF exports.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Text("Opacity: ${(opacity * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Slider(value = opacity, onValueChange = { push(newOpacity = it) }, valueRange = 0.05f..1f)
        Text("Width: ${formatLenShort(widthCm, unit)}  •  Height: ${formatLenShort(widthCm * aspect, unit)}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Slider(value = widthCm, onValueChange = { push(newW = it) }, valueRange = 100f..2000f)
        Text("Position X: ${formatLenShort(posX, unit)}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Slider(value = posX, onValueChange = { push(newX = it) }, valueRange = -1000f..3000f)
        Text("Position Y: ${formatLenShort(posY, unit)}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Slider(value = posY, onValueChange = { push(newY = it) }, valueRange = -1000f..3000f)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(selected = false, onClick = {
                val rs = project.rooms.filter { it.floor == activeFloor }
                if (rs.isNotEmpty()) {
                    val minX = rs.minOf { it.x }; val maxX = rs.maxOf { it.x + it.w }
                    val minY = rs.minOf { it.y }; val maxY = rs.maxOf { it.y + it.h }
                    val cx = (minX + maxX) / 2f; val cy = (minY + maxY) / 2f
                    push(newX = cx - widthCm / 2f, newY = cy - widthCm * aspect / 2f)
                }
            }, label = { Text("🎯 Center") })
            FilterChip(selected = false, onClick = {
                val rs = project.rooms.filter { it.floor == activeFloor }
                if (rs.isNotEmpty()) {
                    val minX = rs.minOf { it.x }; val maxX = rs.maxOf { it.x + it.w }
                    val minY = rs.minOf { it.y }; val maxY = rs.maxOf { it.y + it.h }
                    val w = (maxX - minX).coerceIn(100f, 2000f)
                    val h = w * aspect
                    push(newW = w, newX = minX, newY = (minY + maxY) / 2f - h / 2f)
                }
            }, label = { Text("📐 Fit to rooms") })
            FilterChip(selected = false, onClick = onReplace, label = { Text("🔁 Replace image") })
            FilterChip(selected = false, onClick = onRemove, label = { Text("🗑 Remove") })
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "Tip: pick a floor plan photo or scan, set opacity around 35–50%, resize it to match one known wall, then draw rooms on top with ✏️ Room.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EstimateSheet(
    project: Project,
    onPng: () -> Unit,
    onPdf: () -> Unit,
    onShare: () -> Unit
) {
    val rows = remember(project) { Estimate.rows(project) }
    val total = remember(rows) { rows.sumOf { it.amount.toDouble() }.toFloat() }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("💰 Cost estimate (BOQ)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text(Estimate.money(total), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
        Text(
            "Indicative Indian market rates for flooring, paint, partitions, doors/windows and furniture — calculated offline. Planning estimate only, not a quotation; actual prices vary by city, brand and finish.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        if (rows.isEmpty()) {
            Text(
                "Add rooms and furniture to the plan and the estimate appears here automatically.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            rows.groupBy { it.group }.forEach { (group, list) ->
                Spacer(Modifier.height(6.dp))
                Text(
                    group.uppercase(java.util.Locale.ROOT),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                list.forEach { r ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(r.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(r.detail, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(Estimate.money(r.amount), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Estimated total (indicative)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        Estimate.money(total),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedButton(onClick = onPng, modifier = Modifier.weight(1f), contentPadding = PaddingValues(4.dp)) { Text("🖼 PNG", maxLines = 1) }
            OutlinedButton(onClick = onPdf, modifier = Modifier.weight(1f), contentPadding = PaddingValues(4.dp)) { Text("📄 PDF", maxLines = 1) }
            OutlinedButton(onClick = onShare, modifier = Modifier.weight(1f), contentPadding = PaddingValues(4.dp)) { Text("📤 Share", maxLines = 1) }
        }
        Text(
            "PNG saves to Pictures/Chettriz Smart AI Floor Planner • PDF to Downloads/Chettriz Smart AI Floor Planner • all free, no watermark.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}
