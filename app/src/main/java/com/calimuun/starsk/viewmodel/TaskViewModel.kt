package com.calimuun.starsk.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calimuun.starsk.database.StarskRoomDatabase
import com.calimuun.starsk.database.TaskDao
import com.calimuun.starsk.database.TaskEntity
import com.calimuun.starsk.database.TaskRepository
import com.calimuun.starsk.utils.AlarmScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/*
* This is a ViewModel
* This will execute the DAO functions and has a flow list to observe the changes to the database
* Also, it's attached to the lifecycle of the activity, fragment or composable
* */
class TaskViewModel(
	private val dao: TaskDao,
	private val repository: TaskRepository
) : ViewModel(), KoinComponent {
	private val context: Context by inject()
	private val db: StarskRoomDatabase by inject()

	val allTasks: StateFlow<List<TaskEntity>> = dao.getAllTasks()
		.stateIn(
			scope = viewModelScope,
			started = SharingStarted.WhileSubscribed(5000),
			initialValue = emptyList()
		)

	fun insertTask(task: TaskEntity) {
		viewModelScope.launch {
			dao.insert(task)
			AlarmScheduler.rescheduleNext(context, db)
		}
	}

	fun deleteBothTasks() {
		viewModelScope.launch {
			repository.deleteAllTasks()
			AlarmScheduler.rescheduleNext(context, db)
		}
	}

	fun deleteAllTasks() {
		viewModelScope.launch {
			dao.deleteAllTasks()
			dao.resetId()
			AlarmScheduler.rescheduleNext(context, db)
		}
	}

	fun deleteTaskById(id: Int) {
		viewModelScope.launch {
			dao.deleteTask(id)
			AlarmScheduler.rescheduleNext(context, db)
		}
	}

	fun updateTask(task: TaskEntity) {
		viewModelScope.launch {
			dao.update(task)
			AlarmScheduler.rescheduleNext(context, db)
		}
	}

	fun completeTask(task: TaskEntity) {
		viewModelScope.launch {
			repository.completeTask(task)
			AlarmScheduler.rescheduleNext(context, db)
		}
	}
}