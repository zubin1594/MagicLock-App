package com.example.util

import android.graphics.Bitmap
import android.graphics.Color
import android.util.LruCache
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.oned.Code128Writer
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

object QrCodeUtil {
    const val MAGIC_LOCK_WEBSITE_URL = "https://www.magiclockdc.com"

    private val bitmapCache = object : LruCache<String, Bitmap>(64) {}

    fun getCachedQrBitmap(
        content: String = MAGIC_LOCK_WEBSITE_URL,
        sizePx: Int = 260,
        darkColor: Int = Color.BLACK,
        lightColor: Int = Color.WHITE
    ): Bitmap? = bitmapCache.get("qr|$content|$sizePx|$darkColor|$lightColor")

    fun getCachedBarcodeBitmap(
        content: String,
        widthPx: Int = 320,
        heightPx: Int = 64,
        darkColor: Int = Color.rgb(17, 17, 17),
        lightColor: Int = Color.TRANSPARENT
    ): Bitmap? {
        val safeContent = content.trim().filter { it.code in 32..126 }.ifBlank { "MAGICLOCK" }
        return bitmapCache.get("bar|$safeContent|$widthPx|$heightPx|$darkColor|$lightColor")
    }

    /**
     * Generates a crisp, scannable QR code Bitmap using ZXing with LRU caching.
     */
    fun generateQrBitmap(
        content: String = MAGIC_LOCK_WEBSITE_URL,
        sizePx: Int = 260,
        darkColor: Int = Color.BLACK,
        lightColor: Int = Color.WHITE
    ): Bitmap? {
        val cacheKey = "qr|$content|$sizePx|$darkColor|$lightColor"
        bitmapCache.get(cacheKey)?.let { return it }

        return runCatching {
            val hints = mapOf(
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
                EncodeHintType.MARGIN to 1,
                EncodeHintType.CHARACTER_SET to "UTF-8"
            )
            val matrix = QRCodeWriter().encode(
                content,
                BarcodeFormat.QR_CODE,
                sizePx,
                sizePx,
                hints
            )
            val width = matrix.width
            val height = matrix.height
            val pixels = IntArray(width * height)
            for (y in 0 until height) {
                val offset = y * width
                for (x in 0 until width) {
                    pixels[offset + x] = if (matrix.get(x, y)) darkColor else lightColor
                }
            }
            Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
                setPixels(pixels, 0, width, 0, 0, width, height)
            }.also { bitmapCache.put(cacheKey, it) }
        }.getOrNull()
    }

    /**
     * Generates a crisp, scannable Code-128 linear barcode Bitmap using ZXing.
     * Computes a single 1D scanline and copies it across rows for ultra-fast generation.
     */
    fun generateBarcodeBitmap(
        content: String,
        widthPx: Int = 320,
        heightPx: Int = 64,
        darkColor: Int = Color.rgb(17, 17, 17),
        lightColor: Int = Color.TRANSPARENT
    ): Bitmap? {
        val safeContent = content.trim().filter { it.code in 32..126 }.ifBlank { "MAGICLOCK" }
        val cacheKey = "bar|$safeContent|$widthPx|$heightPx|$darkColor|$lightColor"
        bitmapCache.get(cacheKey)?.let { return it }

        return runCatching {
            val matrix = Code128Writer().encode(
                safeContent,
                BarcodeFormat.CODE_128,
                widthPx,
                1,
                mapOf(EncodeHintType.MARGIN to 2)
            )
            val width = matrix.width
            val height = heightPx.coerceAtLeast(1)
            val singleRow = IntArray(width) { x ->
                if (matrix.get(x, 0)) darkColor else lightColor
            }
            val pixels = IntArray(width * height)
            for (y in 0 until height) {
                System.arraycopy(singleRow, 0, pixels, y * width, width)
            }
            Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
                setPixels(pixels, 0, width, 0, 0, width, height)
            }.also { bitmapCache.put(cacheKey, it) }
        }.getOrNull()
    }
}
