package com.smartaifloorplanner.app.ui

import android.graphics.BitmapFactory
import android.graphics.Paint as APaint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.graphics.Path
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import com.smartaifloorplanner.app.data.Catalog
import com.smartaifloorplanner.app.data.CatalogItem
import com.smartaifloorplanner.app.data.DimensionLine
import com.smartaifloorplanner.app.data.Finishes
import com.smartaifloorplanner.app.data.LengthUnit
import com.smartaifloorplanner.app.data.Opening
import com.smartaifloorplanner.app.data.Partition
import com.smartaifloorplanner.app.data.PlanLabel
import com.smartaifloorplanner.app.data.PlacedItem
import com.smartaifloorplanner.app.data.Project
import com.smartaifloorplanner.app.data.Room
import com.smartaifloorplanner.app.data.bounds
import com.smartaifloorplanner.app.data.bulgeToward
import com.smartaifloorplanner.app.data.clampPos
import com.smartaifloorplanner.app.data.curveLength
import com.smartaifloorplanner.app.data.curveMidpoint
import com.smartaifloorplanner.app.data.curvePoints
import com.smartaifloorplanner.app.data.formatArea
import com.smartaifloorplanner.app.data.formatLenShort
import com.smartaifloorplanner.app.data.hitTestDimension
import com.smartaifloorplanner.app.data.hitTestLabel
import com.smartaifloorplanner.app.data.hitTestOpening
import com.smartaifloorplanner.app.data.hitTestPartition
import com.smartaifloorplanner.app.data.hitTestRoomHandle
import com.smartaifloorplanner.app.data.nearestWallAnywhere
import com.smartaifloorplanner.app.data.openingEndpoints
import com.smartaifloorplanner.app.data.resizeRoom
import com.smartaifloorplanner.app.data.roomOf
import com.smartaifloorplanner.app.data.wallPoint
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round
import kotlin.math.roundToInt
import kotlin.math.sin
import java.io.File

enum class EditorMode { Select, Room, Wall, Label, Dimension, Measure }

/** Live 2D plan viewport: world (cm) -> screen pixels via `originInWindow + offset + world * scale`. */
data class PlanViewport(
    val scale: Float,
    val offset: Offset,
    val size: IntSize,
    val originInWindow: Offset
) {
    fun toWindow(worldX: Float, worldY: Float): Offset =
        Offset(originInWindow.x + offset.x + worldX * scale, originInWindow.y + offset.y + worldY * scale)

    fun toWorld(window: Offset): Offset =
        Offset((window.x - originInWindow.x - offset.x) / scale, (window.y - originInWindow.y - offset.y) / scale)
}

private data class OpeningDrag(val opening: Opening, val room: Room, val wall: Int)
private data class OpeningPlacement(val room: Room, val wall: Int, val pos: Float)
private data class PartitionDrag(val partition: Partition, val endpoint: Int, val startWorld: Offset)
private data class PartitionBendDrag(val partition: Partition)
private data class DimensionDrag(val dimension: DimensionLine, val startWorld: Offset, val endpoint: Int)
private data class LabelDrag(val label: PlanLabel, val startWorld: Offset)
private data class OpeningResizeDrag(val opening: Opening, val room: Room, val end: Int)
private data class ItemResizeDrag(val item: PlacedItem, val sx: Float, val sy: Float)
private data class ItemRotateDrag(val item: PlacedItem, val startAngle: Float)

private fun itemToWorld(item: PlacedItem, lx: Float, ly: Float): Offset {
    val rad = Math.toRadians(item.rotation.toDouble())
    val c = cos(rad).toFloat()
    val s = sin(rad).toFloat()
    return Offset(item.x + lx * c - ly * s, item.y + lx * s + ly * c)
}

private fun worldToItem(item: PlacedItem, world: Offset): Offset {
    val dx = world.x - item.x
    val dy = world.y - item.y
    val a = Math.toRadians((-item.rotation).toDouble())
    val c = cos(a).toFloat()
    val s = sin(a).toFloat()
    return Offset(dx * c - dy * s, dx * s + dy * c)
}

@Composable
fun PlanCanvas(
    project: Project,
    unit: LengthUnit,
    activeFloor: Int,
    mode: EditorMode,
    pendingOpening: CatalogItem?,
    selectedItemId: String?,
    selectedRoomId: String?,
    selectedOpeningId: String?,
    selectedPartitionId: String?,
    selectedLabelId: String?,
    selectedDimensionId: String?,
    onSelectItem: (String?) -> Unit,
    onSelectRoom: (String?) -> Unit,
    onSelectOpening: (String?) -> Unit,
    onSelectPartition: (String?) -> Unit,
    onSelectLabel: (String?) -> Unit,
    onSelectDimension: (String?) -> Unit,
    onAddRoom: (Room) -> Unit,
    onMoveItem: (String, Float, Float) -> Unit,
    onResizeItem: (String, Float, Float, Float, Float) -> Unit,
    onRotateItem: (String, Float) -> Unit,
    onMoveRoom: (String, Float, Float) -> Unit,
    onResizeRoom: (String, Room) -> Unit,
    onMoveOpening: (String, Int, Float) -> Unit,
    onResizeOpening: (String, Float, Float) -> Unit,
    onPlaceOpening: (String, Int, Float) -> Unit,
    onAddPartition: (Partition) -> Unit,
    onMovePartition: (String, Float, Float, Float, Float) -> Unit,
    onBendPartition: (String, Float) -> Unit,
    onAddLabel: (PlanLabel) -> Unit,
    onMoveLabel: (String, Float, Float) -> Unit,
    onAddDimension: (DimensionLine) -> Unit,
    onMoveDimension: (String, Float, Float, Float, Float) -> Unit,
    modifier: Modifier = Modifier,
    fitKey: Any? = null,
    onInteract: () -> Unit = {},
    onViewport: (PlanViewport) -> Unit = {}
) {
    val density = LocalDensity.current
    val appContext = LocalContext.current.applicationContext
    val traceBitmap = remember(project.tracePath) {
        project.tracePath?.let { name ->
            runCatching {
                val file = File(appContext.filesDir, name)
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(file.absolutePath, bounds)
                var sample = 1
                while (bounds.outWidth / sample > 2048 || bounds.outHeight / sample > 2048) sample *= 2
                val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                BitmapFactory.decodeFile(file.absolutePath, opts)?.asImageBitmap()
            }.getOrNull()
        }
    }
    fun sp(v: Float): Float = with(density) { v.sp.toPx() }
    var scale by remember { mutableFloatStateOf(1.4f) } // pixels per cm
    var offset by remember { mutableStateOf(Offset.Zero) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var fittedSig by remember { mutableStateOf<String?>(null) }
    var preview by remember { mutableStateOf<Rect?>(null) }
    var placementPreview by remember { mutableStateOf<OpeningPlacement?>(null) }
    var wallPreview by remember { mutableStateOf<Pair<Offset, Offset>?>(null) }
    var measureA by remember { mutableStateOf<Offset?>(null) }
    var measureB by remember { mutableStateOf<Offset?>(null) }
    var dimA by remember { mutableStateOf<Offset?>(null) }
    var dimB by remember { mutableStateOf<Offset?>(null) }

    val curProject by rememberUpdatedState(project)
    val curUnit by rememberUpdatedState(unit)
    val curFloor by rememberUpdatedState(activeFloor)
    val curMode by rememberUpdatedState(mode)
    val curPending by rememberUpdatedState(pendingOpening)
    val curSelectedItem by rememberUpdatedState(selectedItemId)
    val curSelectedRoom by rememberUpdatedState(selectedRoomId)
    val curSelectedOpening by rememberUpdatedState(selectedOpeningId)
    val curSelectedPartition by rememberUpdatedState(selectedPartitionId)
    val curSelectedLabel by rememberUpdatedState(selectedLabelId)
    val curSelectedDimension by rememberUpdatedState(selectedDimensionId)
    val curOnSelectItem by rememberUpdatedState(onSelectItem)
    val curOnSelectRoom by rememberUpdatedState(onSelectRoom)
    val curOnSelectOpening by rememberUpdatedState(onSelectOpening)
    val curOnSelectPartition by rememberUpdatedState(onSelectPartition)
    val curOnSelectLabel by rememberUpdatedState(onSelectLabel)
    val curOnSelectDimension by rememberUpdatedState(onSelectDimension)
    val curOnAddRoom by rememberUpdatedState(onAddRoom)
    val curOnMoveItem by rememberUpdatedState(onMoveItem)
    val curOnResizeItem by rememberUpdatedState(onResizeItem)
    val curOnRotateItem by rememberUpdatedState(onRotateItem)
    val curOnMoveRoom by rememberUpdatedState(onMoveRoom)
    val curOnResizeRoom by rememberUpdatedState(onResizeRoom)
    val curOnMoveOpening by rememberUpdatedState(onMoveOpening)
    val curOnResizeOpening by rememberUpdatedState(onResizeOpening)
    val curOnPlaceOpening by rememberUpdatedState(onPlaceOpening)
    val curOnAddPartition by rememberUpdatedState(onAddPartition)
    val curOnMovePartition by rememberUpdatedState(onMovePartition)
    val curOnBendPartition by rememberUpdatedState(onBendPartition)
    val curOnAddLabel by rememberUpdatedState(onAddLabel)
    val curOnMoveLabel by rememberUpdatedState(onMoveLabel)
    val curOnAddDimension by rememberUpdatedState(onAddDimension)
    val curOnMoveDimension by rememberUpdatedState(onMoveDimension)
    val curOnInteract by rememberUpdatedState(onInteract)

    val fitSignature = "$activeFloor|$fitKey"
    LaunchedEffect(canvasSize, fitSignature) {
        if (canvasSize.width > 0 && canvasSize.height > 0 && fittedSig != fitSignature) {
            fittedSig = fitSignature
            val b = project.bounds(activeFloor) ?: project.bounds()
            if (b != null) {
                val bw = max(60f, b[2] - b[0] + 160f)
                val bh = max(60f, b[3] - b[1] + 160f)
                val s = min(canvasSize.width / bw, canvasSize.height / bh).coerceIn(0.25f, 2.6f)
                scale = s
                offset = Offset(
                    canvasSize.width / 2f - ((b[0] + b[2]) / 2f) * s,
                    canvasSize.height / 2f - ((b[1] + b[3]) / 2f) * s
                )
            } else {
                scale = 1.4f
                offset = Offset(canvasSize.width / 2f - 250f * scale, canvasSize.height / 2f - 200f * scale)
            }
        }
    }

    LaunchedEffect(mode) {
        if (mode != EditorMode.Measure) {
            measureA = null
            measureB = null
        }
        dimA = null
        dimB = null
    }

    LaunchedEffect(activeFloor) {
        measureA = null
        measureB = null
        dimA = null
        dimB = null
        wallPreview = null
        placementPreview = null
    }

    var originInWindow by remember { mutableStateOf(Offset.Zero) }
    val curOnViewport by rememberUpdatedState(onViewport)
    LaunchedEffect(scale, offset, canvasSize, originInWindow) {
        if (canvasSize.width > 0 && canvasSize.height > 0) {
            curOnViewport(PlanViewport(scale, offset, canvasSize, originInWindow))
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF2F5FA))
            .onSizeChanged { canvasSize = it }
            .onGloballyPositioned { originInWindow = it.positionInWindow() }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val p0 = curProject
                    val sc0 = scale
                    val off0 = offset
                    val floor = curFloor
                    val downWorld = Offset((down.position.x - off0.x) / sc0, (down.position.y - off0.y) / sc0)
                    val pending = curPending

                    var dragItemId: String? = null
                    var dragOpening: OpeningDrag? = null
                    var dragRoomId: String? = null
                    var dragRoomStartWorld: Offset? = null
                    var dragRoomAnchor: Room? = null
                    var resizeRoomId: String? = null
                    var resizeHandle = 0
                    var resizeAnchor: Room? = null
                    var resizeItemDrag: ItemResizeDrag? = null
                    var rotateItemDrag: ItemRotateDrag? = null
                    var resizeOpeningDrag: OpeningResizeDrag? = null
                    var dragPartition: PartitionDrag? = null
                    var dragPartitionBend: PartitionBendDrag? = null
                    var dragLabel: LabelDrag? = null
                    var dragDimension: DimensionDrag? = null
                    var roomStart: Offset? = null
                    var roomEnd: Offset? = null
                    var wallStartW: Offset? = null
                    var wallEndW: Offset? = null
                    var labelDown: Offset? = null
                    var placing: Boolean = false

                    val modeNow = curMode
                    if (pending != null && modeNow == EditorMode.Select) {
                        // placing a door/window onto a wall
                        placing = true
                        val tol = max(35f, 46f / sc0)
                        val near = p0.nearestWallAnywhere(downWorld.x, downWorld.y, tol, floor)
                        if (near != null) {
                            val (room, wall, pos) = near
                            placementPreview = OpeningPlacement(
                                room, wall, clampPos(room, wall, pending.w, pos)
                            )
                        } else placementPreview = null
                    } else when (modeNow) {
                        EditorMode.Select -> {
                            val selRoom = p0.rooms.firstOrNull { it.id == curSelectedRoom && it.floor == floor }
                            val selItem = p0.items.firstOrNull { it.id == curSelectedItem && it.floor == floor }
                            val selOpening = p0.openings.firstOrNull { it.id == curSelectedOpening }
                            val selOpeningRoom = selOpening?.let { p0.roomOf(it) }
                            val selPart = p0.partitions.firstOrNull { it.id == curSelectedPartition && it.floor == floor }
                            val selDim = p0.dimensions.firstOrNull { it.id == curSelectedDimension && it.floor == floor }
                            val handleTol = max(12f, 22f / sc0)
                            val partEndTol = max(14f, 26f / sc0)
                            var handled = false

                            // 1) handles of the selected item: 4 corner resize handles + rotation handle
                            if (selItem != null) {
                                val rotOff = 28f * density.density / sc0
                                val rotHandle = itemToWorld(selItem, 0f, -(selItem.d / 2f + rotOff))
                                if (hypot((downWorld.x - rotHandle.x).toDouble(), (downWorld.y - rotHandle.y).toDouble()) <= handleTol) {
                                    val angle = Math.toDegrees(atan2((downWorld.y - selItem.y).toDouble(), (downWorld.x - selItem.x).toDouble())).toFloat()
                                    rotateItemDrag = ItemRotateDrag(selItem, angle)
                                    handled = true
                                } else {
                                    for ((sx, sy) in listOf(1f to 1f, -1f to 1f, 1f to -1f, -1f to -1f)) {
                                        val hw = itemToWorld(selItem, sx * selItem.w / 2f, sy * selItem.d / 2f)
                                        if (hypot((downWorld.x - hw.x).toDouble(), (downWorld.y - hw.y).toDouble()) <= handleTol) {
                                            resizeItemDrag = ItemResizeDrag(selItem, sx, sy)
                                            handled = true
                                            break
                                        }
                                    }
                                }
                                if (handled) curOnInteract()
                            }

                            // 2) endpoint handles of selected door/window (resize width)
                            if (!handled && selOpening != null && selOpeningRoom != null && selOpeningRoom.floor == floor) {
                                val e = openingEndpoints(selOpeningRoom, selOpening)
                                val d1 = hypot((downWorld.x - e[0]).toDouble(), (downWorld.y - e[1]).toDouble())
                                val d2 = hypot((downWorld.x - e[2]).toDouble(), (downWorld.y - e[3]).toDouble())
                                if (d1 <= handleTol || d2 <= handleTol) {
                                    resizeOpeningDrag = OpeningResizeDrag(selOpening, selOpeningRoom, if (d1 <= d2) 1 else 2)
                                    handled = true
                                    curOnInteract()
                                }
                            }

                            // 3) endpoint handles of the selected partition wall
                            if (!handled && selPart != null) {
                                val d1 = hypot((downWorld.x - selPart.x1).toDouble(), (downWorld.y - selPart.y1).toDouble())
                                val d2 = hypot((downWorld.x - selPart.x2).toDouble(), (downWorld.y - selPart.y2).toDouble())
                                if (d1 <= partEndTol || d2 <= partEndTol) {
                                    dragPartition = PartitionDrag(selPart, if (d1 <= d2) 1 else 2, downWorld)
                                    handled = true
                                    curOnInteract()
                                }
                            }

                            // 3b) bend handle at the selected partition's curve midpoint
                            if (!handled && selPart != null) {
                                val mid = selPart.curveMidpoint()
                                val dMid = hypot((downWorld.x - mid.first).toDouble(), (downWorld.y - mid.second).toDouble())
                                if (dMid <= partEndTol) {
                                    dragPartitionBend = PartitionBendDrag(selPart)
                                    handled = true
                                    curOnInteract()
                                }
                            }

                            // 3c) endpoint handles of the selected dimension line
                            if (!handled && selDim != null) {
                                val d1 = hypot((downWorld.x - selDim.x1).toDouble(), (downWorld.y - selDim.y1).toDouble())
                                val d2 = hypot((downWorld.x - selDim.x2).toDouble(), (downWorld.y - selDim.y2).toDouble())
                                if (d1 <= handleTol || d2 <= handleTol) {
                                    dragDimension = DimensionDrag(selDim, downWorld, if (d1 <= d2) 1 else 2)
                                    handled = true
                                    curOnInteract()
                                }
                            }

                            // 4) corner / edge handles of any room on the floor (works on first touch)
                            if (!handled) {
                                var bestRoom: Room? = null
                                var bestCode = 0
                                var bestDist = Float.MAX_VALUE
                                for (r in p0.rooms) {
                                    if (r.floor != floor) continue
                                    val tol = if (r.id == curSelectedRoom) max(14f, 24f / sc0) else max(8f, 14f / sc0)
                                    val pts = listOf(
                                        5 to (r.x to r.y), 10 to (r.x + r.w to r.y),
                                        9 to (r.x to r.y + r.h), 12 to (r.x + r.w to r.y + r.h),
                                        1 to (r.x to r.cy), 2 to (r.x + r.w to r.cy),
                                        4 to (r.cx to r.y), 8 to (r.cx to r.y + r.h)
                                    )
                                    for ((code, pt) in pts) {
                                        val d = hypot((downWorld.x - pt.first).toDouble(), (downWorld.y - pt.second).toDouble()).toFloat()
                                        if (d <= tol && d < bestDist) {
                                            bestDist = d; bestRoom = r; bestCode = code
                                        }
                                    }
                                }
                                if (bestRoom != null) {
                                    curOnSelectRoom(bestRoom.id)
                                    curOnSelectItem(null); curOnSelectOpening(null); curOnSelectPartition(null); curOnSelectLabel(null); curOnSelectDimension(null)
                                    resizeRoomId = bestRoom.id
                                    resizeHandle = bestCode
                                    resizeAnchor = bestRoom
                                    handled = true
                                    curOnInteract()
                                }
                            }

                            if (!handled) {
                                val openTol = p0.wallThickness / 2f + max(16f, 26f / sc0)
                                val hitOpening = p0.hitTestOpening(downWorld.x, downWorld.y, openTol, floor)
                                if (hitOpening != null) {
                                    val room = p0.roomOf(hitOpening)
                                    curOnSelectOpening(hitOpening.id)
                                    curOnSelectItem(null); curOnSelectRoom(null); curOnSelectPartition(null); curOnSelectLabel(null); curOnSelectDimension(null)
                                    if (room != null) dragOpening = OpeningDrag(hitOpening, room, hitOpening.wall)
                                    handled = true
                                }
                            }
                            if (!handled) {
                                val item = hitTestItem(p0, downWorld, floor)
                                if (item != null) {
                                    dragItemId = item.id
                                    curOnSelectItem(item.id)
                                    curOnSelectRoom(null); curOnSelectOpening(null); curOnSelectPartition(null); curOnSelectLabel(null); curOnSelectDimension(null)
                                    curOnInteract()
                                    handled = true
                                }
                            }
                            if (!handled) {
                                val part = p0.hitTestPartition(downWorld.x, downWorld.y, max(8f, 14f / sc0), floor)
                                if (part != null) {
                                    curOnSelectPartition(part.id)
                                    curOnSelectItem(null); curOnSelectRoom(null); curOnSelectOpening(null); curOnSelectLabel(null); curOnSelectDimension(null)
                                    dragPartition = PartitionDrag(part, 0, downWorld)
                                    handled = true
                                }
                            }
                            if (!handled) {
                                val label = p0.hitTestLabel(downWorld.x, downWorld.y, max(18f, 32f / sc0), floor)
                                if (label != null) {
                                    curOnSelectLabel(label.id)
                                    curOnSelectItem(null); curOnSelectRoom(null); curOnSelectOpening(null); curOnSelectPartition(null); curOnSelectDimension(null)
                                    dragLabel = LabelDrag(label, downWorld)
                                    handled = true
                                }
                            }
                            if (!handled) {
                                val dim = p0.hitTestDimension(downWorld.x, downWorld.y, max(10f, 18f / sc0), floor)
                                if (dim != null) {
                                    curOnSelectDimension(dim.id)
                                    curOnSelectItem(null); curOnSelectRoom(null); curOnSelectOpening(null); curOnSelectPartition(null); curOnSelectLabel(null)
                                    dragDimension = DimensionDrag(dim, downWorld, 0)
                                    handled = true
                                }
                            }
                            if (!handled) {
                                val room = p0.rooms.lastOrNull {
                                    it.floor == floor &&
                                        downWorld.x >= it.x && downWorld.x <= it.x + it.w &&
                                        downWorld.y >= it.y && downWorld.y <= it.y + it.h
                                }
                                if (room != null) {
                                    curOnSelectRoom(room.id)
                                    curOnSelectItem(null); curOnSelectOpening(null); curOnSelectPartition(null); curOnSelectLabel(null); curOnSelectDimension(null)
                                    dragRoomId = room.id
                                    dragRoomStartWorld = downWorld
                                    dragRoomAnchor = room
                                    curOnInteract()
                                } else {
                                    curOnSelectItem(null); curOnSelectRoom(null); curOnSelectOpening(null); curOnSelectPartition(null); curOnSelectLabel(null); curOnSelectDimension(null)
                                }
                            }
                        }
                        EditorMode.Room -> {
                            roomStart = downWorld
                            roomEnd = downWorld
                        }
                        EditorMode.Wall -> {
                            measureA = null
                            measureB = null
                            val s = Offset(snap5(downWorld.x), snap5(downWorld.y))
                            wallStartW = s
                            wallEndW = s
                            wallPreview = s to s
                        }
                        EditorMode.Label -> {
                            measureA = null
                            measureB = null
                            labelDown = downWorld
                        }
                        EditorMode.Dimension -> {
                            measureA = null
                            measureB = null
                            val s = Offset(snap5(downWorld.x), snap5(downWorld.y))
                            dimA = s
                            dimB = s
                        }
                        EditorMode.Measure -> {
                            val s = Offset(snap5(downWorld.x), snap5(downWorld.y))
                            measureA = s
                            measureB = s
                        }
                    }

                    while (true) {
                        val event = awaitPointerEvent()
                        val pressed = event.changes.filter { it.pressed }
                        if (pressed.isEmpty()) break

                        if (pressed.size >= 2) {
                            val zoom = event.calculateZoom()
                            val pan = event.calculatePan()
                            val centroid = event.calculateCentroid(useCurrent = false)
                            if (zoom != 1f || pan != Offset.Zero) {
                                val oldScale = scale
                                val newScale = (oldScale * zoom).coerceIn(0.2f, 5f)
                                val factor = newScale / oldScale
                                offset = Offset(
                                    centroid.x + (offset.x - centroid.x) * factor + pan.x,
                                    centroid.y + (offset.y - centroid.y) * factor + pan.y
                                )
                                scale = newScale
                            }
                            dragItemId = null
                            dragOpening = null
                            dragRoomId = null
                            resizeRoomId = null
                            resizeItemDrag = null
                            rotateItemDrag = null
                            resizeOpeningDrag = null
                            dragPartition = null
                            dragPartitionBend = null
                            dragLabel = null
                            dragDimension = null
                            dimA = null
                            dimB = null
                            roomStart = null
                            roomEnd = null
                            preview = null
                            placementPreview = null
                            placing = false
                            wallStartW = null
                            wallEndW = null
                            wallPreview = null
                            labelDown = null
                            measureA = null
                            measureB = null
                            event.changes.forEach { it.consume() }
                        } else {
                            val change = pressed[0]
                            val pos = change.position
                            val world = Offset((pos.x - offset.x) / scale, (pos.y - offset.y) / scale)
                            if (placing && pending != null) {
                                val tol = max(35f, 46f / scale)
                                val cur = curProject
                                val near = cur.nearestWallAnywhere(world.x, world.y, tol, floor)
                                placementPreview = if (near != null) {
                                    val (room, wall, p) = near
                                    OpeningPlacement(room, wall, clampPos(room, wall, pending.w, p))
                                } else null
                                change.consume()
                            } else if (dragItemId != null) {
                                val sx = round(world.x / 5f) * 5f
                                val sy = round(world.y / 5f) * 5f
                                curOnMoveItem(dragItemId, sx, sy)
                                change.consume()
                            } else if (resizeItemDrag != null) {
                                val d = resizeItemDrag!!
                                val it0 = d.item
                                val lp = worldToItem(it0, world)
                                val fixedX = -d.sx * it0.w / 2f
                                val fixedY = -d.sy * it0.d / 2f
                                val rawW = if (d.sx > 0) lp.x - fixedX else fixedX - lp.x
                                val rawD = if (d.sy > 0) lp.y - fixedY else fixedY - lp.y
                                val newW = max(10f, round(rawW / 5f) * 5f)
                                val newD = max(10f, round(rawD / 5f) * 5f)
                                val cxLocal = fixedX + d.sx * newW / 2f
                                val cyLocal = fixedY + d.sy * newD / 2f
                                val cw = itemToWorld(it0, cxLocal, cyLocal)
                                curOnResizeItem(it0.id, cw.x, cw.y, newW, newD)
                                change.consume()
                            } else if (rotateItemDrag != null) {
                                val d = rotateItemDrag!!
                                val ang = Math.toDegrees(atan2((world.y - d.item.y).toDouble(), (world.x - d.item.x).toDouble())).toFloat()
                                var rot = d.item.rotation + (ang - d.startAngle)
                                rot = ((round(rot / 5f) * 5f) % 360f + 360f) % 360f
                                curOnRotateItem(d.item.id, rot)
                                change.consume()
                            } else if (resizeOpeningDrag != null) {
                                val d = resizeOpeningDrag!!
                                val o = d.opening
                                val room = d.room
                                val horizontal = o.wall == 0 || o.wall == 2
                                val coord = if (horizontal) world.x - room.x else world.y - room.y
                                val len = room.wallLength(o.wall)
                                val startOld = o.pos - o.width / 2f
                                val endOld = o.pos + o.width / 2f
                                if (d.end == 1) {
                                    val ns = (round(coord / 5f) * 5f).coerceIn(0f, endOld - 30f)
                                    val nw = endOld - ns
                                    curOnResizeOpening(o.id, nw, (ns + endOld) / 2f)
                                } else {
                                    val ne = (round(coord / 5f) * 5f).coerceIn(startOld + 30f, len)
                                    val nw = ne - startOld
                                    curOnResizeOpening(o.id, nw, (startOld + ne) / 2f)
                                }
                                change.consume()
                            } else if (dragOpening != null) {
                                val d = dragOpening!!
                                val horizontal = d.wall == 0 || d.wall == 2
                                val raw = if (horizontal) world.x - d.room.x else world.y - d.room.y
                                val snapped = round(raw / 5f) * 5f
                                val clamped = clampPos(d.room, d.wall, d.opening.width, snapped)
                                curOnMoveOpening(d.opening.id, d.wall, clamped)
                                change.consume()
                            } else if (dragRoomId != null) {
                                val startW = dragRoomStartWorld!!
                                val dx = round((world.x - startW.x) / 5f) * 5f
                                val dy = round((world.y - startW.y) / 5f) * 5f
                                val origX = dragRoomAnchor?.x ?: 0f
                                val origY = dragRoomAnchor?.y ?: 0f
                                curOnMoveRoom(dragRoomId, origX + dx, origY + dy)
                                change.consume()
                            } else if (resizeRoomId != null) {
                                val base = resizeAnchor ?: return@awaitEachGesture
                                val newRoom = resizeRoom(base, resizeHandle, world.x, world.y)
                                curOnResizeRoom(resizeRoomId, newRoom)
                                change.consume()
                            } else if (dragPartition != null) {
                                val d = dragPartition!!
                                val p = d.partition
                                if (d.endpoint == 0) {
                                    val dx = round((world.x - d.startWorld.x) / 5f) * 5f
                                    val dy = round((world.y - d.startWorld.y) / 5f) * 5f
                                    curOnMovePartition(p.id, p.x1 + dx, p.y1 + dy, p.x2 + dx, p.y2 + dy)
                                } else {
                                    val ex = snap5(world.x)
                                    val ey = snap5(world.y)
                                    if (d.endpoint == 1) {
                                        if (hypot((ex - p.x2).toDouble(), (ey - p.y2).toDouble()) >= 10.0) {
                                            curOnMovePartition(p.id, ex, ey, p.x2, p.y2)
                                        }
                                    } else {
                                        if (hypot((ex - p.x1).toDouble(), (ey - p.y1).toDouble()) >= 10.0) {
                                            curOnMovePartition(p.id, p.x1, p.y1, ex, ey)
                                        }
                                    }
                                }
                                change.consume()
                            } else if (dragPartitionBend != null) {
                                val d = dragPartitionBend!!
                                curOnBendPartition(d.partition.id, round(d.partition.bulgeToward(world.x, world.y) / 5f) * 5f)
                                change.consume()
                            } else if (dragLabel != null) {
                                val d = dragLabel!!
                                val dx = round((world.x - d.startWorld.x) / 5f) * 5f
                                val dy = round((world.y - d.startWorld.y) / 5f) * 5f
                                curOnMoveLabel(d.label.id, d.label.x + dx, d.label.y + dy)
                                change.consume()
                            } else if (dragDimension != null) {
                                val d = dragDimension!!
                                val dm = d.dimension
                                if (d.endpoint == 0) {
                                    val dx = round((world.x - d.startWorld.x) / 5f) * 5f
                                    val dy = round((world.y - d.startWorld.y) / 5f) * 5f
                                    curOnMoveDimension(dm.id, dm.x1 + dx, dm.y1 + dy, dm.x2 + dx, dm.y2 + dy)
                                } else if (d.endpoint == 1) {
                                    curOnMoveDimension(dm.id, snap5(world.x), snap5(world.y), dm.x2, dm.y2)
                                } else {
                                    curOnMoveDimension(dm.id, dm.x1, dm.y1, snap5(world.x), snap5(world.y))
                                }
                                change.consume()
                            } else if (dimA != null) {
                                dimB = Offset(snap5(world.x), snap5(world.y))
                                change.consume()
                            } else if (roomStart != null) {
                                roomEnd = world
                                preview = Rect(
                                    min(roomStart!!.x, world.x),
                                    min(roomStart!!.y, world.y),
                                    max(roomStart!!.x, world.x),
                                    max(roomStart!!.y, world.y)
                                )
                                change.consume()
                            } else if (wallStartW != null) {
                                val end = snapWallEnd(wallStartW!!, world)
                                wallEndW = end
                                wallPreview = wallStartW to end
                                change.consume()
                            } else if (labelDown != null) {
                                if (hypot((world.x - labelDown!!.x).toDouble(), (world.y - labelDown!!.y).toDouble()) > 12.0) {
                                    labelDown = null
                                }
                                change.consume()
                            } else if (measureA != null) {
                                measureB = Offset(snap5(world.x), snap5(world.y))
                                change.consume()
                            } else {
                                val pan = change.positionChange()
                                if (pan != Offset.Zero) {
                                    offset += pan
                                    change.consume()
                                }
                            }
                        }
                    }

                    preview = null
                    if (placing) {
                        val pp = placementPreview
                        placementPreview = null
                        if (pp != null && pending != null) {
                            curOnPlaceOpening(pp.room.id, pp.wall, pp.pos)
                        }
                    }
                    if (modeNow == EditorMode.Room) {
                        val start = roomStart
                        val end = roomEnd
                        if (start != null && end != null) {
                            val left = min(start.x, end.x)
                            val top = min(start.y, end.y)
                            val w = abs(end.x - start.x)
                            val h = abs(end.y - start.y)
                            if (w >= 60f && h >= 60f) {
                                val snap = 5f
                                val nx = round(left / snap) * snap
                                val ny = round(top / snap) * snap
                                val nw = max(60f, round(w / snap) * snap)
                                val nh = max(60f, round(h / snap) * snap)
                                val countOnFloor = curProject.rooms.count { it.floor == floor }
                                curOnAddRoom(
                                    Room(
                                        name = if (countOnFloor == 0) "Room 1" else "Room ${countOnFloor + 1}",
                                        x = nx, y = ny, w = nw, h = nh, floor = floor
                                    )
                                )
                            }
                        }
                    }
                    if (modeNow == EditorMode.Wall) {
                        val a = wallStartW
                        val b = wallEndW
                        wallStartW = null
                        wallEndW = null
                        wallPreview = null
                        if (a != null && b != null) {
                            val len = hypot((b.x - a.x).toDouble(), (b.y - a.y).toDouble())
                            if (len >= 20.0) {
                                curOnAddPartition(
                                    Partition(
                                        floor = floor,
                                        x1 = a.x, y1 = a.y, x2 = b.x, y2 = b.y,
                                        thickness = max(6f, curProject.wallThickness * 0.8f),
                                        height = curProject.wallHeight,
                                        color = 0xFF546E7A.toInt()
                                    )
                                )
                            }
                        }
                    }
                    if (modeNow == EditorMode.Label) {
                        val ld = labelDown
                        labelDown = null
                        if (ld != null) {
                            val x = round(ld.x / 5f) * 5f
                            val y = round(ld.y / 5f) * 5f
                            curOnAddLabel(PlanLabel(floor = floor, x = x, y = y, text = "Label"))
                        }
                    }
                    if (modeNow == EditorMode.Dimension) {
                        val a = dimA
                        val b = dimB
                        dimA = null
                        dimB = null
                        if (a != null && b != null && hypot((b.x - a.x).toDouble(), (b.y - a.y).toDouble()) >= 10.0) {
                            curOnAddDimension(DimensionLine(floor = floor, x1 = a.x, y1 = a.y, x2 = b.x, y2 = b.y))
                        }
                    }
                }
            }
    ) {
        val pxPerCm = scale
        val origin = offset
        val bg = Color(0xFFF2F5FA)
        val wallPx = (project.wallThickness * pxPerCm).coerceIn(4f, 34f)
        val floorRooms = project.rooms.filter { it.floor == activeFloor }
        val floorRoomIds = floorRooms.map { it.id }.toSet()

        // visible world rect
        val visLeft = (0f - origin.x) / pxPerCm
        val visTop = (0f - origin.y) / pxPerCm
        val visRight = (size.width - origin.x) / pxPerCm
        val visBottom = (size.height - origin.y) / pxPerCm

        // grid
        var grid = 50f
        while (grid * pxPerCm < 24f) grid *= 2f
        val gridColor = Color(0xFFE4E9F0)
        val gridColorMajor = Color(0xFFD5DCE6)
        var gx = floor(visLeft / grid) * grid
        while (gx <= visRight) {
            val major = abs(gx / (grid * 2f) - round(gx / (grid * 2f))) < 0.01f
            drawLine(
                color = if (major) gridColorMajor else gridColor,
                start = Offset(origin.x + gx * pxPerCm, 0f),
                end = Offset(origin.x + gx * pxPerCm, size.height),
                strokeWidth = if (major) 1.5f * density.density else 1f * density.density
            )
            gx += grid
        }
        var gy = floor(visTop / grid) * grid
        while (gy <= visBottom) {
            val major = abs(gy / (grid * 2f) - round(gy / (grid * 2f))) < 0.01f
            drawLine(
                color = if (major) gridColorMajor else gridColor,
                start = Offset(0f, origin.y + gy * pxPerCm),
                end = Offset(size.width, origin.y + gy * pxPerCm),
                strokeWidth = if (major) 1.5f * density.density else 1f * density.density
            )
            gy += grid
        }

        // optional tracing photo under the plan
        if (traceBitmap != null && project.traceFloor == activeFloor) {
            val tx = origin.x + project.traceX * pxPerCm
            val ty = origin.y + project.traceY * pxPerCm
            val tw = (project.traceW * pxPerCm).roundToInt().coerceAtLeast(1)
            val th = (project.traceH * pxPerCm).roundToInt().coerceAtLeast(1)
            drawImage(
                image = traceBitmap,
                dstOffset = IntOffset(tx.roundToInt(), ty.roundToInt()),
                dstSize = IntSize(tw, th),
                alpha = project.traceOpacity.coerceIn(0.05f, 1f),
                filterQuality = FilterQuality.Medium
            )
            drawRect(
                color = Color(0xFF3B6BFF).copy(alpha = 0.55f),
                topLeft = Offset(tx, ty),
                size = Size(tw.toFloat(), th.toFloat()),
                style = Stroke(width = 1.6f * density.density, pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f * density.density, 6f * density.density)))
            )
        }

        // rooms on the active floor
        floorRooms.forEach { room ->
            val left = origin.x + room.x * pxPerCm
            val top = origin.y + room.y * pxPerCm
            val w = room.w * pxPerCm
            val h = room.h * pxPerCm
            val selected = room.id == selectedRoomId
            drawRect(color = Color(room.floorColor), topLeft = Offset(left, top), size = Size(w, h))
            drawFloorFinish(room, left, top, w, h, pxPerCm, density.density)
            drawRect(
                color = if (selected) Color(0xFF3B6BFF) else Color(0xFF37474F),
                topLeft = Offset(left, top),
                size = Size(w, h),
                style = Stroke(width = wallPx)
            )
        }

        // openings cut into walls
        project.openings.forEach { o ->
            if (o.roomId !in floorRoomIds) return@forEach
            val room = project.roomOf(o) ?: return@forEach
            drawOpening(
                room = room, wall = o.wall, pos = o.pos, width = o.width, kind = o.kind,
                color = o.color, selected = o.id == selectedOpeningId,
                origin = origin, pxPerCm = pxPerCm, wallPx = wallPx, background = bg, ghost = false,
                flip = o.flip, hingeFlip = o.hingeFlip, unit = unit
            )
            if (o.id == selectedOpeningId) {
                val e = openingEndpoints(room, o)
                listOf(Offset(origin.x + e[0] * pxPerCm, origin.y + e[1] * pxPerCm),
                    Offset(origin.x + e[2] * pxPerCm, origin.y + e[3] * pxPerCm)).forEach { hp ->
                    val hs = 7f * density.density
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(hp.x - hs, hp.y - hs),
                        size = Size(hs * 2f, hs * 2f),
                        cornerRadius = CornerRadius(4f * density.density)
                    )
                    drawRoundRect(
                        color = Color(0xFF3B6BFF),
                        topLeft = Offset(hp.x - hs, hp.y - hs),
                        size = Size(hs * 2f, hs * 2f),
                        cornerRadius = CornerRadius(4f * density.density),
                        style = Stroke(width = 2.2f * density.density)
                    )
                }
            }
        }

        // CAD partition walls (curved walls use a sampled Bezier path)
        project.partitions.filter { it.floor == activeFloor }.forEach { p ->
            val selected = p.id == selectedPartitionId
            val tPx = (p.thickness * pxPerCm).coerceIn(3f * density.density, 40f * density.density)
            val pts = p.curvePoints(28)
            val path = Path()
            var i = 0
            while (i + 1 < pts.size) {
                val sx = origin.x + pts[i] * pxPerCm
                val sy = origin.y + pts[i + 1] * pxPerCm
                if (i == 0) path.moveTo(sx, sy) else path.lineTo(sx, sy)
                i += 2
            }
            if (selected) drawPath(path, Color(0xFF3B6BFF), style = Stroke(tPx + 4f * density.density, cap = StrokeCap.Round))
            drawPath(path, Color(p.color), style = Stroke(tPx, cap = StrokeCap.Round))
            drawPath(path, Color(0x5578909C), style = Stroke(tPx * 0.28f, cap = StrokeCap.Round))
            val end1 = Offset(origin.x + p.x1 * pxPerCm, origin.y + p.y1 * pxPerCm)
            val end2 = Offset(origin.x + p.x2 * pxPerCm, origin.y + p.y2 * pxPerCm)
            val midCurve = p.curveMidpoint()
            val mx = origin.x + midCurve.first * pxPerCm
            val my = origin.y + midCurve.second * pxPerCm
            val cdx = end2.x - end1.x
            val cdy = end2.y - end1.y
            val clen = hypot(cdx.toDouble(), cdy.toDouble()).toFloat()
            if (clen > 18f * density.density) {
                val nx = -cdy / clen
                val ny = cdx / clen
                val off = tPx / 2f + 12f * density.density
                val lx = (end1.x + end2.x) / 2f + nx * off
                val ly = (end1.y + end2.y) / 2f + ny * off
                val tag = formatLenShort(p.curveLength(), unit)
                val pPaint = APaint().apply {
                    color = if (selected) android.graphics.Color.rgb(59, 107, 255) else android.graphics.Color.rgb(69, 90, 100)
                    textSize = sp(9.5f)
                    isAntiAlias = true
                    typeface = Typeface.DEFAULT_BOLD
                    textAlign = APaint.Align.CENTER
                }
                val tw = pPaint.measureText(tag)
                val fm = pPaint.fontMetrics
                val th = fm.descent - fm.ascent
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.88f),
                    topLeft = Offset(lx - tw / 2f - 3f * density.density, ly - th / 2f - 1f * density.density),
                    size = Size(tw + 6f * density.density, th + 2f * density.density),
                    cornerRadius = CornerRadius(4f * density.density)
                )
                drawContext.canvas.nativeCanvas.drawText(tag, lx, ly - (fm.ascent + fm.descent) / 2f, pPaint)
            }
            if (selected) {
                listOf(end1, end2).forEach { pt ->
                    val hs = 10f * density.density
                    val tl = Offset(pt.x - hs / 2f, pt.y - hs / 2f)
                    drawRoundRect(
                        color = Color.White, topLeft = tl, size = Size(hs, hs),
                        cornerRadius = CornerRadius(3f * density.density)
                    )
                    drawRoundRect(
                        color = Color(0xFF3B6BFF), topLeft = tl, size = Size(hs, hs),
                        cornerRadius = CornerRadius(3f * density.density),
                        style = Stroke(width = 2f * density.density)
                    )
                }
                // bend handle at the curve midpoint — drag sideways to curve the wall
                drawCircle(Color.White, 7f * density.density, Offset(mx, my))
                drawCircle(Color(0xFF3B6BFF), 7f * density.density, Offset(mx, my), style = Stroke(width = 2.2f * density.density))
                drawCircle(Color(0xFF3B6BFF), 2.2f * density.density, Offset(mx, my))
            }
        }

        // placement ghost
        placementPreview?.let { pp ->
            val pending = pendingOpening
            if (pending != null) {
                drawOpening(
                    room = pp.room, wall = pp.wall, pos = pp.pos, width = pending.w,
                    kind = pending.openingKind, color = pending.defaultColor, selected = true,
                    origin = origin, pxPerCm = pxPerCm, wallPx = wallPx, background = bg, ghost = true
                )
            }
        }

        // room labels (drawn above openings)
        floorRooms.forEach { room ->
            val left = origin.x + room.x * pxPerCm
            val top = origin.y + room.y * pxPerCm
            val wallPad = wallPx / 2f + 6f
            val namePaint = APaint().apply {
                color = android.graphics.Color.argb(200, 35, 45, 60)
                textSize = sp(12f)
                isAntiAlias = true
                typeface = Typeface.DEFAULT_BOLD
            }
            drawContext.canvas.nativeCanvas.drawText(room.name, left + wallPad, top + wallPad + sp(16f), namePaint)
            val sizePaint = APaint().apply {
                color = android.graphics.Color.argb(150, 35, 45, 60)
                textSize = sp(10f)
                isAntiAlias = true
            }
            drawContext.canvas.nativeCanvas.drawText(
                "${formatLenShort(room.w, unit)} × ${formatLenShort(room.h, unit)}",
                left + wallPad, top + wallPad + sp(31f), sizePaint
            )
            val areaPaint = APaint().apply {
                color = android.graphics.Color.argb(130, 35, 45, 60)
                textSize = sp(9f)
                isAntiAlias = true
            }
            drawContext.canvas.nativeCanvas.drawText(
                formatArea(room.w * room.h / 10000f, unit),
                left + wallPad, top + wallPad + sp(44f), areaPaint
            )
        }

        // dimension lines for every room (selected room also gets resize handles)
        floorRooms.forEach { room ->
            val left = origin.x + room.x * pxPerCm
            val top = origin.y + room.y * pxPerCm
            val w = room.w * pxPerCm
            val h = room.h * pxPerCm
            val isSel = room.id == selectedRoomId
            val dimColor = if (isSel) Color(0xFF3B6BFF) else Color(0xB0546E7A)
            val dimStroke = if (isSel) 2f * density.density else 1.2f * density.density
            val dimOffset = sp(18f)
            // width dimension below room
            val by = top + h + dimOffset
            drawLine(dimColor, Offset(left, by), Offset(left + w, by), dimStroke)
            drawLine(dimColor, Offset(left, by - 5f * density.density), Offset(left, by + 5f * density.density), dimStroke)
            drawLine(dimColor, Offset(left + w, by - 5f * density.density), Offset(left + w, by + 5f * density.density), dimStroke)
            val dimPaint = APaint().apply {
                color = if (isSel) android.graphics.Color.rgb(59, 107, 255) else android.graphics.Color.rgb(84, 110, 122)
                textSize = sp(if (isSel) 11f else 10f)
                isAntiAlias = true
                typeface = Typeface.DEFAULT_BOLD
                textAlign = APaint.Align.CENTER
            }
            val wLabel = formatLenShort(room.w, unit)
            drawContext.canvas.nativeCanvas.drawText(wLabel, left + w / 2f, by - 6f * density.density, dimPaint)
            // height dimension on the right
            val rx = left + w + dimOffset
            drawLine(dimColor, Offset(rx, top), Offset(rx, top + h), dimStroke)
            drawLine(dimColor, Offset(rx - 5f * density.density, top), Offset(rx + 5f * density.density, top), dimStroke)
            drawLine(dimColor, Offset(rx - 5f * density.density, top + h), Offset(rx + 5f * density.density, top + h), dimStroke)
            val hLabel = formatLenShort(room.h, unit)
            drawContext.canvas.nativeCanvas.save()
            drawContext.canvas.nativeCanvas.translate(rx + 6f * density.density, top + h / 2f)
            drawContext.canvas.nativeCanvas.rotate(-90f)
            drawContext.canvas.nativeCanvas.drawText(hLabel, 0f, 0f, dimPaint)
            drawContext.canvas.nativeCanvas.restore()

            if (isSel) {
                // 8 handles
                val handles = listOf(
                    Offset(left, top), Offset(left + w / 2f, top), Offset(left + w, top),
                    Offset(left, top + h / 2f), Offset(left + w, top + h / 2f),
                    Offset(left, top + h), Offset(left + w / 2f, top + h), Offset(left + w, top + h)
                )
                val hs = 9f * density.density
                handles.forEach { p ->
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(p.x - hs / 2f, p.y - hs / 2f),
                        size = Size(hs, hs),
                        cornerRadius = CornerRadius(2.5f * density.density)
                    )
                    drawRoundRect(
                        color = dimColor,
                        topLeft = Offset(p.x - hs / 2f, p.y - hs / 2f),
                        size = Size(hs, hs),
                        cornerRadius = CornerRadius(2.5f * density.density),
                        style = Stroke(width = 2f * density.density)
                    )
                }
            }
        }

        // persistent dimension annotations
        project.dimensions.filter { it.floor == activeFloor }.forEach { d ->
            val ax = origin.x + d.x1 * pxPerCm
            val ay = origin.y + d.y1 * pxPerCm
            val bx = origin.x + d.x2 * pxPerCm
            val by = origin.y + d.y2 * pxPerCm
            val ddx = bx - ax
            val ddy = by - ay
            val lenPx = hypot(ddx.toDouble(), ddy.toDouble()).toFloat()
            if (lenPx < 1f) return@forEach
            val sel = d.id == selectedDimensionId
            val col = if (sel) Color(0xFF3B6BFF) else Color(d.color)
            val sw = if (sel) 2.4f * density.density else 1.7f * density.density
            val ux = ddx / lenPx
            val uy = ddy / lenPx
            val nx = -uy
            val ny = ux
            val tick = 8f * density.density
            drawLine(col, Offset(ax, ay), Offset(bx, by), sw, StrokeCap.Round)
            // perpendicular end ticks + along-line extension ticks
            drawLine(col, Offset(ax - nx * tick, ay - ny * tick), Offset(ax + nx * tick, ay + ny * tick), sw, StrokeCap.Round)
            drawLine(col, Offset(bx - nx * tick, by - ny * tick), Offset(bx + nx * tick, by + ny * tick), sw, StrokeCap.Round)
            val ex = ux * tick * 0.8f
            val ey = uy * tick * 0.8f
            drawLine(col, Offset(ax - ex, ay - ey), Offset(ax + ex, ay + ey), sw, StrokeCap.Round)
            drawLine(col, Offset(bx - ex, by - ey), Offset(bx + ex, by + ey), sw, StrokeCap.Round)
            // arrows at both ends
            val arrow = 10f * density.density
            listOf(Offset(ax, ay) to 1f, Offset(bx, by) to -1f).forEach { (pt, dir) ->
                val fx = pt.x + ux * dir * arrow
                val fy = pt.y + uy * dir * arrow
                drawLine(col, Offset(pt.x, pt.y), Offset(fx + nx * arrow * 0.42f, fy + ny * arrow * 0.42f), sw, StrokeCap.Round)
                drawLine(col, Offset(pt.x, pt.y), Offset(fx - nx * arrow * 0.42f, fy - ny * arrow * 0.42f), sw, StrokeCap.Round)
            }
            val lx = (ax + bx) / 2f + nx * 15f * density.density
            val ly = (ay + by) / 2f + ny * 15f * density.density
            val tag = formatLenShort(d.length, unit)
            val paint = APaint().apply {
                color = if (sel) android.graphics.Color.rgb(59, 107, 255) else d.color
                textSize = sp(11f)
                isAntiAlias = true
                typeface = Typeface.DEFAULT_BOLD
                textAlign = APaint.Align.CENTER
            }
            val tw = paint.measureText(tag)
            val fm = paint.fontMetrics
            val th = fm.descent - fm.ascent
            drawRoundRect(
                color = Color.White.copy(alpha = 0.92f),
                topLeft = Offset(lx - tw / 2f - 5f * density.density, ly - th / 2f - 2f * density.density),
                size = Size(tw + 10f * density.density, th + 4f * density.density),
                cornerRadius = CornerRadius(5f * density.density)
            )
            drawContext.canvas.nativeCanvas.drawText(tag, lx, ly - (fm.ascent + fm.descent) / 2f, paint)
            if (sel) {
                listOf(Offset(ax, ay), Offset(bx, by)).forEach { pt ->
                    drawCircle(Color.White, 6f * density.density, pt)
                    drawCircle(Color(0xFF3B6BFF), 6f * density.density, pt, style = Stroke(width = 2f * density.density))
                }
                drawLine(Color(0xFF3B6BFF), Offset(lx, ly - 4f * density.density), Offset(lx, ly + 4f * density.density), 2f * density.density, StrokeCap.Round)
            }
        }

        // live dimension drawing preview
        val curDimA = dimA
        val curDimB = dimB
        if (curDimA != null && curDimB != null) {
            val ax = origin.x + curDimA.x * pxPerCm
            val ay = origin.y + curDimA.y * pxPerCm
            val bx = origin.x + curDimB.x * pxPerCm
            val by = origin.y + curDimB.y * pxPerCm
            val lenPx = hypot((bx - ax).toDouble(), (by - ay).toDouble()).toFloat()
            if (lenPx > 1f) {
                drawLine(Color(0xFF3B6BFF), Offset(ax, ay), Offset(bx, by), 2.2f * density.density, StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f * density.density, 6f * density.density)))
                val ux = (bx - ax) / lenPx
                val uy = (by - ay) / lenPx
                val nx = -uy
                val ny = ux
                val tick = 8f * density.density
                drawLine(Color(0xFF3B6BFF), Offset(ax - nx * tick, ay - ny * tick), Offset(ax + nx * tick, ay + ny * tick), 2f * density.density, StrokeCap.Round)
                drawLine(Color(0xFF3B6BFF), Offset(bx - nx * tick, by - ny * tick), Offset(bx + nx * tick, by + ny * tick), 2f * density.density, StrokeCap.Round)
                drawCircle(Color.White, 4f * density.density, Offset(ax, ay))
                drawCircle(Color(0xFF3B6BFF), 4f * density.density, Offset(ax, ay), style = Stroke(width = 2f * density.density))
                drawCircle(Color.White, 4f * density.density, Offset(bx, by))
                drawCircle(Color(0xFF3B6BFF), 4f * density.density, Offset(bx, by), style = Stroke(width = 2f * density.density))
                val distCm = hypot((curDimB.x - curDimA.x).toDouble(), (curDimB.y - curDimA.y).toDouble()).toFloat()
                val tag = formatLenShort(distCm, unit)
                val paint = APaint().apply {
                    color = android.graphics.Color.rgb(59, 107, 255)
                    textSize = sp(11f)
                    isAntiAlias = true
                    typeface = Typeface.DEFAULT_BOLD
                    textAlign = APaint.Align.CENTER
                }
                val tw = paint.measureText(tag)
                val fm = paint.fontMetrics
                val th = fm.descent - fm.ascent
                val lx = (ax + bx) / 2f + nx * 16f * density.density
                val ly = (ay + by) / 2f + ny * 16f * density.density
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.94f),
                    topLeft = Offset(lx - tw / 2f - 5f * density.density, ly - th / 2f - 2f * density.density),
                    size = Size(tw + 10f * density.density, th + 4f * density.density),
                    cornerRadius = CornerRadius(5f * density.density)
                )
                drawContext.canvas.nativeCanvas.drawText(tag, lx, ly - (fm.ascent + fm.descent) / 2f, paint)
            }
        }

        // preview room
        preview?.let { r ->
            val left = origin.x + r.left * pxPerCm
            val top = origin.y + r.top * pxPerCm
            val w = r.width * pxPerCm
            val h = r.height * pxPerCm
            drawRect(color = Color(0x223B6BFF), topLeft = Offset(left, top), size = Size(w, h))
            drawRect(
                color = Color(0xFF3B6BFF),
                topLeft = Offset(left, top),
                size = Size(w, h),
                style = Stroke(width = 3f * density.density, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 8f)))
            )
            val dimPaint = APaint().apply {
                color = android.graphics.Color.rgb(59, 107, 255)
                textSize = sp(11f)
                isAntiAlias = true
                typeface = Typeface.DEFAULT_BOLD
                textAlign = APaint.Align.CENTER
            }
            drawContext.canvas.nativeCanvas.drawText(
                "${formatLenShort(r.width / pxPerCm, unit)} × ${formatLenShort(r.height / pxPerCm, unit)}",
                left + w / 2f, top - 8f * density.density, dimPaint
            )
        }

        // items on the active floor
        project.items.filter { it.floor == activeFloor }.forEach { item ->
            val cx = origin.x + item.x * pxPerCm
            val cy = origin.y + item.y * pxPerCm
            val w = item.w * pxPerCm
            val h = item.d * pxPerCm
            val selected = item.id == selectedItemId
            translate(cx, cy) {
                rotate(item.rotation, pivot = Offset.Zero) {
                    val tl = Offset(-w / 2f, -h / 2f)
                    if (item.catalogId == "rug") {
                        drawRoundRect(
                            color = Color(item.color).copy(alpha = 0.75f),
                            topLeft = tl,
                            size = Size(w, h),
                            cornerRadius = CornerRadius(6f * density.density)
                        )
                        drawRoundRect(
                            color = if (selected) Color(0xFF3B6BFF) else Color(item.color).copy(alpha = 0.9f),
                            topLeft = tl,
                            size = Size(w, h),
                            cornerRadius = CornerRadius(6f * density.density),
                            style = Stroke(width = (if (selected) 3f else 2f) * density.density)
                        )
                    } else {
                        drawRoundRect(
                            color = Color(item.color),
                            topLeft = tl,
                            size = Size(w, h),
                            cornerRadius = CornerRadius(min(w, h) * 0.18f)
                        )
                        drawRoundRect(
                            color = if (selected) Color(0xFF3B6BFF) else Color(0x55000000),
                            topLeft = tl,
                            size = Size(w, h),
                            cornerRadius = CornerRadius(min(w, h) * 0.18f),
                            style = Stroke(width = (if (selected) 3.5f else 1.5f) * density.density)
                        )
                    }
                    val emoji = Catalog.find(item.catalogId)?.emoji ?: ""
                    if (emoji.isNotEmpty() && item.catalogId != "rug") {
                        val ep = APaint().apply {
                            textSize = (min(item.w, item.d) * 0.24f).coerceIn(12f, 34f) * density.density
                            textAlign = APaint.Align.CENTER
                            isAntiAlias = true
                        }
                        val fm = ep.fontMetrics
                        drawContext.canvas.nativeCanvas.drawText(
                            emoji, 0f, -(fm.ascent + fm.descent) / 2f, ep
                        )
                    }
                    if (selected) {
                        val hs = 6.5f * density.density
                        listOf(
                            Offset(-w / 2f, -h / 2f), Offset(w / 2f, -h / 2f),
                            Offset(-w / 2f, h / 2f), Offset(w / 2f, h / 2f)
                        ).forEach { hp ->
                            drawCircle(Color.White, hs, hp)
                            drawCircle(Color(0xFF3B6BFF), hs, hp, style = Stroke(2.2f * density.density))
                        }
                        val rotY = -h / 2f - 28f * density.density
                        drawLine(Color(0xFF3B6BFF), Offset(0f, -h / 2f), Offset(0f, rotY), 2f * density.density)
                        drawCircle(Color.White, 7.5f * density.density, Offset(0f, rotY))
                        drawCircle(Color(0xFFFF7043), 7.5f * density.density, Offset(0f, rotY), style = Stroke(2.5f * density.density))
                        // little rotate arrow glyph
                        val rp = APaint().apply {
                            color = android.graphics.Color.rgb(255, 112, 67)
                            textSize = 9f * density.density
                            isAntiAlias = true
                            typeface = Typeface.DEFAULT_BOLD
                            textAlign = APaint.Align.CENTER
                        }
                        val rfm = rp.fontMetrics
                        drawContext.canvas.nativeCanvas.drawText("⟳", 0f, rotY - (rfm.ascent + rfm.descent) / 2f, rp)
                    }
                }
            }
        }

        // text labels on the active floor
        project.labels.filter { it.floor == activeFloor }.forEach { l ->
            val cx = origin.x + l.x * pxPerCm
            val cy = origin.y + l.y * pxPerCm
            val selected = l.id == selectedLabelId
            val paint = APaint().apply {
                color = l.color
                textSize = sp(l.fontSize.coerceIn(8f, 48f))
                isAntiAlias = true
                typeface = Typeface.DEFAULT_BOLD
                textAlign = APaint.Align.CENTER
            }
            val tw = paint.measureText(l.text)
            val fm = paint.fontMetrics
            val th = fm.descent - fm.ascent
            val padH = 6f * density.density
            val padV = 3f * density.density
            val tl = Offset(cx - tw / 2f - padH, cy - th / 2f - padV)
            val sz = Size(tw + padH * 2f, th + padV * 2f)
            drawRoundRect(
                color = Color.White.copy(alpha = 0.85f), topLeft = tl, size = sz,
                cornerRadius = CornerRadius(5f * density.density)
            )
            if (selected) {
                drawRoundRect(
                    color = Color(0xFF3B6BFF), topLeft = tl, size = sz,
                    cornerRadius = CornerRadius(5f * density.density),
                    style = Stroke(width = 2f * density.density)
                )
            }
            drawContext.canvas.nativeCanvas.drawText(l.text, cx, cy - (fm.ascent + fm.descent) / 2f, paint)
        }

        // CAD partition wall preview
        wallPreview?.let { pair ->
            val (a, b) = pair
            val ax = origin.x + a.x * pxPerCm
            val ay = origin.y + a.y * pxPerCm
            val bx = origin.x + b.x * pxPerCm
            val by = origin.y + b.y * pxPerCm
            val lenPx = hypot((bx - ax).toDouble(), (by - ay).toDouble()).toFloat()
            if (lenPx > 1f) {
                val tPx = (project.wallThickness * pxPerCm).coerceIn(4f * density.density, 34f * density.density)
                drawLine(Color(0x443B6BFF), Offset(ax, ay), Offset(bx, by), tPx, StrokeCap.Square)
                drawLine(Color(0xFF3B6BFF), Offset(ax, ay), Offset(bx, by), 2.5f * density.density, StrokeCap.Round)
                val lenCm = hypot((b.x - a.x).toDouble(), (b.y - a.y).toDouble()).toFloat()
                val label = formatLenShort(lenCm, unit)
                val paint = APaint().apply {
                    color = android.graphics.Color.rgb(59, 107, 255)
                    textSize = sp(11f)
                    isAntiAlias = true
                    typeface = Typeface.DEFAULT_BOLD
                    textAlign = APaint.Align.CENTER
                }
                drawContext.canvas.nativeCanvas.drawText(label, (ax + bx) / 2f, (ay + by) / 2f - 10f * density.density, paint)
                drawCircle(Color.White, 5f * density.density, Offset(ax, ay))
                drawCircle(Color(0xFF3B6BFF), 5f * density.density, Offset(ax, ay), style = Stroke(width = 2f * density.density))
            }
        }

        // measure / ruler overlay
        val mA = measureA
        val mB = measureB
        if (mA != null && mB != null) {
            val ax = origin.x + mA.x * pxPerCm
            val ay = origin.y + mA.y * pxPerCm
            val bx = origin.x + mB.x * pxPerCm
            val by = origin.y + mB.y * pxPerCm
            val lenPx = hypot((bx - ax).toDouble(), (by - ay).toDouble()).toFloat()
            if (lenPx > 1f) {
                drawLine(Color(0xFF3B6BFF), Offset(ax, ay), Offset(bx, by), 2.5f * density.density, StrokeCap.Round)
                val ux = (bx - ax) / lenPx
                val uy = (by - ay) / lenPx
                val nx = -uy
                val ny = ux
                val tick = 7f * density.density
                drawLine(Color(0xFF3B6BFF), Offset(ax - nx * tick, ay - ny * tick), Offset(ax + nx * tick, ay + ny * tick), 2f * density.density, StrokeCap.Round)
                drawLine(Color(0xFF3B6BFF), Offset(bx - nx * tick, by - ny * tick), Offset(bx + nx * tick, by + ny * tick), 2f * density.density, StrokeCap.Round)
                drawCircle(Color.White, 4f * density.density, Offset(ax, ay))
                drawCircle(Color(0xFF3B6BFF), 4f * density.density, Offset(ax, ay), style = Stroke(width = 2f * density.density))
                drawCircle(Color.White, 4f * density.density, Offset(bx, by))
                drawCircle(Color(0xFF3B6BFF), 4f * density.density, Offset(bx, by), style = Stroke(width = 2f * density.density))
                val distCm = hypot((mB.x - mA.x).toDouble(), (mB.y - mA.y).toDouble()).toFloat()
                val main = formatLenShort(distCm, unit)
                val sub = "${formatLenShort(abs(mB.x - mA.x), unit)} × ${formatLenShort(abs(mB.y - mA.y), unit)}"
                val paint = APaint().apply {
                    color = android.graphics.Color.rgb(30, 50, 120)
                    textSize = sp(12f)
                    isAntiAlias = true
                    typeface = Typeface.DEFAULT_BOLD
                    textAlign = APaint.Align.CENTER
                }
                val subPaint = APaint().apply {
                    color = android.graphics.Color.rgb(90, 105, 140)
                    textSize = sp(9f)
                    isAntiAlias = true
                    textAlign = APaint.Align.CENTER
                }
                val mx = (ax + bx) / 2f
                val my = (ay + by) / 2f - 34f * density.density
                val wBox = max(paint.measureText(main), subPaint.measureText(sub)) + 14f * density.density
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.92f),
                    topLeft = Offset(mx - wBox / 2f, my - 15f * density.density),
                    size = Size(wBox, 34f * density.density),
                    cornerRadius = CornerRadius(8f * density.density)
                )
                drawContext.canvas.nativeCanvas.drawText(main, mx, my, paint)
                drawContext.canvas.nativeCanvas.drawText(sub, mx, my + 12f * density.density, subPaint)
            }
        }
    }
}

private fun snap5(v: Float): Float = round(v / 5f) * 5f

private fun snapWallEnd(start: Offset, world: Offset): Offset {
    val dx = world.x - start.x
    val dy = world.y - start.y
    val len = hypot(dx.toDouble(), dy.toDouble())
    if (len < 1.0) return start
    val angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
    val snappedAngle = round(angle / 15f) * 15f
    val snappedLen = max(20f, round(len.toFloat() / 5f) * 5f)
    val rad = Math.toRadians(snappedAngle.toDouble())
    val ex = start.x + cos(rad).toFloat() * snappedLen
    val ey = start.y + sin(rad).toFloat() * snappedLen
    return Offset(snap5(ex), snap5(ey))
}

private fun DrawScope.drawOpening(
    room: Room,
    wall: Int,
    pos: Float,
    width: Float,
    kind: String,
    color: Int,
    selected: Boolean,
    origin: Offset,
    pxPerCm: Float,
    wallPx: Float,
    background: Color,
    ghost: Boolean,
    flip: Boolean = false,
    hingeFlip: Boolean = false,
    unit: LengthUnit? = null
) {
    val start = pos - width / 2f
    val end = pos + width / 2f
    val a = room.wallPoint(wall, start)
    val b = room.wallPoint(wall, end)
    val ax = origin.x + a.first * pxPerCm
    val ay = origin.y + a.second * pxPerCm
    val bx = origin.x + b.first * pxPerCm
    val by = origin.y + b.second * pxPerCm
    val dx = bx - ax
    val dy = by - ay
    val len = hypot(dx.toDouble(), dy.toDouble()).toFloat()
    if (len <= 0f) return
    val ux = dx / len
    val uy = dy / len
    val nx = -uy
    val ny = ux
    val baseInward: Pair<Float, Float> = when (wall) {
        0 -> 0f to 1f
        1 -> -1f to 0f
        2 -> 0f to -1f
        else -> 1f to 0f
    }
    // flip=true swings the door leaf to the outside of the room
    val inward: Pair<Float, Float> = if (flip) (-baseInward.first) to (-baseInward.second) else baseInward
    val alpha = if (ghost) 0.65f else 1f
    val density = this.density

    if (kind == "window") {
        drawLine(
            color = if (ghost) Color(0xFF3B6BFF).copy(alpha = 0.35f) else background,
            start = Offset(ax, ay), end = Offset(bx, by),
            strokeWidth = wallPx * 1.32f, cap = StrokeCap.Butt
        )
        drawLine(
            color = if (ghost) Color(0xFF3B6BFF).copy(alpha = alpha) else Color(0xFF263238),
            start = Offset(ax, ay), end = Offset(bx, by),
            strokeWidth = wallPx * 0.78f, cap = StrokeCap.Butt
        )
        drawLine(
            color = if (ghost) Color(0xCC3B6BFF) else Color(color),
            start = Offset(ax, ay), end = Offset(bx, by),
            strokeWidth = wallPx * 0.42f, cap = StrokeCap.Butt
        )
        drawLine(
            color = if (ghost) Color(0xFF3B6BFF) else Color(0xFF263238).copy(alpha = 0.55f),
            start = Offset(ax, ay), end = Offset(bx, by),
            strokeWidth = max(1f, wallPx * 0.10f)
        )
    } else {
        // white gap cut
        drawLine(
            color = if (ghost) Color(0xFF3B6BFF).copy(alpha = 0.25f) else background,
            start = Offset(ax, ay), end = Offset(bx, by),
            strokeWidth = wallPx * 1.35f, cap = StrokeCap.Butt
        )
        val leafColor = if (ghost) Color(0xFF3B6BFF) else Color(color)
        val inx = inward.first
        val iny = inward.second
        // door leaf (opened 90°); hingeFlip moves the hinge to the other jamb
        if (kind == "double") {
            val hx = ax + inx * len / 2f
            val hy = ay + iny * len / 2f
            val hx2 = bx + inx * len / 2f
            val hy2 = by + iny * len / 2f
            drawLine(leafColor, Offset(ax, ay), Offset(hx, hy), max(2f, wallPx * 0.28f), StrokeCap.Round)
            drawLine(leafColor, Offset(bx, by), Offset(hx2, hy2), max(2f, wallPx * 0.28f), StrokeCap.Round)
            val midX = (ax + bx) / 2f
            val midY = (ay + by) / 2f
            val r = len / 2f
            val a1 = angleDeg(ax, ay, hx, hy)
            drawArc(
                color = leafColor.copy(alpha = 0.7f),
                startAngle = a1,
                sweepAngle = normSweep(a1, angleDeg(ax, ay, midX, midY)),
                useCenter = false,
                topLeft = Offset(ax - r, ay - r),
                size = Size(len, len),
                style = Stroke(max(1.5f, wallPx * 0.12f))
            )
            val a2 = angleDeg(bx, by, hx2, hy2)
            drawArc(
                color = leafColor.copy(alpha = 0.7f),
                startAngle = a2,
                sweepAngle = normSweep(a2, angleDeg(bx, by, midX, midY)),
                useCenter = false,
                topLeft = Offset(bx - r, by - r),
                size = Size(len, len),
                style = Stroke(max(1.5f, wallPx * 0.12f))
            )
        } else {
            val hingeX = if (hingeFlip) bx else ax
            val hingeY = if (hingeFlip) by else ay
            val otherX = if (hingeFlip) ax else bx
            val otherY = if (hingeFlip) ay else by
            val ex = hingeX + inx * len
            val ey = hingeY + iny * len
            drawLine(leafColor, Offset(hingeX, hingeY), Offset(ex, ey), max(2f, wallPx * 0.32f), StrokeCap.Round)
            val startAngle = angleDeg(hingeX, hingeY, ex, ey)
            val wallAngle = angleDeg(hingeX, hingeY, otherX, otherY)
            val sweep = normSweep(startAngle, wallAngle)
            drawArc(
                color = leafColor.copy(alpha = 0.75f),
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(hingeX - len, hingeY - len),
                size = Size(len * 2f, len * 2f),
                style = Stroke(max(1.5f, wallPx * 0.14f))
            )
        }
        // jambs
        val jambColor = if (ghost) Color(0xFF3B6BFF) else Color(0xFF37474F)
        val j = wallPx * 0.55f
        drawLine(jambColor, Offset(ax - nx * j, ay - ny * j), Offset(ax + nx * j, ay + ny * j), max(2f, wallPx * 0.34f))
        drawLine(jambColor, Offset(bx - nx * j, by - ny * j), Offset(bx + nx * j, by + ny * j), max(2f, wallPx * 0.34f))
    }

    if (unit != null && !ghost) {
        val tag = formatLenShort(width, unit)
        val tp = APaint().apply {
            this.color = android.graphics.Color.rgb(38, 50, 56)
            this.textSize = 9.5f * density
            isAntiAlias = true
            typeface = Typeface.DEFAULT_BOLD
            textAlign = APaint.Align.CENTER
        }
        val tw = tp.measureText(tag)
        val fm = tp.fontMetrics
        val th = fm.descent - fm.ascent
        val off = wallPx * 0.65f + 8f * density + th / 2f
        val mx = (ax + bx) / 2f + inward.first * off
        val my = (ay + by) / 2f + inward.second * off
        drawRoundRect(
            color = Color.White.copy(alpha = 0.88f),
            topLeft = Offset(mx - tw / 2f - 3f * density, my - th / 2f - 0.5f * density),
            size = Size(tw + 6f * density, th + 1f * density),
            cornerRadius = CornerRadius(4f * density)
        )
        drawContext.canvas.nativeCanvas.drawText(tag, mx, my - (fm.ascent + fm.descent) / 2f, tp)
    }

    if (selected) {
        val half = wallPx * 0.85f
        val ex = ux * 5f
        val ey = uy * 5f
        drawLine(
            color = Color(0xFF3B6BFF).copy(alpha = if (ghost) 0.5f else 1f),
            start = Offset(ax - ex - nx * half, ay - ey - ny * half),
            end = Offset(bx + ex + nx * half, by + ey + ny * half),
            strokeWidth = max(2f, 2f * density),
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF3B6BFF).copy(alpha = if (ghost) 0.5f else 1f),
            start = Offset(ax - ex + nx * half, ay - ey + ny * half),
            end = Offset(bx + ex + nx * half, by + ey + ny * half),
            strokeWidth = max(2f, 2f * density),
            cap = StrokeCap.Round
        )
    }
}

private fun angleDeg(ax: Float, ay: Float, bx: Float, by: Float): Float =
    Math.toDegrees(atan2((by - ay).toDouble(), (bx - ax).toDouble())).toFloat()

private fun normSweep(a: Float, b: Float): Float {
    var d = b - a
    while (d > 180f) d -= 360f
    while (d < -180f) d += 360f
    return d
}

private fun hitTestItem(project: Project, world: Offset, floor: Int): PlacedItem? {
    for (item in project.items.asReversed()) {
        if (item.floor != floor) continue
        val dx = world.x - item.x
        val dy = world.y - item.y
        val a = Math.toRadians((-item.rotation).toDouble())
        val c = cos(a).toFloat()
        val s = sin(a).toFloat()
        val lx = dx * c - dy * s
        val ly = dx * s + dy * c
        if (abs(lx) <= item.w / 2f && abs(ly) <= item.d / 2f) return item
    }
    return null
}

fun fmt(v: Float): String {
    val whole = v.toInt()
    val dec = ((v - whole) * 10).toInt().coerceIn(0, 9)
    return if (dec == 0) "$whole" else "$whole.$dec"
}

/** Procedural floor-finish pattern drawn under the room fill (2D editor). Muted lines so walls and furniture stay readable. */
private fun DrawScope.drawFloorFinish(room: Room, left: Float, top: Float, w: Float, h: Float, pxPerCm: Float, densityScale: Float) {
    val type = room.floorType
    val ink = if (type == "Marble") Color(0xFF546E7A) else Color(0xFF263238)
    val thin = 1.1f * densityScale
    clipRect(left = left, top = top, right = left + w, bottom = top + h) {
        when (type) {
            "Tile", "Checker" -> {
                val stepPx = (40f * pxPerCm).coerceAtLeast(14f * densityScale)
                if (type == "Checker") {
                    val shade = Color(0xFF263238).copy(alpha = 0.10f)
                    var col = 0
                    var x = left
                    while (x < left + w) {
                        var row = 0
                        var y = top
                        while (y < top + h) {
                            if ((col + row) % 2 == 0) {
                                drawRect(
                                    color = shade,
                                    topLeft = Offset(x, y),
                                    size = Size(min(stepPx, left + w - x), min(stepPx, top + h - y))
                                )
                            }
                            y += stepPx; row++
                        }
                        x += stepPx; col++
                    }
                }
                val grid = ink.copy(alpha = 0.14f)
                var x = left
                while (x <= left + w + 0.5f) {
                    drawLine(grid, Offset(x, top), Offset(x, top + h), thin)
                    x += stepPx
                }
                var y = top
                while (y <= top + h + 0.5f) {
                    drawLine(grid, Offset(left, y), Offset(left + w, y), thin)
                    y += stepPx
                }
            }
            "Marble" -> {
                val vein = Color(0xFF78909C).copy(alpha = 0.24f)
                for (i in 0..5) {
                    val x0 = left + w * Finishes.hash(i, 3, 5)
                    val y0 = top + h * Finishes.hash(i, 7, 5)
                    val dx = (Finishes.hash(i, 11, 5) - 0.5f) * w * 0.9f
                    val dy = (Finishes.hash(i, 13, 5) - 0.5f) * h * 0.9f
                    drawLine(vein, Offset(x0, y0), Offset(x0 + dx, y0 + dy), 2.2f * densityScale, StrokeCap.Round)
                    val x1 = x0 + dx * 0.55f + (Finishes.hash(i, 17, 5) - 0.5f) * w * 0.25f
                    val y1 = y0 + dy * 0.55f + (Finishes.hash(i, 19, 5) - 0.5f) * h * 0.25f
                    drawLine(Color(0xFFB0BEC5).copy(alpha = 0.28f), Offset(x0 + dx * 0.3f, y0 + dy * 0.3f), Offset(x1, y1), 1.6f * densityScale, StrokeCap.Round)
                }
            }
            "Terrazzo" -> {
                val cols = listOf(Color(0xFF8D6E63), Color(0xFF90A4AE), Color(0xFFB0BEC5), Color(0xFFD7997A), Color(0xFF80CBC4))
                val step = (22f * pxPerCm).coerceAtLeast(11f * densityScale)
                var ix = 0
                var x = left + step * 0.3f
                while (x < left + w) {
                    var iy = 0
                    var y = top + step * 0.3f
                    while (y < top + h) {
                        val hx = Finishes.hash(ix, iy, 91)
                        val hy = Finishes.hash(ix, iy, 37)
                        val ci = (Finishes.hash(ix, iy, 53) * cols.size).toInt().coerceIn(0, cols.size - 1)
                        val r = (1.4f + hx * 2.6f) * pxPerCm
                        drawCircle(cols[ci].copy(alpha = 0.34f), r, Offset(x + (hy - 0.5f) * step * 0.7f, y + (hx - 0.5f) * step * 0.7f))
                        y += step; iy++
                    }
                    x += step; ix++
                }
            }
            "Carpet" -> {
                val step = (7f * pxPerCm).coerceAtLeast(5f * densityScale)
                val dot = Color(0xFF263238).copy(alpha = 0.11f)
                val r = 0.9f * densityScale
                var ix = 0
                var x = left + step * 0.5f
                while (x < left + w) {
                    var iy = 0
                    var y = top + step * 0.5f
                    while (y < top + h) {
                        if ((ix + iy) % 2 == 0) drawCircle(dot, r, Offset(x, y))
                        y += step; iy++
                    }
                    x += step; ix++
                }
            }
            "Concrete" -> {
                val joint = Color(0xFF263238).copy(alpha = 0.15f)
                val stepPx = (120f * pxPerCm).coerceAtLeast(40f * densityScale)
                var x = left + stepPx
                while (x < left + w) {
                    drawLine(joint, Offset(x, top), Offset(x, top + h), 1.4f * densityScale); x += stepPx
                }
                var y = top + stepPx
                while (y < top + h) {
                    drawLine(joint, Offset(left, y), Offset(left + w, y), 1.4f * densityScale); y += stepPx
                }
                for (i in 0..3) {
                    val cxp = left + w * Finishes.hash(i, 1, 77)
                    val cyp = top + h * Finishes.hash(i, 2, 77)
                    val rad = min(w, h) * (0.08f + 0.10f * Finishes.hash(i, 3, 77))
                    drawCircle(Color(0xFF546E7A).copy(alpha = 0.07f), rad, Offset(cxp, cyp))
                }
            }
            "Herringbone" -> {
                val cell = (26f * pxPerCm).coerceAtLeast(10f * densityScale)
                val inkH = ink.copy(alpha = 0.17f)
                val cols = (w / cell).toInt() + 1
                val rows = (h / cell).toInt() + 1
                for (r in 0 until rows) for (c in 0 until cols) {
                    val x = left + c * cell
                    val y = top + r * cell
                    val x2 = min(x + cell, left + w)
                    val y2 = min(y + cell, top + h)
                    if ((r + c) % 2 == 0) drawLine(inkH, Offset(x, y), Offset(x2, y2), 1.3f * densityScale)
                    else drawLine(inkH, Offset(x2, y), Offset(x, y2), 1.3f * densityScale)
                }
            }
            else -> { // Wood planks
                val plank = (17f * pxPerCm).coerceAtLeast(7f * densityScale)
                val seam = ink.copy(alpha = 0.12f)
                var yLine = top + plank
                while (yLine < top + h) {
                    drawLine(seam, Offset(left, yLine), Offset(left + w, yLine), thin)
                    yLine += plank
                }
                val joint = (110f * pxPerCm).coerceAtLeast(30f * densityScale)
                var yy = top
                var rIdx = 0
                while (yy < top + h) {
                    val end = min(yy + plank, top + h)
                    var x = left + joint * (0.35f + 0.4f * Finishes.hash(rIdx, 5, 23))
                    while (x < left + w) {
                        drawLine(seam, Offset(x, yy), Offset(x, end), thin)
                        x += joint
                    }
                    yy += plank; rIdx++
                }
            }
        }
    }
}
