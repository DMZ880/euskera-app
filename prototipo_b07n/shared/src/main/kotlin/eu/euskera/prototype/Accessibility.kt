package eu.euskera.prototype

import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.input.key.*
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp

/**
 * Additional high contrast keyboard outline, independent of hover and color-only feedback. It takes the surrounding
 * text colour, so inside a coloured band (a result banner) it contrasts with the band instead of drawing a white box.
 */
fun Modifier.focusOutline(): Modifier = composed {
    var focused by remember { mutableStateOf(false) }
    val color = LocalContentColor.current
    onFocusChanged { focused = it.hasFocus }.then(if (focused) Modifier.border(3.dp,color,MaterialTheme.shapes.small) else Modifier)
}
fun Modifier.announced() = semantics { liveRegion = LiveRegionMode.Polite }
fun Modifier.reading() = focusOutline().focusable().padding(4.dp)

/** Handle Tab before multiline editors can insert it into an answer or personal note. */
fun Modifier.keyboardTraversal(): Modifier = composed {
    val focus=LocalFocusManager.current
    onPreviewKeyEvent { event ->
        if(event.type == KeyEventType.KeyDown && event.key == Key.Tab &&
            !event.isCtrlPressed && !event.isAltPressed && !event.isMetaPressed) {
            focus.moveFocus(if(event.isShiftPressed) FocusDirection.Previous else FocusDirection.Next)
            true
        } else false
    }
}

@Composable fun FocusButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, content: @Composable RowScope.() -> Unit) {
    Button(onClick,modifier.focusOutline(),enabled,content=content)
}
@Composable fun FocusOutlinedButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, content: @Composable RowScope.() -> Unit) {
    OutlinedButton(onClick,modifier.focusOutline(),enabled,content=content)
}
@Composable fun FocusTextButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, content: @Composable RowScope.() -> Unit) {
    TextButton(onClick,modifier.focusOutline(),enabled,content=content)
}
