package at.kamp.goto_camp.core.map

import androidx.compose.ui.graphics.ImageBitmap
import at.kamp.goto_camp.core.rooms.Room
import at.kamp.goto_camp.core.rooms.RoomData
import com.charleskorn.kaml.Yaml
import com.charleskorn.kaml.YamlConfiguration
import goto_camp.shared.generated.resources.Res
import goto_camp.shared.generated.resources.allDrawableResources
import kotlinx.coroutines.CancellationException
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.decodeToImageBitmap
import org.jetbrains.compose.resources.getDrawableResourceBytes
import org.jetbrains.compose.resources.getSystemResourceEnvironment

private val floorName = Regex("floor_(\\d+)")
private val yaml = Yaml(configuration = YamlConfiguration(strictMode = false))

/** Numbers of all floors, which are the images called `drawable/floor_<number>.png`. */
@OptIn(ExperimentalResourceApi::class)
val floorNumbers: List<Int> =
    Res.allDrawableResources.keys.mapNotNull { floorName.matchEntire(it)?.groupValues?.get(1)?.toInt() }.sorted()

/** Loads `drawable/floor_<number>.png` and its rooms from `files/floor_<number>.yaml`. */
@OptIn(ExperimentalResourceApi::class)
suspend fun loadFloor(number: Int): Floor {
    val drawable = Res.allDrawableResources.getValue("floor_$number")
    val image = getDrawableResourceBytes(getSystemResourceEnvironment(), drawable).decodeToImageBitmap()
    val rooms = try {
        val text = Res.readBytes("files/floor_$number.yaml").decodeToString()
        yaml.decodeFromString(RoomData.serializer(), text).rooms
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        println("Floor $number: could not read files/floor_$number.yaml: ${e.message}")
        emptyList()
    }
    return createFloor(number, image, rooms)
}

private fun createFloor(number: Int, image: ImageBitmap, rooms: List<Room>): Floor {
    val calibration = MapCalibration(image)
    val scale = calibration.findScale(rooms)
    if (scale == null) println("Floor $number: the rooms don't match the image, so they can't be tapped")
    return Floor(number, image, rooms, calibration.crop, scale)
}
