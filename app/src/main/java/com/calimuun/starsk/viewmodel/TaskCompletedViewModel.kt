package com.calimuun.starsk.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calimuun.starsk.database.StarskRoomDatabase
import com.calimuun.starsk.database.TaskCompletedDao
import com.calimuun.starsk.database.TaskCompletedEntity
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
class TaskCompletedViewModel(
	private val dao: TaskCompletedDao,
	private val repository: TaskRepository
) : ViewModel(), KoinComponent {
	private val context: Context by inject()
	private val db: StarskRoomDatabase by inject()

	val allCompletedTasks: StateFlow<List<TaskCompletedEntity>> = dao.getAllCompletedTasks()
		.stateIn(
			scope = viewModelScope,
			started = SharingStarted.WhileSubscribed(5000),
			initialValue = emptyList()
		)

	fun uncompleteTask(task: TaskCompletedEntity) {
		viewModelScope.launch {
			repository.uncompleteTask(task)
			AlarmScheduler.rescheduleNext(context, db)
		}
	}

	fun deleteAllCompletedTasks() {
		viewModelScope.launch {
			dao.deleteAllCompletedTasks()
			dao.resetId()
		}
	}
}