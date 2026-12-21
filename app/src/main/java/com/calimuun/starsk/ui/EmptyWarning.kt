package com.calimuun.starsk.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.calimuun.starsk.R

@Composable
fun EmptyWarning(
	text: String,
	subtitle: String? = null
) {
	Column (
		modifier = Modifier.fillMaxSize(),
		verticalArrangement = Arrangement.Center,
		horizontalAlignment = Alignment.CenterHorizontally
	) {
		Image(
			painter = painterResource(R.drawable.ic_all_things_completed),
			contentDescription = null,
			colorFilter = ColorFilter.tint(
				MaterialTheme.colorScheme.surfaceBright
			),
			modifier = Modifier.size(120.dp)
		)

		Text(
			text = text,
			style = MaterialTheme.typography.titleMedium,
			color = MaterialTheme.colorScheme.onSurface,
			modifier = Modifier
				.padding(top = 16.dp)
				.alpha(0.5f)
		)

		if (!subtitle.isNullOrEmpty()) {
			Text(
				text = subtitle,
				style = MaterialTheme.typography.bodyMedium,
				color = MaterialTheme.colorScheme.onSurface,
				modifier = Modifier.alpha(0.5f)
			)
		}
	}
}