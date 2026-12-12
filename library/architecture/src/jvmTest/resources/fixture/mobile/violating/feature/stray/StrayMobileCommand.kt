package fixture.mobile.violating.feature.stray

sealed interface StrayMobileCommand {
    data object Refresh : StrayMobileCommand
}
