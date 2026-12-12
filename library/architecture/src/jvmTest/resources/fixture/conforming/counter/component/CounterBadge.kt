package fixture.conforming.counter.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun CounterBadge(count: Int?) {
    CounterBadgeText(count?.toString() ?: "-")
}

@Composable
private fun CounterBadgeText(text: String) {
    println(text)
}

@Preview
@Composable
private fun CounterBadge_Preview_Empty() {
    CounterBadge(count = null)
}
