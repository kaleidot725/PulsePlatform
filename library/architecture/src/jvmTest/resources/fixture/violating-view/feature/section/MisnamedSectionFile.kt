package fixture.violating.feature.section

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun RealSection(count: Int) {
    println(count)
}

@Preview
@Composable
private fun RealSection_Preview() {
    RealSection(count = 1)
}
