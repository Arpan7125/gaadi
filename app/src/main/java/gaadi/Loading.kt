package gaadi

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface Load<out T> {
    data object Busy : Load<Nothing>
    data class Ready<T>(val value: T) : Load<T>
    data class Failed(val why: String) : Load<Nothing>
}

/** Loads one thing, and keeps it while the phone is turned. */
class Loader<T>(private val work: suspend () -> T) : ViewModel() {
    private val now = MutableStateFlow<Load<T>>(Load.Busy)
    val state = now.asStateFlow()
    private var job: Job? = null

    init { start() }

    fun start() {
        if (job?.isActive == true) return
        now.value = Load.Busy
        job = viewModelScope.launch {
            now.value = try {
                Load.Ready(work())
            } catch (e: CarProblem) {
                Load.Failed(e.message.orEmpty())
            }
        }
    }
}

/** Shows [content] once [work] is done, and otherwise a sign of waiting or what went wrong. */
@Composable
fun <T> Loaded(key: String, work: suspend () -> T, top: @Composable () -> Unit = {}, content: @Composable (T) -> Unit) {
    val loader: Loader<T> = viewModel(key = key, factory = viewModelFactory { initializer { Loader(work) } })
    val state by loader.state.collectAsStateWithLifecycle()
    when (val now = state) {
        is Load.Ready -> content(now.value)
        is Load.Busy -> Column(Modifier.verticalScroll(rememberScrollState())) { top(); Middle { CircularProgressIndicator(Modifier.semantics { contentDescription = "Loading" }) } }
        is Load.Failed -> Column(Modifier.verticalScroll(rememberScrollState())) { top(); Middle {
            Text(now.why, Modifier.semantics { liveRegion = LiveRegionMode.Polite }, style = MaterialTheme.typography.titleMedium)
            Button(onClick = loader::start) { Text("Try again") }
        } }
    }
}

@Composable
fun Middle(content: @Composable () -> Unit) = Column(
    Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 48.dp),
    verticalArrangement = Arrangement.spacedBy(20.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
) { content() }
