package ua.edu.mobile.smartlife.data.auth

import android.content.Context
import android.content.SharedPreferences
import ua.edu.mobile.smartlife.data.security.TokenCipher

/** Сесія: за вимкненого «Запам'ятати мене» токени існують лише в пам'яті процесу. */
object AuthSessionManager {
    private const val PREFS = "smartlife_secure_session"
    private val cipher by lazy { TokenCipher("smartlife_session_key") }
    @Volatile private var memoryAccess: String? = null
    @Volatile private var memoryRefresh: String? = null

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun save(context: Context, access: String, refresh: String, remember: Boolean) {
        if (remember) {
            memoryAccess = null; memoryRefresh = null
            prefs(context).edit()
                .putString("access", cipher.encrypt(access))
                .putString("refresh", cipher.encrypt(refresh))
                .putBoolean("remember", true).apply()
        } else {
            prefs(context).edit().clear().apply()
            memoryAccess = access; memoryRefresh = refresh
        }
    }

    fun access(context: Context): String? = memoryAccess ?: prefs(context).getString("access", null)?.let(cipher::decrypt)
    fun refresh(context: Context): String? = memoryRefresh ?: prefs(context).getString("refresh", null)?.let(cipher::decrypt)
    fun hasSavedSession(context: Context): Boolean = access(context) != null
    fun update(context: Context, access: String, refresh: String) {
        if (memoryAccess != null) { memoryAccess = access; memoryRefresh = refresh }
        else prefs(context).edit().putString("access", cipher.encrypt(access)).putString("refresh", cipher.encrypt(refresh)).apply()
    }
    fun clear(context: Context) {
        memoryAccess = null; memoryRefresh = null; prefs(context).edit().clear().apply()
    }
}
