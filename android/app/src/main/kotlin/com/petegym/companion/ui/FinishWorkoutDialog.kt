package com.petegym.companion.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

@Composable internal fun FinishWorkoutDialog(additions: List<String>, oneOff: Boolean, enabled: Boolean,
    error: String?, onKeep: () -> Unit, onTodayOnly: () -> Unit, onCancel: () -> Unit) {
    val windowHeight = LocalWindowInfo.current.containerSize.height
    val maxHeight = with(LocalDensity.current) { windowHeight.toDp() } * 0.85f
    Dialog(onDismissRequest = onCancel) {
        Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            Column(Modifier.fillMaxWidth().heightIn(max = maxHeight).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Keep added exercises?", style = MaterialTheme.typography.headlineSmall)
                // Only the description/list grows or scrolls. Actions keep their natural height.
                Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Save these to the routine for next time?", style = MaterialTheme.typography.bodyMedium)
                    additions.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
                    if (oneOff) Text("This workout will become a saved routine.", style = MaterialTheme.typography.bodySmall)
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
                Column(Modifier.fillMaxWidth()) {
                    TextButton(onClick = onKeep, enabled = enabled,
                        modifier = Modifier.fillMaxWidth().testTag("finish_keep_additions")) { Text("Add permanently and finish") }
                    TextButton(onClick = onTodayOnly, enabled = enabled,
                        modifier = Modifier.fillMaxWidth().testTag("finish_today_only")) { Text("Today only and finish") }
                    TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) { Text("Keep working out") }
                }
            }
        }
    }
}
