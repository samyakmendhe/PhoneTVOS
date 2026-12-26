package com.phonetvos.launcher.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.phonetvos.launcher.ui.theme.TvPalette
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TvClockWidget(
    use24Hour: Boolean,
    modifier: Modifier = Modifier
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    val timePattern = if (use24Hour) "HH:mm" else "h:mm a"
    val timeText = remember(nowMs, use24Hour) {
        SimpleDateFormat(timePattern, Locale.getDefault()).format(Date(nowMs))
    }
    val dateText = remember(nowMs) {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(nowMs))
    }

    Column(modifier = modifier, horizontalAlignment = Alignment.End) {
        Text(
            text = timeText,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = TvPalette.TextPrimary
        )
        Text(
            text = dateText,
            fontSize = 12.sp,
            color = TvPalette.TextMuted
        )
    }
}
