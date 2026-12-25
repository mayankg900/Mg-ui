package com.example.aura.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.aura.data.LauncherApp
import com.example.ui.theme.LocalAuraPalette

/**
 * Glossy optical glass medallion/squircle app icons matching the luxury Moha Lab sphere feel.
 */
@Composable
fun AuraAppBadge(
    app: LauncherApp,
    size: Dp = 58.dp,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuraPalette.current
    val isNothing = palette.id.usesDotGrid
    val shape = if (isNothing) CircleShape else RoundedCornerShape(size * 0.30f)

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .drawBehind {
                val r = this.size.minDimension / 2f
                // Deep smoked optical core tinted delicately by app accent
                drawRect(
                    brush = Brush.radialGradient(
                        colors = if (isNothing) {
                            listOf(Color(0xFF222227), Color(0xFF101013))
                        } else {
                            listOf(
                                app.accent.copy(alpha = 0.42f),
                                Color(0xFF14181A).copy(alpha = 0.86f),
                            )
                        },
                        center = Offset(this.size.width * 0.32f, this.size.height * 0.28f),
                        radius = r * 1.4f,
                    )
                )
                // Glossy top optical sheen arc
                drawArc(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.White.copy(alpha = 0.65f), Color.Transparent),
                    ),
                    startAngle = -145f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(2.dp.toPx(), 2.dp.toPx()),
                    size = Size(this.size.width - 4.dp.toPx(), this.size.height - 4.dp.toPx()),
                    style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round),
                )
            }
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = if (isNothing) {
                        listOf(Color(0xFF3A3A44), Color(0xFF1C1C20))
                    } else {
                        listOf(
                            Color.White.copy(alpha = 0.56f),
                            Color.White.copy(alpha = 0.10f),
                            app.accent.copy(alpha = 0.58f),
                        )
                    },
                ),
                shape = shape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (app.iconBitmap != null) {
            val matrix = if (isNothing) {
                ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.18f) })
            } else null
            Image(
                bitmap = app.iconBitmap,
                contentDescription = app.label,
                contentScale = ContentScale.Crop,
                colorFilter = matrix,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (isNothing) 8.dp else 6.dp)
                    .clip(if (isNothing) CircleShape else RoundedCornerShape(size * 0.22f)),
            )
        } else {
            Icon(
                imageVector = glyphToVector(app.glyph),
                contentDescription = app.label,
                tint = Color.White,
                modifier = Modifier.size(size * 0.44f),
            )
        }
    }
}

fun glyphToVector(glyph: String): ImageVector = when (glyph) {
    "music" -> Icons.Rounded.MusicNote
    "globe" -> Icons.Rounded.Public
    "play" -> Icons.Rounded.PlayArrow
    "book" -> Icons.AutoMirrored.Rounded.MenuBook
    "folder" -> Icons.Rounded.Folder
    "terminal" -> Icons.Rounded.Terminal
    "atom" -> Icons.Rounded.Science
    "layers" -> Icons.Rounded.Layers
    "film" -> Icons.Rounded.Movie
    "image" -> Icons.Rounded.Image
    "calculator" -> Icons.Rounded.Calculate
    "shopping-bag" -> Icons.Rounded.ShoppingBag
    "settings" -> Icons.Rounded.Settings
    "clock" -> Icons.Rounded.Schedule
    else -> Icons.Rounded.Apps
}
