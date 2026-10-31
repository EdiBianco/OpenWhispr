package com.edib.openwhispr

import org.apache.commons.compress.archivers.tar.TarArchiveEntry
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream
import org.apache.commons.compress.compressors.bzip2.BZip2CompressorOutputStream
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.io.FileOutputStream
import java.nio.file.Files

class ModelDownloaderTest {

    @Test fun `extracts tar bz2 with nested files`() {
        withTempDir { tmp ->
            val archive = File(tmp, "test.tar.bz2")
            val outDir = File(tmp, "out")

            writeTarBz2(archive, mapOf(
                "mymodel/tokens.txt" to "hello\nworld",
                "mymodel/encoder.onnx" to "fake-onnx-data",
            ))

            ModelDownloader.extractTarBz2(archive, outDir)

            assertTrue(File(outDir, "mymodel").isDirectory)
            assertEquals("hello\nworld", File(outDir, "mymodel/tokens.txt").readText())
            assertEquals("fake-onnx-data", File(outDir, "mymodel/encoder.onnx").readText())
        }
    }

    @Test fun `rejects path traversal`() {
        withTempDir { tmp ->
            val archive = File(tmp, "evil.tar.bz2")
            writeTarBz2(archive, mapOf("../evil.txt" to "gotcha"))

            assertThrows(IllegalArgumentException::class.java) {
                ModelDownloader.extractTarBz2(archive, File(tmp, "out"))
            }
        }
    }

    @Test fun `installs a complete archive by moving it into place`() {
        withTempDir { tmp ->
            val archive = File(tmp, "m.tar.bz2")
            writeTarBz2(archive, mapOf("mymodel/encoder.onnx" to "fake-onnx-data"))
            val models = File(tmp, "models")

            ModelDownloader.installArchive(archive, models, "mymodel", File(tmp, "staging"))

            assertEquals("fake-onnx-data", File(models, "mymodel/encoder.onnx").readText())
            assertFalse(File(tmp, "staging").exists())
        }
    }

    @Test fun `truncated archive leaves no model folder behind`() {
        withTempDir { tmp ->
            val archive = File(tmp, "m.tar.bz2")
            writeTarBz2(archive, mapOf("mymodel/encoder.onnx" to "x".repeat(200_000) + (0..50_000).joinToString()))
            val bytes = archive.readBytes()
            archive.writeBytes(bytes.copyOf(bytes.size / 2))
            val models = File(tmp, "models")

            assertThrows(Exception::class.java) {
                ModelDownloader.installArchive(archive, models, "mymodel", File(tmp, "staging"))
            }
            assertFalse(File(models, "mymodel").exists())
            assertFalse(File(tmp, "staging").exists())
        }
    }

    @Test fun `catalog has expected structure and only the Parakeet transducer supports hotwords`() {
        assertEquals(6, MODEL_CATALOG.size)
        assertTrue(MODEL_CATALOG.any { it.recommended })
        assertTrue(MODEL_CATALOG.all { it.archive.startsWith("sherpa-onnx-") })
        assertTrue(MODEL_CATALOG.all { it.sizeMb > 0 })
        assertEquals(
            listOf("sherpa-onnx-nemo-parakeet-tdt-0.6b-v3-int8"),
            MODEL_CATALOG.filter { it.hotwordModelingUnit != null }.map { it.archive },
        )
        assertEquals("cjkchar", MODEL_CATALOG.single { it.hotwordModelingUnit != null }.hotwordModelingUnit)
    }

    // -- helpers --

    private fun withTempDir(block: (File) -> Unit) {
        val tmp = Files.createTempDirectory("model-test").toFile()
        try { block(tmp) } finally { tmp.deleteRecursively() }
    }

    private fun writeTarBz2(file: File, entries: Map<String, String>) {
        TarArchiveOutputStream(BZip2CompressorOutputStream(FileOutputStream(file))).use { tar ->
            for ((name, content) in entries) {
                val bytes = content.toByteArray()
                tar.putArchiveEntry(TarArchiveEntry(name).apply { size = bytes.size.toLong() })
                tar.write(bytes)
                tar.closeArchiveEntry()
            }
        }
    }
}
