
package ua.edu.mobile.smartlife.ui.records

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import ua.edu.mobile.smartlife.data.local.RecordEntity
import ua.edu.mobile.smartlife.ui.viewmodel.RecordsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordsScreen(
    viewModel: RecordsViewModel,
    modifier: Modifier = Modifier
) {
    val records by viewModel.records.collectAsState()
    val currentFilter by viewModel.currentFilter.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Вода") }
    var editingRecord by remember { mutableStateOf<RecordEntity?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = "SmartLife",
                fontSize = 28.sp
            )

            Text(
                text = "Журнал записів",
                fontSize = 20.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Усі", "Вода", "Пульс").forEach { filter ->
                    FilterChip(
                        selected = currentFilter ==
                                if (filter == "Усі") null else filter,
                        onClick = {
                            viewModel.filterByType(
                                if (filter == "Усі") null else filter
                            )
                        },
                        label = { Text(filter) }
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Сон", "Вага", "Настрій").forEach { filter ->
                    FilterChip(
                        selected = currentFilter == filter,
                        onClick = {
                            viewModel.filterByType(filter)
                        },
                        label = { Text(filter) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    editingRecord = null
                    title = ""
                    description = ""
                    type = "Вода"
                    showDialog = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Додати запис")
            }

            OutlinedButton(
                onClick = {
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            "Функція поширення SmartLife"
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Поділитися")
            }

            TextButton(
                onClick = { showAboutDialog = true }
            ) {
                Text("Про застосунок")
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (records.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Записів поки немає")
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(records) { record ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = record.title,
                                    fontSize = 18.sp
                                )
                                Text("Тип: ${record.type}")
                                Text(record.description)

                                Row {
                                    TextButton(
                                        onClick = {
                                            editingRecord = record
                                            title = record.title
                                            description = record.description
                                            type = record.type
                                            showDialog = true
                                        }
                                    ) {
                                        Text("Редагувати")
                                    }

                                    TextButton(
                                        onClick = {
                                            viewModel.deleteRecord(record)
                                        }
                                    ) {
                                        Text("Видалити")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = {
                showDialog = false
                editingRecord = null
            },
            title = {
                Text(
                    if (editingRecord == null)
                        "Новий запис"
                    else
                        "Редагування запису"
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Тип запису")

                    listOf(
                        "Вода",
                        "Пульс",
                        "Сон",
                        "Вага",
                        "Настрій"
                    ).forEach { item ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = type == item,
                                onClick = { type = item }
                            )
                            Text(item)
                        }
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Назва") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text
                        )
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Опис") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (title.isNotBlank()) {
                            val record = editingRecord

                            if (record == null) {
                                viewModel.addRecord(
                                    RecordEntity(
                                        type = type,
                                        title = title,
                                        description = description,
                                        date = System.currentTimeMillis()
                                    )
                                )
                            } else {
                                viewModel.updateRecord(
                                    record.copy(
                                        type = type,
                                        title = title,
                                        description = description
                                    )
                                )
                            }

                            title = ""
                            description = ""
                            type = "Вода"
                            editingRecord = null
                            showDialog = false
                        }
                    }
                ) {
                    Text("Зберегти")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDialog = false
                        editingRecord = null
                    }
                ) {
                    Text("Скасувати")
                }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = {
                showAboutDialog = false
            },
            title = {
                Text("Про застосунок")
            },
            text = {
                Text(
                    "SmartLife — застосунок для ведення " +
                            "щоденника здоров'я. Дозволяє додавати, " +
                            "редагувати, видаляти та фільтрувати записи."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showAboutDialog = false
                    }
                ) {
                    Text("Закрити")
                }
            }
        )
    }
}
