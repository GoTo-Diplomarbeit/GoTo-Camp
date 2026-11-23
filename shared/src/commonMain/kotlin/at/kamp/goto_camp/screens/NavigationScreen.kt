package at.kamp.goto_camp.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import goto_camp.shared.generated.resources.Res
import goto_camp.shared.generated.resources.goto_map
import org.jetbrains.compose.resources.stringResource

class NavigationScreen : Screen {
    @Composable
    override fun Content() {
        Column {

            val navigator = LocalNavigator.currentOrThrow

            Button(onClick = { navigator.pop() }) {
                Text(text = stringResource(Res.string.goto_map))
            }
        }


    }
}
