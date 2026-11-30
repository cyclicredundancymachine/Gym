package com.petegym.companion.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.petegym.companion.core.CatalogueEntry
import com.petegym.companion.core.EquipmentCatalogue

@Composable internal fun EquipmentCatalogueDialog(onChoose: (CatalogueEntry?) -> Unit, onClose: () -> Unit, visible: Boolean = true) {
    var query by rememberSaveable { mutableStateOf("") }
    var areas by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var kinds by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var descending by rememberSaveable { mutableStateOf(false) }
    var filters by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val results = remember(query, areas, kinds, descending) {
        EquipmentCatalogue.search(query, areas.toSet(), kinds.toSet(), descending)
    }
    // Keep browsing state alive while the editor temporarily replaces the dialog.
    if (!visible) return
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.systemBars).imePadding().padding(horizontal = 16.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Add equipment", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = onClose) { Text("Close") }
                }
                OutlinedTextField(query, { query = it }, label = { Text("Search name or body area") },
                    singleLine = true, modifier = Modifier.fillMaxWidth().testTag("catalogue_search"))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CompactAction("Filters (${areas.size + kinds.size})", onClick = { filters = true })
                    CompactAction(if (descending) "Z–A" else "A–Z", onClick = { descending = !descending })
                    CompactAction("Create custom", onClick = { onChoose(null) })
                }
                Text("${results.size} matches · ${EquipmentCatalogue.entries.size} entries", style = MaterialTheme.typography.bodySmall)
                LazyColumn(Modifier.weight(1f).fillMaxWidth().testTag("catalogue_list"), state = listState, contentPadding = PaddingValues(bottom = 16.dp)) {
                    if (results.isEmpty()) item { Text("No matches. Clear filters or create custom equipment.", Modifier.padding(vertical = 20.dp)) }
                    results.groupBy { it.name.first().uppercaseChar() }.forEach { (letter, group) ->
                        item("header-$letter") { Text(letter.toString(), Modifier.padding(top = 16.dp, bottom = 4.dp), style = MaterialTheme.typography.titleLarge) }
                        items(group, key = { it.id }) { entry ->
                            Row(Modifier.fillMaxWidth().clickable(enabled = entry.loggingSupported) { onChoose(entry) }
                                .padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(entry.name, style = MaterialTheme.typography.bodyLarge,
                                        color = if (entry.loggingSupported) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("${entry.bodyArea} · ${entry.category}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (!entry.loggingSupported) Text("Workout logging not available yet", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
        if (filters) CatalogueFilters(areas, kinds, { areas = it }, { kinds = it }) { filters = false }
    }
}

@Composable internal fun CatalogueFilters(areas: List<String>, kinds: List<String>, onAreas: (List<String>) -> Unit,
    onKinds: (List<String>) -> Unit, title: String = "Filter equipment", includeUnclassified: Boolean = false, close: () -> Unit) {
    fun toggle(list: List<String>, value: String) = if (value in list) list - value else list + value
    AlertDialog(onDismissRequest = close, title = { Text(title) }, text = {
        // Lazy content keeps all filters reachable with larger text and on small screens.
        LazyColumn {
            item { Text("Body area", style = MaterialTheme.typography.titleMedium) }
            item { FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (EquipmentCatalogue.bodyAreas + if (includeUnclassified) listOf("Unclassified") else emptyList()).forEach { area -> FilterChip(selected = area in areas,
                    onClick = { onAreas(toggle(areas, area)) }, label = { Text(area) }) }
            } }
            item { Text("Category", Modifier.padding(top = 12.dp), style = MaterialTheme.typography.titleMedium) }
            item { FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (EquipmentCatalogue.categories + if (includeUnclassified) listOf("Unclassified") else emptyList()).forEach { kind -> FilterChip(selected = kind in kinds,
                    onClick = { onKinds(toggle(kinds, kind)) }, label = { Text(kind) }) }
            } }
        }
    }, confirmButton = { TextButton(onClick = close) { Text("Done") } },
        dismissButton = { TextButton(onClick = { onAreas(emptyList()); onKinds(emptyList()) }) { Text("Clear filters") } })
}
