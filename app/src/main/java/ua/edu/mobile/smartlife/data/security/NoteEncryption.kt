package ua.edu.mobile.smartlife.data.security

/** Формат із префіксом дає змогу читати старі записи, що зберігалися відкритим текстом. */
object NoteEncryption {
    private const val PREFIX = "enc:v1:"
    fun encrypt(note: String, cipher: TokenCipher): String =
        if (note.isEmpty() || note.startsWith(PREFIX)) note else PREFIX + cipher.encrypt(note)
    fun decrypt(value: String, cipher: TokenCipher): String = when {
        !value.startsWith(PREFIX) -> value
        else -> cipher.decrypt(value.removePrefix(PREFIX)) ?: "🔒 Нотатку неможливо розшифрувати"
    }
}
