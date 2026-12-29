package com.example.inventory.ui.item

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.inventory.ui.itemsRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailsScreen(
    itemId: Int,
    onBack: () -> Unit,
    onEdit: (Int) -> Unit,
    viewModel: ItemDetailsViewModel = viewModel(factory = ItemDetailsViewModelFactory(itemId, LocalContext.current.itemsRepository()))
) {
    val coroutineScope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val showDeleteDialog = remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Сведения об элементе") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onEdit(itemId) }) {
                Icon(imageVector = Icons.Default.Edit, contentDescription = "Изменить")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text(text = uiState.itemDetails.name, style = MaterialTheme.typography.headlineSmall)
            Text(text = "Цена: ${uiState.itemDetails.price}")
            Text(text = "Количество: ${uiState.itemDetails.quantity}")
            Button(
                enabled = !uiState.outOfStock,
                onClick = { viewModel.reduceQuantityByOne() },
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
            ) {
                Text("Продать")
            }
            OutlinedButton(
                onClick = { showDeleteDialog.value = true },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Text("Удалить")
            }
        }
    }

    if (showDeleteDialog.value) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog.value = false },
            title = { Text("Удалить элемент?") },
            text = { Text("Удалить выбранный товар из базы?") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog.value = false
                        coroutineScope.launch {
                            viewModel.deleteItem()
                            onBack()
                        }
                    }
                ) {
                    Text("Да")
                }
            },
            dismissButton = {
                Button(onClick = { showDeleteDialog.value = false }) {
                    Text("Нет")
                }
            }
        )
    }
}
