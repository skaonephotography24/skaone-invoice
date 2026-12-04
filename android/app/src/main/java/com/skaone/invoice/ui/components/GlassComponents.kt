package com.skaone.invoice.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.haze
import dev.chrisbanes.haze.hazeChild

@Composable
fun glassStyle(dark: Boolean): HazeStyle = HazeStyle(
    // WAJIB diisi: Haze 1.1.1 memakai warna ini sebagai latar di balik konten yang
    // di-blur pada API >= 32. Tanpa ini, require(bg.isSpecified) melempar exception
    // saat hazeChild pertama kali digambar (crash di Android 12+ / LDPlayer 14).
    backgroundColor = MaterialTheme.colorScheme.surface,
    tint = HazeTint(
        if (dark) Color(0xFF1E293B).copy(alpha = 0.56f)
        else Color.White.copy(alpha = 0.62f)
    ),
    blurRadius = 20.dp,
    noiseFactor = 0.06f,
    fallbackTint = HazeTint(if (dark) Color(0xCC1E293B) else Color(0xCCFFFFFF))
)

/**
 * Latar dengan mesh gradient yang diamasi lambat. Modifikasi [haze] ditempatkan
 * di sini sehingga semua [GlassCard] di atasnya mendapat efek kaca.
 */
@Composable
fun GlassBackdrop(
    hazeState: HazeState,
    dark: Boolean,
    content: @Composable BoxScope.() -> Unit
) {
    val transition = rememberInfiniteTransition(label = "mesh")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift"
    )

    val backgroundBrush = if (dark) {
        Brush.linearGradient(
            listOf(Color(0xFF0F172A), Color(0xFF1E1B4B), Color(0xFF0F172A))
        )
    } else {
        Brush.linearGradient(
            listOf(Color(0xFFEFF6FF), Color(0xFFEEF2FF), Color(0xFFF5F3FF))
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .haze(hazeState)
                .background(backgroundBrush)
        ) {
            Box(
                Modifier
                    .offset(x = (28f + drift * 24f).dp, y = (-60f).dp)
                    .size(300.dp)
                    .clip(CircleShape)
                    .background(if (dark) Color(0x333B82F6) else Color(0x552563EB))
            )
            Box(
                Modifier
                    .offset(x = (-70f).dp, y = (180f + drift * 30f).dp)
                    .size(260.dp)
                    .clip(CircleShape)
                    .background(if (dark) Color(0x2F7C3AED) else Color(0x448B5CF6))
            )
        }
        content()
    }
}

@Composable
fun GlassCard(
    hazeState: HazeState,
    modifier: Modifier = Modifier,
    dark: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(26.dp)
    val highlight = Brush.linearGradient(
        listOf(
            Color.White.copy(alpha = 0.55f),
            Color.White.copy(alpha = 0f)
        )
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .hazeChild(hazeState, style = glassStyle(dark))
            .border(BorderStroke(1.dp, highlight), shape),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp), content = content)
    }
}

@Composable
fun glassOutlinedTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
    disabledTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
    disabledBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
    focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.18f),
    unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.10f),
    disabledContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.08f),
    focusedLabelColor = MaterialTheme.colorScheme.primary,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
    disabledLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
    cursorColor = MaterialTheme.colorScheme.primary,
    focusedTrailingIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
    unfocusedTrailingIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
    disabledTrailingIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
)

@Composable
fun GlassTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = singleLine,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = visualTransformation,
        trailingIcon = trailingIcon,
        shape = RoundedCornerShape(16.dp),
        colors = glassOutlinedTextFieldColors(),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun GlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    danger: Boolean = false,
    compact: Boolean = false
) {
    val shape = RoundedCornerShape(16.dp)
    val gradient = if (danger) {
        Brush.linearGradient(listOf(Color(0xFFEF4444), Color(0xFFDC2626)))
    } else {
        Brush.linearGradient(listOf(Color(0xFF3B82F6), Color(0xFF2563EB)))
    }

    val buttonHeight = if (compact) 44.dp else 52.dp

    Button(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = Color.White,
            disabledContainerColor = Color.Transparent
        ),
        modifier = modifier.height(buttonHeight)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(gradient),
            contentAlignment = Alignment.Center
        ) {
            Text(text, fontSize = if (compact) 13.sp else 14.sp)
        }
    }
}

@Composable
fun StatusPill(status: String) {
    val color = when (status) {
        "Lunas" -> Color(0xFF16A34A)
        "Belum Lunas (DP)" -> Color(0xFFF59E0B)
        else -> Color(0xFF64748B)
    }

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = color.copy(alpha = 0.92f)
    ) {
        Text(
            text = status,
            color = Color.White,
            fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
        )
    }
}
