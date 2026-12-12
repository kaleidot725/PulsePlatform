package fixture.conforming.counter.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun CounterLabel(count: Int) {
    CounterLabelText("$count")
}

@Composable
private fun CounterLabelText(text: String) {
    println(text)
}

@Preview
@Composable
private fun CounterLabel_Preview() {
    CounterLabel(count = 7)
}
