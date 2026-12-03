package ua.edu.mobile.smartlife

// Визначення якості сну
fun sleepQuality(hours: Double): String {
    return when {
        hours < 6.0 -> "Недостатня тривалість сну"
        hours <= 9.0 -> "Нормальна тривалість сну"
        else -> "Надмірна тривалість сну"
    }
}

// Перевірка роботи функції
fun testSleepQuality() {
    println(sleepQuality(5.0))
    println(sleepQuality(8.0))
    println(sleepQuality(10.0))
}

// Дані про сон
data class SleepRecord(
    val hours: Double
)

// Дані про здоров'я
data class HealthRecord(
    val steps: Int,
    val water: Double
)

// Підсумок за день
data class DaySummary(
    val sleepHours: Double,
    val steps: Int,
    val water: Double
)
