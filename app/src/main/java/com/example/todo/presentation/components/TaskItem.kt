package com.example.todo.presentation.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.todo.R
import com.example.todo.presentation.contract.TaskUiModel
import com.example.todo.presentation.theme.TodoTheme

@Composable
fun TaskItem(
    task: TaskUiModel,
    onToggle: (Long) -> Unit,
    onDelete: (TaskUiModel) -> Unit,
    onEdit: (Long) -> Unit,
) {
    val checkboxDescription = stringResource(R.string.content_description_checkbox)
    val editDescription = stringResource(R.string.edit)
    val deleteDescription = stringResource(R.string.content_description_delete)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            checked = task.isCompleted,
            onCheckedChange = { onToggle(task.id) },
            modifier = Modifier.semantics { contentDescription = checkboxDescription },
        )
        Text(
            text = task.title,
            style = MaterialTheme.typography.bodyLarge,
            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
            color = if (task.isCompleted) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp),
        )
        IconButton(onClick = { onEdit(task.id) }) {
            Icon(
                imageVector = Icons.Filled.Edit,
                contentDescription = editDescription,
            )
        }
        IconButton(onClick = { onDelete(task) }) {
            Icon(
                imageVector = Icons.Filled.Delete,
                contentDescription = deleteDescription,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TaskItemPreview() {
    TodoTheme {
        TaskItem(
            task = TaskUiModel(id = 1L, title = "Buy groceries", isCompleted = false, createdAt = 0L),
            onToggle = {},
            onDelete = {},
            onEdit = {},
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TaskItemCompletedPreview() {
    TodoTheme {
        TaskItem(
            task = TaskUiModel(id = 2L, title = "Read a book", isCompleted = true, createdAt = 0L),
            onToggle = {},
            onDelete = {},
            onEdit = {},
        )
    }
}
