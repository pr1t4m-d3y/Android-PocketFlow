package com.pritam.pocketflow.ui.theme

import androidx.compose.ui.graphics.Color

val BlueiOS = Color(0xFF007AFF)
val GreeniOS = Color(0xFF34C759)
val OrangeiOS = Color(0xFFFF9500)
val PurpleiOS = Color(0xFF5856D6)
val PinkiOS = Color(0xFFFF2D55)
val TealIncomediOS = Color(0xFF30B0C7)
val GrayiOS = Color(0xFF8E8E93)

val LightBackground = Color(0xFFF2F2F7)
val CardBackground = Color(0xFFFFFFFF)
val TextPrimary = Color(0xFF000000)
val TextSecondary = Color(0xFF8E8E93)

// Category Mappings
fun getCategoryColor(category: String): Color {
    return when (category) {
        "Food" -> OrangeiOS
        "Travel" -> BlueiOS
        "Study" -> PurpleiOS
        "Groceries" -> GreeniOS
        "Contri" -> PinkiOS
        "Income" -> TealIncomediOS
        else -> GrayiOS
    }
}
