package com.sbro.emucorex.data

import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.UUID

/**
 * Writes into a sibling temporary file and only publishes it after the input is fully copied
 * and synced. Failed/interrupted copies never truncate the previous destination.
 */
internal fun writeFileAtomically(
    input: InputStream,
    target: File,
    maxBytes: Long = Long.MAX_VALUE,
    replaceExisting: Boolean
) {
    require(maxBytes > 0L) { "Maximum file size must be positive" }
    val parent = requireNotNull(target.parentFile) { "Target must have a parent directory" }
    check(parent.exists() || parent.mkdirs()) { "Unable to create target directory" }
    val temporary = File(parent, ".${target.name}.${UUID.randomUUID()}.writing")
    try {
        FileOutputStream(temporary).use { output ->
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            var total = 0L
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                total += read
                require(total <= maxBytes) { "File exceeds the allowed size" }
                output.write(buffer, 0, read)
            }
            output.fd.sync()
        }

        if (replaceExisting) {
            try {
                Files.move(
                    temporary.toPath(),
                    target.toPath(),
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING
                )
            } catch (_: AtomicMoveNotSupportedException) {
                Files.move(
                    temporary.toPath(),
                    target.toPath(),
                    StandardCopyOption.REPLACE_EXISTING
                )
            }
        } else {
            // Deliberately omit REPLACE_EXISTING: a concurrent save/import must win rather
            // than being silently overwritten by this operation.
            Files.move(temporary.toPath(), target.toPath())
        }
    } finally {
        temporary.delete()
    }
}
