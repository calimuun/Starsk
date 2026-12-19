package com.calimuun.starsk.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.calimuun.starsk.database.StarskRoomDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class BootReceiver: BroadcastReceiver(), KoinComponent {
	private val db: StarskRoomDatabase by inject()

	override fun onReceive(context: Context, intent: Intent) {
		if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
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
}