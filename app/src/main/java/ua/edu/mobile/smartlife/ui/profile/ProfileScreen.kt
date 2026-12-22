package ua.edu.mobile.smartlife.ui.profile

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import ua.edu.mobile.smartlife.data.local.RecordEntity
import java.io.File

private val AccentColor = Color(0xFFEF6C00)
private val BackgroundColor = Color(0xFFFFF8F0)
private val CardColor = Color(0xFFFFE8D6)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    records: List<RecordEntity>,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val preferences = remember {
        context.getSharedPreferences("smartlife_profile", 0)
    }

    var name by remember {
        mutableStateOf(
            preferences.getString("name", "Олександр") ?: "Олександр"
        )
    }
    var editedName by remember { mutableStateOf(name) }
    var waterGoal by remember {
        mutableFloatStateOf(preferences.getFloat("water_goal", 2f))
    }
    var saved by remember { mutableStateOf(false) }
    var photoPath by remember {
        mutableStateOf(preferences.getString("photo_path", null))
    }

    var showPhotoSheet by rememberSaveable { mutableStateOf(false) }
    var cameraUri by rememberSaveable { mutableStateOf<String?>(null) }
    var photoMessage by remember { mutableStateOf<String?>(null) }

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    fun savePhoto(uri: Uri) {
        val oldPath = photoPath
        val destination = File(
            context.filesDir,
            "profile_${System.currentTimeMillis()}.jpg"
        )

        val result = runCatching {
            val input = context.contentResolver.openInputStream(uri)
                ?: error("Не вдалося відкрити фото")

            input.use {
                destination.outputStream().use { output ->
                    it.copyTo(output)
                }
            }

            preferences.edit()
                .putString("photo_path", destination.absolutePath)
                .apply()

            photoPath = destination.absolutePath
            oldPath?.let { File(it).delete() }
        }

        if (result.isSuccess) {
            photoMessage = "Фото профілю оновлено"
        } else {
            destination.delete()
            photoMessage = "Не вдалося зберегти фото"
        }
    }

    val takePicture = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            cameraUri?.let { savePhoto(Uri.parse(it)) }
        }
    }

    fun openCamera() {
        val result = runCatching {
            val directory = File(context.cacheDir, "images")
            directory.mkdirs()

            val file = File.createTempFile("camera_", ".jpg", directory)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            cameraUri = uri.toString()
            takePicture.launch(uri)
        }

        if (result.isFailure) {
            photoMessage = "Не вдалося відкрити камеру"
        }
    }

    val cameraPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            openCamera()
        } else {
            photoMessage = "Без дозволу на камеру зробити фото неможливо"
        }
    }

    val pickPhoto = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { savePhoto(it) }
    }

    if (showPhotoSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPhotoSheet = false },
            sheetState = sheetState,
            containerColor = BackgroundColor
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Фото профілю",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                ListItem(
                    headlineContent = { Text("Зробити фото") },
                    leadingContent = {
                        Icon(Icons.Default.CameraAlt, null, tint = AccentColor)
                    },
                    modifier = Modifier.clickable {
                        showPhotoSheet = false
                        if (ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                        ) {
                            openCamera()
                        } else {
                            cameraPermission.launch(Manifest.permission.CAMERA)
                        }
                    },
                    colors = ListItemDefaults.colors(containerColor = CardColor)
                )

                ListItem(
                    headlineContent = { Text("Обрати з галереї") },
                    leadingContent = {
                        Icon(Icons.Default.PhotoLibrary, null, tint = AccentColor)
                    },
                    modifier = Modifier.clickable {
                        showPhotoSheet = false
                        pickPhoto.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    },
                    colors = ListItemDefaults.colors(containerColor = CardColor)
                )

                if (photoPath != null) {
                    ListItem(
                        headlineContent = { Text("Видалити фото") },
                        leadingContent = {
                            Icon(Icons.Default.Delete, null, tint = Color.Red)
                        },
                        modifier = Modifier.clickable {
                            photoPath?.let { File(it).delete() }
                            photoPath = null
                            preferences.edit().remove("photo_path").apply()
                            showPhotoSheet = false
                            photoMessage = "Фото профілю видалено"
                        },
                        colors = ListItemDefaults.colors(containerColor = CardColor)
                    )
                }
            }
        }
    }

    photoMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { photoMessage = null },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = { photoMessage = null }) {
                    Text("ОК", color = AccentColor)
                }
            },
            containerColor = BackgroundColor
        )
    }

    Scaffold(
        containerColor = BackgroundColor,
        topBar = {
            TopAppBar(
                title = { Text("Профіль") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BackgroundColor
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardColor),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        Modifier
                            .size(104.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFD2A6))
                            .clickable { showPhotoSheet = true },
                        contentAlignment = Alignment.Center
                    ) {
                        val path = photoPath
                        if (path != null && File(path).exists()) {
                            AsyncImage(
                                model = File(path),
                                contentDescription = "Фото профілю",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                Icons.Default.Person,
                                null,
                                tint = AccentColor,
                                modifier = Modifier.size(56.dp)
                            )
                        }
                    }

                    Text(
                        "Натисніть на фото, щоб змінити його",
                        color = Color.DarkGray,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Користувач Smart Life", color = Color.DarkGray)
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Settings, null, tint = AccentColor)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Налаштування профілю",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedTextField(
                        value = editedName,
                        onValueChange = {
                            editedName = it
                            saved = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Ваше ім’я") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentColor,
                            cursorColor = AccentColor
                        )
                    )

                    Text(
                        "Денна норма води: ${"%.1f".format(waterGoal)} л",
                        fontWeight = FontWeight.Medium
                    )

                    Slider(
                        value = waterGoal,
                        onValueChange = {
                            waterGoal = it
                            saved = false
                        },
                        valueRange = 1f..4f,
                        steps = 11,
                        colors = SliderDefaults.colors(
                            thumbColor = AccentColor,
                            activeTrackColor = AccentColor
                        )
                    )

                    Button(
                        onClick = {
                            name = editedName.trim().ifBlank { "Користувач" }
                            editedName = name
                            preferences.edit()
                                .putString("name", name)
                                .putFloat("water_goal", waterGoal)
                                .apply()
                            saved = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentColor
                        )
                    ) {
                        Text("Зберегти налаштування")
                    }

                    if (saved) {
                        Text(
                            "Налаштування збережено",
                            color = Color(0xFF2E7D32)
                        )
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = CardColor),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        "Моя активність",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Усього записів: ${records.size}")
                    Text("Вода: ${records.count { it.type == "Вода" }} записів")
                    Text("Пульс: ${records.count { it.type == "Пульс" }} записів")
                    Text("Сон: ${records.count { it.type == "Сон" }} записів")
                }
            }

            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = AccentColor
                )
            ) {
                Text("Вийти з акаунта")
            }
        }
    }
}