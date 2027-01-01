package gaadi

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
fun Title(text: String, back: (() -> Unit)? = null, above: String? = null) = Row(
    Modifier.fillMaxWidth().padding(start = if (back == null) 20.dp else 4.dp, end = 20.dp, top = 16.dp, bottom = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
) {
    if (back != null) IconButton(onClick = back) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
    Column {
        if (above != null) Text(above, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
    }
}

/** A list with a search field above it. */
@Composable
private fun Names(names: List<String>, hint: String, nothing: String, key: Any, open: (String) -> Unit) {
    var search by rememberSaveable(key) { mutableStateOf("") }
    val words = search.trim().split(Regex("\\s+"))
    val shown = names.filter { name -> words.all { name.contains(it, ignoreCase = true) } }
    if (names.isEmpty()) return Middle { Text(nothing) }
    OutlinedTextField(search, { search = it }, Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp), label = { Text(hint) }, singleLine = true)
    if (shown.isEmpty()) return Middle { Text("Nothing here is called “${search.trim()}”.") }
    LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
        items(shown, key = { it }) { name ->
            Text(
                name,
                Modifier.fillMaxWidth().clickable { open(name) }.heightIn(min = 56.dp).padding(horizontal = 20.dp, vertical = 16.dp),
                style = MaterialTheme.typography.titleMedium,
            )
            HorizontalDivider(Modifier.padding(horizontal = 20.dp), color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@Composable
fun MakesPage(cars: Cars, open: (Int, String) -> Unit) = Column {
    Title("Which car?")
    Loaded("years", cars::years) { years ->
        if (years.isEmpty()) return@Loaded Middle { Text("The car service has no cars right now.") }
        // The newest year is still filling up, so the one before it is the better start.
        var year by rememberSaveable { mutableIntStateOf(years.getOrElse(1) { years[0] }) }
        val at = rememberLazyListState((years.indexOf(year) - 1).coerceAtLeast(0))
        Column {
            LazyRow(state = at, contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(years) { FilterChip(it == year, { year = it }, { Text("$it") }) }
            }
            Loaded("makes $year", { cars.makes(year) }) { makes ->
                Column { Names(makes.distinct(), "Search the makers", "No makers are listed for $year.", "makes") { open(year, it) } }
            }
        }
    }
}

@Composable
fun ModelsPage(cars: Cars, year: Int, make: String, back: () -> Unit, open: (String) -> Unit) = Column {
    Title(make, back, "$year")
    Loaded("models", { cars.models(year, make) }) { models ->
        Column { Names(models.distinct(), "Search the models", "No models are listed.", "models", open) }
    }
}

@Composable
fun VersionsPage(cars: Cars, year: Int, make: String, model: String, back: () -> Unit, open: (String) -> Unit) = Column {
    Title(model, back, "$year $make")
    Loaded("versions", { cars.versions(year, make, model) }) { versions ->
        if (versions.isEmpty()) return@Loaded Middle { Text("No versions are listed.") }
        LazyColumn {
            items(versions) { version ->
                Text(
                    version.text,
                    Modifier.fillMaxWidth().clickable { open(version.value) }.heightIn(min = 56.dp).padding(horizontal = 20.dp, vertical = 16.dp),
                    style = MaterialTheme.typography.titleMedium,
                )
                HorizontalDivider(Modifier.padding(horizontal = 20.dp), color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}
