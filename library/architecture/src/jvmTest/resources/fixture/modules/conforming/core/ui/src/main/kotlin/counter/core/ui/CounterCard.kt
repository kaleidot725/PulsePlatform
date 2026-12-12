package counter.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import counter.core.designsystem.button.PulseButton
import counter.core.domain.model.Counter

@Composable
fun CounterCard(counter: Counter) = PulseButton(counter.value.toString())

@Preview
@Composable
private fun CounterCard_Preview() = CounterCard(Counter(value = 1))
