package gaadi

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.ui.test.ComposeTimeoutException
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Uses the app on a real Android system like a person would. The car service is a stand-in with real answers. */
@RunWith(AndroidJUnit4::class)
class PhoneTest {
    @get:Rule val phone = createEmptyComposeRule()
    private val tools = InstrumentationRegistry.getInstrumentation()
    private val app get() = tools.targetContext.applicationContext as GaadiApp
    private val server = MockWebServer()
    @Volatile private var down = false

    private fun menu(vararg names: String) = names.joinToString(",", """{"menuItem":[""", "]}") { """{"text":"$it","value":"$it"}""" }

    @Before fun start() {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                val url = request.requestUrl!!
                val body = when (url.pathSegments.last()) {
                    "year" -> menu("2027", "2026", "2025")
                    "make" -> if (url.queryParameter("year") == "2025") menu("Tesla") else menu("Honda", "Toyota")
                    "model" -> if (url.queryParameter("make") == "Tesla") menu("Model 3 Long Range RWD") else menu("4Runner 4WD", "Corolla", "Corolla Hybrid")
                    "options" -> """{"menuItem":{"text":"The only version","value":"${if (url.queryParameter("make") == "Tesla") 48765 else 49809}"}}"""
                    "48765" -> """{"id":"48765","year":"2025","make":"Tesla","model":"Model 3 Long Range RWD","fuelType1":"Electricity","atvType":"EV","comb08":"137","combE":"24.6398","range":"363","evMotor":"192 kW ACPM 3-Phase","drive":"Rear-Wheel Drive","VClass":"Midsize Cars"}"""
                    "49809" -> """{"id":"49809","year":"2026","make":"Toyota","model":"Corolla","fuelType1":"Regular Gasoline","comb08":"35","city08":"32","highway08":"41","co2TailpipeGpm":"254.0","displ":"2.0","cylinders":"4","trany":"Automatic (AV-S10)","drive":"Front-Wheel Drive","VClass":"Compact Cars"}"""
                    else -> "null"
                }
                return if (down) MockResponse().setResponseCode(503) else MockResponse().setBody(body)
            }
        }
        server.start()
        kotlinx.coroutines.runBlocking {
            for (car in app.garage.kept.value.cars) app.garage.remove(car)
            app.garage.distance("1000")
            for (energy in Energy.entries) app.garage.price(energy, "")
        }
        app.cars = Cars(server.url("/").toString())
    }

    @After fun stop() = server.shutdown()

    private fun see(text: String) = try {
        phone.waitUntil(15_000) { phone.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty() }
    } catch (e: ComposeTimeoutException) {
        picture("failed")
        throw AssertionError("\"$text\" did not appear", e)
    }
    private fun tap(text: String) {
        see(text)
        phone.onNodeWithText(text).performClick()
    }

    /**
     * Turns the phone and waits until the new page is there, without asking Compose anything meanwhile.
     * On Android 15 the test library can wait forever when it is asked while the old page is being replaced.
     */
    private fun turn(screen: ActivityScenario<MainActivity>, to: Int, expected: Int) {
        screen.onActivity { it.requestedOrientation = to }
        val end = SystemClock.uptimeMillis() + 15_000
        var turned = false
        while (!turned && SystemClock.uptimeMillis() < end) {
            Thread.sleep(250)
            screen.onActivity { turned = it.resources.configuration.orientation == expected && it.hasWindowFocus() }
        }
        check(turned) { "The phone did not turn" }
        Thread.sleep(1500)
    }

    private fun picture(name: String) {
        phone.waitForIdle()
        Thread.sleep(600)
        File(tools.targetContext.getExternalFilesDir(null), "$name.png").outputStream().use {
            tools.uiAutomation.takeScreenshot().compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    @Test fun findSaveAndCompare() {
        ActivityScenario.launch(MainActivity::class.java).use { screen ->
            see("Toyota")
            picture("1-makers")
            phone.onNodeWithText("Search the makers").performTextInput("toy")
            phone.onAllNodesWithText("Honda").assertCountEquals(0)
            tap("Toyota"); tap("Corolla"); tap("The only version")
            see("Save this car")
            phone.onNodeWithContentDescription("14.9 km per litre. More is better.").assertExists()
            phone.onNodeWithText("Enter what you pay for one litre of petrol.").performScrollTo()
            phone.onNode(hasText("₹ per litre") and hasSetTextAction()).performTextInput("100")
            see("₹6,720 a month")
            Espresso.closeSoftKeyboard()
            phone.onNodeWithText("Save this car").performScrollTo().performClick()
            see("Saved on this phone")
            picture("2-car")

            turn(screen, ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE, Configuration.ORIENTATION_LANDSCAPE)
            see("₹6,720 a month")
            tap("Find a car")
            phone.onNodeWithText("toy").assertExists() // the search is still there
            picture("8-sideways")
            turn(screen, ActivityInfo.SCREEN_ORIENTATION_PORTRAIT, Configuration.ORIENTATION_PORTRAIT)

            tap("2025"); see("Nothing here is called")
            phone.onNodeWithContentDescription("Clear the search").performClick()
            tap("Tesla"); tap("Model 3 Long Range RWD"); tap("The only version")
            tap("Save this car")
            phone.onNodeWithContentDescription("15.3 kWh per 100 km. Less is better.").assertExists()
            picture("3-electric")

            tap("Saved")
            see("2025 Tesla Model 3 Long Range RWD")
            phone.onNodeWithText("Choose two to compare").assertIsNotEnabled()
            phone.onNodeWithContentDescription("Compare 2026 Toyota Corolla").performClick()
            phone.onNodeWithContentDescription("Compare 2025 Tesla Model 3 Long Range RWD").performClick()
            picture("4-saved")
            tap("Compare these two")
            see("Side by side")
            see("158 g/km")
            see("Enter a price on the car's page")
            picture("5-compare")
            Espresso.pressBack()
            see("Saved cars")
        }
    }

    @Test fun withoutTheService() {
        down = true
        ActivityScenario.launch(MainActivity::class.java).use {
            see("The car service has a problem")
            picture("6-problem")
            down = false
            tap("Try again")
            see("Honda")
            tap("Toyota"); tap("Corolla"); tap("The only version"); tap("Save this car")
            see("Saved on this phone")
            down = true
            app.cars = Cars(server.url("/").toString()) // nothing is remembered, as after a restart
            tap("Saved"); tap("2026 Toyota Corolla")
            phone.onNodeWithContentDescription("14.9 km per litre. More is better.").assertExists()
            tap("Remove")
            see("Save this car")
            tap("Saved")
            see("Cars you save stay here")
        }
    }

    /** Against the real service, only when asked for: am instrument -e real true */
    @Test fun theRealService() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("real") == "true")
        app.cars = Cars("https://www.fueleconomy.gov/")
        ActivityScenario.launch(MainActivity::class.java).use {
            see("Search the makers")
            phone.onNode(hasText("Search the makers") and hasSetTextAction()).performTextReplacement("toy")
            tap("Toyota")
            see("Search the models")
            phone.onNode(hasText("Search the models") and hasSetTextAction()).performTextReplacement("corolla")
            Espresso.closeSoftKeyboard()
            tap("Corolla")
            phone.waitUntil(30_000) { phone.onAllNodesWithText("Auto", substring = true).fetchSemanticsNodes().isNotEmpty() }
            phone.onAllNodesWithText("Auto", substring = true)[0].performClick()
            see("Save this car")
            phone.onNode(hasContentDescription("km per litre", substring = true)).assertExists()
            picture("7-real")
        }
    }
}
