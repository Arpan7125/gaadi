package gaadi

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.lifecycle.Lifecycle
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
    // The first page stays below the others, so its year and search are still there.
    fun tab(route: String) = nav.navigate(route, navOptions { popUpTo("makes"); launchSingleTop = true })
    // A page that is already leaving doesn't react, so a double tap opens or closes only one page.
    fun NavBackStackEntry.go(how: () -> Unit) { if (lifecycle.currentState == Lifecycle.State.RESUMED) how() }
    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(selected = !saved, onClick = { tab("makes") }, icon = { Icon(Icons.Default.Search, null) }, label = { Text("Find a car") })
                NavigationBarItem(selected = saved, onClick = { tab("saved") }, icon = { Icon(Icons.Default.Favorite, null) }, label = { Text("Saved") })
            }
        },
    ) { edges ->
        NavHost(nav, startDestination = "makes", modifier = Modifier.padding(edges).consumeWindowInsets(edges).imePadding()) {
            composable("makes") { at -> MakesPage(app.cars) { year, make -> at.go { nav.navigate("models?year=$year&make=${Uri.encode(make)}") } } }
            composable("models?year={year}&make={make}") { at ->
                val year = at.text("year").toIntOrNull() ?: 0
                val make = at.text("make")
                ModelsPage(app.cars, year, make, { at.go { nav.navigateUp() } }) { model -> at.go { nav.navigate("versions?year=$year&make=${Uri.encode(make)}&model=${Uri.encode(model)}") } }
            }
            composable("versions?year={year}&make={make}&model={model}") { at ->
                VersionsPage(app.cars, at.text("year").toIntOrNull() ?: 0, at.text("make"), at.text("model"), { at.go { nav.navigateUp() } }) { id -> at.go { nav.navigate("car?id=$id") } }
            }
            composable("car?id={id}") { at -> CarPage(app, at.text("id").toIntOrNull() ?: 0) { at.go { nav.navigateUp() } } }
            composable("saved") { at -> SavedPage(app, { id -> at.go { nav.navigate("car?id=$id") } }, { a, b -> at.go { nav.navigate("compare?a=$a&b=$b") } }, { tab("makes") }) }
            composable("compare?a={a}&b={b}") { at -> ComparePage(app, at.text("a").toIntOrNull() ?: 0, at.text("b").toIntOrNull() ?: 0) { at.go { nav.navigateUp() } } }
        }
    }
}
