package gaadi

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

private val INDIA = Locale.forLanguageTag("en-IN")
private fun one(number: Double) = "%.1f".format(Locale.ROOT, number)
private fun rupees(amount: Double) = "₹" + NumberFormat.getIntegerInstance(INDIA).format(amount)

/** What a person typed as a number: "1,000" and "104.5" count, and nothing below zero or absurd does. */
fun typed(text: String): Double? = text.replace(",", "").trim().toDoubleOrNull()?.takeIf { it > 0 && it <= 1_000_000 }

private fun noReading(car: Car) =
    if (car.energy == Energy.OTHER) "This app can't show the use of a car that runs on ${car.fuel.lowercase()}." else "The source has no figure for what this car uses."

/** The one big number of a car. An electric car is better when its needle stays low, and the words say so. */
private class Reading(val number: Double, val unit: String, val full: Double, val note: String)

private fun reading(car: Car) = when {
    car.kmPerLitre != null -> Reading(car.kmPerLitre, "km per litre", 30.0, if (car.energy == Energy.PLUG_IN || car.fuel.startsWith("Petrol or")) "On petrol. More is better." else "More is better.")
    car.kwhPer100Km != null -> Reading(car.kwhPer100Km, "kWh per 100 km", 40.0, "Less is better.")
    else -> null
}

@Composable
private fun Gauge(car: Car) {
    val read = reading(car)
    val turn = remember { Animatable(0f) }
    LaunchedEffect(car.id) {
        turn.animateTo(((read?.number ?: 0.0) / (read?.full ?: 1.0)).coerceIn(0.0, 1.0).toFloat(), spring(0.55f, Spring.StiffnessVeryLow))
    }
    Column(
        Modifier.fillMaxWidth().background(Petrol, RoundedCornerShape(20.dp)).padding(20.dp).clearAndSetSemantics {
            contentDescription = read?.let { "${one(it.number)} ${it.unit}. ${it.note}" } ?: noReading(car)
        },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (read == null) return@Column Text(noReading(car), color = Color.White)
        Box(contentAlignment = Alignment.BottomCenter) {
            Canvas(Modifier.widthIn(max = 320.dp).fillMaxWidth().aspectRatio(1.75f)) {
                val thick = 14.dp.toPx()
                val middle = Offset(size.width / 2, size.height - thick)
                val round = minOf(size.width / 2, size.height) - thick * 1.5f
                val corner = Offset(middle.x - round, middle.y - round)
                drawArc(Dial.copy(alpha = .3f), 180f, 180f, false, corner, Size(round * 2, round * 2), style = Stroke(thick, cap = StrokeCap.Round))
                drawArc(Needle, 180f, 180f * turn.value.coerceIn(0f, 1f), false, corner, Size(round * 2, round * 2), style = Stroke(thick, cap = StrokeCap.Round))
                for (i in 0..6) {
                    val a = Math.PI * (1 + i / 6.0)
                    fun at(r: Float) = Offset(middle.x + r * cos(a).toFloat(), middle.y + r * sin(a).toFloat())
                    drawLine(Dial, at(round - thick * 1.1f), at(round - thick * 1.9f), 2.dp.toPx())
                }
                val a = Math.PI * (1 + turn.value.coerceIn(0f, 1f))
                fun at(r: Float) = Offset(middle.x + r * cos(a).toFloat(), middle.y + r * sin(a).toFloat())
                drawLine(Color.White, at(round * .62f), at(round + thick * .5f), 4.dp.toPx(), StrokeCap.Round)
            }
            Text(one(read.number), color = Color.White, fontSize = 52.sp, fontWeight = FontWeight.Bold)
        }
        Text(read.unit, color = Color.White, style = MaterialTheme.typography.titleMedium)
        Text(read.note, color = Dial)
    }
}

/** All figures of a car, in the same order on every page. */
private fun facts(car: Car): List<Pair<String, String?>> = listOf(
    "Runs on" to car.fuel,
    "Combined" to car.kmPerLitre?.let { "${one(it)} km/l" + if (car.energy == Energy.PLUG_IN) " on petrol" else "" },
    "In the city" to car.cityKmPerLitre?.let { "${one(it)} km/l" },
    "On the highway" to car.highwayKmPerLitre?.let { "${one(it)} km/l" },
    "Electricity" to car.kwhPer100Km?.let { "${one(it)} kWh/100 km" },
    "Range" to car.rangeKm?.let { "$it km" + if (car.energy == Energy.PLUG_IN) " on electricity" else "" },
    "CO₂ from the exhaust" to car.co2PerKm?.let { "$it g/km" + if (car.energy == Energy.PLUG_IN) " if charged often" else "" },
    "Engine" to car.version,
    "Drive" to car.drive,
    "Size" to car.size,
).map { (name, value) -> name to value?.ifEmpty { null } }

@Composable
private fun Source() = Text(
    "Figures from fueleconomy.gov, measured in US tests and turned into Indian units. A car with the same name in India can have another engine.",
    Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium,
)

@Composable
private fun Cost(app: GaadiApp, car: Car, kept: Kept) {
    val electric = car.energy == Energy.ELECTRIC
    Text("What it costs to drive", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
    if (car.energy == Energy.PLUG_IN) return Text("That depends on how often you charge it, so this app doesn't guess.")
    if (monthlyCost(car, 1.0, 1.0) == null) return Text("The figures aren't enough to work this out.")
    // The field keeps its own text, because saving it takes a moment.
    var distance by rememberSaveable { mutableStateOf(kept.kmPerMonth) }
    var price by rememberSaveable { mutableStateOf(kept.prices[car.energy].orEmpty()) }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        val numbers = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        OutlinedTextField(
            distance, { new -> distance = new.take(9); app.scope.launch { app.garage.distance(distance) } }, Modifier.weight(1f),
            label = { Text("Km per month") }, singleLine = true, keyboardOptions = numbers, isError = distance.isNotEmpty() && typed(distance) == null,
        )
        OutlinedTextField(
            price, { new -> price = new.take(9); app.scope.launch { app.garage.price(car.energy, price) } }, Modifier.weight(1f),
            label = { Text(if (electric) "₹ per unit" else "₹ per litre") }, singleLine = true, keyboardOptions = numbers, isError = price.isNotEmpty() && typed(price) == null,
        )
    }
    val km = typed(distance)
    val each = typed(price)
    if (km == null || each == null) {
        Text(if (electric) "Enter what you pay for one unit (kWh)." else "Enter what you pay for one litre of ${if (car.energy == Energy.DIESEL) "diesel" else "petrol"}.")
    } else {
        Text("${rupees(monthlyCost(car, km, each)!!)} a month", style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
private fun CarBody(app: GaadiApp, car: Car, back: () -> Unit) {
    val kept by app.garage.kept.collectAsStateWithLifecycle()
    val saved = kept.cars.any { it.id == car.id }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        Title(car.model, back, "${car.year} ${car.make}")
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Gauge(car)
            // "Remove" is not where "Save" was, so a double tap can't undo itself.
            if (saved) Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Text("Saved on this phone", fontWeight = FontWeight.SemiBold)
                OutlinedButton({ app.scope.launch { app.garage.remove(car) } }) { Text("Remove") }
            } else Button({ app.scope.launch { app.garage.keep(car) } }, Modifier.fillMaxWidth()) { Text("Save this car") }
            Cost(app, car, kept)
            Column {
                for ((name, value) in facts(car)) if (value != null) {
                    Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}.padding(vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(name, Modifier.weight(.45f), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(value, Modifier.weight(.55f), fontWeight = FontWeight.SemiBold)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
            Source()
        }
    }
}

@Composable
fun CarPage(app: GaadiApp, id: Int, back: () -> Unit) {
    // A saved car opens without a connection. It stays open when it is removed from the saved ones here.
    val own = remember(id) { app.garage.kept.value.cars.find { it.id == id } }
    if (own != null) return CarBody(app, own, back)
    Column {
        Loaded("car", { app.cars.car(id) }, top = { Title("Car", back) }) { CarBody(app, it, back) }
    }
}

@Composable
fun SavedPage(app: GaadiApp, open: (Int) -> Unit, compare: (Int, Int) -> Unit, find: () -> Unit) {
    val kept by app.garage.kept.collectAsStateWithLifecycle()
    var chosen by rememberSaveable { mutableStateOf(listOf<Int>()) }
    val picked = chosen.filter { id -> kept.cars.any { it.id == id } }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        Title("Saved cars")
        if (kept.cars.isEmpty()) {
            Middle {
                Text("Cars you save stay here, also without a connection.")
                Button(find) { Text("Find a car") }
            }
        }
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (kept.cars.size > 1) {
                Button({ compare(picked[0], picked[1]) }, Modifier.fillMaxWidth(), enabled = picked.size == 2) { Text(if (picked.size == 2) "Compare these two" else "Choose two to compare") }
            }
            for (car in kept.cars) {
                Surface({ open(car.id) }, Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceContainerHighest) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(car.name, style = MaterialTheme.typography.titleMedium)
                            if (car.version.isNotEmpty()) Text(car.version, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            reading(car)?.let { Text("${one(it.number)} ${it.unit}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) }
                            TextButton({ app.scope.launch { app.garage.remove(car) } }, Modifier.semantics { contentDescription = "Remove ${car.name}" }) { Text("Remove") }
                        }
                        if (kept.cars.size > 1) {
                            Checkbox(
                                car.id in picked,
                                { on -> chosen = if (on) (picked + car.id).takeLast(2) else picked - car.id },
                                Modifier.semantics { contentDescription = "Compare ${car.name}" },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ComparePage(app: GaadiApp, a: Int, b: Int, back: () -> Unit) {
    val kept by app.garage.kept.collectAsStateWithLifecycle()
    val left = kept.cars.find { it.id == a }
    val right = kept.cars.find { it.id == b }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        Title("Side by side", back)
        if (left == null || right == null) return@Column Middle { Text("One of these cars is no longer saved.") }
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
            fun cost(car: Car): String? {
                if (car.energy == Energy.PLUG_IN) return "Depends on charging"
                if (monthlyCost(car, 1.0, 1.0) == null) return null
                val km = typed(kept.kmPerMonth) ?: return "Enter a distance on the car's page"
                val price = typed(kept.prices[car.energy].orEmpty()) ?: return "Enter a price on the car's page"
                return monthlyCost(car, km, price)?.let(::rupees)
            }
            val rows = facts(left).zip(facts(right)).map { (l, r) -> Triple(l.first, l.second, r.second) } +
                Triple(if (typed(kept.kmPerMonth) == null) "Cost a month" else "Cost of ${kept.kmPerMonth} km a month", cost(left), cost(right))
            Row(Modifier.padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                for (car in listOf(left, right)) Text(car.name, Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.titleMedium)
            }
            for ((name, l, r) in rows) if (l != null || r != null) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Column(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}.padding(vertical = 10.dp)) {
                    Text(name, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        for (value in listOf(l, r)) Text(value ?: "No figure", Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Source()
        }
    }
}
