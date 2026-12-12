package fixture.violating.feature

sealed interface StrayCommand {
    data object Refresh : StrayCommand
}
