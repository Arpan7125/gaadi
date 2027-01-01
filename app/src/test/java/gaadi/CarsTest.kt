package gaadi

import com.google.gson.JsonParser
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class CarsTest {
    @get:Rule val folder = TemporaryFolder()
    private val server = MockWebServer()
    private val cars by lazy { Cars(server.url("/").toString()) }

    @After fun stop() = server.shutdown()

    private fun answer(body: String, code: Int = 200) = server.enqueue(MockResponse().setResponseCode(code).setBody(body))
    private fun problem(work: suspend () -> Unit) = assertThrows(CarProblem::class.java) { runBlocking { work() } }.message!!
    private fun car(vararg fields: Pair<String, String>) = readCar(
        JsonParser.parseString(
            (mapOf("id" to "1", "year" to "2026", "make" to "Toyota", "model" to "Corolla", "fuelType1" to "Regular Gasoline") + fields)
                .entries.joinToString(",", "{", "}") { "\"${it.key}\":\"${it.value}\"" },
        ),
    )

    @Test fun `the three shapes of a menu`() = runBlocking {
        answer("""{"menuItem":[{"text":"Audi","value":"Audi"},{"text":"BMW","value":"BMW"}]}""")
        answer("""{"menuItem":{"text":"Auto, 4 cyl, 2.0 L","value":"49809"}}""")
        answer("null")
        assertEquals(listOf("Audi", "BMW"), cars.makes(2026))
        assertEquals(listOf(Choice("Auto, 4 cyl, 2.0 L", "49809")), cars.versions(2026, "Toyota", "Corolla"))
        assertEquals(emptyList<String>(), cars.models(2026, "Yugo"))
    }

    @Test fun `names with special signs arrive whole`() = runBlocking {
        answer("null")
        cars.versions(2026, "Rolls-Royce", "A & B / 100% + C")
        val url = server.takeRequest().requestUrl!!
        assertEquals("A & B / 100% + C", url.queryParameter("model"))
    }

    @Test fun `a list is loaded once, but an empty one or a failure is asked for again`() = runBlocking {
        answer("""{"menuItem":{"text":"2026","value":"2026"}}""")
        repeat(3) { assertEquals(listOf(2026), cars.years()) }
        assertEquals(1, server.requestCount)
        answer("null")
        answer("", 500)
        answer("""{"menuItem":{"text":"Audi","value":"Audi"}}""")
        assertEquals(emptyList<String>(), cars.makes(2026))
        problem { cars.makes(2026) }
        assertEquals(listOf("Audi"), cars.makes(2026))
    }

    @Test fun `problems are told in words`() {
        answer("<html>404</html>", 404)
        assertEquals("This car is no longer listed.", problem { cars.car(1) })
        answer("down", 503)
        assertTrue(problem { cars.car(1) }.startsWith("The car service has a problem"))
        for (strange in listOf("", "<html>", "[]", "{}", "5", """{"menuItem":5}""")) {
            answer(strange)
            assertTrue(strange, problem { cars.makes(1999) }.contains("doesn't understand"))
        }
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AFTER_REQUEST))
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AFTER_REQUEST))
        assertTrue(problem { cars.car(2) }.startsWith("The car service can't be reached"))
    }

    @Test fun `a petrol car in Indian units`() {
        val corolla = car("comb08" to "35", "city08" to "32", "highway08" to "41", "co2TailpipeGpm" to "254.0", "displ" to "2.0", "cylinders" to "4", "trany" to "Automatic (AV-S10)", "combE" to "0.0", "range" to "0")
        assertEquals(14.88, corolla.kmPerLitre!!, 0.005)
        assertEquals(158, corolla.co2PerKm)
        assertEquals("2.0 L, 4 cylinders, Automatic (AV-S10)", corolla.version)
        assertNull(corolla.kwhPer100Km)
        assertNull(corolla.rangeKm)
        assertEquals(6720.0, monthlyCost(corolla, 1000.0, 100.0)!!, 1.0)
        assertEquals("Petrol, hybrid", car("atvType" to "Hybrid").fuel)
    }

    @Test fun `an electric car has no litres`() {
        val tesla = car("fuelType1" to "Electricity", "atvType" to "EV", "comb08" to "137", "combE" to "24.6398", "range" to "363", "co2TailpipeGpm" to "0.0")
        assertEquals(Energy.ELECTRIC, tesla.energy)
        assertNull(tesla.kmPerLitre)
        assertEquals(15.31, tesla.kwhPer100Km!!, 0.005)
        assertEquals(584, tesla.rangeKm)
        assertEquals(0, tesla.co2PerKm)
        assertEquals(1225.0, monthlyCost(tesla, 1000.0, 8.0)!!, 1.0)
    }

    @Test fun `a plug-in car gets no single cost`() {
        val prius = car("atvType" to "Plug-in Hybrid", "comb08" to "48", "combE" to "26.0", "range" to "", "rangeA" to "45")
        assertEquals(72, prius.rangeKm)
        assertEquals(20.4, prius.kmPerLitre!!, 0.05)
        assertNull(monthlyCost(prius, 1000.0, 100.0))
    }

    @Test fun `other and second fuels are named, and hydrogen has no CO2`() {
        val mirai = car("fuelType1" to "Hydrogen", "comb08" to "74", "co2TailpipeGpm" to "0.0")
        assertEquals(Energy.OTHER, mirai.energy)
        assertEquals(0, mirai.co2PerKm)
        assertEquals("Petrol or natural gas", car("fuelType2" to "Natural Gas", "atvType" to "Bifuel (CNG)").fuel)
        assertEquals("Petrol or E85", car("fuelType2" to "E85", "atvType" to "FFV").fuel)
    }

    @Test fun `versions that differ only in the engine look different`() {
        assertEquals("1.5 L, turbo, CA model", car("displ" to "1.5", "tCharger" to "T", "eng_dscr" to "CA model").version)
    }

    @Test fun `missing figures stay missing`() {
        val bare = car("comb08" to "0", "co2TailpipeGpm" to "-1", "displ" to "", "cylinders" to "")
        assertNull(bare.kmPerLitre)
        assertNull(bare.co2PerKm)
        assertNull(monthlyCost(bare, 1000.0, 100.0))
        assertEquals("", bare.version)
        assertNull(car("fuelType1" to "Hydrogen", "comb08" to "70").kmPerLitre)
    }

    @Test fun `saved cars survive a restart, and a broken file does not stop the app`() = runBlocking {
        val file = File(folder.root, "garage.json")
        val garage = Garage(file)
        garage.keep(car("id" to "7"))
        garage.keep(car("id" to "8"))
        garage.keep(car("id" to "8"))
        garage.remove(car("id" to "7"))
        garage.price(Energy.PETROL, "104.5")
        val again = Garage(file).kept.value
        assertEquals(listOf(8), again.cars.map { it.id })
        assertEquals("104.5", again.prices[Energy.PETROL])
        for (broken in listOf("", "{", "[]", "null", "{}", """{"cars":[null,{"id":3}]}""", """{"cars":[{"id":3,"make":"A","model":"B","energy":"PETROL"}]}""")) {
            file.writeText(broken)
            assertEquals(broken, emptyList<Car>(), Garage(file).kept.value.cars)
        }
    }

    @Test fun `many changes at once all stay`() = runBlocking {
        val file = File(folder.root, "garage.json")
        val garage = Garage(file)
        (1..40).map { async(kotlinx.coroutines.Dispatchers.Default) { garage.keep(car("id" to "$it")) } }.awaitAll()
        assertEquals((1..40).toSet(), Garage(file).kept.value.cars.map { it.id }.toSet())
    }
}
