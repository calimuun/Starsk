package com.calimuun.starsk.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calimuun.starsk.database.RoutineDao
import com.calimuun.starsk.database.RoutineEntity
import com.calimuun.starsk.database.StarskRoomDatabase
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
class RoutineViewModel(private val dao: RoutineDao) : ViewModel(), KoinComponent {
	private val context: Context by inject()
	private val db: StarskRoomDatabase by inject()

	val allRoutines: StateFlow<List<RoutineEntity>> = dao.getAllRoutines()
		.stateIn(
			scope = viewModelScope,
			started = SharingStarted.WhileSubscribed(5000),
			initialValue = emptyList()
		)

	fun insertRoutine(routine: RoutineEntity) {
		viewModelScope.launch {
			dao.insert(routine)
			AlarmScheduler.rescheduleNext(context, db)
		}
	}

	fun deleteAllRoutines() {
		viewModelScope.launch {
			dao.deleteAllRoutines()
			dao.resetId()
			AlarmScheduler.rescheduleNext(context, db)
		}
	}
	fun deleteRoutineById(id: Int) {
		viewModelScope.launch {
			dao.deleteRoutine(id)
			AlarmScheduler.rescheduleNext(context, db)
		}
	}

	fun updateRoutine(routine: RoutineEntity) {
		viewModelScope.launch {
			dao.update(routine)
			AlarmScheduler.rescheduleNext(context, db)
		}
	}
}
