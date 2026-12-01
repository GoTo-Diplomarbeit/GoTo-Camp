package at.kamp.goto_camp.screens

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import at.kamp.goto_camp.screens.misc.LostConnectionScreen
import cafe.adriel.voyager.core.annotation.ExperimentalVoyagerApi
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.rememberScreenModel
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.core.stack.StackEvent
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import cafe.adriel.voyager.transitions.ScreenTransition
import goto_camp.shared.generated.resources.Res
import goto_camp.shared.generated.resources.abort
import goto_camp.shared.generated.resources.abort_message
import goto_camp.shared.generated.resources.abort_title
import goto_camp.shared.generated.resources.connection_status
import goto_camp.shared.generated.resources.connection_status_OK
import goto_camp.shared.generated.resources.connection_status_weak
import goto_camp.shared.generated.resources.no
import goto_camp.shared.generated.resources.yes
import goto_camp.shared.generated.resources.logo
import goto_camp.shared.generated.resources.navigation
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.seconds



/** Below this signal strength, the connection counts as weak. */
private const val WEAK_SIGNAL = 0.4f
private val StrongSignalColor = Color(219, 247, 255)
private val WeakSignalColor = Color(255, 246, 199)

class NavigationScreenModel: ScreenModel {
    var hasArrived by mutableStateOf(false)
    var isStillConnected by mutableStateOf(true)
    /** From 0 (no signal) to 1 (full signal). */
    // TODO set this from the real signal strength
    var signalStrength by mutableStateOf(1f)
    val isWeakConnection get() = signalStrength < WEAK_SIGNAL
}

@OptIn(ExperimentalVoyagerApi::class)
class NavigationScreen : Screen, ScreenTransition {
    override fun enter(lastEvent: StackEvent): EnterTransition = fadeIn()
    override fun exit(lastEvent: StackEvent): ExitTransition = fadeOut()
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        var showAbortDialog by remember { mutableStateOf(false) }
        var navigationScreenModel = rememberScreenModel { NavigationScreenModel() }


        LaunchedEffect(navigationScreenModel.hasArrived, navigationScreenModel.isStillConnected) {
            if (navigationScreenModel.hasArrived) {
                navigator.replace(ArrivedScreen())
            }
            if (!navigationScreenModel.isStillConnected) {
                navigator.replace(LostConnectionScreen())
            }
            delay(1.seconds)
        }

        // Animated, so that the color doesn't jump when the signal suddenly changes
        val backgroundColor by animateColorAsState(
            lerp(WeakSignalColor, StrongSignalColor, navigationScreenModel.signalStrength)
        )

        Scaffold(containerColor = backgroundColor) {
        Column(modifier = Modifier.fillMaxSize().padding(ScreenPadding)) {


            Text(stringResource(Res.string.navigation), fontSize = 50.sp)

            val connectionStatus: String = if (navigationScreenModel.isWeakConnection) {
                stringResource(Res.string.connection_status_weak)
            } else {
                stringResource(Res.string.connection_status_OK)
            }


            Text(stringResource(Res.string.connection_status) + connectionStatus)
            Spacer(Modifier.weight(1f))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                // TODO: either show a gif of the robot dog walking OR show the camera feed OR arrow that shows where the robot is
                Image(
                    painter = painterResource(Res.drawable.logo),
                    contentDescription = "GoTo logo",
                    modifier = Modifier.height(250.dp)
                )
            }

            Spacer(Modifier.weight(1f))

            Button(onClick = {
                showAbortDialog = true
            }, colors = ButtonDefaults.buttonColors(Color.Red)) {
                Text(stringResource(Res.string.abort))
            }

            // TODO: remove later, DEBUG
            Button(onClick = {
                navigationScreenModel.hasArrived = true
            }) {
                Text("DEBUG ARRIVED")
            }
            Button(onClick = {
                navigationScreenModel.isStillConnected = false
            }) {
                Text("DEBUG LOST CONNECTION")
            }
            Text("DEBUG SIGNAL STRENGTH: ${(navigationScreenModel.signalStrength * 100).roundToInt()} %")
            Slider(
                value = navigationScreenModel.signalStrength,
                onValueChange = { navigationScreenModel.signalStrength = it },
            )
        }
        }

        if (showAbortDialog) {
            AlertDialog(
                onDismissRequest = { showAbortDialog = false },
                title = { Text(stringResource(Res.string.abort_title)) },
                text = { Text(stringResource(Res.string.abort_message)) },
                confirmButton = {
                    TextButton(onClick = {
                        showAbortDialog = false
                        navigator.popUntilRoot()

                    }) {
                        Text(stringResource(Res.string.yes), color = Color.Red)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAbortDialog = false }) {
                        Text(stringResource(Res.string.no))
                    }
                }
            )
        }


    }
}
