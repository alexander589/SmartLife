
package ua.edu.mobile.smartlife.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ua.edu.mobile.smartlife.data.local.RecordEntity

private val dialogAccentOrange = Color(0xFFEF6C00)
private val dialogSelectedOrange = Color(0xFFFFD2A6)
private val dialogChipBackground = Color(0xFFFFE8D6)
private val dialogBackground = Color(0xFFFFF8F0)

@Composable
fun AddRecordDialog(
    record: RecordEntity? = null,
    onDismiss: () -> Unit,
    onSave: (RecordEntity) -> Unit
) {
    var type by remember(record) {
        mutableStateOf(record?.type ?: "Пульс")
    }

    var title by remember(record) {
        mutableStateOf(record?.title ?: "")
    }

    var description by remember(record) {
        mutableStateOf(record?.description ?: "")
    }

    var photoUri by remember(record) { mutableStateOf(record?.photoUri) }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> photoUri = uri?.toString() }

    var errorMessage by remember(record) {
        mutableStateOf("")
    }

    val types = listOf(
        "Вода",
        "Пульс",
        "Вага",
        "Сон",
        "Настрій"
    )

    val valueLabel = when (type) {
        "Вода" -> "Значення, л"
        "Пульс" -> "Значення, уд/хв"
        "Вага" -> "Значення, кг"
        "Сон" -> "Значення, год"
        "Настрій" -> "Значення, бал"
        else -> "Значення"
    }

    AlertDialog(
        onDismissRequest = onDismiss,

        containerColor = dialogBackground,

        title = {
            Text(
                if (record == null) {
                    "Новий запис"
                } else {
                    "Редагування запису"
                }
            )
        },

        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 430.dp)
                    .verticalScroll(rememberScrollState()),

                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Тип показника")

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    types.take(2).forEach { item ->
                        RecordTypeChip(
                            type = item,
                            selectedType = type,
                            onClick = {
                                type = item
                                errorMessage = ""
                            }
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    types.drop(2).take(2).forEach { item ->
                        RecordTypeChip(
                            type = item,
                            selectedType = type,
                            onClick = {
                                type = item
                                errorMessage = ""
                            }
                        )
                    }
                }

                Row {
                    RecordTypeChip(
                        type = "Настрій",
                        selectedType = type,
                        onClick = {
                            type = "Настрій"
                            errorMessage = ""
                        }
                    )
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        errorMessage = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = {
                        Text(valueLabel)
                    }
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        description = it
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = {
                        Text("Нотатка (необов'язково)")
                    },
                    label = {
                        Text("Примітка")
                    }
                )

                OutlinedButton(onClick = { photoPicker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (photoUri == null) "Додати фото до запису" else "Фото додано")
                }
                if (photoUri != null) Text("Фото прикріплено")

                if (errorMessage.isNotEmpty()) {
                    Text(
                        text = errorMessage,
                        color = Color(0xFFB3261E)
                    )
                }
            }
        },

        confirmButton = {
            TextButton(
                onClick = {
                    if (title.isBlank()) {
                        errorMessage = "Введіть значення"
                    } else {
                        onSave(
                            RecordEntity(
                                id = record?.id ?: 0,
                                type = type,
                                title = title.trim(),
                                description = description.trim(),
                                date = record?.date
                                    ?: System.currentTimeMillis(),
                                photoUri = photoUri,
                                latitude = record?.latitude,
                                longitude = record?.longitude
                            )
                        )
                    }
                }
            ) {
                Text(
                    "Зберегти",
                    color = dialogAccentOrange
                )
            }
        },

        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text(
                    "Скасувати",
                    color = dialogAccentOrange
                )
            }
        }
    )
}

@Composable
private fun RecordTypeChip(
    type: String,
    selectedType: String,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selectedType == type,
        onClick = onClick,

        label = {
            Text(type)
        },

        leadingIcon = {
            Icon(
                imageVector = recordIcon(type),
                contentDescription = null
            )
        },

        colors = FilterChipDefaults.filterChipColors(
            containerColor = dialogChipBackground,
            labelColor = Color.DarkGray,
            iconColor = dialogAccentOrange,
            selectedContainerColor = dialogSelectedOrange,
            selectedLabelColor = dialogAccentOrange,
            selectedLeadingIconColor = dialogAccentOrange
        ),

        border = BorderStroke(
            1.dp,
            dialogAccentOrange
        )
    )
}
