
package ua.edu.mobile.smartlife.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ua.edu.mobile.smartlife.data.local.RecordEntity
import ua.edu.mobile.smartlife.ui.components.AboutAppDialog
import ua.edu.mobile.smartlife.ui.components.recordIcon
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val homeAccentOrange = Color(0xFFEF6C00)
private val homeCardOrange = Color(0xFFFFE8D6)
private val homeScreenBackground = Color(0xFFFFF8F0)
private val homeIconBackground = Color(0xFFFFD2A6)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    records: List<RecordEntity>,
    onRecordClick: (Int) -> Unit,
    onAddRecord: () -> Unit,
    onOpenRecords: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val summaryTypes = listOf("Вода", "Пульс", "Сон", "Вага")
    val recentRecords = records.sortedByDescending { it.date }.take(3)

    Scaffold(
        containerColor = homeScreenBackground,
        topBar = {
            TopAppBar(
                title = { Text("Smart Life") },
                actions = {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Меню"
                        )
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Про застосунок") },
                            onClick = {
                                menuExpanded = false
                                showAboutDialog = true
                            }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = homeScreenBackground
                )
            )
        }
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Вітаємо!",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Ваші показники за сьогодні",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                }
            }

            items(summaryTypes.chunked(2)) { rowTypes ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowTypes.forEach { type ->
                        val latestRecord = records
                            .filter { it.type == type }
                            .maxByOrNull { it.date }

                        SummaryCard(
                            title = type,
                            value = latestRecord?.let {
                                homeRecordValueText(it)
                            } ?: "—",
                            iconType = type,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Останні записи",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium
                    )

                    TextButton(onClick = onOpenRecords) {
                        Text(
                            text = "Усі записи",
                            color = homeAccentOrange,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            if (recentRecords.isEmpty()) {
                item {
                    Text(
                        text = "Поки що записів немає",
                        color = Color.Gray,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            } else {
                items(
                    items = recentRecords,
                    key = { record -> record.id }
                ) { record ->
                    HomeRecordCard(
                        record = record,
                        onClick = { onRecordClick(record.id) }
                    )
                }
            }

            item {
                TextButton(
                    onClick = onAddRecord,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Додати запис",
                        color = homeAccentOrange
                    )
                }
            }
        }
    }

    if (showAboutDialog) {
        AboutAppDialog(
            onDismiss = { showAboutDialog = false }
        )
    }
}

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    iconType: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(90.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = homeCardOrange
        )
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = recordIcon(iconType),
                contentDescription = null,
                tint = homeAccentOrange,
                modifier = Modifier.size(20.dp)
            )

            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )

            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HomeRecordCard(
    record: RecordEntity,
    onClick: () -> Unit
) {
    val formattedDate = remember(record.date) {
        SimpleDateFormat(
            "dd.MM.yyyy HH:mm",
            Locale.getDefault()
        ).format(Date(record.date))
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = homeCardOrange
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = RoundedCornerShape(50),
                color = homeIconBackground
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = recordIcon(record.type),
                        contentDescription = null,
                        tint = homeAccentOrange,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = record.type,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )

                Text(
                    text = formattedDate,
                    fontSize = 9.sp,
                    color = Color.Gray
                )

                if (record.description.isNotBlank()) {
                    Text(
                        text = record.description,
                        fontSize = 10.sp,
                        color = Color.Gray,
                        maxLines = 1
                    )
                }
            }

            Text(
                text = homeRecordValueText(record),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = homeAccentOrange,
                maxLines = 1
            )
        }
    }
}

private fun homeRecordValueText(record: RecordEntity): String {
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
