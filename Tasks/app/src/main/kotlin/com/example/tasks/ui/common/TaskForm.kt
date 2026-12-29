package com.example.tasks.ui.common

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tasks.data.formatDate
import com.example.tasks.data.formatTime

/**
 * Общие поля формы для создания и редактирования: одинаковый вид и одна
 * точка правки. Поля даты и времени только для чтения — их меняют пикеры.
 */
@Composable
fun TaskFormFields(
    title: String,
    onTitleChange: (String) -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    date: Long,
    onPickDate: () -> Unit,
    timeMinutes: Int,
    onPickTime: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = title,
            onValueChange = onTitleChange,
            label = { Text("Название") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = description,
            onValueChange = onDescriptionChange,
            label = { Text("Описание") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = formatDate(date),
                onValueChange = {},
                label = { Text("Дата") },
                readOnly = true,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onPickDate) {
                Icon(imageVector = Icons.Default.DateRange, contentDescription = "Выбрать дату")
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = formatTime(timeMinutes),
                onValueChange = {},
                label = { Text("Время") },
                readOnly = true,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onPickTime) {
                Icon(imageVector = Icons.Default.AccessTime, contentDescription = "Выбрать время")
            }
        }
    }
}
