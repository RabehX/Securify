package io.github.rabehx.securify.feature.home.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

internal enum class VerdictTone { Good, Warning, Bad, Neutral }

@Composable
internal fun VerdictSurface(
    tone: VerdictTone,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.largeIncreased,
        color = when (tone) {
            VerdictTone.Good -> colors.primaryContainer
            VerdictTone.Warning -> colors.secondaryContainer
            VerdictTone.Bad -> colors.errorContainer
            VerdictTone.Neutral -> colors.surfaceContainerHighest
        },
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(Modifier.padding(16.dp)) { content() }
    }
}
