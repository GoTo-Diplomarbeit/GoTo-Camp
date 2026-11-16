package at.kamp.goto_camp.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow

class NavigationScreen: Screen {
    @Composable
    override fun Content() {
        Column {
            Map.Render()

            val navigator = LocalNavigator.currentOrThrow

            Button(onClick = {navigator.pop()}) {
                Text(text = "Goto Map")
            }
        }


    }
}

object Map {
    init {

    }

    @Composable
    fun Render() {
        Text("Map")
    }
}