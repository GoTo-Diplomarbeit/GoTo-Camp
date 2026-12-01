package at.kamp.goto_camp.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculateCentroidSize
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import at.kamp.goto_camp.core.map.Floor
import at.kamp.goto_camp.core.rooms.Room
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.roundToInt

private const val MAX_ZOOM = 6f
/** Zoom per wheel step, and how much of the browser's scroll delta counts as one step. */
private const val WHEEL_ZOOM = 0.2f
private const val WHEEL_STEP = 100f
/** Shape of the placeholder, similar to the maps so that the layout doesn't jump. */
private const val PLACEHOLDER_ASPECT_RATIO = 1028f / 922f

/**
 * Full-width map of [floor] that can be zoomed and moved, or a placeholder while it is loading (null).
 * Tapping a room calls [onRoomTap]; [selectedRoom] is highlighted.
 */
@Composable
fun FloorMapView(
    floor: Floor?,
    selectedRoom: Room?,
    onRoomTap: (Room) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        // Always full width. If there isn't enough height, the rest is reachable by moving the map
        val height = minOf(maxHeight, maxWidth / (floor?.aspectRatio ?: PLACEHOLDER_ASPECT_RATIO))
        val size = Modifier.fillMaxWidth().height(height)
        if (floor != null) {
            // A new map for each floor, so that each starts at its own size
            key(floor) { ZoomableMap(floor, selectedRoom, onRoomTap, size) }
        } else {
            Box(
                modifier = size.background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
private fun ZoomableMap(
    floor: Floor,
    selectedRoom: Room?,
    onRoomTap: (Room) -> Unit,
    modifier: Modifier,
) {
    val state = remember(floor) { MapViewState(floor.aspectRatio) }
    val highlight = MaterialTheme.colorScheme.primary
    val outline = remember(floor, selectedRoom) { selectedRoom?.let { floor.outline(it) }.orEmpty() }
    val onTap by rememberUpdatedState { position: Offset ->
        val room = floor.roomAt(state.toMap(position))
        if (room != null) onRoomTap(room)
    }

    Canvas(
        modifier
            .clipToBounds()
            .onSizeChanged { state.resize(it.toSize()) }
            .pointerInput(state) { detectMapGestures(state) { onTap(it) } }
            .pointerInput(state) { detectWheelZoom(state) }
    ) {
        val topLeft = state.fromMap(Offset.Zero)
        val content = state.contentSize
        drawImage(
            image = floor.image,
            srcOffset = floor.crop.topLeft,
            srcSize = floor.crop.size,
            dstOffset = IntOffset(topLeft.x.roundToInt(), topLeft.y.roundToInt()),
            dstSize = IntSize(content.width.roundToInt(), content.height.roundToInt()),
            filterQuality = FilterQuality.Medium,
        )
        if (outline.isNotEmpty()) {
            val path = Path().apply {
                outline.forEachIndexed { i, corner ->
                    val (x, y) = state.fromMap(corner)
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            drawPath(path, highlight, alpha = 0.3f)
            drawPath(path, highlight, style = Stroke(3.dp.toPx()))
        }
    }
}

/** Which part of a map is visible. Positions on the map go from (0, 0) at the top left to (1, 1) at the bottom right. */
@Stable
private class MapViewState(private val aspectRatio: Float) {
    private var viewport by mutableStateOf(Size.Zero)
    /** 1 = the map is exactly as wide as the viewport. */
    private var zoom by mutableStateOf(1f)
    /** Position on the map that is in the middle of the viewport. */
    private var center by mutableStateOf(Offset(0.5f, 0.5f))

    /** Size of the whole map on screen. */
    val contentSize get() = Size(viewport.width * zoom, viewport.width * zoom / aspectRatio)

    fun fromMap(position: Offset): Offset = Offset(
        viewport.width / 2 + (position.x - center.x) * contentSize.width,
        viewport.height / 2 + (position.y - center.y) * contentSize.height,
    )

    fun toMap(position: Offset): Offset {
        if (contentSize.isEmpty()) return center
        return center + Offset(
            (position.x - viewport.width / 2) / contentSize.width,
            (position.y - viewport.height / 2) / contentSize.height,
        )
    }

    fun resize(size: Size) {
        viewport = size
        center = keepInside(center)
    }

    /** Moves the map by [pan] and zooms it around [focus]. Returns whether that changed anything. */
    fun transform(focus: Offset, pan: Offset, zoomBy: Float): Boolean {
        if (contentSize.isEmpty()) return false
        val oldZoom = zoom
        val oldCenter = center
        val anchor = toMap(focus)
        zoom = (zoom * zoomBy).coerceIn(1f, MAX_ZOOM)
        // Keep the point that was under the fingers under the fingers
        center = keepInside(center + anchor - toMap(focus + pan))
        return zoom != oldZoom || center != oldCenter
    }

    /** Moves [position] so that no empty space is shown next to the map. */
    private fun keepInside(position: Offset): Offset {
        if (contentSize.isEmpty()) return position
        fun keepInside(value: Float, viewport: Float, content: Float): Float {
            val margin = viewport / content / 2
            return if (margin >= 0.5f) 0.5f else value.coerceIn(margin, 1f - margin)
        }
        return Offset(
            keepInside(position.x, viewport.width, contentSize.width),
            keepInside(position.y, viewport.height, contentSize.height),
        )
    }
}

/** One finger moves the map, two fingers zoom it, a short tap calls [onTap]. */
private suspend fun PointerInputScope.detectMapGestures(state: MapViewState, onTap: (Offset) -> Unit) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false)
        var moving = false
        var multiTouch = false
        var pan = Offset.Zero
        var zoom = 1f
        while (true) {
            val event = awaitPointerEvent()
            if (event.changes.any { it.isConsumed }) return@awaitEachGesture
            if (event.changes.none { it.pressed }) {
                if (!moving && !multiTouch) {
                    event.changes.first().let {
                        it.consume()
                        onTap(it.position)
                    }
                }
                return@awaitEachGesture
            }
            if (event.changes.count { it.pressed } > 1) multiTouch = true

            val panChange = event.calculatePan()
            val zoomChange = event.calculateZoom()
            // Where the fingers were before this event
            val focus = event.calculateCentroid(useCurrent = false)
            if (!moving) {
                // Small movements still count as a tap
                pan += panChange
                zoom *= zoomChange
                val zoomDistance = abs(1 - zoom) * event.calculateCentroidSize(useCurrent = false)
                val slop = viewConfiguration.touchSlop
                if (pan.getDistance() <= slop && zoomDistance <= slop) continue
            }
            if (focus != Offset.Unspecified) {
                val changed = state.transform(focus, panChange, zoomChange)
                // The map can't move that way, so leave the gesture to the page's scrolling
                if (!moving && !changed && !multiTouch) return@awaitEachGesture
            }
            moving = true
            event.changes.forEach { if (it.positionChanged()) it.consume() }
        }
    }
}

/** Zooms with the mouse wheel. At the zoom limits, the page scrolls instead. */
private suspend fun PointerInputScope.detectWheelZoom(state: MapViewState) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent()
            if (event.type != PointerEventType.Scroll) continue
            val change = event.changes.first()
            val steps = (change.scrollDelta.y / WHEEL_STEP).coerceIn(-1f, 1f)
            if (state.transform(change.position, Offset.Zero, exp(-steps * WHEEL_ZOOM))) change.consume()
        }
    }
}
