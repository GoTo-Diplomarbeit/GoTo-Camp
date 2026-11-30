package at.kamp.goto_camp.core.rooms

import kotlinx.serialization.Serializable

@Serializable
data class RoomData(val rooms: List<Room>)

@Serializable
data class Goal(val x: Double, val y: Double, val yaw: Double)

@Serializable
data class Room(
    val name: String,
    val area: List<List<Double>>,
    val goal: Goal,
    // val floor: int
)