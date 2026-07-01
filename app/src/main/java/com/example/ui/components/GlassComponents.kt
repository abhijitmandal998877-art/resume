package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*

@Composable
fun GlassyCard(
    modifier: Modifier = Modifier,
    isHighlighted: Boolean = false,
    highlightColor: Color = NeonBlue,
    shape: Shape = RoundedCornerShape(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val borderWidth by animateDpAsState(
        targetValue = if (isHighlighted) 2.dp else 1.dp,
        animationSpec = tween(durationMillis = 200),
        label = "borderWidth"
    )

    val borderColor by animateColorAsState(
        targetValue = if (isHighlighted) highlightColor else GlassBorderLight,
        animationSpec = tween(durationMillis = 200),
        label = "borderColor"
    )

    val shadowElevation by animateDpAsState(
        targetValue = if (isHighlighted) 8.dp else 0.dp,
        label = "shadow"
    )

    var cardModifier = modifier
        .shadow(
            elevation = shadowElevation,
            shape = shape,
            ambientColor = highlightColor,
            spotColor = highlightColor
        )
        .clip(shape)
        .background(GlassBackground)
        .border(
            border = BorderStroke(borderWidth, borderColor),
            shape = shape
        )

    if (onClick != null) {
        cardModifier = cardModifier.clickable(onClick = onClick)
    }

    Column(
        modifier = cardModifier.padding(16.dp),
        content = content
    )
}

@Composable
fun NeonButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = NeonBlue,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(50.dp)
            .shadow(4.dp, RoundedCornerShape(12.dp), ambientColor = accentColor, spotColor = accentColor),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = Color.White,
            disabledContainerColor = Color(0x11FFFFFF),
            disabledContentColor = Color(0x33FFFFFF)
        ),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.5.dp, if (enabled) accentColor else Color(0x22FFFFFF)),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
        enabled = enabled
    ) {
        val brush = Brush.horizontalGradient(
            colors = listOf(accentColor.copy(alpha = 0.15f), accentColor.copy(alpha = 0.02f))
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(brush)
                .wrapContentSize(Alignment.Center)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = content
            )
        }
    }
}

@Composable
fun GlowingDivider(
    modifier: Modifier = Modifier,
    color: Color = NeonBlue,
    height: Dp = 1.dp
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        color,
                        color.copy(alpha = 0.5f),
                        Color.Transparent
                    )
                )
            )
    )
}
