package io.github.rabehx.securify.feature.settings.component

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.rabehx.securify.R
import io.github.rabehx.securify.core.designsystem.component.BottomSheet
import io.github.rabehx.securify.core.model.LegalDocument
import io.github.rabehx.securify.feature.settings.LegalDocumentContent
import io.github.rabehx.securify.feature.settings.LegalDocumentSheetState

@get:StringRes
private val LegalDocument.titleRes: Int
    get() = when (this) {
        LegalDocument.PRIVACY_POLICY -> R.string.privacy_policy
        LegalDocument.TERMS_OF_SERVICE -> R.string.terms_of_service
    }

@Composable
internal fun LegalDocumentSheet(
    state: LegalDocumentSheetState,
    onDismissRequest: () -> Unit,
) {
    BottomSheet(title = state.document.titleRes, onDismissRequest = onDismissRequest) {
        when (val content = state.content) {
            LegalDocumentContent.Loading -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                contentAlignment = Alignment.Center,
            ) {
                LoadingIndicator(modifier = Modifier.size(32.dp))
            }

            is LegalDocumentContent.Loaded -> MarkdownText(
                markdown = content.markdown,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 24.dp, end = 24.dp, bottom = 38.dp),
            )

            LegalDocumentContent.Failed -> Text(
                text = stringResource(R.string.failed_to_load_document),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
            )
        }
    }
}
