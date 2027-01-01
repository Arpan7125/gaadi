package gaadi

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navOptions

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { GaadiTheme { Gaadi(application as GaadiApp) } }
    }
}

private fun NavBackStackEntry.text(name: String) = arguments?.getString(name).orEmpty()

@Composable
fun Gaadi(app: GaadiApp) {
    val nav = rememberNavController()
    val here = nav.currentBackStackEntryAsState().value?.destination?.route.orEmpty()
    val saved = here == "saved" || here.startsWith("compare")
    fun tab(route: String) = nav.navigate(route, navOptions { popUpTo("makes") { inclusive = route == "makes" }; launchSingleTop = true })
    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(selected = !saved, onClick = { tab("makes") }, icon = { Icon(Icons.Default.Search, null) }, label = { Text("Find a car") })
                NavigationBarItem(selected = saved, onClick = { tab("saved") }, icon = { Icon(Icons.Default.Favorite, null) }, label = { Text("Saved") })
            }
        },
    ) { edges ->
        // Without a fade: while a page fades out, it still lies on top and swallows the next tap.
        NavHost(
            nav, startDestination = "makes", modifier = Modifier.padding(edges).consumeWindowInsets(edges).imePadding(),
            enterTransition = { EnterTransition.None }, exitTransition = { ExitTransition.None },
        ) {
            composable("makes") { MakesPage(app.cars) { year, make -> nav.navigate("models?year=$year&make=${Uri.encode(make)}") } }
            composable("models?year={year}&make={make}") { at ->
                val year = at.text("year").toIntOrNull() ?: 0
                val make = at.text("make")
                ModelsPage(app.cars, year, make, nav::navigateUp) { nav.navigate("versions?year=$year&make=${Uri.encode(make)}&model=${Uri.encode(it)}") }
            }
            composable("versions?year={year}&make={make}&model={model}") { at ->
                VersionsPage(app.cars, at.text("year").toIntOrNull() ?: 0, at.text("make"), at.text("model"), nav::navigateUp) { nav.navigate("car?id=$it") }
            }
            composable("car?id={id}") { at -> CarPage(app, at.text("id").toIntOrNull() ?: 0, nav::navigateUp) }
            composable("saved") { SavedPage(app, { nav.navigate("car?id=$it") }, { a, b -> nav.navigate("compare?a=$a&b=$b") }, { tab("makes") }) }
            composable("compare?a={a}&b={b}") { at -> ComparePage(app, at.text("a").toIntOrNull() ?: 0, at.text("b").toIntOrNull() ?: 0, nav::navigateUp) }
        }
    }
}
