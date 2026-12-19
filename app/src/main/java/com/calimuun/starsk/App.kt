package com.calimuun.starsk

import android.annotation.SuppressLint
import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import com.calimuun.starsk.database.AppDatabase
import com.calimuun.starsk.utils.koinModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

/*
* An Application class is a class that represents the application as a whole
* It is used here for storing an instance of the database,
* start Koin dependency injector
* and create a notification channel
* */
class App: Application() {
	val database: AppDatabase
		get() = AppDatabase.getDatabase(this)

	override fun onCreate() {
		super.onCreate()
		createNotificationChannel(getString(R.string.task_title), getString(R.string.notification_task_channel_description))

		startKoin {
			androidLogger()
			androidContext(this@App)
			modules(koinModule)
		}
	}

	@SuppressLint("ServiceCast")
	private fun createNotificationChannel(name: String, description: String) {
		val channel = NotificationChannel("tasky_notifications", name, NotificationManager.IMPORTANCE_HIGH).apply {
			this.description = description
		}

		(getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(channel)
	}

}