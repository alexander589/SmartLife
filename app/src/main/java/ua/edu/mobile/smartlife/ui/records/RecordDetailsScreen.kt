
package ua.edu.mobile.smartlife.ui.records

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import ua.edu.mobile.smartlife.data.local.RecordEntity

private val BackgroundColor = Color(0xFFFFF8F0)
private val CardColor = Color(0xFFFFE8D6)
private val AccentColor = Color(0xFFEF6C00)
private val TextColor = Color(0xFF29252D)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordDetailsScreen(
    record: RecordEntity,
    records: List<RecordEntity>,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    val recordNumber = records.indexOfFirst {
        it.id == record.id
    } + 1

    Scaffold(
        containerColor = BackgroundColor,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Деталі запису",
                        color = TextColor
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BackgroundColor
                )
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = CardColor
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        text = record.type,
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextColor
                    )

                    Spacer(
                        modifier = Modifier.height(4.dp)
                    )

                    Text(
                        text = "Номер запису: $recordNumber",
                        color = TextColor
                    )

                    Text(
                        text = "Значення: ${record.title}",
                        color = TextColor
                    )

                    Text(
                        text = "Примітка: ${record.description.ifBlank { "Не вказано" }}",
                        color = TextColor
                    )
                    if (!record.photoUri.isNullOrBlank()) {
                        AsyncImage(model = Uri.parse(record.photoUri), contentDescription = "Фото запису", modifier = Modifier.fillMaxWidth().height(190.dp), contentScale = ContentScale.Crop)
                    }
                    if (record.latitude != null && record.longitude != null) {
                        Text("Координати: ${record.latitude}, ${record.longitude}", color = TextColor)
                    }
                }
            }

            Button(
                onClick = {
                    val shareText = """
                        ${record.type}
                        Номер запису: $recordNumber
                        Значення: ${record.title}
                        Примітка: ${record.description.ifBlank { "Не вказано" }}
                    """.trimIndent()

                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }

                    context.startActivity(
                        Intent.createChooser(
                            intent,
                            "Поділитися записом"
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentColor,
                    contentColor = Color.White
                )
            ) {
                Text("Поділитися")
            }

            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentColor,
                    contentColor = Color.White
                )
            ) {
                Text("Назад")
            }
        }
    }
}
