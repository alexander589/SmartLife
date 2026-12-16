package ua.edu.mobile.smartlife.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.ui.graphics.vector.ImageVector

fun recordIcon(type: String): ImageVector = when (type) {
    "Вода" -> Icons.Default.WaterDrop
    "Пульс" -> Icons.Default.Favorite
    "Сон" -> Icons.Default.Bedtime
    "Вага" -> Icons.Default.FitnessCenter
    else -> Icons.Default.SentimentSatisfied
}
