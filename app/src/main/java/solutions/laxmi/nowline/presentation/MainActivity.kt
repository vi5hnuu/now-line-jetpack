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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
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
import androidx.core.content.edit
import java.time.YearMonth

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
            prefs.edit { putString("birthdate", selectedDate) }
            birthdate = selectedDate

            // ✅ Update the complication when birthdate is saved
            context.updateLifeTrackerComplication()
        }
    } else {
        val elapsed = remember(birthdate) { calculateElapsed(birthdate!!) }

        Box(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            Column(modifier = Modifier.fillMaxSize().padding(vertical =16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("⏳ Now Line")
                Box(modifier = Modifier.fillMaxHeight(0.7f),contentAlignment = Alignment.Center) {
                    Text(elapsed, color = Color.Cyan)
                }

                Button(modifier = Modifier.height(32.dp),onClick = {
                    prefs.edit { remove("birthdate") }
                    birthdate = null
                    context.updateLifeTrackerComplication()
                }) {
                    Text("Reset", style = TextStyle.Default)
                }
            }
        }
    }
}

@Composable
fun BirthdatePicker(onDateSelected: (String) -> Unit) {
    val years = remember { (1950..LocalDate.now().year).map { it.toString() } }
    val months = remember { (1..12).map { it.toString().padStart(2, '0') } }

    val yearState = rememberPickerState(
        initialNumberOfOptions = years.size,
        initiallySelectedOption = years.indexOf("2000").coerceAtLeast(0)
    )
    val monthState = rememberPickerState(initialNumberOfOptions = months.size)

    // Calculate days based on selected month and year
    val daysInMonth = remember(yearState.selectedOption, monthState.selectedOption) {
        val year = years[yearState.selectedOption].toInt()
        val month = months[monthState.selectedOption].toInt()
        YearMonth.of(year, month).lengthOfMonth()
    }

    val days = remember(daysInMonth) { (1..daysInMonth).map { it.toString().padStart(2, '0') } }

    val dayState = rememberPickerState(
        initialNumberOfOptions = days.size,
        initiallySelectedOption = 0
    )

    // Adjust day if it exceeds the new month's max days
    LaunchedEffect(daysInMonth) {
        if (dayState.selectedOption >= daysInMonth) {
            dayState.scrollToOption(daysInMonth - 1)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .background(MaterialTheme.colors.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Your DOB", color = Color.White)

            Row(
                modifier = Modifier.fillMaxHeight(0.7f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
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