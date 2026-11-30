package at.kamp.goto_camp.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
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
import at.kamp.goto_camp.core.rooms.Room
import at.kamp.goto_camp.core.rooms.loadRooms
import cafe.adriel.voyager.core.model.screenModelScope
import kotlinx.coroutines.launch
import kotlin.collections.emptyList


class SelectionScreenModel: ScreenModel {
    var amountFloors by mutableStateOf(5)
    var selectedFloor by mutableStateOf(1)

    // TODO select correct floor. file name = database of rooms in that floor
    var rooms by mutableStateOf<List<Room>>(emptyList())
        private set
    var selectedRoom by mutableStateOf<String?>(null)
        private set

    init {
        screenModelScope.launch {
            rooms = loadRooms()
        }
    }


    /** Selects [room] and switches to the floor it is on. */
    fun selectRoom(room: String) {
        selectedRoom = room
    }
}

class SelectionScreen: Screen {
    @Composable
    override fun Content() {
        val navigate = LocalNavigator.currentOrThrow
        val selectionScreenModels = rememberScreenModel { SelectionScreenModel() }
        Scaffold {
        Column(Modifier.fillMaxSize().padding(ScreenPadding)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(Res.string.select_destination), fontSize = 30.sp)
            }
            Spacer(Modifier.weight(0.5f))
            SearchableDropdown(
                options = selectionScreenModels.rooms.map { it.name },
                selected = selectionScreenModels.selectedRoom,
                onSelect = { selectionScreenModels.selectRoom(it) },
                label = stringResource(Res.string.select_destination),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.weight(1f))
            // TODO replace with actual map
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Box(Modifier.size(250.dp).background(MaterialTheme.colorScheme.primary)) {}
            }
            Spacer(Modifier.weight(0.5f))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text(stringResource(Res.string.floors), fontSize = 15.sp)
            }
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                for (i in 1..selectionScreenModels.amountFloors) {
                    SegmentedButton(
                        selected = selectionScreenModels.selectedFloor == i,
                        onClick = { selectionScreenModels.selectedFloor = i },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = i - 1,
                            count = selectionScreenModels.amountFloors
                        ),
                    ) {
                        Text(i.toString())
                    }
                }
            }


            Spacer(Modifier.weight(1f))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                val selectedRoom = selectionScreenModels.selectedRoom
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
            Spacer(Modifier.weight(1f))


        }
        }
    }
}