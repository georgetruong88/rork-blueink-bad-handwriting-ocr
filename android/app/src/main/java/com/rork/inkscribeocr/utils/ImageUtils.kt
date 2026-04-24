package com.rork.inkscribeocr.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import java.io.ByteArrayOutputStream
import kotlin.math.max

object ImageUtils {

    private data class Step(val maxEdge: Int, val quality: Int)

    private val ladder = listOf(
        Step(1600, 85),
        Step(1280, 82),
        Step(1024, 78),
        Step(832, 74),
        Step(640, 70),
        Step(512, 65),
    )

    private const val MAX_BYTES = 3_000_000

    fun loadAndEncodeForUpload(context: Context, uri: Uri): String? {
        val bitmap = decodeOriented(context, uri) ?: return null
        try {
            for (step in ladder) {
                val scaled = scaleIfNeeded(bitmap, step.maxEdge)
                val bytes = ByteArrayOutputStream().use { out ->
                    scaled.compress(Bitmap.CompressFormat.JPEG, step.quality, out)
                    out.toByteArray()
                }
                if (scaled !== bitmap) scaled.recycle()
                if (bytes.size <= MAX_BYTES) {
                    return android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
                }
            }
            return null
        } finally {
            bitmap.recycle()
        }
    }

    private fun decodeOriented(context: Context, uri: Uri): Bitmap? {
        val bitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        } ?: return null
        val orientation = try {
            context.contentResolver.openInputStream(uri)?.use { ExifInterface(it) }
                ?.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
                ?: ExifInterface.ORIENTATION_NORMAL
        } catch (_: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            else -> return bitmap
        }
        val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        if (rotated !== bitmap) bitmap.recycle()
        return rotated
    }

    private fun scaleIfNeeded(bitmap: Bitmap, maxEdge: Int): Bitmap {
        val longest = max(bitmap.width, bitmap.height)
        if (longest <= maxEdge) return bitmap
        val scale = maxEdge.toFloat() / longest.toFloat()
        val newW = (bitmap.width * scale).toInt().coerceAtLeast(1)
        val newH = (bitmap.height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
    }
}
