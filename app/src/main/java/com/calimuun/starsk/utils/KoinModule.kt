package com.calimuun.starsk.utils

import com.calimuun.starsk.database.AppDatabase
import com.calimuun.starsk.database.TaskRepository
import com.calimuun.starsk.viewmodel.RoutineViewModel
import com.calimuun.starsk.viewmodel.TaskCompletedViewModel
import com.calimuun.starsk.viewmodel.TaskViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import org.koin.plugin.module.dsl.single
import org.koin.plugin.module.dsl.viewModel

val koinModule = module {
	single<AppDataStore>()
	single { AppDatabase.getDatabase(androidContext()) }
	single { get<AppDatabase>().taskDao() }
	single { get<AppDatabase>().routineDao() }
	single { get<AppDatabase>().taskCompletedDao() }
	single<TaskRepository>()

	viewModel<TaskViewModel>()
	viewModel<RoutineViewModel>()
	viewModel<TaskCompletedViewModel>()
}