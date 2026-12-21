package com.calimuun.starsk.ui

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface Route : NavKey {
	@Serializable
	data object OnboardingRoute : Route

	@Serializable
	data object NormalRoute: Route {
		@Serializable
		data object TaskRoute : Route

		@Serializable
		data object RoutineRoute : Route

		@Serializable
		data object MoreRoute : Route

		@Serializable
		data object TaskCompletedRoute : Route
	}
}