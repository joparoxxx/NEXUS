package com.sbro.emucorex.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.nio.file.Files

class AtomicFileWriterTest {
    @Test
    fun interruptedWritePreservesExistingSaveAndCleansTemporaryFile() {
        val directory = Files.createTempDirectory("nexus-atomic-save").toFile()
        val target = File(directory, "game.01.p2s")
        target.writeText("previous-valid-save")
        try {
            val result = runCatching {
                writeFileAtomically(
                    input = FailingInputStream("new-save-data".toByteArray(), failAfterBytes = 4),
                    target = target,
                    replaceExisting = true
                )
            }

            assertTrue("The injected I/O interruption must fail the write", result.isFailure)
            assertEquals("previous-valid-save", target.readText())
            assertEquals(listOf(target.name), directory.list()?.toList())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun completedWriteReplacesExistingSaveOnlyAfterCopyFinishes() {
        val directory = Files.createTempDirectory("nexus-atomic-save").toFile()
        val target = File(directory, "game.01.p2s")
        target.writeText("previous-valid-save")
        try {
            writeFileAtomically(
                input = ByteArrayInputStream("complete-new-save".toByteArray()),
                target = target,
                replaceExisting = true
            )

            assertEquals("complete-new-save", target.readText())
            assertEquals(listOf(target.name), directory.list()?.toList())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun importDoesNotOverwriteTargetThatAppearsBeforeCommit() {
        val directory = Files.createTempDirectory("nexus-atomic-import").toFile()
        val target = File(directory, "game.01.p2s")
        target.writeText("newer-save")
        try {
            val result = runCatching {
                writeFileAtomically(
                    input = ByteArrayInputStream("imported-save".toByteArray()),
                    target = target,
                    replaceExisting = false
                )
            }

            assertTrue("Import must fail rather than overwrite an occupied slot", result.isFailure)
            assertEquals("newer-save", target.readText())
            assertEquals(listOf(target.name), directory.list()?.toList())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun sizeLimitFailureDoesNotPublishPartialFile() {
        val directory = Files.createTempDirectory("nexus-atomic-limit").toFile()
        val target = File(directory, "game.01.p2s")
        try {
            val result = runCatching {
                writeFileAtomically(
                    input = ByteArrayInputStream("too-large".toByteArray()),
                    target = target,
                    maxBytes = 4L,
                    replaceExisting = false
                )
            }

            assertTrue(result.isFailure)
            assertFalse(target.exists())
            assertTrue(directory.list().orEmpty().isEmpty())
        } finally {
            directory.deleteRecursively()
        }
    }

    private class FailingInputStream(
        private val bytes: ByteArray,
        private val failAfterBytes: Int
    ) : InputStream() {
        private var offset = 0

        override fun read(): Int {
            if (offset >= failAfterBytes) throw IOException("Simulated interrupted save write")
            if (offset >= bytes.size) return -1
            return bytes[offset++].toInt() and 0xff
        }

        override fun read(buffer: ByteArray, byteOffset: Int, length: Int): Int {
            if (offset >= failAfterBytes) throw IOException("Simulated interrupted save write")
            if (offset >= bytes.size) return -1
            val count = minOf(length, failAfterBytes - offset, bytes.size - offset)
            bytes.copyInto(buffer, byteOffset, offset, offset + count)
            offset += count
            return count
        }
    }
}
