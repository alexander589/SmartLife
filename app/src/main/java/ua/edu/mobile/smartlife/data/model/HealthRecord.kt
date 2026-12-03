
package ua.edu.mobile.smartlife.data.model

enum class RecordType(
    val title: String,
    val fieldLabel: String,
    val unit: String,
    val icon: String
) {
    WATER("Вода", "Об'єм води", "мл", "💧"),
    PULSE("Пульс", "Значення пульсу", "уд/хв", "❤️"),
    WEIGHT("Вага", "Вага", "кг", "⚖️"),
    SLEEP("Сон", "Тривалість сну", "год", "🌙"),
    MOOD("Настрій", "Оцінка настрою", "балів", "😊")
}

data class HealthRecord(
    val id: Long = System.currentTimeMillis(),
    val type: RecordType,
    val value: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
