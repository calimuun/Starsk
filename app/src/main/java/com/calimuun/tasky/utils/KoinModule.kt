package com.calimuun.tasky.utils

import com.calimuun.tasky.database.AppDatabase
import com.calimuun.tasky.database.TaskRepository
import com.calimuun.tasky.viewmodel.RoutineViewModel
import com.calimuun.tasky.viewmodel.TaskCompletedViewModel
import com.calimuun.tasky.viewmodel.TaskViewModel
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