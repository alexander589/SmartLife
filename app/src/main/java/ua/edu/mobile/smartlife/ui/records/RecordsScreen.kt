
package ua.edu.mobile.smartlife.ui.records

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import ua.edu.mobile.smartlife.data.local.RecordEntity
import ua.edu.mobile.smartlife.ui.components.recordIcon
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val recordsAccentOrange = Color(0xFFEF6C00)
private val recordsCardOrange = Color(0xFFFFE8D6)
private val recordsIconBackground = Color(0xFFFFD2A6)
private val recordsScreenBackground = Color(0xFFFFF8F0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordsScreen(
    records: List<RecordEntity>,
    selectedType: String?,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onExportCsv: () -> Unit,
    onFilterChange: (String?) -> Unit,
    onAddRecord: () -> Unit,
    onEditRecord: (RecordEntity) -> Unit,
    onRecordClick: (Int) -> Unit,
    onDeleteRecord: (RecordEntity) -> Unit,
    onUndoDelete: () -> Unit
) {
    val snackbarHostState = remember {
        SnackbarHostState()
    }

    val scope = rememberCoroutineScope()

    var selectedRecord by remember {
        mutableStateOf<RecordEntity?>(null)
    }

    val recordTypes = listOf(
        "Вода",
        "Пульс",
        "Сон",
        "Вага",
        "Настрій"
    )

    // Відкриваємо журнал без активного фільтра.
    LaunchedEffect(Unit) {
        if (selectedType != null) {
            onFilterChange(null)
        }
    }

    Scaffold(
        containerColor = recordsScreenBackground,

        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },

        topBar = {
            TopAppBar(
                title = {
                    Text("Журнал показників")
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = recordsScreenBackground
                )
            )
        },

        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddRecord,
                containerColor = recordsIconBackground,
                contentColor = recordsAccentOrange
            ) {
                Text("+", fontSize = 26.sp)
            }
        }
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 12.dp),

            contentPadding = PaddingValues(
                top = 12.dp,
                bottom = 16.dp
            ),

            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("Пошук за значенням або нотаткою") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = recordsAccentOrange,
                        cursorColor = recordsAccentOrange,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onExportCsv, enabled = records.isNotEmpty()) {
                        Icon(Icons.Default.FileDownload, contentDescription = null, tint = recordsAccentOrange)
                        Spacer(Modifier.width(6.dp))
                        Text("Експорт CSV", color = recordsAccentOrange)
                    }
                }
            }

            // Фільтри категорій
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    FilterChip(
                        selected = selectedType == null,
                        onClick = {
                            onFilterChange(null)
                        },
                        label = {
                            Text("Усі")
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = recordsAccentOrange,
                            selectedLabelColor = Color.White,
                            containerColor = recordsCardOrange,
                            labelColor = Color.DarkGray
                        ),
                        border = null
                    )

                    recordTypes.forEach { type ->

                        FilterChip(
                            selected = selectedType == type,
                            onClick = {
                                onFilterChange(
                                    if (selectedType == type) null else type
                                )
                            },
                            label = {
                                Text(type)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = recordsAccentOrange,
                                selectedLabelColor = Color.White,
                                containerColor = recordsCardOrange,
                                labelColor = Color.DarkGray
                            ),
                            border = null
                        )
                    }
                }
            }

            // Повідомлення, якщо записів немає
            if (records.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when {
                                searchQuery.isNotBlank() -> "За вашим запитом нічого не знайдено"
                                selectedType == null -> "Записів поки немає"
                                else -> "Записів цієї категорії поки немає"
                            },
                            color = Color.Gray
                        )
                    }
                }
            } else {

                // Список записів
                items(
                    items = records,
                    key = { it.id }
                ) { record ->

                    RecordCard(
                        record = record,
                        onClick = {
                            onRecordClick(record.id)
                        },
                        onLongClick = {
                            selectedRecord = record
                        }
                    )
                }
            }
        }
    }

    // Діалог керування записом
    selectedRecord?.let { record ->

        AlertDialog(
            onDismissRequest = {
                selectedRecord = null
            },

            containerColor = recordsScreenBackground,

            title = {
                Text("Керування записом")
            },

            text = {
                Text("Що потрібно зробити із записом «${record.type}»?")
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        selectedRecord = null
                        onEditRecord(record)
                    }
                ) {
                    Text(
                        "Редагувати",
                        color = recordsAccentOrange
                    )
                }
            },

            dismissButton = {
                Row {

                    TextButton(
                        onClick = {
                            selectedRecord = null
                            onDeleteRecord(record)

                            scope.launch {
                                val result = snackbarHostState.showSnackbar(
                                    message = "Запис видалено",
                                    actionLabel = "Скасувати",
                                    withDismissAction = true
                                )

                                if (result == SnackbarResult.ActionPerformed) {
                                    onUndoDelete()
                                }
                            }
                        }
                    ) {
                        Text(
                            "Видалити",
                            color = Color(0xFFB3261E)
                        )
                    }

                    TextButton(
                        onClick = {
                            selectedRecord = null
                        }
                    ) {
                        Text(
                            "Скасувати",
                            color = recordsAccentOrange
                        )
                    }
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RecordCard(
    record: RecordEntity,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val dateText = remember(record.date) {
        SimpleDateFormat(
            "dd.MM.yyyy HH:mm",
            Locale.getDefault()
        ).format(Date(record.date))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(78.dp)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),

        colors = CardDefaults.cardColors(
            containerColor = recordsCardOrange
        ),

        shape = MaterialTheme.shapes.large
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),

            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        recordsIconBackground,
                        CircleShape
                    ),

                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = recordIcon(record.type),
                    contentDescription = record.type,
                    tint = recordsAccentOrange,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = record.type,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )

                Text(
                    text = dateText,
                    fontSize = 9.sp,
                    color = Color.Gray,
                    maxLines = 1
                )

                Text(
                    text = record.description.ifBlank {
                        "Без примітки"
                    },
                    fontSize = 10.sp,
                    color = Color.DarkGray,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = recordValueText(record),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = recordsAccentOrange,
                maxLines = 1
            )
        }
    }
}

private fun recordValueText(record: RecordEntity): String {
    val value = record.title.trim()

    if (value.isEmpty()) return "—"

    val unit = when (record.type) {
        "Вода" -> "л"
        "Пульс" -> "уд/хв"
        "Сон" -> "год"
        "Вага" -> "кг"
        "Настрій" -> "бал"
        else -> return value
    }

    val numericValue = value
        .replace(',', '.')
        .toDoubleOrNull()

    return if (numericValue != null && !value.endsWith(unit)) {
        "$value $unit"
    } else {
        value
    }
}
