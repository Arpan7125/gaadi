package gaadi

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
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

@Composable
private fun Line(text: String, open: () -> Unit) {
    Text(
        text,
        Modifier.fillMaxWidth().clickable(onClick = open).heightIn(min = 56.dp).padding(horizontal = 20.dp, vertical = 16.dp),
        style = MaterialTheme.typography.titleMedium,
    )
    HorizontalDivider(Modifier.padding(horizontal = 20.dp), color = MaterialTheme.colorScheme.outlineVariant)
}

/** A list with a search field. Everything scrolls together, so a phone on its side has room for the names too. */
@Composable
private fun Names(names: List<String>, hint: String, nothing: String, search: String, type: (String) -> Unit, top: @Composable () -> Unit, open: (String) -> Unit) {
    val words = search.trim().split(Regex("\\s+"))
    val shown = names.filter { name -> words.all { name.contains(it, ignoreCase = true) } }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        item { Column { top() } }
        if (names.isEmpty()) item { Middle { Text(nothing) } }
        else item {
            OutlinedTextField(
                search, type, Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp), label = { Text(hint) }, singleLine = true,
                trailingIcon = if (search.isEmpty()) null else ({ IconButton({ type("") }) { Icon(Icons.Default.Clear, "Clear the search") } }),
            )
        }
        if (names.isNotEmpty() && shown.isEmpty()) item { Middle { Text("Nothing here is called “${search.trim()}”.") } }
        items(shown, key = { it }) { name -> Line(name) { open(name) } }
    }
}

@Composable
fun MakesPage(cars: Cars, open: (Int, String) -> Unit) = Column {
    Loaded("years", cars::years, top = { Title("Which car?") }) { years ->
        if (years.isEmpty()) return@Loaded Column { Title("Which car?"); Middle { Text("The car service has no cars right now.") } }
        // The newest year is still filling up, so the one before it is the better start.
        var year by rememberSaveable { mutableIntStateOf(years.getOrElse(1) { years[0] }) }
        var search by rememberSaveable { mutableStateOf("") }
        val at = rememberLazyListState((years.indexOf(year) - 1).coerceAtLeast(0))
        val top = @Composable {
            Title("Which car?")
            LazyRow(state = at, contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(years) { FilterChip(it == year, { year = it }, { Text("$it") }) }
            }
        }
        Loaded("makes $year", { cars.makes(year) }, top) { makes ->
            Names(makes.distinct(), "Search the makers", "No makers are listed for $year.", search, { search = it }, top) { open(year, it) }
        }
    }
}

@Composable
fun ModelsPage(cars: Cars, year: Int, make: String, back: () -> Unit, open: (String) -> Unit) = Column {
    var search by rememberSaveable { mutableStateOf("") }
    val top = @Composable { Title(make, back, "$year") }
    Loaded("models", { cars.models(year, make) }, top) { models ->
        Names(models.distinct(), "Search the models", "No models are listed.", search, { search = it }, top, open)
    }
}

@Composable
fun VersionsPage(cars: Cars, year: Int, make: String, model: String, back: () -> Unit, open: (String) -> Unit) = Column {
    val top = @Composable { Title(model, back, "$year $make") }
    Loaded("versions", { cars.versions(year, make, model) }, top) { versions ->
        LazyColumn(Modifier.fillMaxSize()) {
            item { top() }
            if (versions.isEmpty()) item { Middle { Text("No versions are listed.") } }
            items(versions) { version -> Line(version.text) { open(version.value) } }
        }
    }
}
