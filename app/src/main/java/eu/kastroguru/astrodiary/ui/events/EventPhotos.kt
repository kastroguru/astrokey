package eu.kastroguru.astrodiary.ui.events

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max

/**
 * Loads event photos at the size they are shown, upright and off the main thread. The stored file is
 * the photo as picked, so it can be 100 megapixels: decoded whole it would take 400 MB.
 */
object EventPhotos {
    const val THUMB_PX = 400
    const val PREVIEW_PX = 1080

    private val cache = object : LruCache<String, Bitmap>(12 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap) = value.byteCount
    }

    fun cached(path: String, px: Int): Bitmap? = cache.get("$px:$path")

    /** The photo with its long edge at most [px], or null when the file is gone or is not a picture. */
    suspend fun load(path: String, px: Int): Bitmap? = cached(path, px) ?: withContext(Dispatchers.IO) {
        decode(path, px)?.also { cache.put("$px:$path", it) }
    }

    /** Called when the app leaves the screen: nothing of the photos stays in memory. */
    fun clear() = cache.evictAll()

    /** The largest power of two that still leaves at least [px] on the long edge, as the decoder wants it. */
    fun sampleFor(longest: Int, px: Int): Int {
        var sample = 1
        while (longest / (sample * 2) >= px) sample *= 2
        return sample
    }

    private fun decode(path: String, px: Int): Bitmap? {
        if (!File(path).exists()) return null
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, bounds)
            val longest = max(bounds.outWidth, bounds.outHeight)
            if (longest <= 0) return null
            val raw = BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sampleFor(longest, px) })
                ?: return null
            val scale = px.toFloat() / max(raw.width, raw.height)
            val m = Matrix()
            if (scale < 1f) m.postScale(scale, scale)
            orient(m, path)
            if (m.isIdentity) raw
            else Bitmap.createBitmap(raw, 0, 0, raw.width.coerceAtLeast(1), raw.height.coerceAtLeast(1), m, true)
                .also { if (it !== raw) raw.recycle() }
        } catch (e: Exception) {
            null
        } catch (e: OutOfMemoryError) {
            null
        }
    }

    /** Phones store the picture as the sensor saw it and only note how the phone was held. */
    private fun orient(m: Matrix, path: String) {
        val how = try {
            ExifInterface(path).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        } catch (e: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }
        when (how) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> m.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> m.postRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> m.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> { m.postRotate(90f); m.postScale(-1f, 1f) }
            ExifInterface.ORIENTATION_ROTATE_90 -> m.postRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> { m.postRotate(-90f); m.postScale(-1f, 1f) }
            ExifInterface.ORIENTATION_ROTATE_270 -> m.postRotate(270f)
        }
    }
}
