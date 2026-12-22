package ua.edu.mobile.smartlife.ui.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.tasks.await
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton

@Composable
fun LocationScreen(viewModel: LocationViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    DisposableEffect(viewModel) { onDispose { viewModel.stopTracking() } }
    val permissions = listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
    var granted by remember { mutableStateOf(permissions.any { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        granted = permissions.any { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }
    }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Назад"
            )
        }
        Text("Геолокація", style = MaterialTheme.typography.headlineMedium)
        Text("Дозвіл потрібен, щоб отримувати координати пристрою та відстежувати його переміщення. Можна надати приблизний або точний доступ.")
        if (!granted) Button(onClick = { launcher.launch(permissions.toTypedArray()) }, modifier = Modifier.fillMaxWidth()) { Text("Надати дозвіл") }
        else {
            Button(onClick = {
                viewModel.setLoading(true)
                scope.launch {
                    try {
                        val loc = LocationServices.getFusedLocationProviderClient(context).getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, CancellationTokenSource().token).await()
                        viewModel.setCurrentLocation(loc)
                    } catch (e: Exception) { viewModel.setError(e.message ?: "Помилка отримання геолокації") }
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Отримати поточне місцезнаходження") }
            OutlinedButton(onClick = { if (state.isTracking) viewModel.stopTracking() else viewModel.startTracking() }, modifier = Modifier.fillMaxWidth()) { Text(if (state.isTracking) "Зупинити відстеження" else "Почати відстеження") }
        }
        if (state.isLoading) CircularProgressIndicator()
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        state.location?.let { loc ->
            Text("Поточні координати", style = MaterialTheme.typography.titleMedium)
            Text("Широта: ${loc.latitude} Довгота: ${loc.longitude} Точність: ${loc.accuracy} м Висота: ${loc.altitude} м")
            state.distanceFromFirstMeters?.let { Text("Відстань від першого вимірювання: %.2f м".format(it)) }
        }
        Text(if (state.isTracking) "Відстеження активне" else "Відстеження не активне")
    }
}
