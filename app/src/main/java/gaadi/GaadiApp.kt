package gaadi

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import java.io.File

class GaadiApp : Application() {
    var cars = Cars("https://www.fueleconomy.gov/")
    /** Saving goes on even when the page that started it is closed. */
    val scope: CoroutineScope = MainScope()
    val garage by lazy { Garage(File(filesDir, "garage.json")) }
}
