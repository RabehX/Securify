package io.github.rabehx.securify.core.designsystem.component

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.materials.HazeMaterials
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.hazeGlass
import io.github.rabehx.securify.core.designsystem.backdrop.Backdrop
import io.github.rabehx.securify.core.designsystem.backdrop.LocalBackdrop
import io.github.rabehx.securify.core.designsystem.backdrop.LocalHazeState
import io.github.rabehx.securify.core.designsystem.backdrop.currentBackdrop

private val SheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

/** Modal bottom sheet with a drag handle and a centered [title]. */
@Composable
fun BottomSheet(
    @StringRes title: Int,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    // The sheet itself stays transparent so the backdrop effect can show through.
    val translucent = currentBackdrop != Backdrop.None

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        shape = SheetShape,
        containerColor = if (translucent) Color.Transparent else BottomSheetDefaults.ContainerColor,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = if (translucent) 0.dp else BottomSheetDefaults.Elevation,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(SheetShape)
                .then(sheetBackground()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BottomSheetDefaults.DragHandle()
            SheetTitle(title)
            content()
        }
    }
}

@Composable
private fun SheetTitle(@StringRes title: Int) {
    Text(
        text = stringResource(title),
        style = MaterialTheme.typography.titleLargeEmphasized.copy(
            shadow = Shadow(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                blurRadius = 16f,
            ),
        ),
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 28.dp),
    )
}

@Composable
private fun sheetBackground(): Modifier {
    val hazeState = LocalHazeState.current
        ?: return Modifier.background(BottomSheetDefaults.ContainerColor, SheetShape)
    return when (LocalBackdrop.current) {
        Backdrop.None -> Modifier.background(BottomSheetDefaults.ContainerColor, SheetShape)

        Backdrop.Blur -> Modifier.hazeBlur(
            input = HazeInput.Backdrop(hazeState),
            style = HazeMaterials.thin(),
        )

        Backdrop.Glass -> {
            val surface = MaterialTheme.colorScheme.surface
            val tint = if (surface.luminance() < 0.5f) {
                Color.Black.copy(alpha = 0.18f)
            } else {
                surface.copy(alpha = 0.14f)
            }
            val style = remember(surface, tint) {
                GlassStyle.clear.then {
                    backgroundColor(surface)
                    tint(tint)
                    shape(SheetShape)
                }
            }
            Modifier.hazeGlass(input = HazeInput.Backdrop(hazeState), style = style)
        }
    }
}
