package com.example.rickmorty

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.rickmorty.characters.character.CharacterPage
import com.example.rickmorty.characters.mainpage.MainPageView
import com.example.rickmorty.ui.theme.RickMortyTheme
import org.koin.android.ext.android.get


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RickMortyTheme {
                val navController = rememberNavController()
                val navigator =  get<Navigator>()
                LaunchedEffect(navController) {
                   navigator.init(navController)
                }

                NavHost(navController = navController, startDestination = navigator.mainPage) {
                    composable(navigator.mainPage) {
                        MainPageView()
                    }

                    composable(navigator.characterPagePattern) {
                        val characterId = it.arguments?.getString("character") ?: "1"
                        CharacterPage(characterId)
                    }
                }
            }
        }
    }
}




@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    RickMortyTheme {
        Greeting("Android")
    }
}