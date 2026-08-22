package com.example.todo.presentation.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.todo.R
import com.example.todo.presentation.theme.TodoTheme

@Composable
fun AddTaskBar(
    value: String,
    enabled: Boolean,
    onValueChange: (String) -> Unit,
    onAdd: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            placeholder = { Text(stringResource(R.string.add_task_hint)) },
            singleLine = true,
        )
        Spacer(Modifier.width(8.dp))
        FilledIconButton(
            onClick = { onAdd(value) },
            enabled = enabled,
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = stringResource(R.string.add),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AddTaskBarPreview() {
    TodoTheme {
        AddTaskBar(
            value = "Buy milk",
            enabled = true,
            onValueChange = {},
            onAdd = {},
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AddTaskBarDisabledPreview() {
    TodoTheme {
        AddTaskBar(
            value = "",
            enabled = false,
            onValueChange = {},
            onAdd = {},
        )
    }
}
