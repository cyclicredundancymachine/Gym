package com.petegym.companion.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.petegym.companion.core.Equipment
import com.petegym.companion.core.MachinePhotoRegion

@Composable internal fun MachineLocationDialog(machine: Equipment, gym: String, regions: List<MachinePhotoRegion>,
    editable: Boolean, onPhoto: (MachinePhotoRegion) -> Unit, onEdit: () -> Unit, onClose: () -> Unit) {
    AlertDialog(onDismissRequest = onClose, modifier = Modifier.testTag("machine_location"), title = { Text("Locate machine") }, text = {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(machine.name, style = MaterialTheme.typography.titleMedium)
            Text(gym, style = MaterialTheme.typography.bodyMedium)
            Text("Floor / area: ${machine.area.ifBlank { "Not recorded" }}")
            regions.forEachIndexed { index, region ->
                OutlinedButton(onClick = { onPhoto(region) }, modifier = Modifier.fillMaxWidth().testTag("location_photo_${region.id}")) {
                    Text(if (regions.size == 1) "View location photo" else "View location photo ${index + 1}")
                }
            }
            if (regions.isEmpty()) Text("No location photo recorded for this machine.", style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = onEdit, enabled = editable, modifier = Modifier.testTag("edit_machine_location")) { Text(if (machine.area.isBlank()) "Add floor / area" else "Edit floor / area") }
        }
    }, confirmButton = { TextButton(onClick = onClose) { Text("Close") } })
}
