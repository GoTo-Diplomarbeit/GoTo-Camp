package at.kamp.goto_camp.core.map

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.IntRect
import at.kamp.goto_camp.core.rooms.Room
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.hypot
import kotlin.math.roundToInt

/** The axes frame has to cover at least this much of the image to be recognised. */
private const val MIN_FRAME_LENGTH = 0.6
/** How much of the room outlines has to be found in the image. Labels and walls may cover some of it. */
private const val MIN_OUTLINE_MATCH = 0.8
/** Allowed distance between a calculated and a drawn outline, in pixels. */
private const val OUTLINE_TOLERANCE = 3

/** Converts metres on the map to pixels of the (uncropped) image. */
class MapScale(
    private val origin: Offset,
    private val pixelsPerMetreX: Float,
    private val pixelsPerMetreY: Float,
) {
    fun toPixel(x: Double, y: Double) = Offset(
        origin.x + x.toFloat() * pixelsPerMetreX,
        origin.y - y.toFloat() * pixelsPerMetreY, // y points up on the map
    )
}

/** Reads from a map image what is needed to show it and to find rooms on it. */
class MapCalibration(image: ImageBitmap) {
    private val width = image.width
    private val height = image.height
    private val pixels = IntArray(width * height).also { image.readPixels(it) }

    /** Area inside the axes frame, or the whole image if it has no frame. */
    val crop: IntRect = findCrop()

    private fun findCrop(): IntRect {
        val whole = IntRect(0, 0, width, height)
        val columns = IntArray(width)
        val rows = IntArray(height)
        for (y in 0 until height) for (x in 0 until width) {
            if (isDark(pixels[y * width + x])) {
                columns[x]++
                rows[y]++
            }
        }
        val (left, right) = insideFrame(columns, height) ?: return whole
        val (top, bottom) = insideFrame(rows, width) ?: return whole
        return IntRect(left, top, right, bottom)
    }

    /** First pixel inside the frame and first one after it, given the number of dark pixels in each line. */
    private fun insideFrame(darkPixels: IntArray, lineLength: Int): Pair<Int, Int>? {
        val longest = darkPixels.max()
        if (longest < lineLength * MIN_FRAME_LENGTH) return null
        fun isFrame(i: Int) = darkPixels[i] >= longest * 0.95

        var start = darkPixels.indices.first(::isFrame)
        var end = darkPixels.indices.last(::isFrame)
        while (start < end && isFrame(start)) start++
        while (end > start && isFrame(end)) end--
        return if (end - start > darkPixels.size / 2) start to end + 1 else null
    }

    /**
     * Finds the scale by comparing where the blue outlines of [rooms] are in the image with where they are in metres.
     * Returns null if they don't match, which means that the image doesn't show these rooms.
     */
    fun findScale(rooms: List<Room>): MapScale? {
        val corners = rooms.flatMap { it.area }
        if (corners.isEmpty()) return null
        val minX = corners.minOf { it[0] }
        val maxX = corners.maxOf { it[0] }
        val minY = corners.minOf { it[1] }
        val maxY = corners.maxOf { it[1] }
        if (minX == maxX || minY == maxY) return null

        var left = Int.MAX_VALUE
        var right = -1
        var top = Int.MAX_VALUE
        var bottom = -1
        for (y in crop.top until crop.bottom) for (x in crop.left until crop.right) {
            if (isOutline(pixels[y * width + x])) {
                left = minOf(left, x)
                right = maxOf(right, x)
                top = minOf(top, y)
                bottom = maxOf(bottom, y)
            }
        }
        if (right <= left || bottom <= top) return null

        val scaleX = ((right - left) / (maxX - minX)).toFloat()
        val scaleY = ((bottom - top) / (maxY - minY)).toFloat()
        val scale = MapScale(
            origin = Offset(
                (left + right + 1) / 2f - ((minX + maxX) / 2).toFloat() * scaleX,
                (top + bottom + 1) / 2f + ((minY + maxY) / 2).toFloat() * scaleY,
            ),
            pixelsPerMetreX = scaleX,
            pixelsPerMetreY = scaleY,
        )
        return scale.takeIf { rooms.all { room -> outlineMatch(room, it) >= MIN_OUTLINE_MATCH } }
    }

    /** How much of the outline of [room] is drawn in the image, from 0 to 1. */
    private fun outlineMatch(room: Room, scale: MapScale): Double {
        val corners = room.area.map { (x, y) -> scale.toPixel(x, y) }
        var found = 0
        var total = 0
        corners.forEachIndexed { i, from ->
            val to = corners[(i + 1) % corners.size]
            val steps = ceil(hypot(to.x - from.x, to.y - from.y)).toInt().coerceAtLeast(1)
            for (step in 0 until steps) {
                val position = from + (to - from) * (step.toFloat() / steps)
                if (hasOutlineNear(position)) found++
                total++
            }
        }
        return if (total == 0) 0.0 else found.toDouble() / total
    }

    private fun hasOutlineNear(position: Offset): Boolean {
        val centerX = position.x.roundToInt()
        val centerY = position.y.roundToInt()
        for (y in centerY - OUTLINE_TOLERANCE..centerY + OUTLINE_TOLERANCE) {
            for (x in centerX - OUTLINE_TOLERANCE..centerX + OUTLINE_TOLERANCE) {
                if (x in 0 until width && y in 0 until height && isOutline(pixels[y * width + x])) return true
            }
        }
        return false
    }
}

private val Int.red get() = this shr 16 and 0xFF
private val Int.green get() = this shr 8 and 0xFF
private val Int.blue get() = this and 0xFF

private fun isDark(argb: Int) = argb.red + argb.green + argb.blue < 240

/** Whether the pixel has the blue (#1f77b4) that the room outlines are drawn in. */
private fun isOutline(argb: Int) =
    abs(argb.red - 0x1F) < 45 && abs(argb.green - 0x77) < 45 && abs(argb.blue - 0xB4) < 45
