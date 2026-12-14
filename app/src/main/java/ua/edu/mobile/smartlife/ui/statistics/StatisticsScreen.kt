
package ua.edu.mobile.smartlife.ui.statistics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ua.edu.mobile.smartlife.data.local.RecordEntity
import ua.edu.mobile.smartlife.ui.components.recordIcon

private val statisticsBackground = Color(0xFFFFF8F0)
private val statisticsCardColor = Color(0xFFFFE8D6)
private val statisticsAccentOrange = Color(0xFFEF6C00)
private val statisticsIconBackground = Color(0xFFFFD2A6)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    records: List<RecordEntity>
) {
    val types = listOf(
        "Вода",
        "Пульс",
        "Сон",
        "Вага",
        "Настрій"
    )

    Scaffold(
        containerColor = statisticsBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text("Статистика")
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = statisticsBackground
                )
            )
        }
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = statisticsAccentOrange
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Усього записів",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = records.size.toString(),
                            color = Color.White,
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Ваші показники SmartLife",
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Показники за типами",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            items(types.chunked(2)) { rowTypes ->

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    rowTypes.forEach { type ->

                        val typeRecords = records.filter {
                            it.type == type
                        }

                        val average = typeRecords.mapNotNull {
                            it.title.toDoubleOrNull()
                                ?: it.title.replace(',', '.').toDoubleOrNull()
                        }.average().takeIf {
                            it.isFinite()
                        }

                        StatisticsCard(
                            name = type,
                            icon = recordIcon(type),
                            count = typeRecords.size,
                            average = average,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (rowTypes.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun StatisticsCard(
    name: String,
    icon: ImageVector,
    count: Int,
    average: Double?,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = statisticsCardColor
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        color = statisticsIconBackground,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = name,
                    tint = statisticsAccentOrange,
                    modifier = Modifier.size(22.dp)
                )
            }

            Text(
                text = name,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "Записів",
                style = MaterialTheme.typography.bodySmall,
                color = Color.DarkGray
            )

            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = statisticsAccentOrange
            )

            Text(
                text = average?.let {
                    "Середнє: ${String.format("%.1f", it)}"
                } ?: "Поки немає даних",
                style = MaterialTheme.typography.bodySmall,
                color = Color.DarkGray
            )
        }
    }
}
