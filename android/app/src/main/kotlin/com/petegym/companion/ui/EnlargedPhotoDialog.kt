package com.petegym.companion.ui

import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable internal fun EnlargedPhotoDialog(onClose: () -> Unit, title: String = "Photo", photo: @Composable (Modifier) -> Unit) {
    var zoom by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var viewport by remember { mutableStateOf(IntSize.Zero) }
    fun constrain(value: Offset, scale: Float): Offset {
        val x = viewport.width * (scale - 1f) / 2f
        val y = viewport.height * (scale - 1f) / 2f
        return Offset(value.x.coerceIn(-x, x), value.y.coerceIn(-y, y))
    }
    val transform = rememberTransformableState { zoomChange, panChange, _ ->
        zoom = (zoom * zoomChange).coerceIn(1f, 6f)
        offset = constrain(offset + panChange, zoom)
    }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Surface(Modifier.fillMaxSize().testTag("enlarged_photo_dialog"), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.systemBars)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = onClose, modifier = Modifier.testTag("close_enlarged_photo")) { Text("Close") }
                }
                Box(Modifier.weight(1f).fillMaxWidth().clipToBounds().onSizeChanged { viewport = it; offset = constrain(offset, zoom) }
                    .transformable(transform), contentAlignment = Alignment.Center) {
                    photo(Modifier.graphicsLayer(scaleX = zoom, scaleY = zoom, translationX = offset.x, translationY = offset.y))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { zoom = (zoom / 1.5f).coerceAtLeast(1f); offset = constrain(offset, zoom) }, enabled = zoom > 1f, modifier = Modifier.testTag("photo_zoom_out")) { Text("−") }
                    Text("${(zoom * 100).toInt()}%", modifier = Modifier.testTag("photo_zoom"))
                    TextButton(onClick = { zoom = (zoom * 1.5f).coerceAtMost(6f) }, enabled = zoom < 6f, modifier = Modifier.testTag("photo_zoom_in")) { Text("+") }
                    TextButton(onClick = { zoom = 1f; offset = Offset.Zero }, modifier = Modifier.testTag("photo_zoom_reset")) { Text("Reset") }
                }
                Text("Pinch to zoom; drag to move.", Modifier.align(Alignment.CenterHorizontally).padding(bottom = 8.dp), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
