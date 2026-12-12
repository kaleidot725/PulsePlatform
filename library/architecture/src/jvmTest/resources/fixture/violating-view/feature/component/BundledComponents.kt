package fixture.violating.feature.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun FirstBadge(label: String) {
    println(label)
}

@Composable
fun SecondBadge(label: String) {
    println(label)
}

@Preview
@Composable
private fun FirstBadge_Preview() {
    FirstBadge(label = "a")
}

@Preview
@Composable
private fun SecondBadge_Preview() {
    SecondBadge(label = "b")
}
