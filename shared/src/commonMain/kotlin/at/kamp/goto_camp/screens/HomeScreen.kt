package at.kamp.goto_camp.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import at.kamp.goto_camp.i18n.AppLanguage
import at.kamp.goto_camp.i18n.LocalLanguage
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import goto_camp.shared.generated.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

// TODO:
class HomeScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow

        Scaffold { innerPadding ->
            Column(
                Modifier.padding(innerPadding).clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { navigator.push(ConnectionScreen()) }
                )
            ) {

                val language = LocalLanguage.current

                val (flag, other) = when (language.current) {
                    AppLanguage.DE -> Res.drawable.Flag_of_Germany to AppLanguage.EN
                    AppLanguage.EN -> Res.drawable.English_language to AppLanguage.DE
                }

                Image(
                    painter = painterResource(flag),
                    contentDescription = stringResource(Res.string.language),
                    modifier = Modifier.height(50.dp).clickable { language.select(other) })



                Spacer(Modifier.weight(1f))

                Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                    Text("GoTo", fontSize = 50.sp)
                }


                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Image(
                        painter = painterResource(Res.drawable.logo),
                        contentDescription = "GoTo logo",
                        modifier = Modifier.height(250.dp)
                    )
                }
                Spacer(Modifier.height(20.dp))

                Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(Res.string.tap_to_start), fontSize = 15.sp)
                }


                Spacer(Modifier.weight(1f))



                Row {
                    Image(
                        painter = painterResource(Res.drawable.SBS_logo),
                        contentDescription = "SBS logo",
                        modifier = Modifier.height(50.dp)
                    )
                    Spacer(Modifier.weight(1f))
                    Image(
                        painter = painterResource(Res.drawable.HTBLuVA_Salzburg_Logo),
                        contentDescription = "HTL logo",
                        modifier = Modifier.height(50.dp)
                    )
                }

                // spacing for search bar?
                Spacer(Modifier.height(20.dp))

            }
        }


    }

}

/** "Sprache: DE | EN" — the active language is bold and highlighted. */
@Composable
private fun LanguageToggle() {
    val language = LocalLanguage.current

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(Res.string.language) + ":")
        AppLanguage.entries.forEach { option ->
            val selected = option == language.current
            TextButton(onClick = { language.select(option) }) {
                Text(
                    text = option.code.uppercase(),
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    color = if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
