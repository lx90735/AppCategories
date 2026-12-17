package com.appcategories.ui.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.ImageBitmap
import com.appcategories.data.AppCategory
import com.appcategories.ui.theme.color
import com.appcategories.ui.theme.icon

/** 应用图标：优先真实图标位图，没有时显示带首字母的彩色圆角占位。 */
@Composable
fun AppIcon(
    label: String,
    bitmap: ImageBitmap?,
    size: Dp = 44.dp,
) {
    val shape = RoundedCornerShape(size * 0.28f)
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = label,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(shape),
        )
    } else {
        val colors = listOf(
            Color(0xFF60A5FA), Color(0xFFF472B6), Color(0xFF34D399),
            Color(0xFFFBBF24), Color(0xFFA78BFA), Color(0xFFFB923C),
        )
        val brush = remember(label) {
            val idx = (label.hashCode() and 0x7fffffff) % colors.size
            Brush.linearGradient(listOf(colors[idx], colors[(idx + 2) % colors.size]))
        }
        Box(
            modifier = Modifier
                .size(size)
                .clip(shape)
                .background(brush),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label.take(1).uppercase(),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.42f).sp,
            )
        }
    }
}

/** 分类小图标：彩色圆角方块 + 白色图标。 */
@Composable
fun CategoryBadge(
    category: AppCategory,
    size: Dp = 40.dp,
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.3f))
            .background(category.color.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.material3.Icon(
            imageVector = category.icon,
            contentDescription = category.displayName,
            tint = category.color,
            modifier = Modifier.size(size * 0.56f),
        )
    }
}

/** 圆形纯色图标块（用于展示某个分类的小标签）。 */
@Composable
fun CategoryChipIcon(category: AppCategory, iconVector: ImageVector? = null) {
    val vector = iconVector ?: category.icon
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(category.color.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.material3.Icon(
            imageVector = vector,
            contentDescription = null,
            tint = category.color,
            modifier = Modifier.size(13.dp),
        )
    }
}

/** 卡片容器统一的圆角与阴影风格。 */
val CardShape = RoundedCornerShape(22.dp)
