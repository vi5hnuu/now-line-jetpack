/* While this template provides a good starting point for using Wear Compose, you can always
 * take a look at https://github.com/android/wear-os-samples/tree/main/ComposeStarter to find the
 * most up to date changes to the libraries and their usages.
 */

package solutions.laxmi.nowline.presentation

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Picker
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import androidx.wear.compose.material.rememberPickerState
import androidx.wear.tooling.preview.devices.WearDevices
import solutions.laxmi.nowline.presentation.theme.NowlineTheme
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import androidx.wear.compose.material.*
import solutions.laxmi.nowline.presentation.core.updateLifeTrackerComplication

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()

        super.onCreate(savedInstanceState)

        setTheme(android.R.style.Theme_DeviceDefault)

        setContent {
            WearApp("Android")
        }
    }
}

@Composable
fun WearApp(greetingName: String) {
    NowlineTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colors.background),
            contentAlignment = Alignment.Center
        ) {
            TimeText()
            LifeTrackerScreen()
        }
    }
}

@Composable
fun LifeTrackerScreen() {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("nowline_prefs", Context.MODE_PRIVATE)
    var birthdate by remember { mutableStateOf(prefs.getString("birthdate", null)) }

    if (birthdate == null) {
        BirthdatePicker { selectedDate ->
            prefs.edit().putString("birthdate", selectedDate).apply()
            birthdate = selectedDate

            // ✅ Update the complication when birthdate is saved
            context.updateLifeTrackerComplication()
        }
    } else {
        val elapsed = remember(birthdate) { calculateElapsed(birthdate!!) }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("⏳ Life Passed")
            Spacer(Modifier.height(4.dp))
            Text(elapsed, color = Color.Cyan)

            Spacer(Modifier.height(12.dp))
            Button(onClick = {
                // Optional: Allow user to reset birthdate
                prefs.edit().remove("birthdate").apply()
                birthdate = null
                context.updateLifeTrackerComplication()
            }) {
                Text("Reset")
            }
        }
    }
}

@Composable
fun BirthdatePicker(onDateSelected: (String) -> Unit) {
    val years = remember { (1950..2025).map { it.toString() } }
    val months = remember { (1..12).map { it.toString().padStart(2, '0') } }
    val days = remember { (1..31).map { it.toString().padStart(2, '0') } }

    val yearState = rememberPickerState(initialNumberOfOptions = years.size, initiallySelectedOption = years.indexOf("2000").coerceAtLeast(0))
    val monthState = rememberPickerState(initialNumberOfOptions = months.size)
    val dayState = rememberPickerState(initialNumberOfOptions = days.size)

    // ✅ Use a fixed height or fillMaxHeight with constrained parent
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colors.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Select Birthdate", color = Color.White)
            Spacer(Modifier.height(8.dp))

            // Restrict picker height explicitly to prevent "height should be bounded"
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.height(120.dp), // ✅ bounded height
                verticalAlignment = Alignment.CenterVertically
            ) {
                Picker(
                    state = yearState,
                    contentDescription = "Year"
                ) { Text(years[it]) }

                Picker(
                    state = monthState,
                    contentDescription = "Month"
                ) { Text(months[it]) }

                Picker(
                    state = dayState,
                    contentDescription = "Day"
                ) { Text(days[it]) }
            }

            Spacer(Modifier.height(12.dp))
            Button(onClick = {
                val selectedDate = "${years[yearState.selectedOption]}-${months[monthState.selectedOption]}-${days[dayState.selectedOption]}"
                onDateSelected(selectedDate)
            }) {
                Text("Save")
            }
        }
    }
}

fun calculateElapsed(birthDateString: String): String {
    val formatter = DateTimeFormatter.ISO_LOCAL_DATE
    val birth = LocalDate.parse(birthDateString, formatter)
    val now = LocalDate.now()
    val period = Period.between(birth, now)
    return "${period.years}y ${period.months}m ${period.days}d"
}

@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
@Composable
fun DefaultPreview() {
    WearApp("Preview Android")
}