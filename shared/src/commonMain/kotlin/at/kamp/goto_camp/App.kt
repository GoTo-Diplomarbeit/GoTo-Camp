package at.kamp.goto_camp

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import at.kamp.goto_camp.screens.ConnectionScreen
import cafe.adriel.voyager.navigator.Navigator

@Composable
fun App() {
    MaterialTheme {
        Navigator(ConnectionScreen())
    }
}