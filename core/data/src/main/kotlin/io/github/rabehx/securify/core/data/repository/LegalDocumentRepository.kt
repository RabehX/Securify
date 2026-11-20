package io.github.rabehx.securify.core.data.repository

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.rabehx.securify.core.common.di.IoDispatcher
import io.github.rabehx.securify.core.model.LegalDocument
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

interface LegalDocumentRepository {
    /** Loads the Markdown text for [document], or null if the asset cannot be read. */
    suspend fun load(document: LegalDocument): String?
}

@Singleton
internal class AssetLegalDocumentRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : LegalDocumentRepository {

    override suspend fun load(document: LegalDocument): String? = withContext(ioDispatcher) {
        val fileName = when (document) {
            LegalDocument.PRIVACY_POLICY -> "privacy_policy.md"
            LegalDocument.TERMS_OF_SERVICE -> "terms_of_service.md"
        }
        try {
            context.assets.open("legal/$fileName").bufferedReader().use { it.readText() }
        } catch (_: IOException) {
            null
        }
    }
}
