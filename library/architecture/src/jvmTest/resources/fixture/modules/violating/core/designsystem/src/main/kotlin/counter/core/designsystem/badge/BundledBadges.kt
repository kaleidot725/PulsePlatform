package counter.core.designsystem.badge

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun PrimaryBadge(label: String) = Unit

@Composable
fun SecondaryBadge(label: String) = Unit

@Preview
@Composable
private fun PrimaryBadge_Preview() = PrimaryBadge(label = "a")

@Preview
@Composable
private fun SecondaryBadge_Preview() = SecondaryBadge(label = "b")
