package clock.desktop.core.designsystem.window

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun WindowFrame(content: @Composable () -> Unit) {
    content()
}

@Preview
@Composable
private fun WindowFrame_Preview() {
    WindowFrame {}
}
