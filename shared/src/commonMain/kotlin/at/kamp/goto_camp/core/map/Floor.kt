package at.kamp.goto_camp.core.map

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.IntRect
import at.kamp.goto_camp.core.rooms.Room

/**
 * A floor with its map and rooms.
 *
 * @param crop part of the image to show, without axes and labels, in image pixels
 * @param scale how metres relate to pixels, or null if the rooms don't belong to the image
 */
class Floor(
    val number: Int,
    val image: ImageBitmap,
    val rooms: List<Room>,
    val crop: IntRect,
    private val scale: MapScale?,
) {
    val aspectRatio = crop.width.toFloat() / crop.height

    /** Corners of [room] on the cropped map, where (0, 0) is top left and (1, 1) bottom right. */
    fun outline(room: Room): List<Offset> {
        if (scale == null) return emptyList()
        return room.area.map { (x, y) ->
            val pixel = scale.toPixel(x, y)
            Offset((pixel.x - crop.left) / crop.width, (pixel.y - crop.top) / crop.height)
        }
    }

    /** Room at [position] on the cropped map (see [outline]), if there is one. */
    fun roomAt(position: Offset): Room? = rooms.firstOrNull { position.isInside(outline(it)) }
}

/** Whether the point lies in [polygon]: a ray going right from it crosses the outline an odd number of times. */
private fun Offset.isInside(polygon: List<Offset>): Boolean {
    var inside = false
    var previous = polygon.lastOrNull() ?: return false
    for (corner in polygon) {
        if ((corner.y > y) != (previous.y > y)) {
            val crossing = corner.x + (y - corner.y) / (previous.y - corner.y) * (previous.x - corner.x)
            if (x < crossing) inside = !inside
        }
        previous = corner
    }
    return inside
}
