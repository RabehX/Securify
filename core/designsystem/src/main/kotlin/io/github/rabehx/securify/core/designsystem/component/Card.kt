package io.github.rabehx.securify.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max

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
    val animatedFillFraction by animateFloatAsState(
        targetValue = fillFraction,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "progressCardFillFraction",
    )
    val animatedTrackColor by animateColorAsState(targetValue = trackColor, label = "progressCardTrack")
    val animatedFillColor by animateColorAsState(targetValue = fillColor, label = "progressCardFill")

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(cardHeight)
            .clip(shape)
            .background(animatedTrackColor),
    ) {
        val cardWidth = maxWidth
        val cardHeightValue = maxHeight

        val activeFillWidth = max(cardHeightValue, cardWidth * animatedFillFraction)
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(activeFillWidth)
                .clip(shape)
                .background(animatedFillColor),
        )

        content()
    }
}
