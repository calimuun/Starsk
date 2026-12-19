package com.calimuun.starsk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.calimuun.starsk.ui.Route
import com.calimuun.starsk.utils.StarskDataStore
import com.calimuun.starsk.utils.StarskTheme
import java.time.LocalTime

class MainActivity : ComponentActivity() {
	override fun onCreate(savedInstanceState: Bundle?) {
		val splashScreen = installSplashScreen()
		super.onCreate(savedInstanceState)

		setContent {
			StarskTheme {
				val context = LocalContext.current
				val dataStore = remember { StarskDataStore(context) }
				val isFirstTime by dataStore.isFirstTime().collectAsState(initial = null)

				splashScreen.setKeepOnScreenCondition { isFirstTime == null }
				MainApp(
					dataStore = dataStore,
					isFirstTime
				)
			}
		}
	}
}

@Composable
fun MainApp(
	dataStore: StarskDataStore,
	isFirstTime: Boolean?
) {
	if (isFirstTime != null) {
		val startDestination: Route = if (isFirstTime) Route.OnboardingRoute else Route.NormalRoute
		val backStack = rememberNavBackStack(startDestination)

		NavDisplay(
			backStack = backStack,
			onBack = { backStack.removeLastOrNull() },
			entryProvider = entryProvider {
				entry<Route.OnboardingRoute> {
					OnboardingScreen(
						onOnboardingFinish = {
							backStack.remove(Route.OnboardingRoute)
							backStack.add(Route.NormalRoute)
						}
					)
				}

				entry<Route.NormalRoute> {
					MainContent(
						dataStore = dataStore
					)
				}
			}
		)
	}
}

@Composable
fun MainContent(
	dataStore: StarskDataStore
) {
	val backStack = rememberNavBackStack(Route.NormalRoute.TaskRoute)

	val username by dataStore.getUsername().collectAsState(initial = "")
	val goodNightText = stringResource(R.string.good_night)
	val goodAfternoonText = stringResource(R.string.good_afternoon)
	val goodMorningText = stringResource(R.string.good_morning)
	val userPlaceholder = stringResource(R.string.user_placeholder)

	val greetingText = remember(username) {
		val now = LocalTime.now()
		val baseGreeting = when {
			now.hour >= 18 -> goodNightText
			now.hour >= 12 -> goodAfternoonText
			else -> goodMorningText
		}
		val nameToShow = username.ifBlank { userPlaceholder }
		"$baseGreeting, $nameToShow!"
	}

	val currentRoute = backStack.lastOrNull()

	Scaffold(
		topBar = {
			TopAppBar(
				title = {
					Text(
						text = greetingText,
						style = MaterialTheme.typography.headlineLarge
					)
				}
			)
		},
		bottomBar = {
			NavigationBar {
				NavigationBarItem(
					selected = currentRoute == Route.NormalRoute.TaskRoute,
					onClick = {
						if (currentRoute != Route.NormalRoute.TaskRoute) {
							backStack.clear()
							backStack.add(Route.NormalRoute.TaskRoute)
						}
					},
					icon = {
						Icon(
							painter = painterResource(R.drawable.ic_task),
							contentDescription = stringResource(R.string.task_title)
						)
					},
					label = { Text(stringResource(R.string.task_title)) }
				)

				NavigationBarItem(
					selected = currentRoute == Route.NormalRoute.RoutineRoute,
					onClick = {
						if (currentRoute != Route.NormalRoute.RoutineRoute) {
							backStack.clear()
							backStack.add(Route.NormalRoute.RoutineRoute)
						}
					},
					icon = {
						Icon(
							painter = painterResource(R.drawable.ic_routine),
							contentDescription = stringResource(R.string.routine_title)
						)
					},
					label = { Text(stringResource(R.string.routine_title)) }
				)

				NavigationBarItem(
					selected = currentRoute == Route.NormalRoute.MoreRoute ||
							currentRoute == Route.NormalRoute.TaskCompletedRoute,
					onClick = {
						if (currentRoute == Route.NormalRoute.TaskCompletedRoute) {
							backStack.removeLastOrNull()
							return@NavigationBarItem
						}

						if (currentRoute != Route.NormalRoute.MoreRoute) {
							backStack.clear()
							backStack.add(Route.NormalRoute.MoreRoute)
						}
					},
					icon = {
						Icon(
							painter = painterResource(R.drawable.ic_more),
							contentDescription = stringResource(R.string.more_title)
						)
					},
					label = { Text(stringResource(R.string.more_title)) }
				)
			}
		}
	) { innerPadding ->
		val isSubRoute = currentRoute == Route.NormalRoute.TaskCompletedRoute

		NavDisplay(
			backStack = backStack,
			onBack = { backStack.removeLastOrNull() },
			entryProvider = entryProvider {
				entry<Route.NormalRoute.TaskRoute> {
					TaskScreen()
				}

				entry<Route.NormalRoute.RoutineRoute> {
					RoutineScreen()
				}

				entry<Route.NormalRoute.MoreRoute> {
					MoreScreen(
						goToCompletedTasksFragment = {
							backStack.add(Route.NormalRoute.TaskCompletedRoute)
						}
					)
				}

				entry<Route.NormalRoute.TaskCompletedRoute> {
					TaskCompletedScreen()
				}
			},
			modifier = Modifier
				.fillMaxSize()
				.padding(innerPadding),
			transitionSpec = {
				if (isSubRoute) {
					slideInHorizontally(initialOffsetX = { it }) togetherWith slideOutHorizontally(targetOffsetX = { -it })
				} else {
					fadeIn() togetherWith fadeOut()
				}
			},
			popTransitionSpec = {
				if (isSubRoute) {
					slideInHorizontally(initialOffsetX = { -it }) togetherWith slideOutHorizontally(targetOffsetX = { it })
				} else {
					fadeIn() togetherWith fadeOut()
				}
			},
			predictivePopTransitionSpec = {
				slideInHorizontally(initialOffsetX = { -it }) togetherWith slideOutHorizontally(targetOffsetX = { it })
			}
		)
	}
}