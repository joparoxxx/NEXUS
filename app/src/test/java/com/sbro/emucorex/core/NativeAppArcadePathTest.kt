package com.sbro.emucorex.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import java.nio.file.Files

class NativeAppArcadePathTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun arcadeRelativePathRejectsTraversalAndAbsolutePaths() {
        assertNull(ArcadeDocumentIds.normalizeRelativeAssetPath("../memcards/card.ps2"))
        assertNull(ArcadeDocumentIds.normalizeRelativeAssetPath("data/../card.ps2"))
        assertNull(ArcadeDocumentIds.normalizeRelativeAssetPath("/data/card.ps2"))
        assertNull(ArcadeDocumentIds.normalizeRelativeAssetPath("data//card.ps2"))
    }

    @Test
    fun containedNestedAssetResolvesWithinManifestDirectory() {
        val base = temporaryFolder.newFolder("game")
        val nested = java.io.File(base, "data").apply { mkdirs() }
        val asset = java.io.File(nested, "asset.bin").apply { writeBytes(byteArrayOf(1, 2, 3)) }

        val resolved = ArcadeDocumentIds.resolveContainedFile(base, "data/asset.bin")

        assertEquals(asset.canonicalFile, resolved)
        assertTrue(resolved?.isFile == true)
    }

    @Test
    fun canonicalSymlinkEscapeIsRejected() {
        val base = temporaryFolder.newFolder("game")
        val outside = temporaryFolder.newFile("outside.bin")
        val link = java.io.File(base, "escape.bin")
        try {
            Files.createSymbolicLink(link.toPath(), outside.toPath())
        } catch (_: UnsupportedOperationException) {
            return
        } catch (_: java.io.IOException) {
            return
        }

        assertNull(ArcadeDocumentIds.resolveContainedFile(base, "escape.bin"))
    }

    @Test
    fun parentOfNestedDocumentUsesSlashSeparator() {
        assertEquals(
            "primary:Games/tekken5",
            ArcadeDocumentIds.parentDocumentId("primary:Games/tekken5/tekken5.acgame")
        )
    }

    @Test
    fun parentOfRootLevelDocumentFallsBackToVolumeRoot() {
        assertEquals("primary:", ArcadeDocumentIds.parentDocumentId("primary:tekken5.acgame"))
        assertEquals("1234-5678:", ArcadeDocumentIds.parentDocumentId("1234-5678:tekken5.acgame"))
    }

    @Test
    fun parentOfOpaqueDocumentIsUnknown() {
        assertNull(ArcadeDocumentIds.parentDocumentId("12345"))
    }

    @Test
    fun appendKeepsVolumeRootWithoutExtraSeparator() {
        assertEquals("primary:tekken5.acgame", ArcadeDocumentIds.appendDocumentId("primary:", "tekken5.acgame"))
        assertEquals("primary:Games/data", ArcadeDocumentIds.appendDocumentId("primary:Games", "data"))
    }

    @Test
    fun ascendStopsAtVolumeRoot() {
        assertEquals("primary:Games", ArcadeDocumentIds.ascendDocumentId("primary:Games/tekken5"))
        assertEquals("primary:", ArcadeDocumentIds.ascendDocumentId("primary:tekken5.acgame"))
        assertNull(ArcadeDocumentIds.ascendDocumentId("primary:"))
        assertNull(ArcadeDocumentIds.ascendDocumentId("12345"))
    }

    @Test
    fun ascendClampsAtGrantedTreeRoot() {
        val floor = "primary:Arcade Namco"
        assertEquals(
            "primary:Arcade Namco",
            ArcadeDocumentIds.ascendDocumentId("primary:Arcade Namco/tekken4", floor)
        )
        assertEquals(
            "primary:Arcade Namco",
            ArcadeDocumentIds.ascendDocumentId("primary:Arcade Namco", floor)
        )
    }

    @Test
    fun sharedMemcardCandidateClampsAtGrantedRoot() {
        val floor = "primary:Arcade Namco"
        var id = "primary:Arcade Namco/tekken4"
        for (part in listOf("..", "..", "memcards", "NM00004.ps2")) {
            id = if (part == "..") {
                ArcadeDocumentIds.ascendDocumentId(id, floor)!!
            } else {
                ArcadeDocumentIds.appendDocumentId(id, part)
            }
        }
        assertEquals("primary:Arcade Namco/memcards/NM00004.ps2", id)
    }
}
