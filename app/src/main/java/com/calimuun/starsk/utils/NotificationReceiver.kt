package com.calimuun.starsk.utils

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.calimuun.starsk.R
import com.calimuun.starsk.database.StarskRoomDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/*
* This class receives the notifications from the AlarmScheduler and builds them to send to the user
* */
class NotificationReceiver: BroadcastReceiver(), KoinComponent {
	private val db: StarskRoomDatabase by inject()

	override fun onReceive(context: Context, intent: Intent) {
		val title = intent.getStringExtra("TITLE")
		val description = intent.getStringExtra("DESC")
		val notificationId = intent.getIntExtra("ID", 0)

		val channelId = "starsk_notifications"

		// if the user is on Android 13+, verifies if the app has notifications permission
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
			if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
				return
			}
		}

		val notification = NotificationCompat.Builder(context, channelId)
			.setSmallIcon(R.drawable.notification_icon)
			.setContentTitle(title)
			.setContentText(description)
			.setPriority(NotificationCompat.PRIORITY_HIGH)
			.setAutoCancel(true)
			.build()

		NotificationManagerCompat.from(context).notify(notificationId, notification)

		val pendingResult = goAsync()
		CoroutineScope(Dispatchers.IO).launch {
			try {
				AlarmScheduler.rescheduleNext(context, db)
			} finally {
				pendingResult.finish()
			}
		}
	}
}