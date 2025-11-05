package solutions.laxmi.nowline.presentation.core

import android.content.Context
import android.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.*
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import solutions.laxmi.nowline.R

class LifeTrackerWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = context.getSharedPreferences("nowline_prefs", Context.MODE_PRIVATE)
        val birth = prefs.getString("birthdate", "Not set")

        provideContent {
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Birthdate: $birth",
                    style = TextStyle(
                        fontSize = 16.sp
                    )
                )
            }
        }
    }
}
