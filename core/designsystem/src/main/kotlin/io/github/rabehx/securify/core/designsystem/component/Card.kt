package io.github.rabehx.securify.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.max

@Composable
fun ProgressCard(
    fillFraction: Float,
    trackColor: Color,
    fillColor: Color,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.extraLargeIncreased,
    cardHeight: Dp = 84.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val fillFractionState = animateFloatAsState(
        targetValue = fillFraction,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "progressCardFillFraction",
    )
    val trackColorState = animateColorAsState(targetValue = trackColor, label = "progressCardTrack")
    val fillColorState = animateColorAsState(targetValue = fillColor, label = "progressCardFill")

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(cardHeight)
            .clip(shape)
            .drawBehind {
                drawRect(trackColorState.value)
                val fillWidth = max(size.height, size.width * fillFractionState.value).coerceAtMost(size.width)
                val outline = shape.createOutline(Size(fillWidth, size.height), layoutDirection, this)
                val left = if (layoutDirection == LayoutDirection.Rtl) size.width - fillWidth else 0f
                translate(left = left) {
                    drawOutline(outline = outline, color = fillColorState.value)
                }
            },
        content = content,
    )
}
