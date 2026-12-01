package at.kamp.goto_camp.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.rememberScreenModel
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import goto_camp.shared.generated.resources.Res
import goto_camp.shared.generated.resources.floors
import goto_camp.shared.generated.resources.go_to_room
import goto_camp.shared.generated.resources.select
import goto_camp.shared.generated.resources.select_destination
import goto_camp.shared.generated.resources.selected_room
import org.jetbrains.compose.resources.stringResource
import at.kamp.goto_camp.core.map.Floor
import at.kamp.goto_camp.core.map.floorNumbers
import at.kamp.goto_camp.core.map.loadFloor
import at.kamp.goto_camp.core.rooms.Room
import cafe.adriel.voyager.core.model.screenModelScope
import kotlinx.coroutines.launch

// TODO ktor connection with robot
class SelectionScreenModel: ScreenModel {
    var selectedFloor by mutableStateOf(floorNumbers.firstOrNull())
    /** The floors that are loaded already, by number. */
    var floors by mutableStateOf<Map<Int, Floor>>(emptyMap())
        private set
    var selectedRoom by mutableStateOf<RoomOption?>(null)
        private set

    val rooms: List<RoomOption>
        get() = floors.values.sortedBy { it.number }.flatMap { floor -> floor.rooms.map { RoomOption(floor.number, it) } }

    init {
        screenModelScope.launch {
            for (number in floorNumbers) {
                floors = floors + (number to loadFloor(number))
            }
        }
    }

    /** Selects [option] and switches to the floor it is on. */
    fun selectRoom(option: RoomOption) {
        selectedRoom = option
        selectedFloor = option.floor
    }
}

/** A room that can be selected. Several floors can have a room with the same name. */
data class RoomOption(val floor: Int, val room: Room)

/** Below this, the page scrolls so that the map doesn't get too small. */
private val MinPageHeight = 600.dp

class SelectionScreen: Screen {
    @Composable
    override fun Content() {
        val navigate = LocalNavigator.currentOrThrow
        val selectionScreenModels = rememberScreenModel { SelectionScreenModel() }
        Scaffold {
        BoxWithConstraints(Modifier.fillMaxSize()) {
        // Fills the page, but scrolls on screens that are too low to fit everything
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .height(maxOf(maxHeight, MinPageHeight))
                .padding(ScreenPadding)
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(Res.string.select_destination), fontSize = 30.sp)
            }
            Spacer(Modifier.height(16.dp))
            val rooms = selectionScreenModels.rooms
            val floorLabel = stringResource(Res.string.floors)
            // The floor is only needed to tell rooms with the same name apart
            val nameCounts = rooms.groupingBy { it.room.name }.eachCount()
            fun label(option: RoomOption) =
                if (nameCounts.getValue(option.room.name) == 1) option.room.name
                else "${option.room.name} ($floorLabel ${option.floor})"
            SearchableDropdown(
                options = rooms.map(::label),
                selected = selectionScreenModels.selectedRoom?.let(::label),
                onSelect = { selected ->
                    rooms.find { label(it) == selected }?.let { selectionScreenModels.selectRoom(it) }
                },
                label = stringResource(Res.string.select_destination),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))
            val selectedFloor = selectionScreenModels.selectedFloor
            FloorMapView(
                floor = selectionScreenModels.floors[selectedFloor],
                selectedRoom = selectionScreenModels.selectedRoom?.takeIf { it.floor == selectedFloor }?.room,
                onRoomTap = { room ->
                    if (selectedFloor != null) selectionScreenModels.selectRoom(RoomOption(selectedFloor, room))
                },
                modifier = Modifier.fillMaxWidth().weight(1f),
            )
            Spacer(Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text(stringResource(Res.string.floors), fontSize = 15.sp)
            }
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                floorNumbers.forEachIndexed { i, number ->
                    SegmentedButton(
                        selected = selectedFloor == number,
                        onClick = { selectionScreenModels.selectedFloor = number },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = i,
                            count = floorNumbers.size
                        ),
                    ) {
                        Text(number.toString())
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                val selectedRoom = selectionScreenModels.selectedRoom?.room?.name
                Button(
                    onClick = {
                        navigate.push(NavigationScreen())
                    },
                    enabled = selectedRoom != null,
                    modifier = Modifier.size(500.dp, 60.dp),
                ) {
                    Text(
                        if (selectedRoom != null) stringResource(Res.string.go_to_room, selectedRoom)
                        else stringResource(Res.string.select),
                        fontSize = 30.sp,
                    )
                }

            }
        }
        }
        }
    }
}
