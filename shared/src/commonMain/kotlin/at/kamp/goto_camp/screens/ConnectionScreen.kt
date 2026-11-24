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
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.rememberScreenModel
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import goto_camp.shared.generated.resources.Res
import goto_camp.shared.generated.resources.connecting
import goto_camp.shared.generated.resources.connection_loading
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.seconds


class ConnectionScreenModel: ScreenModel {
    var isConnected by mutableStateOf(true)
}

class ConnectionScreen : Screen {
    @Composable
    override fun Content() {
        val connectionScreenModel = rememberScreenModel { ConnectionScreenModel() }

        val navigate = LocalNavigator.currentOrThrow
        LaunchedEffect(connectionScreenModel.isConnected) {
            if (connectionScreenModel.isConnected) {
                navigate.push(SelectionScreen())
            }
            delay(1.seconds)
        }

        Scaffold {
        Column(
            modifier = Modifier.fillMaxSize().padding(ScreenPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                CircularProgressIndicator(strokeWidth = 6.dp)
            }
            Spacer(Modifier.height(20.dp))
            Text(stringResource(Res.string.connection_loading), fontSize = 15.sp)

        }
        }



    }
}