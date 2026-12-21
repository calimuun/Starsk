package com.calimuun.starsk.utils

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.calimuun.starsk.database.RoutineEntity
import com.calimuun.starsk.database.StarskRoomDatabase
import com.calimuun.starsk.database.TaskEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime

/*
* This object is responsible for scheduling notifications
* */
object AlarmScheduler {

	private const val ACTION_TASK = "com.calimuun.starsk.TASK_NOTIFICATION"
	private const val ACTION_ROUTINE = "com.calimuun.starsk.ROUTINE_NOTIFICATION"
	private const val ALARM_REQUEST_CODE = 0

	fun cancelCurrentAlarm(context: Context) {
		val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

		val taskIntent = Intent(context, NotificationReceiver::class.java).apply {
			action = ACTION_TASK
		}
		val taskPendingIntent = PendingIntent.getBroadcast(
			context, ALARM_REQUEST_CODE, taskIntent,
			PendingIntent.FLAG_CANCEL_CURRENT or PendingIntent.FLAG_IMMUTABLE
		)
		if (taskPendingIntent != null) {
			alarmManager.cancel(taskPendingIntent)
			taskPendingIntent.cancel()
		}

		val routineIntent = Intent(context, NotificationReceiver::class.java).apply {
			action = ACTION_ROUTINE
		}
		val routinePendingIntent = PendingIntent.getBroadcast(
			context, ALARM_REQUEST_CODE, routineIntent,
			PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
		)
		if (routinePendingIntent != null) {
			alarmManager.cancel(routinePendingIntent)
			routinePendingIntent.cancel()
		}
	}

	private fun scheduleTask(context: Context, task: TaskEntity) {
		val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			if (!alarmManager.canScheduleExactAlarms()) {
				return
			}
		}

		val intent = Intent(context, NotificationReceiver::class.java).apply {
			action = ACTION_TASK
			putExtra("ID", task.id)
			putExtra("TITLE", task.title)
			putExtra("DESC", task.description)
		}

		val pendingIntent = PendingIntent.getBroadcast(
			context, ALARM_REQUEST_CODE, intent,
			PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
		)

		val zonedDateTime = LocalDateTime.of(task.date, task.time).atZone(ZoneId.systemDefault())

		if (zonedDateTime.isBefore(ZonedDateTime.now())) return

		val timeInMillis = zonedDateTime.toInstant().toEpochMilli()

		try {
			alarmManager.setExactAndAllowWhileIdle(
				AlarmManager.RTC_WAKEUP,
				timeInMillis,
				pendingIntent
			)
		} catch (e: SecurityException) {
			e.printStackTrace()
		}
	}

	private fun scheduleRoutine(context: Context, routine: RoutineEntity) {
		val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			if (!alarmManager.canScheduleExactAlarms()) {
				return
			}
		}

		val intent = Intent(context, NotificationReceiver::class.java).apply {
			action = ACTION_ROUTINE
			putExtra("ID", routine.id)
			putExtra("TITLE", routine.title)
			putExtra("DESC", routine.description)
		}

		val pendingIntent = PendingIntent.getBroadcast(
			context, ALARM_REQUEST_CODE, intent,
			PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
		)

		var zonedDateTime = LocalDateTime.of(routine.date, routine.time).atZone(ZoneId.systemDefault())

		if (zonedDateTime.isBefore(ZonedDateTime.now())) zonedDateTime = zonedDateTime.plusDays(1)

		val timeInMillis = zonedDateTime.toInstant().toEpochMilli()

		try {
			alarmManager.setExactAndAllowWhileIdle(
				AlarmManager.RTC_WAKEUP,
				timeInMillis,
				pendingIntent
			)
		} catch (e: SecurityException) {
			e.printStackTrace()
		}
	}

	suspend fun rescheduleNext(context: Context, database: StarskRoomDatabase) = withContext(Dispatchers.IO) {
		// Cancel the current active alarm first
		cancelCurrentAlarm(context)

		val now = LocalDateTime.now()
		val tasks = database.taskDao().getAllTasksSync()
		val routines = database.routineDao().getAllRoutinesSync()

		val nextTask = tasks
			.filter { it.date != null && it.time != null } // get only tasks without date and time nulls
			.map { it to LocalDateTime.of(it.date, it.time) } // map to a list of pairs of type Pair<TaskEntity, LocalDateTime>
			.filter { it.second.isAfter(now) } // get only pairs that have a LocalDateTime after now
			.minByOrNull { it.second } // get the pair with the smallest LocalDateTime

		val nextRoutine = routines
			.map { it to LocalDateTime.of(it.date, it.time) }
			.filter { it.second.isAfter(now) }
			.minByOrNull { it.second }

		// Schedule only the single nearest upcoming item (task or routine)
		when {
			nextTask != null && (nextRoutine == null || nextTask.second.isBefore(nextRoutine.second)) -> {
				scheduleTask(context, nextTask.first)
			}

			nextRoutine != null -> {
				scheduleRoutine(context, nextRoutine.first)
			}
		}
	}
}