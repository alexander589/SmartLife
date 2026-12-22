package ua.edu.mobile.smartlife.ui.devices

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private val DevicesAccent = Color(0xFFEF6C00)

@Composable
fun DevicesScreen(
    onOpenBle: () -> Unit,
    onOpenLocation: () -> Unit,
    onOpenSensors: () -> Unit
) {
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Пристрої",
            style = MaterialTheme.typography.headlineMedium
        )

        // Bluetooth LE
        Card(
            onClick = onOpenBle,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Icon(
                    imageVector = Icons.Default.Bluetooth,
                    contentDescription = null,
                    tint = DevicesAccent
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Bluetooth LE",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Підключення та пошук Bluetooth-пристроїв",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Геолокація
        Card(
            onClick = onOpenLocation,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = DevicesAccent
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Геолокація",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Визначення координат та відстеження місцезнаходження",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Сенсори
        Card(
            onClick = onOpenSensors,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Icon(
                    imageVector = Icons.Default.Sensors,
                    contentDescription = null,
                    tint = DevicesAccent
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Сенсори",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Акселерометр, гіроскоп, освітленість, наближення та крокомір",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }


    }
}