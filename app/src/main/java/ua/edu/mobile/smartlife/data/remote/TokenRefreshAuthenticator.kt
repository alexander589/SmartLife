package ua.edu.mobile.smartlife.data.remote

import android.content.Context
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route
import org.json.JSONObject
import ua.edu.mobile.smartlife.data.auth.AuthSessionManager

/** Оновлює access token після 401 через DummyJSON /auth/refresh. */
class TokenRefreshAuthenticator(private val context: Context) : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= 2) return null
        val refresh = AuthSessionManager.refresh(context) ?: return null
        return try {
            val body = JSONObject().put("refreshToken", refresh).put("expiresInMins", 30)
                .toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder().url("https://dummyjson.com/auth/refresh").post(body).build()
            val result = okhttp3.OkHttpClient().newCall(request).execute()
            result.use {
                if (!it.isSuccessful) return null
                val json = JSONObject(it.body?.string().orEmpty())
                val access = json.optString("accessToken")
                val newRefresh = json.optString("refreshToken", refresh)
                if (access.isBlank()) return null
                AuthSessionManager.update(context, access, newRefresh)
                response.request.newBuilder().header("Authorization", "Bearer $access").build()
            }
        } catch (_: Exception) { null }
    }

    private fun responseCount(response: Response): Int {
        var count = 1; var prior = response.priorResponse
        while (prior != null) { count++; prior = prior.priorResponse }
        return count
    }
}

object AuthenticatedHttp {
    fun client(context: Context): okhttp3.OkHttpClient = okhttp3.OkHttpClient.Builder()
        .addInterceptor { chain ->
            val token = AuthSessionManager.access(context)
            val request = if (token.isNullOrBlank()) chain.request() else
                chain.request().newBuilder().header("Authorization", "Bearer $token").build()
            chain.proceed(request)
        }
        .authenticator(TokenRefreshAuthenticator(context))
        .build()
}
