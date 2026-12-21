package com.calimuun.starsk.widget

import android.content.Context
import android.util.Log
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import com.calimuun.starsk.database.TaskCompletedDao
import com.calimuun.starsk.database.TaskCompletedEntity
import com.calimuun.starsk.database.TaskDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class CompleteTaskAction : ActionCallback, KoinComponent {

	private val taskDao: TaskDao by inject()
	private val taskCompletedDao: TaskCompletedDao by inject()

	companion object {
		val TASK_ID_KEY = ActionParameters.Key<Int>("task_id")
	}

	override suspend fun onAction(
		context: Context,
		glanceId: GlanceId,
		parameters: ActionParameters
	) {
		val taskId = parameters[TASK_ID_KEY] ?: return

		Log.d("CompleteTaskAction", "Action triggered for taskId: $taskId")
		withContext(Dispatchers.IO) {
			val task = taskDao.getAllTasksSync().find { it.id == taskId }
			if (task != null) {
				val completedTask = TaskCompletedEntity(
					title = task.title,
					description = task.description,
					date = task.date,
					time = task.time
				)
				taskCompletedDao.insert(completedTask)
				taskDao.delete(task)
			}
		}

		Widget3x1().update(context, glanceId)
	}
}