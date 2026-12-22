package ua.edu.mobile.smartlife.ui.features

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import ua.edu.mobile.smartlife.data.local.RecordEntity

@Composable
fun FeaturesScreen(records: List<RecordEntity>, onSaveSteps: (Int) -> Unit, onOpenBle: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf("Готово до роботи") }
    var locationText by remember { mutableStateOf("Місцезнаходження ще не отримано") }
    var latitude by remember { mutableStateOf<Double?>(null) }
    var longitude by remember { mutableStateOf<Double?>(null) }
    var steps by remember { mutableIntStateOf(0) }
    var stepListener by remember { mutableStateOf<SensorEventListener?>(null) }
    val needed = remember { buildList { add(Manifest.permission.ACCESS_FINE_LOCATION); add(Manifest.permission.ACCESS_COARSE_LOCATION); add(Manifest.permission.ACTIVITY_RECOGNITION); if (Build.VERSION.SDK_INT >= 31) { add(Manifest.permission.BLUETOOTH_SCAN); add(Manifest.permission.BLUETOOTH_CONNECT) } } }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result -> status = if (result.values.all { it }) "Дозволи надано" else "Частину дозволів не надано" }
    DisposableEffect(Unit) { onDispose { val manager=context.getSystemService(Context.SENSOR_SERVICE) as SensorManager; stepListener?.let { manager.unregisterListener(it) } } }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Text("Можливості пристрою", style=MaterialTheme.typography.headlineSmall)
        Text(status)
        Button(onClick={ permissionLauncher.launch(needed.toTypedArray()) }, modifier=Modifier.fillMaxWidth()) { Text("Надати дозволи") }
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Text("Геолокація", style=MaterialTheme.typography.titleMedium)
            Text(locationText)
            Button(onClick={ scope.launch {
                try {
                    val fine=ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED
                    val coarse=ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED
                    if (!fine && !coarse) { status="Спочатку надайте дозвіл на геолокацію"; return@launch }
                    val loc=LocationServices.getFusedLocationProviderClient(context).getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, CancellationTokenSource().token).await()
                    if (loc!=null) { latitude=loc.latitude; longitude=loc.longitude; locationText="Широта: ${loc.latitude}\nДовгота: ${loc.longitude}\nТочність: ${loc.accuracy} м"; status="Координати отримано" } else status="Не вдалося отримати координати"
                } catch(e:Exception) { status="Помилка геолокації: ${e.localizedMessage}" }
            } }, modifier=Modifier.fillMaxWidth()) { Text("Отримати моє місцезнаходження") }
        } }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
                Text("Bluetooth LE", style=MaterialTheme.typography.titleMedium)
                Text("Пошук BLE-пристроїв, підключення до пульсометра, отримання пульсу та рівня заряду батареї.")
                Button(onClick = onOpenBle, modifier = Modifier.fillMaxWidth()) {
                    Text("Відкрити Bluetooth LE")
                }
            }
        }
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Text("Крокомір", style=MaterialTheme.typography.titleMedium)
            Text("Кроки: $steps")
            Button(onClick={
                if(Build.VERSION.SDK_INT>=29 && ContextCompat.checkSelfPermission(context,Manifest.permission.ACTIVITY_RECOGNITION)!=PackageManager.PERMISSION_GRANTED){status="Надайте дозвіл на розпізнавання активності";return@Button}
                val sm=context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
                val sensor=sm.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
                if(sensor==null){status="Крокомір відсутній на цьому пристрої";return@Button}
                val listener=object:SensorEventListener{var initial:Float?=null;override fun onSensorChanged(e:SensorEvent){if(initial==null)initial=e.values[0];steps=(e.values[0]-(initial?:e.values[0])).toInt().coerceAtLeast(0)};override fun onAccuracyChanged(s:Sensor?,a:Int){}}
                stepListener?.let{sm.unregisterListener(it)}; stepListener=listener; sm.registerListener(listener,sensor,SensorManager.SENSOR_DELAY_UI); status="Крокомір активовано"
            }, modifier=Modifier.fillMaxWidth()) { Text("Увімкнути крокомір") }
            Button(onClick={onSaveSteps(steps)}, enabled=steps>0, modifier=Modifier.fillMaxWidth()) { Text("Зберегти кроки в журнал") }
        } }
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Text("Карта записів", style=MaterialTheme.typography.titleMedium)
            Text("Мітки відображають записи, для яких збережені координати.")
            AndroidView(modifier=Modifier.fillMaxWidth().height(300.dp), factory={ ctx ->
                Configuration.getInstance().load(ctx, ctx.getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
                MapView(ctx).apply { setMultiTouchControls(true); controller.setZoom(12.0); controller.setCenter(GeoPoint(latitude?:50.4501, longitude?:30.5234)) }
            }, update={ map ->
                map.overlays.clear(); val points=records.filter{it.latitude!=null && it.longitude!=null}.map{GeoPoint(it.latitude!!,it.longitude!!)}
                records.filter{it.latitude!=null && it.longitude!=null}.forEach { r -> Marker(map).apply { position=GeoPoint(r.latitude!!,r.longitude!!); title="${r.type}: ${r.title}"; setAnchor(Marker.ANCHOR_CENTER,Marker.ANCHOR_BOTTOM); map.overlays.add(this) } }
                if(points.size>1){ val line=Polyline(); line.setPoints(points); map.overlays.add(line) }; if(points.isNotEmpty()) map.controller.setCenter(points.last()); map.invalidate()
            })
            Text("Записів із координатами: ${records.count{it.latitude!=null && it.longitude!=null}}")
        } }
    }
}
