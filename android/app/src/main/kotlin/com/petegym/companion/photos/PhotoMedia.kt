package com.petegym.companion.photos

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.util.Base64
import com.petegym.companion.core.PhotoAsset
import com.petegym.companion.core.PhotoBox
import com.petegym.companion.core.PhotoDomain
import com.petegym.companion.core.PortableStore
import java.io.File
import java.io.FilterInputStream
import java.io.IOException
import com.petegym.companion.core.MediaStreams
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.time.Instant
import java.util.UUID
import kotlin.math.max
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

data class ImportedPhoto(val asset: PhotoAsset, val bytes: ByteArray)

/** The working folder receives the exact gallery bytes; previews and AI JPEGs are derived in memory. */
class PhotoSelectionException(message: String, cause: Throwable? = null) : Exception(message, cause)
data class StagedPhoto(val asset: PhotoAsset, val file: File) : java.io.Closeable {
    override fun close() { file.delete() }
}
object PhotoMedia {
    /** Stage exact original bytes on disk; bitmap allocation is bounded independently of file size. */
    fun stagePhoto(resolver: ContentResolver, uri: Uri, cache: File, gymId: String, area: String, sample: Boolean): StagedPhoto {
        require(gymId.isNotBlank())
        cache.mkdirs()
        val file = File.createTempFile("gallery-import-", ".tmp", cache)
        try {
            val input = try { resolver.openInputStream(uri) ?: throw IOException("Unreadable gallery selection") }
                catch (e: Exception) { throw PhotoSelectionException("Cannot read this gallery photo.", e) }
            val hash = input.use { source -> file.outputStream().use { output ->
                val checked = object : FilterInputStream(source) {
                    override fun read(buffer: ByteArray, offset: Int, length: Int): Int =
                        try { super.read(buffer, offset, length) } catch (e: IOException) { throw PhotoSelectionException("Cannot read this gallery photo.", e) }
                }
                try { MediaStreams.copy(checked, output) }
                catch (e: IllegalArgumentException) { throw PhotoSelectionException(e.message.orEmpty(), e) }
            } }
            val decoded = try { decode(file, PREVIEW_EDGE) }
                catch (e: Exception) { throw PhotoSelectionException(e.message ?: "Unsupported or damaged photo.", e) }
            decoded.bitmap.recycle()
            val extension = PhotoDomain.mimeExtensions.getValue(decoded.mimeType)
            return StagedPhoto(PhotoAsset(UUID.randomUUID().toString(), gymId, "media-$hash.$extension", hash,
                decoded.mimeType, decoded.width, decoded.height, area.trim(), Instant.now().toString(), sample), file)
        } catch (e: Exception) { file.delete(); throw e }
    }
    fun normalizedBitmap(file: File): Bitmap = decode(file, PREVIEW_EDGE).bitmap
    fun aiDataUrl(file: File): String = jpegDataUrl(decode(file, AI_EDGE).bitmap)
    fun aiReferenceDataUrl(file: File, box: PhotoBox): String {
        PhotoDomain.validateBox(box)
        return referenceDataUrl(decode(file, AI_EDGE).bitmap, box)
    }

    private const val MAX_IN_MEMORY_BYTES = 20 * 1024 * 1024
    private const val PREVIEW_EDGE = 2048
    private const val AI_EDGE = 1600
    private const val MAX_PIXELS = 250_000_000L

    /** Small-file compatibility API; production gallery imports use stagePhoto and File overloads. */
    fun importPhoto(resolver: ContentResolver, uri: Uri, gymId: String, area: String, sample: Boolean): ImportedPhoto {
        require(gymId.isNotBlank()) { "Select a gym before importing a photo." }
        val bytes = resolver.openInputStream(uri)?.use { source ->
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(32 * 1024)
            while (true) {
                val count = source.read(buffer)
                if (count < 0) break
                require(output.size().toLong() + count <= MAX_IN_MEMORY_BYTES) { "Choose a photo smaller than 20 MiB." }
                output.write(buffer, 0, count)
            }
            output.toByteArray()
        } ?: error("Cannot read the selected gallery photo.")
        val decoded = decode(bytes, PREVIEW_EDGE)
        decoded.bitmap.recycle()
        val hash = PortableStore.hash(bytes)
        val extension = PhotoDomain.mimeExtensions.getValue(decoded.mimeType)
        return ImportedPhoto(PhotoAsset(UUID.randomUUID().toString(), gymId, "media-$hash.$extension", hash,
            decoded.mimeType, decoded.width, decoded.height, area.trim(), Instant.now().toString(), sample), bytes)
    }

    /** Aspect ratio and orientation match the source dimensions stored in PhotoAsset. */
    fun normalizedBitmap(bytes: ByteArray): Bitmap = decode(bytes, PREVIEW_EDGE).bitmap

    /** Only this bounded, metadata-free derivative is sent after the app's explicit photo consent. */
    fun aiDataUrl(bytes: ByteArray): String {
        return jpegDataUrl(decode(bytes, AI_EDGE).bitmap)
    }
    private fun jpegDataUrl(bitmap: Bitmap): String {
        try {
            val output = ByteArrayOutputStream()
            require(bitmap.compress(Bitmap.CompressFormat.JPEG, 85, output)) { "Cannot prepare this photo for analysis." }
            return "data:image/jpeg;base64," + Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP)
        } finally {
            bitmap.recycle()
        }
    }

    /** A bounded derivative with context and an explicit reference outline; originals are untouched. */
    fun aiReferenceDataUrl(bytes: ByteArray, box: PhotoBox): String {
        PhotoDomain.validateBox(box)
        return referenceDataUrl(decode(bytes, AI_EDGE).bitmap, box)
    }
    private fun referenceDataUrl(source: Bitmap, box: PhotoBox): String {
        try {
            val marginX = max(.04f, box.width * .18f)
            val marginY = max(.04f, box.height * .18f)
            val left = floor((box.x - marginX) * source.width).toInt().coerceIn(0, source.width - 1)
            val top = floor((box.y - marginY) * source.height).toInt().coerceIn(0, source.height - 1)
            val right = ceil((box.x + box.width + marginX) * source.width).toInt().coerceIn(left + 1, source.width)
            val bottom = ceil((box.y + box.height + marginY) * source.height).toInt().coerceIn(top + 1, source.height)
            val (width, height) = targetSize(right - left, bottom - top, 768)
            val reference = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            try {
                val canvas = Canvas(reference)
                canvas.drawBitmap(source, Rect(left, top, right, bottom), RectF(0f, 0f, width.toFloat(), height.toFloat()),
                    Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
                val scaleX = width.toFloat() / (right - left); val scaleY = height.toFloat() / (bottom - top)
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.rgb(255, 213, 79); style = Paint.Style.STROKE; strokeWidth = max(2f, width / 250f)
                }
                canvas.drawRect((box.x * source.width - left) * scaleX, (box.y * source.height - top) * scaleY,
                    ((box.x + box.width) * source.width - left) * scaleX,
                    ((box.y + box.height) * source.height - top) * scaleY, paint)
                val output = ByteArrayOutputStream()
                require(reference.compress(Bitmap.CompressFormat.JPEG, 85, output)) { "Cannot prepare a reference view." }
                return "data:image/jpeg;base64," + Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP)
            } finally { reference.recycle() }
        } finally { source.recycle() }
    }

    /** Four labeled reference crops per image keep matching useful without one request per machine. */
    fun aiReferenceSheet(views: List<Pair<String, String>>): String {
        require(views.size in 1..4 && views.map { it.first }.distinct().size == views.size &&
            views.all { it.first.matches(Regex("view[1-9][0-9]?")) }) { "Invalid reference sheet." }
        val cell = 768
        val sheet = Bitmap.createBitmap(cell * 2, cell * ((views.size + 1) / 2), Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(sheet)
            canvas.drawColor(Color.rgb(24, 24, 24))
            val imagePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 213, 79); textSize = 34f; isFakeBoldText = true }
            views.forEachIndexed { index, (key, dataUrl) ->
                val data = Base64.decode(dataUrl.substringAfter(','), Base64.NO_WRAP)
                val image = requireNotNull(BitmapFactory.decodeByteArray(data, 0, data.size)) { "Cannot decode a reference view." }
                try {
                    val left = (index % 2) * cell; val top = (index / 2) * cell
                    canvas.drawText(key, left + 16f, top + 40f, labelPaint)
                    val scale = minOf((cell - 32f) / image.width, (cell - 72f) / image.height)
                    val width = image.width * scale; val height = image.height * scale
                    val x = left + (cell - width) / 2; val y = top + 56f + (cell - 72f - height) / 2
                    canvas.drawBitmap(image, null, RectF(x, y, x + width, y + height), imagePaint)
                } finally { image.recycle() }
            }
            val output = ByteArrayOutputStream()
            require(sheet.compress(Bitmap.CompressFormat.JPEG, 85, output)) { "Cannot prepare reference comparisons." }
            return "data:image/jpeg;base64," + Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP)
        } finally { sheet.recycle() }
    }

    private data class Decoded(val bitmap: Bitmap, val mimeType: String, val width: Int, val height: Int)

    private fun decode(bytes: ByteArray, edge: Int): Decoded {
        require(bytes.isNotEmpty() && bytes.size <= MAX_IN_MEMORY_BYTES) { "Choose a readable photo smaller than 20 MiB." }
        return if (Build.VERSION.SDK_INT >= 28) decodeModern(bytes, edge) else decodeLegacy(bytes, edge)
    }

    private fun decode(file: File, edge: Int): Decoded {
        require(file.length() in 1..MediaStreams.MAX_ORIGINAL_BYTES) { "Choose a readable photo up to 512 MiB." }
        return if (Build.VERSION.SDK_INT >= 28) decodeModern(ImageDecoder.createSource(file), edge) else decodeLegacy(null, edge, file)
    }

    @androidx.annotation.RequiresApi(28)
    private fun decodeModern(bytes: ByteArray, edge: Int): Decoded = decodeModern(ImageDecoder.createSource(ByteBuffer.wrap(bytes)), edge)

    @androidx.annotation.RequiresApi(28)
    private fun decodeModern(source: ImageDecoder.Source, edge: Int): Decoded {
        var mime = ""
        var width = 0
        var height = 0
        // ImageDecoder applies EXIF rotation/mirroring before reporting and scaling its image size.
        val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            width = info.size.width
            height = info.size.height
            mime = info.mimeType
            checkHeader(mime, width, height)
            val target = targetSize(width, height, edge)
            decoder.setTargetSize(target.first, target.second)
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            decoder.setOnPartialImageListener { false }
        }
        return Decoded(bitmap, mime, width, height)
    }

    private fun decodeLegacy(bytes: ByteArray?, edge: Int, file: File? = null): Decoded {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        if (file != null) BitmapFactory.decodeFile(file.path, bounds) else BitmapFactory.decodeByteArray(bytes!!, 0, bytes.size, bounds)
        val mime = bounds.outMimeType.orEmpty()
        checkHeader(mime, bounds.outWidth, bounds.outHeight)
        val orientation = (file?.inputStream() ?: ByteArrayInputStream(bytes!!)).use { source ->
            ExifInterface(source).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        }
        val swaps = orientation in setOf(ExifInterface.ORIENTATION_TRANSPOSE, ExifInterface.ORIENTATION_ROTATE_90,
            ExifInterface.ORIENTATION_TRANSVERSE, ExifInterface.ORIENTATION_ROTATE_270)
        val width = if (swaps) bounds.outHeight else bounds.outWidth
        val height = if (swaps) bounds.outWidth else bounds.outHeight
        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= edge) sample *= 2
        val options = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
            inScaled = false
        }
        val encoded = requireNotNull(if (file != null) BitmapFactory.decodeFile(file.path, options) else BitmapFactory.decodeByteArray(bytes!!, 0, bytes.size, options)) { "Cannot decode this photo." }
        val matrix = Matrix().apply {
            when (orientation) {
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> setScale(-1f, 1f)
                ExifInterface.ORIENTATION_ROTATE_180 -> setRotate(180f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> setScale(1f, -1f)
                ExifInterface.ORIENTATION_TRANSPOSE -> { setRotate(90f); postScale(-1f, 1f) }
                ExifInterface.ORIENTATION_ROTATE_90 -> setRotate(90f)
                ExifInterface.ORIENTATION_TRANSVERSE -> { setRotate(270f); postScale(-1f, 1f) }
                ExifInterface.ORIENTATION_ROTATE_270 -> setRotate(270f)
            }
        }
        val oriented = if (matrix.isIdentity) encoded else Bitmap.createBitmap(encoded, 0, 0, encoded.width, encoded.height, matrix, true)
        if (oriented !== encoded) encoded.recycle()
        val target = targetSize(oriented.width, oriented.height, edge)
        val preview = if (target.first == oriented.width && target.second == oriented.height) oriented
            else Bitmap.createScaledBitmap(oriented, target.first, target.second, true)
        if (preview !== oriented) oriented.recycle()
        return Decoded(preview, mime, width, height)
    }

    private fun checkHeader(mime: String, width: Int, height: Int) {
        require(mime in PhotoDomain.mimeExtensions) { "Choose a JPEG, PNG, WebP, HEIC or HEIF photo." }
        require(width in 1..100_000 && height in 1..100_000 && width.toLong() * height <= MAX_PIXELS) {
            "This photo's dimensions are unsupported. Choose a smaller version."
        }
    }

    private fun targetSize(width: Int, height: Int, edge: Int): Pair<Int, Int> {
        val ratio = minOf(1.0, edge.toDouble() / max(width, height))
        return max(1, (width * ratio).roundToInt()) to max(1, (height * ratio).roundToInt())
    }
}
