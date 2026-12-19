package com.calimuun.starsk

import android.Manifest
import android.app.Activity
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.calimuun.starsk.utils.StarskDataStore
import com.calimuun.starsk.utils.OptionRow
import com.calimuun.starsk.utils.StarskTheme
import com.calimuun.starsk.utils.DialogPopup
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun OnboardingScreen(
	onOnboardingFinish: () -> Unit,
	dataStore: StarskDataStore = koinInject()
) {
	val context = LocalContext.current
	val coroutineScope = rememberCoroutineScope()
	val pagerState = rememberPagerState(pageCount = { 5 })
	val username = rememberTextFieldState()

	val permissionAlreadyGrantedText = stringResource(R.string.permission_already_granted)
	var showRationaleDialog by remember { mutableStateOf(false) }

	val notificationPermissionLauncher = rememberLauncherForActivityResult(
		contract = ActivityResultContracts.RequestPermission()
	) { isGranted ->
		if (isGranted) {
			Toast.makeText(context, permissionAlreadyGrantedText, Toast.LENGTH_SHORT).show()
		}
	}

	val onRequestNotificationPermission = {
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
			when {
				ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED -> {
					Toast.makeText(context, permissionAlreadyGrantedText, Toast.LENGTH_SHORT).show()
				}
				(context as? Activity)?.let {
					ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.POST_NOTIFICATIONS)
				} == true -> {
					showRationaleDialog = true
				}
				else -> {
					notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
				}
			}
		} else {
			Toast.makeText(context, permissionAlreadyGrantedText, Toast.LENGTH_SHORT).show()
		}
	}

	val onRequestAlarmPermission = {
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
			if (!alarmManager.canScheduleExactAlarms()) {
				val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
				context.startActivity(intent)
			} else {
				Toast.makeText(context, permissionAlreadyGrantedText, Toast.LENGTH_SHORT).show()
			}
		} else {
			Toast.makeText(context, permissionAlreadyGrantedText, Toast.LENGTH_SHORT).show()
		}
	}

	Scaffold(
		modifier = Modifier
			.fillMaxSize()
			.background(MaterialTheme.colorScheme.background)
	) { innerPadding ->
		Column(
			modifier = Modifier
				.fillMaxSize()
				.padding(innerPadding)
		) {
			HorizontalPager(
				modifier = Modifier
					.weight(1f)
					.fillMaxWidth(),
				state = pagerState
			) { page ->
				when (page) {
					0 -> NormalOnboardingPage(
						title = stringResource(R.string.app_name),
						description = stringResource(R.string.onboard_1_description),
						iconResId = R.drawable.notification_icon
					)

					1 -> NormalOnboardingPage(
						title = stringResource(R.string.onboard_2_title),
						description = stringResource(R.string.onboard_2_description),
						iconResId = R.drawable.ic_task
					)

					2 -> NormalOnboardingPage(
						title = stringResource(R.string.onboard_3_title),
						description = stringResource(R.string.onboard_3_description),
						iconResId = R.drawable.ic_routine
					)

					3 -> PermissionOnboardingPage(
						onRequestNotificationPermission = onRequestNotificationPermission,
						onRequestAlarmPermission = onRequestAlarmPermission
					)

					4 -> FinalOnboardingPage(
						username = username,
						coroutineScope = coroutineScope,
						dataStore = dataStore,
						onOnboardingFinish = onOnboardingFinish
					)
				}
			}

			Row(
				modifier = Modifier
					.fillMaxWidth()
					.padding(),
				horizontalArrangement = Arrangement.Center,
				verticalAlignment = Alignment.CenterVertically
			) {
				Row(
					horizontalArrangement = Arrangement.spacedBy(8.dp),
					verticalAlignment = Alignment.CenterVertically
				) {
					repeat(5) { index ->
						val isSelected = pagerState.currentPage == index
						Box(
							modifier = Modifier
								.size(if (isSelected) 12.dp else 8.dp)
								.background(
									color = if (isSelected) MaterialTheme.colorScheme.primary
									else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
									shape = CircleShape
								)
								.clickable(onClick = {
									coroutineScope.launch {
										pagerState.animateScrollToPage(
											page = index
										)
									}
								})
						)
					}
				}
			}
		}
	}

	if (showRationaleDialog) {
		DialogPopup(
			title = stringResource(R.string.notifications_permission),
			positiveButtonText = stringResource(R.string.notifications_permission_rationale_positive),
			positiveButtonAction = {
				showRationaleDialog = false
				if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
					notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
				}
			},
			negativeButtonText = stringResource(R.string.notifications_permission_rationale_negative),
			negativeButtonAction = { showRationaleDialog = false },
			onDismissRequest = { showRationaleDialog = false }
		) {
			Text(text = stringResource(R.string.notifications_permission_rationale))
		}
	}
}

@Composable
private fun NormalOnboardingPage(
	title: String,
	description: String,
	iconResId: Int
) {
	Column(
		modifier = Modifier
			.fillMaxSize()
			.padding(
				horizontal = 10.dp
			),
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.Center
	) {
		Image(
			painter = painterResource(id = iconResId),
			contentDescription = null,
			colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface),
			modifier = Modifier
				.width(200.dp)
				.height(200.dp)
		)

		Text(
			text = title,
			style = MaterialTheme.typography.displaySmall,
			color = MaterialTheme.colorScheme.onSurface,
			fontWeight = FontWeight.Bold
		)

		Text(
			text = description,
			style = MaterialTheme.typography.bodyLarge,
			color = MaterialTheme.colorScheme.onSurface
		)
	}
}

@Composable
private fun PermissionOnboardingPage(
	onRequestNotificationPermission: () -> Unit,
	onRequestAlarmPermission: () -> Unit
) {
	Column(
		modifier = Modifier
			.fillMaxSize()
			.padding(
				horizontal = 10.dp
			),
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.Center
	) {
		Text(
			text = stringResource(R.string.onboard_permission_page_text_1),
			style = MaterialTheme.typography.bodyLarge,
			color = MaterialTheme.colorScheme.onSurface
		)

		Text(
			text = stringResource(R.string.onboard_permission_page_text_2),
			style = MaterialTheme.typography.bodyLarge,
			color = MaterialTheme.colorScheme.onSurface,
			modifier = Modifier.padding(bottom = 15.dp),
			textAlign = TextAlign.Center
		)

		Card(
			modifier = Modifier.fillMaxWidth(),
			colors = CardDefaults.cardColors(
				containerColor = MaterialTheme.colorScheme.surfaceContainer
			),
			border = null
		) {
			Column {
				OptionRow(
					mainIconResId = R.drawable.ic_notifications,
					name = stringResource(id = R.string.notifications_permission),
					hasAsideIcon = true,
					onClick = onRequestNotificationPermission
				)

				HorizontalDivider(
					color = MaterialTheme.colorScheme.surface
				)

				OptionRow(
					mainIconResId = R.drawable.ic_alarm_clock,
					name = stringResource(id = R.string.alarms_permission),
					hasAsideIcon = true,
					onClick = onRequestAlarmPermission
				)
			}
		}
	}
}

@Composable
private fun FinalOnboardingPage(
	username: TextFieldState,
	coroutineScope: CoroutineScope,
	dataStore: StarskDataStore,
	onOnboardingFinish: () -> Unit
) {
	val userPlaceholder = stringResource(R.string.user_placeholder)

	Column(
		modifier = Modifier
			.fillMaxSize()
			.padding(
				horizontal = 10.dp
			),
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.Center
	) {
		Text(
			text = stringResource(R.string.onboard_last_page_text),
			style = MaterialTheme.typography.titleLarge,
			modifier = Modifier.padding(bottom = 16.dp),
			color = MaterialTheme.colorScheme.onBackground,
			textAlign = TextAlign.Center
		)

		TextField(
			state = username,
			placeholder = { Text(text = stringResource(R.string.onboard_last_page_input_hint)) },
			modifier = Modifier.fillMaxWidth()
		)

		Button(
			modifier = Modifier.padding(
				top = 32.dp
			),
			onClick = {
				val username = username.text.toString()
				coroutineScope.launch {
					val realUsername = username.ifEmpty { userPlaceholder }
					dataStore.setUsername(realUsername.trim())
					dataStore.setFirstTime(false)
					onOnboardingFinish()
				}
			}
		) {
			Text(text = stringResource(R.string.onboard_last_page_button_text))
		}
	}
}

@Preview(
	showBackground = true
)
@Composable
fun PreviewOnboarding() {
	StarskTheme {
		OnboardingScreen(
			onOnboardingFinish = {}
		)
	}
}