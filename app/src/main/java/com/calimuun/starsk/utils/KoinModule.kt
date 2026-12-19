package com.calimuun.starsk.utils

import com.calimuun.starsk.database.StarskRoomDatabase
import com.calimuun.starsk.database.TaskRepository
import com.calimuun.starsk.viewmodel.RoutineViewModel
import com.calimuun.starsk.viewmodel.TaskCompletedViewModel
import com.calimuun.starsk.viewmodel.TaskViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import org.koin.plugin.module.dsl.single
import org.koin.plugin.module.dsl.viewModel

val koinModule = module {
	single<StarskDataStore>()
	single { StarskRoomDatabase.getDatabase(androidContext()) }
	single { get<StarskRoomDatabase>().taskDao() }
	single { get<StarskRoomDatabase>().routineDao() }
	single { get<StarskRoomDatabase>().taskCompletedDao() }
	single<TaskRepository>()

	viewModel<TaskViewModel>()
	viewModel<RoutineViewModel>()
	viewModel<TaskCompletedViewModel>()
}