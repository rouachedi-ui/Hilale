package com.rouachedi.hilal

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ألوان بنكهة جزائرية عتيقة: ورق قديم، أخضر الزليج، طين الكاشان، ذهب باهت
val Paper = Color(0xFFF2E6CC)
val PaperLight = Color(0xFFF8F0DC)
val Ink = Color(0xFF3B2414)
val Green = Color(0xFF0F5C4A)
val Terracotta = Color(0xFFA63A2B)
val Gold = Color(0xFFC49A3A)

@Composable
fun HilalTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Green,
            onPrimary = Paper,
            secondary = Terracotta,
            background = Paper,
            surface = PaperLight,
            onSurface = Ink
        ),
        content = content
    )
}
