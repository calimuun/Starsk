package com.calimuun.starsk.widget

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.Action
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.RadioButton
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.calimuun.starsk.R
import com.calimuun.starsk.database.TaskDao
import com.calimuun.starsk.database.TaskEntity
import com.calimuun.starsk.utils.formatTaskDateTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.time.LocalDateTime

class Widget3x1Receiver: GlanceAppWidgetReceiver() {
	override val glanceAppWidget: GlanceAppWidget = Widget3x1()
}

class Widget3x1: GlanceAppWidget(), KoinComponent {
	// Widgets do not support ViewModel
	private val taskDao: TaskDao by inject()

	override suspend fun provideGlance(context: Context, id: GlanceId) {
		val tasks = withContext(Dispatchers.IO){
			taskDao.getAllTasksSync()
		}
		provideContent {
			GlanceTheme {
				val isTaskWidget = true

				Column(
					modifier = GlanceModifier
						.fillMaxSize()
						.background(GlanceTheme.colors.widgetBackground)
				) {
					Row(
						modifier = GlanceModifier
							.fillMaxWidth()
							.clickable {
								Toast.makeText(context, "Test", Toast.LENGTH_LONG).show()
							}
							.padding(
								vertical = 8.dp,
								horizontal = 16.dp
							),
						verticalAlignment = Alignment.CenterVertically
					) {
						Text(
							text = context.getString(
								if (isTaskWidget)
									R.string.widget_task_title
								else
									R.string.widget_routine_title
							),
							style = TextStyle(
								color = GlanceTheme.colors.onSurface,
								fontWeight = FontWeight.Bold
							)
						)
						Image(
							provider = ImageProvider(R.drawable.ic_arrow_down),
							contentDescription = null,
							colorFilter = ColorFilter.tint(GlanceTheme.colors.onSurface)
						)
					}

					LazyColumn(
						modifier = GlanceModifier
							.defaultWeight()
							.padding(horizontal = 16.dp),
					) {
						val tasksSorted = tasks.sortedBy { task ->
							if (task.date != null && task.time != null) {
								LocalDateTime.of(task.date, task.time)
							} else {
								LocalDateTime.now()
							}
						}.sortedBy { task ->
							if (task.date == null && task.time == null) {
								task.title
							} else {
								""
							}
						}

						items(
							items = tasksSorted,
							itemId = { it.id.toLong() }
						) { task ->
							TaskCard(task)
						}
					}
				}
			}
		}
	}

	@Composable
	private fun TaskCard(
		task: TaskEntity
	) {
		val date = formatTaskDateTime(task.date, task.time).ifEmpty { null }

		ItemCard(
			title = task.title,
			date = date,
			action = actionRunCallback<CompleteTaskAction>(
				actionParametersOf(CompleteTaskAction.TASK_ID_KEY to task.id)
			)
		)
	}

	@Composable
	private fun ItemCard(
		title: String,
		date: String?,
		action: Action
	) {
		Row(
			modifier = GlanceModifier
				.fillMaxWidth()
				.padding(bottom = 2.dp),
			verticalAlignment = Alignment.CenterVertically
		) {
			RadioButton(
				checked = false ,
				onClick = action
			)

			Column {
				Text(
					text = title,
					style = TextStyle(
						color = GlanceTheme.colors.onSurface,
						fontSize = 16.sp,
						fontWeight = FontWeight.Bold
					)
				)

				if (date != null) {
					Text(
						text = date,
						style = TextStyle(
							color = GlanceTheme.colors.onSurface,
							fontSize = 13.sp
						)
					)
				}
			}
		}
	}
}