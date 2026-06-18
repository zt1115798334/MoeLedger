package com.moeteam.moeledger.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val MoeShapes = Shapes(
    none = RoundedCornerShape(0.dp),
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

// ==========================================
// 特殊形状
// ==========================================

object MoeSpecialShapes {
    val capsule = RoundedCornerShape(50.dp)
    val card = RoundedCornerShape(16.dp)
    val dialog = RoundedCornerShape(24.dp)
    val chip = RoundedCornerShape(8.dp)
    val button = RoundedCornerShape(12.dp)
}
