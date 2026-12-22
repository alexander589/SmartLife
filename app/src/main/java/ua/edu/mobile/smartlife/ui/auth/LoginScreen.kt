package ua.edu.mobile.smartlife.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import ua.edu.mobile.smartlife.data.auth.AuthSessionManager
import ua.edu.mobile.smartlife.data.remote.AuthenticatedHttp

private val Accent = Color(0xFFEF6C00)
private val Background = Color(0xFFFFF8F0)

@Composable
fun LoginScreen(
    onLogin: () -> Unit,
    onRegister: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var rememberMe by rememberSaveable { mutableStateOf(true) }
    var isLoading by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Logo
            Box(
                modifier = Modifier.size(104.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .background(Accent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "SmartLife",
                        tint = Color.White,
                        modifier = Modifier.size(58.dp)
                    )

                    androidx.compose.foundation.Canvas(
                        modifier = Modifier.size(48.dp)
                    ) {
                        val path = androidx.compose.ui.graphics.Path().apply {
                            moveTo(size.width * 0.05f, size.height * 0.52f)
                            lineTo(size.width * 0.28f, size.height * 0.52f)
                            lineTo(size.width * 0.40f, size.height * 0.25f)
                            lineTo(size.width * 0.52f, size.height * 0.78f)
                            lineTo(size.width * 0.65f, size.height * 0.18f)
                            lineTo(size.width * 0.76f, size.height * 0.52f)
                            lineTo(size.width * 0.95f, size.height * 0.52f)
                        }

                        drawPath(
                            path = path,
                            color = Accent,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(
                                width = 3.dp.toPx(),
                                cap = androidx.compose.ui.graphics.StrokeCap.Round,
                                join = androidx.compose.ui.graphics.StrokeJoin.Round
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Smart Life",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = Accent
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Ваш особистий щоденник здоров'я",
                color = Color.DarkGray,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    error = ""
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                label = { Text("Логін або email") },
                leadingIcon = {
                    Icon(Icons.Default.Email, contentDescription = null, tint = Accent)
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Accent,
                    focusedLabelColor = Accent,
                    cursorColor = Accent
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            var passwordVisible by remember { mutableStateOf(false) }
            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    error = ""
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                label = { Text("Пароль") },
                leadingIcon = {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = Accent)
                },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) {
                                Icons.Default.VisibilityOff
                            } else {
                                Icons.Default.Visibility
                            },
                            contentDescription = "Показати пароль",
                            tint = Accent
                        )
                    }
                },
                visualTransformation = if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Accent,
                    focusedLabelColor = Accent,
                    cursorColor = Accent
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Запам'ятати мене", color = Color(0xFF3D3028), fontWeight = FontWeight.Medium)
                    Text(
                        if (rememberMe) "Залишатися в системі після перезапуску" else "Сесія зникне після закриття застосунку",
                        color = Color.DarkGray,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Switch(checked = rememberMe, onCheckedChange = { rememberMe = it })
            }

            if (error.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    if (email.isBlank() || password.isBlank()) {
                        error = "Введіть логін та пароль"
                    } else {
                        scope.launch {
                            isLoading = true
                            error = ""
                            try {
                                val tokens = withContext(Dispatchers.IO) {
                                    val payload = JSONObject().put("username", email.trim())
                                        .put("password", password).put("expiresInMins", 30).toString()
                                    val body = payload.toRequestBody("application/json".toMediaType())
                                    val request = Request.Builder().url("https://dummyjson.com/auth/login").post(body).build()
                                    OkHttpClient().newCall(request).execute().use { response ->
                                        val json = JSONObject(response.body?.string().orEmpty())
                                        if (!response.isSuccessful) throw IllegalStateException("Неправильний логін або пароль")
                                        val access = json.optString("accessToken")
                                        val refresh = json.optString("refreshToken")
                                        if (access.isBlank() || refresh.isBlank()) throw IllegalStateException("Сервер не повернув токени авторизації")
                                        access to refresh
                                    }
                                }
                                AuthSessionManager.save(context, tokens.first, tokens.second, rememberMe)
                                // Запит профілю проходить через OkHttp Authenticator: за HTTP 401
                                // він оновить access token за допомогою refresh token.
                                withContext(Dispatchers.IO) {
                                    runCatching {
                                        val profileRequest = Request.Builder().url("https://dummyjson.com/auth/me").get().build()
                                        AuthenticatedHttp.client(context).newCall(profileRequest).execute().close()
                                    }
                                }
                                onLogin()
                            } catch (e: Exception) {
                                error = e.message ?: "Не вдалося виконати вхід. Перевірте інтернет-з'єднання."
                            } finally {
                                isLoading = false
                            }
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (isLoading) "Вхід..." else "Увійти")
            }

            Spacer(modifier = Modifier.height(4.dp))

            TextButton(
                onClick = onRegister
            ) {
                Text(
                    "Створити обліковий запис",
                    color = Accent
                )
            }
            Text(
                "Тестовий акаунт: emilys / emilyspass",
                color = Color.DarkGray,
                style = MaterialTheme.typography.bodySmall
            )

        }
    }
}
