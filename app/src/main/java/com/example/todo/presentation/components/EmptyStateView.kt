package com.example.todo.presentation.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.todo.R
import com.example.todo.domain.model.TaskFilter
import com.example.todo.presentation.theme.TodoTheme

@Composable
fun EmptyStateView(filter: TaskFilter) {
    val icon: ImageVector
    val message: String
    when (filter) {
        TaskFilter.ALL -> {
            icon = Icons.Outlined.Inbox
            message = stringResource(R.string.empty_all)
        }

        TaskFilter.ACTIVE -> {
            icon = Icons.Outlined.CheckCircle
            message = stringResource(R.string.empty_active)
        }

        TaskFilter.COMPLETED -> {
            icon = Icons.Outlined.DoneAll
            message = stringResource(R.string.empty_completed)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EmptyStateViewPreview() {
    TodoTheme {
        EmptyStateView(filter = TaskFilter.ALL)
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun EmptyStateViewCompletedPreview() {
    TodoTheme {
        EmptyStateView(filter = TaskFilter.COMPLETED)
    }
}
