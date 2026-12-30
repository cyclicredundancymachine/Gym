package com.petegym.companion

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.petegym.companion.core.PortableStore
import com.petegym.companion.core.PhotoBox
import com.petegym.companion.photos.PhotoMedia
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/** Local synthetic pixels exercise image transforms; no sample user photo leaves this process. */
@RunWith(AndroidJUnit4::class)
class PhotoMediaTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val colors = listOf(Color.RED, Color.GREEN, Color.BLUE, Color.YELLOW)

    @Test fun interruptedOriginalStreamDoesNotDamageExistingMedia() {
        val destination = File(context.cacheDir, "stream-failure-${java.util.UUID.randomUUID()}")
        try {
            val store = com.petegym.companion.storage.PrivateMediaFolder(destination)
            val bytes = "keep exact original".toByteArray()
            val hash = PortableStore.hash(bytes); val name = "media-$hash.jpg"
            store.writeNewStream(name) { ByteArrayInputStream(bytes) }
            val newName = "media-${"a".repeat(64)}.jpg"
            assertThrows(java.io.IOException::class.java) { store.writeNewStream(newName) {
                object : java.io.InputStream() { override fun read(): Int = throw java.io.IOException("Interrupted source") }
            } }
            assertFalse(File(destination, newName).exists())
            assertArrayEquals(bytes, store.verifiedFile(name, hash).readBytes())
        } finally { destination.deleteRecursively() }
    }

    @Test fun fileBackedImportAboveTwentyMiBPreservesOriginalAndPreparesBoundedAiImage() {
        val source = fixture(2400, 800, ExifInterface.ORIENTATION_ROTATE_90)
        val staging = File(context.cacheDir, "staging-${java.util.UUID.randomUUID()}")
        val destination = File(context.cacheDir, "media-${java.util.UUID.randomUUID()}")
        try {
            // Trailing JPEG padding tests encoded size without allocating a huge fixture bitmap.
            source.appendBytes(ByteArray(21 * 1024 * 1024))
            PhotoMedia.stagePhoto(context.contentResolver, Uri.fromFile(source), staging, "gym", "Area", false).use { photo ->
                assertEquals(800, photo.asset.width); assertEquals(2400, photo.asset.height)
                assertEquals(source.length(), photo.file.length())
                val store = com.petegym.companion.storage.PrivateMediaFolder(destination)
                store.writeNewStream(photo.asset.fileName) { photo.file.inputStream() }
                val saved = store.verifiedFile(photo.asset.fileName, photo.asset.sha256)
                assertEquals(source.length(), saved.length())
                val data = PhotoMedia.aiDataUrl(saved)
                val decoded = Base64.decode(data.substringAfter(','), Base64.NO_WRAP)
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(decoded, 0, decoded.size, bounds)
                assertTrue(bounds.outWidth <= 1600 && bounds.outHeight <= 1600)
                val originalHash = source.inputStream().use(com.petegym.companion.core.MediaStreams::hash)
                assertEquals(originalHash, photo.asset.sha256)
                assertEquals(originalHash, saved.inputStream().use(com.petegym.companion.core.MediaStreams::hash))
            }
            assertTrue(staging.listFiles().orEmpty().isEmpty())
        } finally { source.delete(); staging.deleteRecursively(); destination.deleteRecursively() }
    }

    @Test fun AT09_originalBytesAndOrientedDimensionsSurviveAllExifTransforms() {
        val expected = mapOf(
            ExifInterface.ORIENTATION_NORMAL to listOf(0, 1, 2, 3),
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL to listOf(1, 0, 3, 2),
            ExifInterface.ORIENTATION_ROTATE_180 to listOf(3, 2, 1, 0),
            ExifInterface.ORIENTATION_FLIP_VERTICAL to listOf(2, 3, 0, 1),
            ExifInterface.ORIENTATION_TRANSPOSE to listOf(0, 2, 1, 3),
            ExifInterface.ORIENTATION_ROTATE_90 to listOf(2, 0, 3, 1),
            ExifInterface.ORIENTATION_TRANSVERSE to listOf(3, 1, 2, 0),
            ExifInterface.ORIENTATION_ROTATE_270 to listOf(1, 3, 0, 2),
        )
        expected.forEach { (orientation, quadrants) ->
            val file = fixture(80, 40, orientation)
            try {
                val original = file.readBytes()
                val imported = PhotoMedia.importPhoto(context.contentResolver, Uri.fromFile(file), "gym", "  Rear  ", true)
                assertArrayEquals(original, imported.bytes)
                assertArrayEquals(original, file.readBytes())
                assertEquals(PortableStore.hash(original), imported.asset.sha256)
                assertEquals("media-${imported.asset.sha256}.jpg", imported.asset.fileName)
                assertEquals("Rear", imported.asset.area)
                assertTrue(imported.asset.sample)
                val swaps = orientation in 5..8
                assertEquals(if (swaps) 40 else 80, imported.asset.width)
                assertEquals(if (swaps) 80 else 40, imported.asset.height)
                val preview = PhotoMedia.normalizedBitmap(imported.bytes)
                try {
                    assertEquals(imported.asset.width, preview.width)
                    assertEquals(imported.asset.height, preview.height)
                    val points = listOf(1 to 1, 3 to 1, 1 to 3, 3 to 3)
                    points.forEachIndexed { index, (x, y) ->
                        assertColor(colors[quadrants[index]], preview.getPixel(preview.width * x / 4, preview.height * y / 4))
                    }
                } finally { preview.recycle() }
            } finally { file.delete() }
        }
    }

    @Test fun AI07_derivativeIsOrientedJpegAtMost1600AndPreservesOriginalBytes() {
        val file = fixture(2400, 800, ExifInterface.ORIENTATION_ROTATE_90)
        try {
            val original = file.readBytes()
            val imported = PhotoMedia.importPhoto(context.contentResolver, Uri.fromFile(file), "gym", "Area", false)
            assertEquals(800, imported.asset.width); assertEquals(2400, imported.asset.height)
            val preview = PhotoMedia.normalizedBitmap(original)
            try {
                assertEquals(2048, preview.height)
                assertTrue(abs(preview.width.toDouble() / preview.height - 1.0 / 3) < 0.001)
            } finally { preview.recycle() }
            val dataUrl = PhotoMedia.aiDataUrl(original)
            assertTrue(dataUrl.startsWith("data:image/jpeg;base64,"))
            val derivative = Base64.decode(dataUrl.substringAfter(','), Base64.NO_WRAP)
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(derivative, 0, derivative.size, bounds)
            assertEquals("image/jpeg", bounds.outMimeType)
            assertEquals(1600, bounds.outHeight)
            assertTrue(bounds.outWidth <= 1600)
            assertTrue(abs(bounds.outWidth.toDouble() / bounds.outHeight - 1.0 / 3) < 0.001)
            ByteArrayInputStream(derivative).use { stream ->
                val orientation = ExifInterface(stream).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_UNDEFINED)
                assertTrue(orientation == ExifInterface.ORIENTATION_UNDEFINED || orientation == ExifInterface.ORIENTATION_NORMAL)
            }
            assertArrayEquals(original, imported.bytes)
            assertArrayEquals(original, file.readBytes())
        } finally { file.delete() }
    }

    @Test fun DAT03_oversizedAndInvalidGalleryInputsAreRejectedBeforeDecode() {
        val oversized = File.createTempFile("photo-limit-", ".jpg", context.cacheDir)
        try {
            FileOutputStream(oversized).use { output ->
                val chunk = ByteArray(1024 * 1024)
                repeat(20) { output.write(chunk) }
                output.write(0)
            }
            assertThrows(IllegalArgumentException::class.java) {
                PhotoMedia.importPhoto(context.contentResolver, Uri.fromFile(oversized), "gym", "", true)
            }
            assertThrows(IllegalArgumentException::class.java) { PhotoMedia.normalizedBitmap(ByteArray(20 * 1024 * 1024 + 1)) }
            assertThrows(IllegalArgumentException::class.java) { PhotoMedia.aiDataUrl(byteArrayOf()) }
            assertThrows(Exception::class.java) { PhotoMedia.normalizedBitmap(byteArrayOf(1, 2, 3, 4)) }
        } finally { oversized.delete() }
    }

    @Test fun referenceCropUsesOrientedSourceCoordinatesAndSheetsStayBoundedWithoutChangingOriginals() {
        val file = fixture(2400, 800, ExifInterface.ORIENTATION_ROTATE_90)
        try {
            val original = file.readBytes()
            // Rotated top-right quadrant is red; use an interior region away from the yellow outline.
            val view = PhotoMedia.aiReferenceDataUrl(original, PhotoBox(.55f, .05f, .4f, .4f))
            val bytes = Base64.decode(view.substringAfter(','), Base64.NO_WRAP)
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            try {
                assertTrue(bitmap.width <= 768 && bitmap.height <= 768)
                assertColor(Color.RED, bitmap.getPixel(bitmap.width / 2, bitmap.height / 2))
            } finally { bitmap.recycle() }
            val sheet = PhotoMedia.aiReferenceSheet((1..4).map { "view$it" to view })
            val sheetBytes = Base64.decode(sheet.substringAfter(','), Base64.NO_WRAP)
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(sheetBytes, 0, sheetBytes.size, bounds)
            assertEquals(1536, bounds.outWidth); assertEquals(1536, bounds.outHeight)
            ByteArrayInputStream(sheetBytes).use { stream ->
                val orientation = ExifInterface(stream).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_UNDEFINED)
                assertTrue(orientation == ExifInterface.ORIENTATION_UNDEFINED || orientation == ExifInterface.ORIENTATION_NORMAL)
            }
            assertArrayEquals(original, file.readBytes())
            assertThrows(IllegalArgumentException::class.java) { PhotoMedia.aiReferenceDataUrl(original, PhotoBox(.9f, .1f, .5f, .5f)) }
            assertThrows(IllegalArgumentException::class.java) { PhotoMedia.aiReferenceSheet(List(5) { "view1" to view }) }
        } finally { file.delete() }
    }

    private fun fixture(width: Int, height: Int, orientation: Int): File {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint()
        listOf(0 to 0, 1 to 0, 0 to 1, 1 to 1).forEachIndexed { index, (x, y) ->
            paint.color = colors[index]
            canvas.drawRect(x * width / 2f, y * height / 2f, (x + 1) * width / 2f, (y + 1) * height / 2f, paint)
        }
        val file = File.createTempFile("photo-orientation-", ".jpg", context.cacheDir)
        try {
            FileOutputStream(file).use { output -> assertTrue(bitmap.compress(Bitmap.CompressFormat.JPEG, 100, output)) }
            ExifInterface(file.absolutePath).apply {
                setAttribute(ExifInterface.TAG_ORIENTATION, orientation.toString())
                saveAttributes()
            }
            return file
        } catch (failure: Throwable) { file.delete(); throw failure }
        finally { bitmap.recycle() }
    }

    private fun assertColor(expected: Int, actual: Int) {
        assertTrue("Red channel differs", abs(Color.red(expected) - Color.red(actual)) < 20)
        assertTrue("Green channel differs", abs(Color.green(expected) - Color.green(actual)) < 20)
        assertTrue("Blue channel differs", abs(Color.blue(expected) - Color.blue(actual)) < 20)
    }
}
