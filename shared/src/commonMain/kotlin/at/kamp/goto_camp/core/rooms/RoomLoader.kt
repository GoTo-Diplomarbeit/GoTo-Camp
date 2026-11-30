package at.kamp.goto_camp.core.rooms

import com.charleskorn.kaml.Yaml
import goto_camp.shared.generated.resources.Res

suspend fun loadRooms(): List<Room> {
    val text = Res.readBytes("files/rooms.yaml").decodeToString()
    return Yaml.default.decodeFromString(RoomData.serializer(), text).rooms
}