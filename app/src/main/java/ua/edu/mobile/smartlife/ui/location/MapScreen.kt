package ua.edu.mobile.smartlife.ui.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import ua.edu.mobile.smartlife.data.local.RecordEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MapScreen(records: List<RecordEntity>, onBack: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var map by remember { mutableStateOf<MapView?>(null) }
    var current by remember { mutableStateOf<GeoPoint?>(null) }
    var selected by remember { mutableStateOf<GeoPoint?>(null) }
    var selectedRecord by remember { mutableStateOf<RecordEntity?>(null) }
    var info by remember { mutableStateOf("") }
    var mapRevision by remember { mutableIntStateOf(0) }

    val routeRecords = remember(records) {
        records.filter { it.latitude != null && it.longitude != null }
            .sortedBy { it.date }
    }

    val routeLengthMeters = remember(routeRecords) {
        routeRecords.zipWithNext().sumOf { (first, second) ->
            val result = FloatArray(1)
            Location.distanceBetween(
                first.latitude!!, first.longitude!!,
                second.latitude!!, second.longitude!!, result
            )
            result[0].toDouble()
        }
    }

    val permissionList = remember {
        arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    }

    var hasPermission by remember {
        mutableStateOf(permissionList.any {
            ContextCompat.checkSelfPermission(context, it) ==
                    PackageManager.PERMISSION_GRANTED
        })
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        hasPermission = permissionList.any {
            ContextCompat.checkSelfPermission(context, it) ==
                    PackageManager.PERMISSION_GRANTED
        }
    }

    fun updateLocation() {
        if (!hasPermission) {
            permissionLauncher.launch(permissionList)
            return
        }

        scope.launch {
            try {
                val location = LocationServices
                    .getFusedLocationProviderClient(context)
                    .getCurrentLocation(
                        Priority.PRIORITY_HIGH_ACCURACY,
                        CancellationTokenSource().token
                    ).await()

                if (location != null) {
                    val point = GeoPoint(location.latitude, location.longitude)
                    current = point
                    info = ""
                    map?.controller?.animateTo(point)
                    map?.invalidate()
                } else {
                    info = "Не вдалося отримати GPS-координати"
                }
            } catch (e: Exception) {
                info = "Не вдалося отримати GPS-координати"
            }
        }
    }

    fun showAllPoints() {
        val points = routeRecords.map {
            GeoPoint(it.latitude!!, it.longitude!!)
        } + listOfNotNull(current)

        if (points.isEmpty()) return

        val minLat = points.minOf { it.latitude }
        val maxLat = points.maxOf { it.latitude }
        val minLon = points.minOf { it.longitude }
        val maxLon = points.maxOf { it.longitude }
        val center = GeoPoint((minLat + maxLat) / 2, (minLon + maxLon) / 2)

        map?.let {
            it.controller.animateTo(center)
            it.controller.zoomToSpan(
                (maxLat - minLat).coerceAtLeast(0.01),
                (maxLon - minLon).coerceAtLeast(0.01)
            )
            it.invalidate()
        }
    }

    fun showMyLocation() {
        selectedRecord = null
        selected = null
        info = ""

        val point = current
        if (point != null) {
            map?.controller?.animateTo(point)
            map?.controller?.setZoom(15.0)
            map?.invalidate()
        } else {
            updateLocation()
        }
    }

    DisposableEffect(lifecycleOwner, map) {
        val currentMap = map
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> currentMap?.onResume()
                Lifecycle.Event.ON_PAUSE -> currentMap?.onPause()
                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            currentMap?.onPause()
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val mapWidth = constraints.maxWidth
        val mapHeight = constraints.maxHeight
        val density = LocalDensity.current

        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                Configuration.getInstance().load(
                    ctx, ctx.getSharedPreferences("osmdroid", Context.MODE_PRIVATE)
                )
                Configuration.getInstance().userAgentValue = ctx.packageName

                val mapView = MapView(ctx)
                mapView.setTileSource(TileSourceFactory.MAPNIK)
                mapView.setMultiTouchControls(true)
                mapView.setBuiltInZoomControls(false)
                mapView.controller.setZoom(12.0)
                mapView.controller.setCenter(GeoPoint(46.4825, 30.7233))

                val eventsReceiver = object : MapEventsReceiver {
                    override fun singleTapConfirmedHelper(point: GeoPoint): Boolean {
                        selected = point
                        selectedRecord = null

                        val distance = current?.let { origin ->
                            val result = FloatArray(1)
                            Location.distanceBetween(
                                origin.latitude, origin.longitude,
                                point.latitude, point.longitude, result
                            )
                            result[0]
                        }

                        info = String.format(
                            Locale.US, "Точка: %.5f, %.5f",
                            point.latitude, point.longitude
                        ) + (distance?.let {
                            String.format(Locale.US, "\nВідстань від вас: %.0f м", it)
                        } ?: "")

                        mapView.invalidate()
                        return true
                    }

                    override fun longPressHelper(point: GeoPoint): Boolean = false
                }

                mapView.overlays.add(MapEventsOverlay(eventsReceiver))
                mapView.addMapListener(object : MapListener {
                    override fun onScroll(event: ScrollEvent?): Boolean {
                        mapRevision++
                        return false
                    }

                    override fun onZoom(event: ZoomEvent?): Boolean {
                        mapRevision++
                        return false
                    }
                })

                map = mapView
                mapView
            },
            update = { mapView ->
                mapView.overlays.removeAll { it is Marker || it is Polyline }

                if (routeRecords.size >= 2) {
                    val routeLine = Polyline(mapView).apply {
                        setPoints(routeRecords.map {
                            GeoPoint(it.latitude!!, it.longitude!!)
                        })
                        outlinePaint.color = AndroidColor.rgb(239, 108, 0)
                        outlinePaint.strokeWidth = 8f
                        title = "Маршрут записів"
                    }
                    mapView.overlays.add(routeLine)
                }

                // Оранжевые метки записей.
                routeRecords.forEach { record ->
                    val marker = Marker(mapView).apply {
                        position = GeoPoint(record.latitude!!, record.longitude!!)
                        title = "${record.type}: ${record.title}"
                        snippet = "${record.description}\n${formatRecordDate(record.date)}"
                        icon = markerDrawable(
                            context, AndroidColor.rgb(239, 108, 0), 48, false
                        )
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        setOnMarkerClickListener { _, _ ->
                            selectedRecord = record
                            selected = null
                            info = ""
                            mapRevision++
                            true
                        }
                    }
                    mapView.overlays.add(marker)
                }

                // Синяя метка местоположения.
                current?.let { point ->
                    val gpsMarker = Marker(mapView).apply {
                        position = point
                        title = "Ваше місцезнаходження"
                        icon = markerDrawable(
                            context, AndroidColor.rgb(33, 150, 243), 30, true
                        )
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        setOnMarkerClickListener { _, _ ->
                            selectedRecord = null
                            selected = null
                            info = "Ваше місцезнаходження"
                            true
                        }
                    }
                    mapView.overlays.add(gpsMarker)
                }

                // Произвольно выбранная точка.
                selected?.let { point ->
                    val selectedMarker = Marker(mapView).apply {
                        position = point
                        title = "Обрана точка"
                        icon = markerDrawable(
                            context, AndroidColor.rgb(190, 55, 55), 38, false
                        )
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        setOnMarkerClickListener { _, _ ->
                            selectedRecord = null
                            true
                        }
                    }
                    mapView.overlays.add(selectedMarker)
                }

                mapView.invalidate()
            },
            onRelease = { releasedMap ->
                releasedMap.onPause()
                releasedMap.onDetach()
                if (map === releasedMap) map = null
            }
        )

        // Подсказка над меткой записи.
        val record = selectedRecord
        val currentMap = map

        if (record != null && currentMap != null &&
            record.latitude != null && record.longitude != null
        ) {
            val revision = mapRevision
            val screenPoint = remember(record, currentMap, revision) {
                currentMap.projection.toPixels(
                    GeoPoint(record.latitude!!, record.longitude!!), null
                )
            }

            val markerHeight = with(density) { 65.dp.roundToPx() }
            val gap = with(density) { 4.dp.roundToPx() }
            val cardWidth = with(density) { 190.dp.roundToPx() }
            var cardHeight by remember { mutableIntStateOf(0) }

            val x = (screenPoint.x - cardWidth / 2)
                .coerceIn(0, (mapWidth - cardWidth).coerceAtLeast(0))
            val y = (screenPoint.y - markerHeight - gap - cardHeight)
                .coerceIn(0, (mapHeight - cardHeight).coerceAtLeast(0))

            if (screenPoint.x in 0..mapWidth && screenPoint.y in 0..mapHeight) {
                Card(
                    modifier = Modifier.offset { IntOffset(x, y) }
                        .width(190.dp)
                        .onSizeChanged { cardHeight = it.height },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            "${record.type}: ${record.title}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (record.description.isNotBlank()) {
                            Text(record.description, style = MaterialTheme.typography.bodySmall)
                        }
                        Text(
                            formatRecordDate(record.date),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Длина маршрута.
        if (routeRecords.size >= 2) {
            Card(
                modifier = Modifier.align(Alignment.TopStart).padding(10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Text("Маршрут записів", style = MaterialTheme.typography.labelLarge)
                    Text(
                        if (routeLengthMeters >= 1000)
                            String.format(Locale.getDefault(), "%.2f км", routeLengthMeters / 1000)
                        else String.format(Locale.getDefault(), "%.0f м", routeLengthMeters),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }

        // Кнопки управления картой.
        Column(
            modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MapControlButton("+") { map?.controller?.zoomIn() }
            MapControlButton("−") { map?.controller?.zoomOut() }
            MapControlButton("⊡", routeRecords.isNotEmpty() || current != null) {
                showAllPoints()
            }
            MapControlButton("◎") { showMyLocation() }
        }

        if (selected != null || info.startsWith("Не вдалося") ||
            info == "Ваше місцезнаходження"
        ) {
            Card(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .padding(start = 10.dp, top = 10.dp, bottom = 10.dp, end = 76.dp)
            ) {
                Text(info, Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }

    LaunchedEffect(hasPermission) {
        if (hasPermission && current == null) updateLocation()
    }
}

private fun formatRecordDate(date: Long): String =
    SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(date))

@Composable
private fun MapControlButton(
    symbol: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(48.dp),
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Text(symbol, style = MaterialTheme.typography.titleLarge)
    }
}

// Круглая метка местоположения или каплеобразная метка записи.
private fun markerDrawable(
    context: Context,
    color: Int,
    sizeDp: Int,
    isLocation: Boolean
): Drawable {
    val density = context.resources.displayMetrics.density
    val width = (sizeDp * density).toInt().coerceAtLeast(1)

    if (isLocation) {
        return GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(color)
            setStroke((2 * density).toInt().coerceAtLeast(1), AndroidColor.WHITE)
            setSize(width, width)
            setBounds(0, 0, width, width)
        }
    }

    val height = (width * 1.35f).toInt()

    return object : Drawable() {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val path = Path()
        private var drawableAlpha = 255
        private var drawableColorFilter: ColorFilter? = null

        override fun draw(canvas: Canvas) {
            val w = bounds.width().toFloat()
            val h = bounds.height().toFloat()
            if (w <= 0f || h <= 0f) return

            canvas.save()
            canvas.translate(bounds.left.toFloat(), bounds.top.toFloat())

            val cx = w / 2f
            val cy = w / 2f
            val r = w / 2f

            path.reset()
            path.moveTo(cx, h)
            path.cubicTo(cx - r * 0.35f, h * 0.80f, 0f, cy + r * 0.55f, 0f, cy)
            path.cubicTo(0f, cy - r * 0.55f, cx - r * 0.55f, 0f, cx, 0f)
            path.cubicTo(cx + r * 0.55f, 0f, w, cy - r * 0.55f, w, cy)
            path.cubicTo(w, cy + r * 0.55f, cx + r * 0.35f, h * 0.80f, cx, h)
            path.close()

            paint.style = Paint.Style.FILL
            paint.color = color
            paint.alpha = drawableAlpha
            paint.colorFilter = drawableColorFilter
            canvas.drawPath(path, paint)

            paint.style = Paint.Style.STROKE
            paint.strokeWidth = w * 0.035f
            paint.color = if (color == AndroidColor.rgb(239, 108, 0))
                AndroidColor.rgb(198, 83, 0)
            else AndroidColor.rgb(130, 35, 35)
            paint.alpha = drawableAlpha
            canvas.drawPath(path, paint)

            paint.style = Paint.Style.FILL
            paint.color = AndroidColor.WHITE
            paint.alpha = drawableAlpha
            canvas.drawCircle(cx, cy, r * 0.36f, paint)
            canvas.restore()
        }

        override fun getIntrinsicWidth(): Int = width
        override fun getIntrinsicHeight(): Int = height

        override fun setAlpha(alpha: Int) {
            drawableAlpha = alpha.coerceIn(0, 255)
            invalidateSelf()
        }

        override fun setColorFilter(colorFilter: ColorFilter?) {
            drawableColorFilter = colorFilter
            invalidateSelf()
        }

        @Suppress("DEPRECATION")
        override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
    }.apply {
        setBounds(0, 0, width, height)
    }
}