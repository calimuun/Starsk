package com.calimuun.starsk

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.calimuun.starsk.ui.EmptyWarning
import com.calimuun.starsk.ui.TaskRoutineCard
import com.calimuun.starsk.utils.formatTaskDateTime
import com.calimuun.starsk.viewmodel.TaskCompletedViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun TaskCompletedScreen(
	viewModel: TaskCompletedViewModel = koinViewModel()
) {
	val completedTasks by viewModel.allCompletedTasks.collectAsState()

	if (completedTasks.isEmpty()) {
		EmptyWarning(
			text = stringResource(R.string.no_completed_tasks)
		)
	} else {
		LazyColumn(
			modifier = Modifier
				.fillMaxSize()
				.background(MaterialTheme.colorScheme.background)
				.padding(horizontal = 10.dp),
			verticalArrangement = Arrangement.spacedBy(10.dp),
		) {
			item {
				Text(
					text = stringResource(R.string.completed_tasks_number, completedTasks.size),
					style = MaterialTheme.typography.titleMedium
				)
			}
			items(
				items = completedTasks,
				key = { it.id }
			) { task ->
				val dateText = remember(task.date, task.time) {
					formatTaskDateTime(task.date, task.time)
				}

				TaskRoutineCard(
					title = task.title,
					description = task.description,
					date = dateText,
					isChecked = true,
					onClick = {},
					onCheckedChange = {
						viewModel.uncompleteTask(task)
					}
				)
			}
		}
	}
}