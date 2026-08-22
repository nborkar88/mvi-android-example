package com.example.todo.presentation.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.todo.R
import com.example.todo.domain.model.TaskFilter
import com.example.todo.presentation.theme.TodoTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterChipsRow(
    selected: TaskFilter,
    onSelect: (TaskFilter) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = selected == TaskFilter.ALL,
            onClick = { onSelect(TaskFilter.ALL) },
            label = { Text(stringResource(R.string.filter_all)) },
        )
        FilterChip(
            selected = selected == TaskFilter.ACTIVE,
            onClick = { onSelect(TaskFilter.ACTIVE) },
            label = { Text(stringResource(R.string.filter_active)) },
        )
        FilterChip(
            selected = selected == TaskFilter.COMPLETED,
            onClick = { onSelect(TaskFilter.COMPLETED) },
            label = { Text(stringResource(R.string.filter_completed)) },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FilterChipsRowPreview() {
    TodoTheme {
        FilterChipsRow(
            selected = TaskFilter.ALL,
            onSelect = {},
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun FilterChipsRowActivePreview() {
    TodoTheme {
        FilterChipsRow(
            selected = TaskFilter.ACTIVE,
            onSelect = {},
        )
    }
}
