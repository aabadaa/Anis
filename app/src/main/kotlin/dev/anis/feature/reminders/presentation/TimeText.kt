package dev.anis.feature.reminders.presentation

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.Date

/** Formats a time as the watch shows times: 12 or 24 hour, in the app's language. */
@Composable
fun rememberTimeText(): (LocalTime) -> String {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    return remember(context, configuration) {
        val format = DateFormat.getTimeFormat(context)
        val formatter: (LocalTime) -> String = { time ->
            format.format(Date.from(LocalDate.now().atTime(time).atZone(ZoneId.systemDefault()).toInstant()))
        }
        formatter
    }
}
