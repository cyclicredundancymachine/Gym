package com.petegym.companion.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect

/** Small visual cell with a full-height touch area. Select after the field's tap handling. */
@Composable internal fun NumericSetCell(value: TextFieldValue, onValueChange: (TextFieldValue) -> Unit,
    description: String, enabled: Boolean, keyboardOptions: KeyboardOptions,
    modifier: Modifier = Modifier, onEnter: () -> Unit = {}, errorMessage: String? = null) {
    val interactions = remember { MutableInteractionSource() }
    val current by rememberUpdatedState(value)
    val change by rememberUpdatedState(onValueChange)
    var focused by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    fun selectAll() { scope.launch { withFrameNanos { }; if (focused) change(current.copy(selection = TextRange(0, current.text.length))) } }
    LaunchedEffect(interactions) {
        interactions.interactions.collect { if (it is PressInteraction.Release) selectAll() }
    }
    BasicTextField(value, onValueChange, enabled = enabled, singleLine = true,
        keyboardOptions = keyboardOptions, interactionSource = interactions,
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        modifier = modifier.heightIn(min = 48.dp).semantics { contentDescription = description; errorMessage?.let { error(it) } }
            .onFocusChanged { focused = it.isFocused; if (focused) { onEnter(); selectAll() } },
        decorationBox = { field -> Column {
        Box(Modifier.fillMaxWidth().heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
            Surface(shape = MaterialTheme.shapes.small, border = BorderStroke(1.dp,
                if (errorMessage != null) MaterialTheme.colorScheme.error else if (focused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = .5f)),
                color = MaterialTheme.colorScheme.surface) {
                Box(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp)) { field() }
            }
        }
        errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall) }
        } })
}
