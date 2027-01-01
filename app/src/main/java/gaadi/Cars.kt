package gaadi

import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonParseException
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path
import retrofit2.http.Query
import java.io.File
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/** The fuel economy service of the US Environmental Protection Agency. It is public and needs no key. */
interface FuelApi {
    @Headers("Accept: application/json")
    @GET("ws/rest/vehicle/menu/year")
    suspend fun years(): ResponseBody

    @Headers("Accept: application/json")
    @GET("ws/rest/vehicle/menu/make")
    suspend fun makes(@Query("year") year: Int): ResponseBody

    @Headers("Accept: application/json")
    @GET("ws/rest/vehicle/menu/model")
    suspend fun models(@Query("year") year: Int, @Query("make") make: String): ResponseBody

    @Headers("Accept: application/json")
    @GET("ws/rest/vehicle/menu/options")
    suspend fun versions(@Query("year") year: Int, @Query("make") make: String, @Query("model") model: String): ResponseBody

    @Headers("Accept: application/json")
    @GET("ws/rest/vehicle/{id}")
    suspend fun car(@Path("id") id: Int): ResponseBody
}

/** A problem in words for the person with the phone. */
class CarProblem(message: String, cause: Throwable? = null) : Exception(message, cause)

class Cars(baseUrl: String) {
    private val api: FuelApi = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(
            OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .callTimeout(40, TimeUnit.SECONDS)
                .build(),
        )
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(FuelApi::class.java)

    // The lists hardly ever change, so going back must not load them again.
    private val seen = ConcurrentHashMap<String, Any>()

    suspend fun years(): List<Int> = once("years") { choices(api.years()).mapNotNull { it.value.toIntOrNull() } }
    suspend fun makes(year: Int) = once("makes $year") { choices(api.makes(year)).map { it.value } }
    suspend fun models(year: Int, make: String) = once("models $year $make") { choices(api.models(year, make)).map { it.value } }
    suspend fun versions(year: Int, make: String, model: String) =
        once("versions $year $make $model") { choices(api.versions(year, make, model)) }

    suspend fun car(id: Int): Car = once("car $id") { readCar(json(api.car(id))) }

    private suspend fun <T : Any> once(key: String, load: suspend () -> T): T {
        @Suppress("UNCHECKED_CAST")
        (seen[key] as T?)?.let { return it }
        return withContext(Dispatchers.IO) {
            try {
                load()
            } catch (e: HttpException) {
                throw CarProblem(if (e.code() == 404) "This car is no longer listed." else "The car service has a problem right now. Try again later.", e)
            } catch (e: JsonParseException) {
                throw CarProblem("The car service sent something this app doesn't understand.", e)
            } catch (e: IOException) {
                throw CarProblem("The car service can't be reached. Check your connection and try again.", e)
            }
        }.also { if (it !is List<*> || it.isNotEmpty()) seen[key] = it }
    }

    private fun choices(body: ResponseBody) = readChoices(json(body))

    /** "null" is an answer and means that there is nothing. An empty answer is a mistake. */
    private fun json(body: ResponseBody): JsonElement =
        body.use { Gson().fromJson(it.string(), JsonElement::class.java) } ?: throw JsonParseException("An empty answer")
}

/** What a person keeps on the phone: saved cars, which also open without a connection, and what they pay and drive. */
data class Kept(
    val cars: List<Car> = emptyList(),
    val kmPerMonth: String = "1000",
    val prices: Map<Energy, String> = emptyMap(),
)

class Garage(private val file: File) {
    private val gson = Gson()
    private val writing = Mutex()
    private val state = MutableStateFlow(read())
    val kept: StateFlow<Kept> = state.asStateFlow()

    suspend fun keep(car: Car) = change { now -> if (now.cars.any { it.id == car.id }) now else now.copy(cars = now.cars + car) }
    suspend fun remove(car: Car) = change { now -> now.copy(cars = now.cars.filter { it.id != car.id }) }

    suspend fun distance(text: String) = change { it.copy(kmPerMonth = text) }
    suspend fun price(energy: Energy, text: String) = change { it.copy(prices = it.prices + (energy to text)) }

    private suspend fun change(how: (Kept) -> Kept) = writing.withLock {
        state.value = how(state.value)
        withContext(Dispatchers.IO) {
            // Written beside the old file and then swapped, so that a dying phone leaves the old one.
            val next = File(file.path + ".new")
            try {
                next.writeText(gson.toJson(state.value))
                if (!next.renameTo(file)) throw IOException("Could not save")
            } catch (_: IOException) {
                next.delete() // The phone is full. What is on the screen stays right until the app closes.
            }
        }
    }

    private fun read(): Kept = try {
        val raw: Kept? = gson.fromJson(file.readText(), object : TypeToken<Kept>() {}.type)
        // Gson doesn't know that these can't be null.
        @Suppress("UNNECESSARY_SAFE_CALL", "USELESS_ELVIS", "SENSELESS_COMPARISON")
        Kept(
            (raw?.cars ?: emptyList()).filter { it != null && it.energy != null && listOf(it.make, it.model, it.version, it.fuel, it.drive, it.gearbox, it.size).all { text -> text != null } },
            raw?.kmPerMonth ?: "1000",
            raw?.prices ?: emptyMap(),
        )
    } catch (_: IOException) {
        Kept()
    } catch (_: JsonParseException) {
        Kept()
    }
}
