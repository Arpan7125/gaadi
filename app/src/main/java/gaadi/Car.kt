package gaadi

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParseException

/** What a car burns. It decides the unit, and whether one price is enough to work out a cost. */
enum class Energy { PETROL, DIESEL, ELECTRIC, PLUG_IN, OTHER }

/** One version of a car, in the units used in India. Null means that the source doesn't say. */
data class Car(
    val id: Int,
    val year: Int,
    val make: String,
    val model: String,
    val version: String,
    val energy: Energy,
    val fuel: String,
    val kmPerLitre: Double?,
    val cityKmPerLitre: Double?,
    val highwayKmPerLitre: Double?,
    val kwhPer100Km: Double?,
    val rangeKm: Int?,
    val co2PerKm: Int?,
    val drive: String,
    val gearbox: String,
    val size: String,
) {
    val name get() = "$year $make $model"
}

data class Choice(val text: String, val value: String)

private const val KM_PER_MILE = 1.609344
private const val LITRES_PER_US_GALLON = 3.785411784

fun kmPerLitre(mpg: Double) = mpg * KM_PER_MILE / LITRES_PER_US_GALLON

/**
 * The service sends a list of choices in three shapes: a list, a single object when there is only one, and null when
 * there are none.
 */
fun readChoices(json: JsonElement?): List<Choice> {
    if (json == null || json.isJsonNull) return emptyList()
    if (!json.isJsonObject) throw JsonParseException("Not a menu")
    val items = json.asJsonObject["menuItem"] ?: throw JsonParseException("Not a menu")
    val all = if (items.isJsonArray) items.asJsonArray.toList() else listOf(items)
    return all.map {
        if (!it.isJsonObject) throw JsonParseException("Not a menu item")
        Choice(it.asJsonObject.text("text"), it.asJsonObject.text("value"))
    }.filter { it.value.isNotEmpty() }
}

fun readCar(json: JsonElement?): Car {
    if (json == null || !json.isJsonObject) throw JsonParseException("Not a car")
    val from = json.asJsonObject
    val kind = from.text("atvType")
    val fuel = from.text("fuelType1")
    val energy = when {
        kind == "Plug-in Hybrid" -> Energy.PLUG_IN
        fuel == "Electricity" -> Energy.ELECTRIC
        fuel == "Diesel" -> Energy.DIESEL
        fuel.endsWith("Gasoline") -> Energy.PETROL
        else -> Energy.OTHER
    }
    // For an electric or a hydrogen car this field holds a made-up "petrol equivalent", which would only confuse.
    val burns = energy == Energy.PETROL || energy == Energy.DIESEL || energy == Energy.PLUG_IN
    fun litres(name: String) = if (burns) from.number(name)?.let(::kmPerLitre) else null
    // In a plug-in car "range" is empty and "rangeA" holds the electric part.
    val miles = if (energy == Energy.PLUG_IN) from.number("rangeA") else from.number("range")
    val engine = listOfNotNull(
        from.number("displ")?.let { "%.1f L".format(java.util.Locale.ROOT, it) },
        from.number("cylinders")?.let { "${it.toInt()} cylinders" },
        "turbo".takeIf { from.text("tCharger").isNotEmpty() },
        "supercharger".takeIf { from.text("sCharger").isNotEmpty() },
        from.text("evMotor").ifEmpty { null },
        from.text("trany").ifEmpty { null },
        from.text("eng_dscr").ifEmpty { null }, // sometimes the only difference between two versions
    )
    return Car(
        id = from.number("id")?.toInt() ?: throw JsonParseException("A car without an ID"),
        year = from.number("year")?.toInt() ?: throw JsonParseException("A car without a year"),
        make = from.text("make"),
        model = from.text("model"),
        version = engine.joinToString(", "),
        energy = energy,
        fuel = when (energy) {
            Energy.PETROL -> when {
                from.text("fuelType2").isNotEmpty() -> "Petrol or " + from.text("fuelType2").let { if (it == "E85") it else it.lowercase() }
                kind == "Hybrid" -> "Petrol, hybrid"
                else -> "Petrol"
            }
            Energy.PLUG_IN -> "Petrol and electricity"
            Energy.ELECTRIC -> "Electricity"
            else -> fuel
        },
        kmPerLitre = litres("comb08"),
        cityKmPerLitre = litres("city08"),
        highwayKmPerLitre = litres("highway08"),
        kwhPer100Km = if (energy == Energy.ELECTRIC || energy == Energy.PLUG_IN) from.number("combE")?.let { it / KM_PER_MILE } else null,
        rangeKm = miles?.let { (it * KM_PER_MILE).toInt() },
        co2PerKm = if (energy == Energy.ELECTRIC || fuel == "Hydrogen") 0 else from.number("co2TailpipeGpm")?.let { Math.round(it / KM_PER_MILE).toInt() },
        drive = from.text("drive"),
        gearbox = from.text("trany"),
        size = from.text("VClass"),
    )
}

/** Rupees for a month, or null where one price cannot give an honest answer. */
fun monthlyCost(car: Car, kmPerMonth: Double, price: Double): Double? = when (car.energy) {
    Energy.PETROL, Energy.DIESEL -> car.kmPerLitre?.let { kmPerMonth / it * price }
    Energy.ELECTRIC -> car.kwhPer100Km?.let { kmPerMonth / 100 * it * price }
    Energy.PLUG_IN, Energy.OTHER -> null
}

private fun JsonObject.text(name: String): String =
    this[name]?.takeIf { it.isJsonPrimitive }?.asString?.trim().orEmpty()

/** The service writes 0, -1 or nothing at all where it has no figure. */
private fun JsonObject.number(name: String): Double? =
    text(name).toDoubleOrNull()?.takeIf { it > 0 && it.isFinite() }
