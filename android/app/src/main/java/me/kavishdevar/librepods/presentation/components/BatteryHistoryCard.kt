package me.kavishdevar.librepods.presentation.components

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import me.kavishdevar.librepods.R
import me.kavishdevar.librepods.data.BatteryHistoryEntry
import java.util.Date

@Composable
fun BatteryHistoryCard(history: List<BatteryHistoryEntry>) {
    val context = LocalContext.current
    StyledList(
        title = stringResource(R.string.battery_history),
        description = stringResource(R.string.battery_history_description)
    ) {
        if (history.isEmpty()) {
            StyledListItem(
                name = stringResource(R.string.battery_history_waiting),
                onClick = null
            )
        } else {
            history.takeLast(8).asReversed().forEach { sample ->
                val levels = listOfNotNull(
                    sample.left?.let { "L $it%" },
                    sample.right?.let { "R $it%" },
                    sample.case?.let { "Case $it%" }
                ).joinToString(" · ")
                StyledListItem(
                    name = DateFormat.getTimeFormat(context).format(Date(sample.sampledAt)),
                    description = levels,
                    onClick = null
                )
            }
        }
    }
}
