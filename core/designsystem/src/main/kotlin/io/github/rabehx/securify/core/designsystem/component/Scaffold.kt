package io.github.rabehx.securify.core.designsystem.component

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FabPosition
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import io.github.rabehx.securify.core.designsystem.backdrop.Backdrop
import io.github.rabehx.securify.core.designsystem.backdrop.LocalBackdrop
import io.github.rabehx.securify.core.designsystem.backdrop.LocalHazeState

/** Single-pane width limit on large screens (`BottomSheetDefaults.SheetMaxWidth`). */
val DefaultMaxContentWidth = 640.dp

/**
 * A screen: a large [title] followed by [content] in a column that scrolls under the top bar.
 * Content fills phones edge-to-edge and centers at [maxContentWidth] on tablets and foldables.
 * The content is the source for the backdrop effects of bars, sheets and buttons.
 */
@Composable
fun AppScaffold(
    @StringRes title: Int,
    modifier: Modifier = Modifier,
    maxContentWidth: Dp = DefaultMaxContentWidth,
    topBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionButtonPosition: FabPosition = FabPosition.End,
    content: @Composable ColumnScope.() -> Unit,
) {
    val hazeState = rememberHazeState()
    val backdropEnabled = LocalBackdrop.current != Backdrop.None

    CompositionLocalProvider(LocalHazeState provides hazeState) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            topBar = topBar,
            floatingActionButton = floatingActionButton,
            floatingActionButtonPosition = floatingActionButtonPosition,
            containerColor = MaterialTheme.colorScheme.background,
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (backdropEnabled) Modifier.hazeSource(hazeState) else Modifier)
                    .verticalScroll(rememberScrollState())
                    .padding(paddingValues)
                    .consumeWindowInsets(paddingValues),
                contentAlignment = Alignment.TopCenter,
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = maxContentWidth)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    ToolbarTitle(title = title, modifier = Modifier.padding(top = 4.dp, bottom = 12.dp))
                    content()
                }
            }
        }
    }
}
