package solutions.laxmi.nowline.presentation.core

import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.LongTextComplicationData
import androidx.wear.watchface.complications.data.PlainComplicationText
import androidx.wear.watchface.complications.data.ShortTextComplicationData
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceService
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import solutions.laxmi.nowline.presentation.MainActivity
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter

class LifeTrackerComplicationService : ComplicationDataSourceService() {

    override fun onComplicationRequest(
        request: ComplicationRequest,
        listener: ComplicationRequestListener
    ) {
        val prefs = getSharedPreferences("nowline_prefs", Context.MODE_PRIVATE)
        val birthdate = prefs.getString("birthdate", null)

        if (birthdate == null) {
            // If no birthdate set, show placeholder
            listener.onComplicationData(
                when (request.complicationType) {
                    ComplicationType.SHORT_TEXT -> {
                        ShortTextComplicationData.Builder(
                            text = PlainComplicationText.Builder("--").build(),
                            contentDescription = PlainComplicationText.Builder("No birthdate set").build()
                        ).build()
                    }
                    ComplicationType.LONG_TEXT -> {
                        LongTextComplicationData.Builder(
                            text = PlainComplicationText.Builder("Set birthdate").build(),
                            contentDescription = PlainComplicationText.Builder("No birthdate set").build()
                        ).build()
                    }
                    else -> null
                }
            )
            return
        }

        val elapsed = calculateElapsed(birthdate)
        val tapIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val complicationData = if (birthdate == null) {
            when (request.complicationType) {
                ComplicationType.SHORT_TEXT ->
                    ShortTextComplicationData.Builder(
                        text = PlainComplicationText.Builder("--").build(),
                        contentDescription = PlainComplicationText.Builder("No birthdate set").build()
                    )
                        .setTapAction(tapIntent)
                        .build()

                ComplicationType.LONG_TEXT ->
                    LongTextComplicationData.Builder(
                        text = PlainComplicationText.Builder("Set birthdate").build(),
                        contentDescription = PlainComplicationText.Builder("No birthdate set").build()
                    )
                        .setTapAction(tapIntent)
                        .build()

                else -> null
            }
        } else {
            val elapsed = calculateElapsed(birthdate)
            when (request.complicationType) {
                ComplicationType.SHORT_TEXT ->
                    ShortTextComplicationData.Builder(
                        text = PlainComplicationText.Builder(elapsed.short).build(),
                        contentDescription = PlainComplicationText.Builder("Life elapsed: $elapsed").build()
                    )
                        .setTitle(PlainComplicationText.Builder("⏳").build())
                        .setTapAction(tapIntent)
                        .build()

                ComplicationType.LONG_TEXT ->
                    LongTextComplicationData.Builder(
                        text = PlainComplicationText.Builder(elapsed.long).build(),
                        contentDescription = PlainComplicationText.Builder("Life elapsed: $elapsed").build()
                    )
                        .setTitle(PlainComplicationText.Builder("Life Passed").build())
                        .setTapAction(tapIntent)
                        .build()

                else -> null
            }
        }

        listener.onComplicationData(complicationData)
    }

    override fun getPreviewData(type: ComplicationType): ComplicationData? {
        return when (type) {
            ComplicationType.SHORT_TEXT -> {
                ShortTextComplicationData.Builder(
                    text = PlainComplicationText.Builder("25y 6m").build(),
                    contentDescription = PlainComplicationText.Builder("Life elapsed preview").build()
                )
                    .setTitle(PlainComplicationText.Builder("⏳").build())
                    .build()
            }
            ComplicationType.LONG_TEXT -> {
                LongTextComplicationData.Builder(
                    text = PlainComplicationText.Builder("25y 6m 15d").build(),
                    contentDescription = PlainComplicationText.Builder("Life elapsed preview").build()
                )
                    .setTitle(PlainComplicationText.Builder("Life Passed").build())
                    .build()
            }
            else -> null
        }
    }

    private fun calculateElapsed(birthDateString: String): ElapsedTime {
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE
        val birth = LocalDate.parse(birthDateString, formatter)
        val now = LocalDate.now()
        val period = Period.between(birth, now)
        
        return ElapsedTime(
            short = "${period.years}y ${period.months}m",
            long = "${period.years}y ${period.months}m ${period.days}d"
        )
    }

    private data class ElapsedTime(val short: String, val long: String)
}

// Extension function to update complications programmatically
fun Context.updateLifeTrackerComplication() {
    val componentName = ComponentName(this, LifeTrackerComplicationService::class.java)
    androidx.wear.watchface.complications.datasource.ComplicationDataSourceUpdateRequester
        .create(this, componentName)
        .requestUpdateAll()
}