package io.github.rabehx.securify.core.designsystem

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.android.tools.screenshot.PreviewTest
import io.github.rabehx.securify.core.designsystem.component.AppSwitch
import io.github.rabehx.securify.core.designsystem.theme.AppTheme

class SwitchScreenshotTest {

    @PreviewTest
    @Preview(showBackground = true)
    @Composable
    fun SwitchLightOnPreview() {
        AppTheme(
            useDarkTheme = false,
            seedColor = 0xFF6750A4,
            useAmoledTheme = false,
        ) {
            Surface {
                Box(
                    modifier = Modifier.padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    AppSwitch(
                        checked = true,
                        onCheckedChange = {},
                    )
                }
            }
        }
    }

    @PreviewTest
    @Preview(showBackground = true)
    @Composable
    fun SwitchLightOffPreview() {
        AppTheme(
            useDarkTheme = false,
            seedColor = 0xFF6750A4,
            useAmoledTheme = false,
        ) {
            Surface {
                Box(
                    modifier = Modifier.padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    AppSwitch(
                        checked = false,
                        onCheckedChange = {},
                    )
                }
            }
        }
    }

    @PreviewTest
    @Preview(showBackground = true)
    @Composable
    fun SwitchDarkOnPreview() {
        AppTheme(
            useDarkTheme = true,
            seedColor = 0xFF6750A4,
            useAmoledTheme = false,
        ) {
            Surface {
                Box(
                    modifier = Modifier.padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    AppSwitch(
                        checked = true,
                        onCheckedChange = {},
                    )
                }
            }
        }
    }

    @PreviewTest
    @Preview(showBackground = true)
    @Composable
    fun SwitchDarkOffPreview() {
        AppTheme(
            useDarkTheme = true,
            seedColor = 0xFF6750A4,
            useAmoledTheme = false,
        ) {
            Surface {
                Box(
                    modifier = Modifier.padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    AppSwitch(
                        checked = false,
                        onCheckedChange = {},
                    )
                }
            }
        }
    }

    @PreviewTest
    @Preview(showBackground = true)
    @Composable
    fun SwitchAmoledOnPreview() {
        AppTheme(
            useDarkTheme = true,
            seedColor = 0xFF6750A4,
            useAmoledTheme = true,
        ) {
            Surface {
                Box(
                    modifier = Modifier.padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    AppSwitch(
                        checked = true,
                        onCheckedChange = {},
                    )
                }
            }
        }
    }

    @PreviewTest
    @Preview(showBackground = true)
    @Composable
    fun SwitchAmoledOffPreview() {
        AppTheme(
            useDarkTheme = true,
            seedColor = 0xFF6750A4,
            useAmoledTheme = true,
        ) {
            Surface {
                Box(
                    modifier = Modifier.padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    AppSwitch(
                        checked = false,
                        onCheckedChange = {},
                    )
                }
            }
        }
    }
}
