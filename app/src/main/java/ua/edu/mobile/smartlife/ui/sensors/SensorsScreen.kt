package ua.edu.mobile.smartlife.ui.sensors

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SensorsScreen(
    onBack: () -> Unit,
    viewModel: SensorsViewModel
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var activityPermissionGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACTIVITY_RECOGNITION
                    ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        activityPermissionGranted = granted
    }

    LaunchedEffect(activityPermissionGranted) {
        viewModel.setStepCounterPermissionGranted(activityPermissionGranted)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Сенсори") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            SensorCard(
                title = "Акселерометр",
                subtitle = "Прискорення по трьох осях",
                icon = {
                    Icon(Icons.Default.ScreenRotation, contentDescription = null)
                },
                available = state.availability.accelerometer
            ) {
                SensorValue("X", "${format(state.accelerometer.x)} м/с²")
                SensorValue("Y", "${format(state.accelerometer.y)} м/с²")
                SensorValue("Z", "${format(state.accelerometer.z)} м/с²")
                SensorValue("Модуль", "${format(state.motion.magnitude)} м/с²")

                Text(
                    text = "Нахил: ${state.motion.pitch.roundToInt()}° вперед/назад, " +
                            "${state.motion.roll.roundToInt()}° вліво/вправо",
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    text = "Струшувань: ${state.motion.shakes}",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            SensorCard(
                title = "Гіроскоп",
                subtitle = "Кутова швидкість обертання",
                icon = {
                    Icon(Icons.Default.Vibration, contentDescription = null)
                },
                available = state.availability.gyroscope
            ) {
                SensorValue("X", "${format(state.gyroscope.x)} рад/с")
                SensorValue("Y", "${format(state.gyroscope.y)} рад/с")
                SensorValue("Z", "${format(state.gyroscope.z)} рад/с")
            }

            SensorCard(
                title = "Датчик освітленості",
                subtitle = "Рівень освітлення навколо пристрою",
                icon = {
                    Icon(Icons.Default.LightMode, contentDescription = null)
                },
                available = state.availability.light
            ) {
                if (state.light != null) {
                    Text(
                        text = "${format(state.light!!)} лк",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = when {
                            state.light!! < 100 -> "Темне приміщення"
                            state.light!! < 500 -> "Звичайне освітлення"
                            state.light!! < 10000 -> "Добре освітлене приміщення"
                            else -> "Яскраве освітлення"
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    Text("Очікування даних сенсора")
                }
            }

            SensorCard(
                title = "Датчик наближення",
                subtitle = "Відстань до об'єкта",
                icon = {
                    Icon(Icons.Default.NearMe, contentDescription = null)
                },
                available = state.availability.proximity
            ) {
                if (state.proximity != null) {
                    val near = state.proximity!! <
                            (viewModel.proximityMaxRange ?: Float.MAX_VALUE)

                    Text(
                        text = if (near) "БЛИЗЬКО — об'єкт біля екрана"
                        else "ДАЛЕКО",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "Відстань: ${format(state.proximity!!)} см",
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    Text("Очікування даних сенсора")
                }
            }

            SensorCard(
                title = "Датчик кроків",
                subtitle = "Кількість кроків після перезавантаження",
                icon = {
                    Icon(Icons.Default.DirectionsWalk, contentDescription = null)
                },
                available = state.availability.stepCounter
            ) {
                when {
                    !activityPermissionGranted &&
                            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                        Text(
                            text = "Для роботи лічильника потрібен дозвіл на фізичну активність.",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Button(
                            onClick = {
                                permissionLauncher.launch(
                                    Manifest.permission.ACTIVITY_RECOGNITION
                                )
                            }
                        ) {
                            Text("Надати дозвіл")
                        }
                    }

                    state.steps != null -> {
                        Text(
                            text = "${state.steps!!.roundToInt()} кроків",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    else -> {
                        Text("Очікування даних сенсора")
                    }
                }
            }
        }
    }
}

@Composable
private fun SensorCard(
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    available: Boolean,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = androidx.compose.ui.graphics.Color(0xFFFFE8D6)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                icon()

                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (available) {
                content()
            } else {
                Text(
                    text = "Сенсор недоступний на цьому пристрої",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun SensorValue(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontWeight = FontWeight.Medium
        )
    }
}

private fun format(value: Float): String {
    return "%+.2f".format(value)
}
