package at.kamp.goto_camp.screens.misc

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.SignalCellularOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import at.kamp.goto_camp.screens.ScreenPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import goto_camp.shared.generated.resources.Res
import goto_camp.shared.generated.resources.arrived
import goto_camp.shared.generated.resources.lost_connection
import goto_camp.shared.generated.resources.lost_connection_info
import goto_camp.shared.generated.resources.return_home
import org.jetbrains.compose.resources.stringResource

val backgroundColor = Color(0xFFFF6F6F)

class LostConnectionScreen: Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        Scaffold(containerColor = backgroundColor) {
        Column(
            Modifier.fillMaxSize().padding(ScreenPadding)
        ) {

            Spacer(Modifier.weight(2f))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                Icon(Icons.Default.SignalCellularOff, "Arrived", Modifier.size(300.dp), Color.White)
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                Text(stringResource(Res.string.lost_connection), fontSize = 30.sp, color = Color.White)

            }

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                Text(stringResource(Res.string.lost_connection_info), color = Color.White)
            }


            Spacer(Modifier.weight(2f))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                Button(onClick = {
                    // TODO: check if all variables are cleared and reset
                    navigator.popUntilRoot()
                }) {
                    Text(stringResource(Res.string.return_home), fontSize = 20.sp)
                }
            }

            Spacer(Modifier.weight(1f))

        }
        }
    }
}