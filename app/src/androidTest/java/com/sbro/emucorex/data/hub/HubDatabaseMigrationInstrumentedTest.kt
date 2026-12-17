package com.sbro.emucorex.data.hub

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HubDatabaseMigrationInstrumentedTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun versionOneRowsSurviveAutomaticMigrationToVersionTwo() = runBlocking {
        val databaseName = "hub-migration-${System.nanoTime()}.db"
        val databaseFile = context.getDatabasePath(databaseName)
        databaseFile.parentFile?.mkdirs()
        context.deleteDatabase(databaseName)

        try {
            createVersionOneDatabase(databaseFile.absolutePath)

            val migrated = Room.databaseBuilder(
                context,
                HubDatabase::class.java,
                databaseName
            ).build()

            try {
                val item = migrated.hubDao().item("legacy-item")
                requireNotNull(item)
                assertEquals("Legacy title", item.title)
                assertEquals("en", item.locale)
                assertEquals(7L, item.catalogRevision)
                // Version 2 adds attribution/license metadata; old records must
                // remain readable with nullable metadata unset.
                assertNull(item.heroAttribution)
                assertNull(item.heroSourceUrl)
                assertNull(item.heroLicenseId)
                assertNull(item.heroLicenseUrl)
            } finally {
                migrated.close()
            }

            SQLiteDatabase.openDatabase(
                databaseFile.absolutePath,
                null,
                SQLiteDatabase.OPEN_READONLY
            ).use { migratedSql ->
                assertEquals(2, migratedSql.version)
            }
        } finally {
            context.deleteDatabase(databaseName)
        }
    }

    private fun createVersionOneDatabase(path: String) {
        val schema = context.assets.open(
            "com.sbro.emucorex.data.hub.HubDatabase/1.json"
        ).bufferedReader().use { JSONObject(it.readText()) }.getJSONObject("database")
        val database = SQLiteDatabase.openOrCreateDatabase(path, null)

        try {
            val entities = schema.getJSONArray("entities")
            for (index in 0 until entities.length()) {
                val entity = entities.getJSONObject(index)
                val tableName = entity.getString("tableName")
                val createSql = entity.getString("createSql")
                    .replace("`${'$'}{TABLE_NAME}`", "`$tableName`")
                database.execSQL(createSql)

                val indices = entity.optJSONArray("indices") ?: continue
                for (indexInTable in 0 until indices.length()) {
                    val indexSql = indices.getJSONObject(indexInTable).getString("createSql")
                        .replace("`${'$'}{TABLE_NAME}`", "`$tableName`")
                    database.execSQL(indexSql)
                }
            }

            val setupQueries = schema.getJSONArray("setupQueries")
            for (index in 0 until setupQueries.length()) {
                database.execSQL(setupQueries.getString(index))
            }

            database.execSQL(
                """
                INSERT INTO hub_items (
                    id, kind, contentVersion, localeVersion, locale, title, summary,
                    publishedAt, updatedAt, categoriesJson, tagsJson, relatedProductIdsJson,
                    featured, priority, canonicalUrl, sourcesJson, imageDownloadAllowed,
                    documentUrl, documentSha256, documentBytes, catalogRevision
                ) VALUES (
                    'legacy-item', 'article', 1, 1, 'en', 'Legacy title', 'Legacy summary',
                    '2026-01-01', '2026-01-02', '[]', '[]', '[]',
                    0, 0, 'https://example.invalid/item', '[]', 0,
                    'https://example.invalid/doc', 'abc', 12, 7
                )
                """.trimIndent()
            )
            database.version = schema.getInt("version")
        } finally {
            database.close()
        }
    }
}
