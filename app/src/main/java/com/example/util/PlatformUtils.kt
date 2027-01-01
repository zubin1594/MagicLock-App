package com.example.util

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.location.Geocoder
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.api.ApiConfig
import com.example.data.api.OrderItem
import com.example.data.api.UserProfile
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.net.URLEncoder
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

data class CapturedLocation(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float,
    val city: String,
    val state: String,
    val addressLabel: String
)

object PlatformUtils {
    private val inrFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
        maximumFractionDigits = 0
    }

    private val downloadHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(35, TimeUnit.SECONDS)
        .build()

    fun formatInr(amount: Double): String = inrFormat.format(amount)

    /**
     * Converts any backend order number (e.g. "ML-ORD-2026-004829") into a clean,
     * short numeric-only Order ID (e.g. "004829" or "104829").
     */
    fun shortNumericOrderId(raw: String, fallbackId: Int = 0): String {
        val digits = raw.filter { it.isDigit() }
        return when {
            digits.length >= 6 -> digits.takeLast(6)
            digits.isNotEmpty() -> digits
            fallbackId > 0 -> (100000 + fallbackId).toString()
            else -> "100000"
        }
    }

    fun nowIsoTimestamp(): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())

    fun nowDisplayTime(): String =
        SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date())

    private fun isSafeHttpUrl(url: String): Boolean {
        val trimmed = url.trim()
        return trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("http://", ignoreCase = true)
    }

    fun isValidEmail(email: String): Boolean {
        val trimmed = email.trim()
        if (trimmed.isEmpty() || trimmed.contains(" ")) return false
        val at = trimmed.indexOf('@')
        if (at <= 0 || at != trimmed.lastIndexOf('@')) return false
        val domain = trimmed.substring(at + 1)
        return domain.contains('.') && !domain.startsWith('.') && !domain.endsWith('.')
    }

    fun openUrl(context: Context, url: String) {
        val trimmed = url.trim()
        if (!isSafeHttpUrl(trimmed)) return
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(trimmed)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    /**
     * Enqueues a system DownloadManager download into Environment.DIRECTORY_DOWNLOADS
     * (zero storage permissions required on modern Android).
     */
    fun downloadFileToStorage(
        context: Context,
        url: String,
        fileName: String,
        title: String,
        mimeType: String = "application/pdf",
        authToken: String? = null
    ): Boolean {
        val trimmed = url.trim()
        if (!isSafeHttpUrl(trimmed)) return false
        return runCatching {
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val safeName = fileName.replace(Regex("[^A-Za-z0-9._-]"), "_").ifBlank { "MagicLock_File.pdf" }
            val req = DownloadManager.Request(Uri.parse(trimmed)).apply {
                setTitle(title.ifBlank { safeName })
                setDescription("Downloading from Magic Lock")
                setMimeType(mimeType)
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, safeName)
                if (!authToken.isNullOrBlank()) {
                    addRequestHeader("Authorization", "Bearer $authToken")
                }
            }
            dm.enqueue(req)
            true
        }.getOrElse {
            openUrl(context, trimmed)
            false
        }
    }

    /**
     * Downloads the live invoice/insurance PDF to app cache and launches FileProvider share sheet.
     * Falls back to plain-text link share sheet (no WhatsApp API triggers).
     */
    suspend fun downloadAndSharePdf(
        context: Context,
        pdfUrl: String,
        fileName: String,
        subject: String,
        authToken: String? = null,
        fallbackMessage: String = ""
    ): Boolean {
        val trimmed = pdfUrl.trim()
        if (!isSafeHttpUrl(trimmed)) return false

        val downloadedFile: File? = withContext(Dispatchers.IO) {
            runCatching {
                val reqBuilder = Request.Builder().url(trimmed)
                if (!authToken.isNullOrBlank()) {
                    reqBuilder.header("Authorization", "Bearer $authToken")
                }
                downloadHttpClient.newCall(reqBuilder.build()).execute().use { resp ->
                    if (!resp.isSuccessful) return@use null
                    val bytes = resp.body?.bytes() ?: return@use null
                    if (bytes.isEmpty()) return@use null
                    val dir = File(context.cacheDir, "exports").apply { mkdirs() }
                    val safeName = fileName.replace(Regex("[^A-Za-z0-9._-]"), "_").ifBlank { "MagicLock_Policy.pdf" }
                    val outFile = File(dir, safeName)
                    outFile.writeBytes(bytes)
                    outFile
                }
            }.getOrNull()
        }

        return withContext(Dispatchers.Main) {
            if (downloadedFile != null) {
                runCatching {
                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", downloadedFile)
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/pdf"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        putExtra(Intent.EXTRA_SUBJECT, subject)
                        if (fallbackMessage.isNotBlank()) {
                            putExtra(Intent.EXTRA_TEXT, fallbackMessage)
                        }
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, subject))
                    true
                }.getOrDefault(false)
            } else {
                runCatching {
                    val shareText = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, subject)
                        putExtra(Intent.EXTRA_TEXT, fallbackMessage.ifBlank { "$subject\n$trimmed" })
                    }
                    context.startActivity(Intent.createChooser(shareText, subject))
                    true
                }.getOrDefault(false)
            }
        }
    }

    /**
     * Builds the Magic Lock Digital ID Card PDF file in app cache containing:
     * User Photo, Full Name, User Code, Area/City, Aadhaar Number, Full Address,
     * State, Email, Phone Number, and a scannable QR code to https://www.magiclockdc.com.
     */
    private suspend fun buildDigitalIdCardPdfFile(
        context: Context,
        user: UserProfile,
        avatarUri: String?
    ): File? {
        val photoBitmap: Bitmap? = withContext(Dispatchers.IO) {
            loadAvatarBitmap(context, avatarUri, user.effectivePhotoUrl)
                ?: runCatching { BitmapFactory.decodeResource(context.resources, R.drawable.ic_magic_lock_logo) }.getOrNull()
        }
        val qrBitmap: Bitmap? = withContext(Dispatchers.IO) {
            QrCodeUtil.generateQrBitmap(QrCodeUtil.MAGIC_LOCK_WEBSITE_URL, 260)
        }

        return withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(context.cacheDir, "exports").apply { mkdirs() }
                val safeCode = user.userCode.replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "PARTNER" }
                val outFile = File(dir, "MagicLock_ID_${safeCode}.pdf")

                val doc = PdfDocument()
                val pageW = 595 // A4 portrait width (pt)
                val pageH = 842 // A4 portrait height (pt)
                val page = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, 1).create())
                val canvas: Canvas = page.canvas

                // Clean white printable sheet backdrop
                val bgPaint = Paint().apply { color = 0xFFF4F5F7.toInt() }
                canvas.drawRect(0f, 0f, pageW.toFloat(), pageH.toFloat(), bgPaint)

                // Sleek monochrome ID Card body centered on page
                val cardLeft = 48f
                val cardTop = 78f
                val cardRight = pageW - 48f
                val cardBottom = 768f
                val cardRect = RectF(cardLeft, cardTop, cardRight, cardBottom)

                val cardShadow = Paint().apply {
                    color = 0x22000000
                    isAntiAlias = true
                }
                canvas.drawRoundRect(
                    RectF(cardLeft + 4f, cardTop + 8f, cardRight + 4f, cardBottom + 8f),
                    24f, 24f, cardShadow
                )

                val cardBg = Paint().apply {
                    color = 0xFF0A0A0A.toInt()
                    isAntiAlias = true
                }
                canvas.drawRoundRect(cardRect, 24f, 24f, cardBg)

                val rimPaint = Paint().apply {
                    color = 0x66FF5514.toInt()
                    style = Paint.Style.STROKE
                    strokeWidth = 1.5f
                    isAntiAlias = true
                }
                canvas.drawRoundRect(cardRect, 24f, 24f, rimPaint)

                // Magic Lock Orange -> Crimson -> Dark Red top accent bar
                val accentPaint = Paint().apply {
                    shader = LinearGradient(
                        cardLeft, cardTop, cardRight, cardTop + 120f,
                        intArrayOf(0xFFFF5514.toInt(), 0xFFB91C1C.toInt(), 0xFF7F1010.toInt()),
                        floatArrayOf(0f, 0.56f, 1f),
                        Shader.TileMode.CLAMP
                    )
                    isAntiAlias = true
                }
                canvas.drawRoundRect(RectF(cardLeft, cardTop, cardRight, cardTop + 124f), 24f, 24f, accentPaint)
                canvas.drawRect(cardLeft, cardTop + 92f, cardRight, cardTop + 124f, accentPaint)

                val brandTitle = Paint().apply {
                    color = 0xFFFFFFFF.toInt()
                    textSize = 24f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    isAntiAlias = true
                }
                val brandSub = Paint().apply {
                    color = 0xFFF5F5F5.toInt()
                    textSize = 11.5f
                    isAntiAlias = true
                }
                canvas.drawText("MAGIC LOCK", cardLeft + 28f, cardTop + 48f, brandTitle)
                canvas.drawText("AUTHORIZED DIGITAL IDENTITY CARD • magiclockdc.com", cardLeft + 28f, cardTop + 70f, brandSub)

                val roleBadgePaint = Paint().apply {
                    color = 0x44000000
                    isAntiAlias = true
                }
                val roleLabel = user.role.uppercase(Locale.US).ifBlank { "PARTNER" }
                val badgeW = 128f
                canvas.drawRoundRect(
                    RectF(cardRight - badgeW - 24f, cardTop + 30f, cardRight - 24f, cardTop + 60f),
                    14f, 14f, roleBadgePaint
                )
                val roleTextPaint = Paint().apply {
                    color = 0xFFFFFFFF.toInt()
                    textSize = 11f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                    isAntiAlias = true
                }
                canvas.drawText(roleLabel, cardRight - (badgeW / 2f) - 24f, cardTop + 49f, roleTextPaint)

                // User Photo Frame
                val photoSize = 104f
                val photoLeft = cardLeft + 28f
                val photoTop = cardTop + 148f
                val photoRect = RectF(photoLeft, photoTop, photoLeft + photoSize, photoTop + photoSize)
                val photoFrame = Paint().apply {
                    color = 0xFFFFFFFF.toInt()
                    isAntiAlias = true
                }
                canvas.drawRoundRect(
                    RectF(photoLeft - 3f, photoTop - 3f, photoLeft + photoSize + 3f, photoTop + photoSize + 3f),
                    18f, 18f, photoFrame
                )
                if (photoBitmap != null) {
                    val save = canvas.save()
                    val clipPath = android.graphics.Path().apply {
                        addRoundRect(photoRect, 15f, 15f, android.graphics.Path.Direction.CW)
                    }
                    canvas.clipPath(clipPath)
                    val srcRect = centerCropRect(photoBitmap.width, photoBitmap.height, photoSize, photoSize)
                    canvas.drawBitmap(photoBitmap, srcRect, photoRect, Paint(Paint.FILTER_BITMAP_FLAG))
                    canvas.restoreToCount(save)
                }

                // Name + User Code beside photo
                val namePaint = Paint().apply {
                    color = 0xFFF5F5F5.toInt()
                    textSize = 21f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    isAntiAlias = true
                }
                val codePaint = Paint().apply {
                    color = 0xFFFF5514.toInt()
                    textSize = 14f
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                    isAntiAlias = true
                }
                val areaPaint = Paint().apply {
                    color = 0xFFA1A1AA.toInt()
                    textSize = 12.5f
                    isAntiAlias = true
                }
                val textX = photoLeft + photoSize + 24f
                canvas.drawText(user.fullName.ifBlank { "Magic Lock Partner" }.take(26), textX, photoTop + 32f, namePaint)
                canvas.drawText("ID: ${user.userCode.ifBlank { "ML-${user.id}" }}", textX, photoTop + 58f, codePaint)
                canvas.drawText(
                    listOf(user.city, user.state).filter { it.isNotBlank() }.joinToString(", ").ifBlank { "India" },
                    textX,
                    photoTop + 82f,
                    areaPaint
                )

                // Divider line
                val dividerPaint = Paint().apply {
                    color = 0x33FF5514
                    strokeWidth = 1f
                }
                val infoStartY = photoTop + photoSize + 28f
                canvas.drawLine(cardLeft + 28f, infoStartY - 12f, cardRight - 28f, infoStartY - 12f, dividerPaint)

                // All required ID card detail fields
                val labelPaint = Paint().apply {
                    color = 0xFFB91C1C.toInt()
                    textSize = 10f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    isAntiAlias = true
                }
                val valuePaint = Paint().apply {
                    color = 0xFFF5F5F5.toInt()
                    textSize = 13f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                    isAntiAlias = true
                }

                val fields = listOf(
                    "FULL NAME" to user.fullName.ifBlank { "—" },
                    "USER CODE" to user.userCode.ifBlank { "ML-${user.id}" },
                    "AREA / CITY" to user.city.ifBlank { "—" },
                    "AADHAAR NUMBER" to formatAadhaarDisplay(user.aadhaar),
                    "FULL ADDRESS" to user.address.ifBlank { "—" },
                    "STATE" to user.state.ifBlank { "—" },
                    "EMAIL ADDRESS" to user.email.ifBlank { "—" },
                    "PHONE NUMBER" to user.phone.ifBlank { "—" }
                )

                var y = infoStartY + 12f
                fields.forEachIndexed { idx, (label, value) ->
                    val colX = if (idx % 2 == 0) cardLeft + 28f else cardLeft + 266f
                    canvas.drawText(label, colX, y, labelPaint)
                    val trimmedVal = if (value.length > 34) value.take(31) + "..." else value
                    canvas.drawText(trimmedVal, colX, y + 17f, valuePaint)
                    if (idx % 2 == 1) {
                        y += 52f
                        if (idx < fields.lastIndex) {
                            canvas.drawLine(cardLeft + 28f, y - 22f, cardRight - 28f, y - 22f, dividerPaint)
                        }
                    }
                }

                // Scannable QR Code section linking to https://www.magiclockdc.com
                val qrSectionTop = y + 6f
                val qrSize = 106f
                val qrLeft = cardLeft + 28f
                if (qrBitmap != null) {
                    val qrFrameRect = RectF(qrLeft - 5f, qrSectionTop - 5f, qrLeft + qrSize + 5f, qrSectionTop + qrSize + 5f)
                    canvas.drawRoundRect(qrFrameRect, 12f, 12f, photoFrame)
                    val dstQr = RectF(qrLeft, qrSectionTop, qrLeft + qrSize, qrSectionTop + qrSize)
                    canvas.drawBitmap(qrBitmap, null, dstQr, Paint(Paint.FILTER_BITMAP_FLAG))
                }
                val qrTitlePaint = Paint().apply {
                    color = 0xFFFF5514.toInt()
                    textSize = 13f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    isAntiAlias = true
                }
                val qrSubPaint = Paint().apply {
                    color = 0xFFD4D4D8.toInt()
                    textSize = 11f
                    isAntiAlias = true
                }
                val qrNotePaint = Paint().apply {
                    color = 0xFF8E8E93.toInt()
                    textSize = 10f
                    isAntiAlias = true
                }
                val qrTextX = qrLeft + qrSize + 24f
                canvas.drawText("SCAN TO VERIFY", qrTextX, qrSectionTop + 34f, qrTitlePaint)
                canvas.drawText("https://www.magiclockdc.com", qrTextX, qrSectionTop + 56f, qrSubPaint)
                canvas.drawText("Official Magic Lock Website & Support", qrTextX, qrSectionTop + 76f, qrNotePaint)

                // Footer Verification Stamp
                val footerPaint = Paint().apply {
                    color = 0xFF71717A.toInt()
                    textSize = 10f
                    isAntiAlias = true
                }
                val issued = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date())
                canvas.drawLine(cardLeft + 28f, cardBottom - 46f, cardRight - 28f, cardBottom - 46f, dividerPaint)
                canvas.drawText("Verified Magic Lock Network Credential  •  Issued $issued", cardLeft + 28f, cardBottom - 24f, footerPaint)

                doc.finishPage(page)
                FileOutputStream(outFile).use { out -> doc.writeTo(out) }
                doc.close()
                outFile
            }.getOrNull()
        }
    }

    suspend fun generateAndShareDigitalIdCardPdf(
        context: Context,
        user: UserProfile,
        avatarUri: String?
    ): Boolean {
        val generatedFile = buildDigitalIdCardPdfFile(context, user, avatarUri)
        return withContext(Dispatchers.Main) {
            if (generatedFile != null) {
                runCatching {
                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", generatedFile)
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/pdf"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        putExtra(Intent.EXTRA_SUBJECT, "Magic Lock Digital ID Card - ${user.fullName}")
                        putExtra(Intent.EXTRA_TEXT, "Magic Lock Authorized Digital ID Card for ${user.fullName} (${user.userCode.ifBlank { "ML-${user.id}" }})")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share ID Card PDF"))
                    true
                }.getOrDefault(false)
            } else {
                false
            }
        }
    }

    /**
     * Saves the generated Digital ID Card PDF directly to the device Downloads folder
     * using MediaStore on API 29+ (zero storage permissions needed).
     */
    suspend fun saveDigitalIdCardPdfToDownloads(
        context: Context,
        user: UserProfile,
        avatarUri: String?
    ): String? {
        val generatedFile = buildDigitalIdCardPdfFile(context, user, avatarUri) ?: return null
        val safeCode = user.userCode.replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "PARTNER" }
        val fileName = "MagicLock_ID_${safeCode}_${System.currentTimeMillis() % 10000}.pdf"

        return withContext(Dispatchers.IO) {
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                        put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                        put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                        put(MediaStore.Downloads.IS_PENDING, 1)
                    }
                    val resolver = context.contentResolver
                    val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                        ?: return@runCatching null
                    resolver.openOutputStream(uri)?.use { out ->
                        generatedFile.inputStream().use { input -> input.copyTo(out) }
                    }
                    values.clear()
                    values.put(MediaStore.Downloads.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    fileName
                } else {
                    @Suppress("DEPRECATION")
                    val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                    downloadsDir.mkdirs()
                    val dest = File(downloadsDir, fileName)
                    generatedFile.copyTo(dest, overwrite = true)
                    fileName
                }
            }.getOrNull()
        }
    }

    private fun formatAadhaarDisplay(raw: String): String {
        val clean = raw.trim()
        if (clean.isEmpty()) return "—"
        val digits = clean.filter { it.isDigit() }
        return if (digits.length == 12) {
            "${digits.substring(0, 4)} ${digits.substring(4, 8)} ${digits.substring(8, 12)}"
        } else {
            clean
        }
    }

    private fun loadAvatarBitmap(context: Context, avatarUri: String?, avatarUrl: String?): Bitmap? {
        if (!avatarUri.isNullOrBlank()) {
            runCatching {
                context.contentResolver.openInputStream(Uri.parse(avatarUri))?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }.getOrNull()?.let { return it }
        }
        val remote = avatarUrl?.trim().orEmpty()
        if (isSafeHttpUrl(remote)) {
            runCatching {
                downloadHttpClient.newCall(Request.Builder().url(remote).build()).execute().use { resp ->
                    if (!resp.isSuccessful) return@use null
                    val bytes = resp.body?.bytes() ?: return@use null
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                }
            }.getOrNull()?.let { return it }
        }
        return null
    }

    private fun centerCropRect(srcW: Int, srcH: Int, dstW: Float, dstH: Float): Rect {
        val srcRatio = srcW.toFloat() / srcH.toFloat().coerceAtLeast(1f)
        val dstRatio = dstW / dstH.coerceAtLeast(1f)
        return if (srcRatio > dstRatio) {
            val cropW = (srcH * dstRatio).toInt()
            val left = (srcW - cropW) / 2
            Rect(left, 0, left + cropW, srcH)
        } else {
            val cropH = (srcW / dstRatio).toInt()
            val top = (srcH - cropH) / 2
            Rect(0, top, srcW, top + cropH)
        }
    }

    fun openDialer(context: Context, phone: String) {
        val digits = phone.filter { it.isDigit() || it == '+' }
        if (digits.isBlank()) return
        runCatching {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$digits")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun openWhatsAppChat(context: Context, phone: String = ApiConfig.COMPANY_WHATSAPP) {
        runCatching {
            val digits = phone.filter { it.isDigit() }
            if (digits.isBlank()) return
            val withCountry = if (digits.length == 10) "91$digits" else digits
            val uri = Uri.parse("https://wa.me/$withCountry")
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun openWhatsApp(context: Context, phone: String = ApiConfig.COMPANY_WHATSAPP, message: String) {
        runCatching {
            val digits = phone.filter { it.isDigit() }
            if (digits.isBlank()) return
            val withCountry = if (digits.length == 10) "91$digits" else digits
            val encoded = URLEncoder.encode(message, "UTF-8")
            val uri = Uri.parse("https://wa.me/$withCountry?text=$encoded")
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun batteryPercent(context: Context): Int {
        return runCatching {
            val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            val status = context.registerReceiver(null, filter) ?: return 100
            val level = status.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = status.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt() else 100
        }.getOrDefault(100)
    }

    fun encodeUriToBase64(context: Context, uriString: String?): String? {
        if (uriString.isNullOrBlank()) return null
        return runCatching {
            val uri = Uri.parse(uriString)
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
            if (bytes.size > 1_500_000) null else Base64.encodeToString(bytes, Base64.NO_WRAP)
        }.getOrNull()
    }

    private fun escCsv(v: String) = "\"${v.replace("\"", "\"\"")}\""

    private fun writeFileAndShare(
        context: Context,
        fileName: String,
        mimeType: String,
        subject: String,
        writer: (File) -> Unit
    ): Boolean {
        return runCatching {
            val dir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(dir, fileName)
            writer(file)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, subject)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, subject))
            true
        }.getOrDefault(false)
    }

    private fun buildSalesCsv(orders: List<OrderItem>): String = buildString {
        appendLine("OrderNumber,Date,Product,SKU,Customer,Phone,City,State,PaymentMode,PaymentStatus,AmountINR,PolicyNumber,InsuranceType,CreatedBy")
        orders.forEach { o ->
            appendLine(
                listOf(
                    escCsv(o.orderNumber), escCsv(o.orderDate), escCsv(o.productName), escCsv(o.sku),
                    escCsv(o.customerName), escCsv(o.customerPhone), escCsv(o.customerCity), escCsv(o.customerState),
                    escCsv(o.paymentMode), escCsv(o.paymentStatus), o.amountCharged.toString(),
                    escCsv(o.policyNumber), escCsv(o.insuranceType), escCsv(o.createdByName)
                ).joinToString(",")
            )
        }
    }

    private fun buildInsuranceCsv(orders: List<OrderItem>): String = buildString {
        appendLine("PolicyNumber,InsuranceType,OrderNumber,Customer,Phone,Product,CoverageINR,StartDate,EndDate,State,Status")
        orders.forEach { o ->
            appendLine(
                listOf(
                    escCsv(o.policyNumber), escCsv(o.insuranceType), escCsv(o.orderNumber),
                    escCsv(o.customerName), escCsv(o.customerPhone), escCsv(o.productName),
                    o.coverageAmount.toString(), escCsv(o.startDate), escCsv(o.endDate),
                    escCsv(o.customerState), escCsv(o.paymentStatus)
                ).joinToString(",")
            )
        }
    }

    private fun buildPendingCsv(orders: List<OrderItem>): String = buildString {
        appendLine("OrderNumber,Date,Customer,Phone,Product,State,PaymentMode,PaymentStatus,AmountDueINR,CreatedBy")
        orders.filter { !it.paymentStatus.equals("Paid", true) }.forEach { o ->
            appendLine(
                listOf(
                    escCsv(o.orderNumber), escCsv(o.orderDate), escCsv(o.customerName),
                    escCsv(o.customerPhone), escCsv(o.productName), escCsv(o.customerState),
                    escCsv(o.paymentMode), escCsv(o.paymentStatus), o.amountCharged.toString(),
                    escCsv(o.createdByName)
                ).joinToString(",")
            )
        }
    }

    private fun buildDealerSummaryCsv(orders: List<OrderItem>, dealers: List<UserProfile>): String = buildString {
        appendLine("DealerName,UserCode,City,State,OrdersCount,TotalRevenueINR,RenewedPolicies,PendingOrders")
        val grouped = orders.groupBy { it.createdBy }
        val allPartners = dealers.distinctBy { it.id }
        allPartners.forEach { d ->
            val list = grouped[d.id].orEmpty()
            appendLine(
                listOf(
                    escCsv(d.fullName), escCsv(d.userCode), escCsv(d.city), escCsv(d.state),
                    list.size.toString(), list.sumOf { it.amountCharged }.toString(),
                    list.count { it.insuranceType.equals("Renewed", true) }.toString(),
                    list.count { !it.paymentStatus.equals("Paid", true) }.toString()
                ).joinToString(",")
            )
        }
    }

    fun exportOrdersCsvAndShare(context: Context, orders: List<OrderItem>, stateLabel: String = "State"): Boolean =
        writeFileAndShare(
            context,
            "magiclock_sales_${stateLabel.replace(" ", "_")}_${System.currentTimeMillis()}.csv",
            "text/csv",
            "Sales Report ($stateLabel)"
        ) { it.writeText(buildSalesCsv(orders)) }

    fun exportInsuranceCsvAndShare(context: Context, orders: List<OrderItem>, label: String, stateLabel: String): Boolean =
        writeFileAndShare(
            context,
            "magiclock_insurance_${label.lowercase(Locale.US)}_${stateLabel.replace(" ", "_")}_${System.currentTimeMillis()}.csv",
            "text/csv",
            "Insurance $label Report ($stateLabel)"
        ) { it.writeText(buildInsuranceCsv(orders)) }

    fun exportPendingCsvAndShare(context: Context, orders: List<OrderItem>, stateLabel: String): Boolean =
        writeFileAndShare(
            context,
            "magiclock_pending_${stateLabel.replace(" ", "_")}_${System.currentTimeMillis()}.csv",
            "text/csv",
            "Pending Payments Report ($stateLabel)"
        ) { it.writeText(buildPendingCsv(orders)) }

    fun exportDealerSummaryCsvAndShare(context: Context, orders: List<OrderItem>, dealers: List<UserProfile>): Boolean =
        writeFileAndShare(
            context,
            "magiclock_dealer_summary_${System.currentTimeMillis()}.csv",
            "text/csv",
            "Dealer Summary Report"
        ) { it.writeText(buildDealerSummaryCsv(orders, dealers)) }

    fun exportTablePdfAndShare(
        context: Context,
        title: String,
        subtitle: String,
        headers: List<String>,
        rows: List<List<String>>,
        filePrefix: String
    ): Boolean = writeFileAndShare(
        context,
        "${filePrefix}_${System.currentTimeMillis()}.pdf",
        "application/pdf",
        title
    ) { file ->
        val doc = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        var page = doc.startPage(pageInfo)
        var canvas = page.canvas

        val headerBg = Paint().apply { color = 0xFFB91C1C.toInt() }
        val titlePaint = Paint().apply {
            color = 0xFFFFFFFF.toInt()
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val subPaint = Paint().apply {
            color = 0xFFFFEDD5.toInt()
            textSize = 10f
            isAntiAlias = true
        }
        val colPaint = Paint().apply {
            color = 0xFF7F1010.toInt()
            textSize = 9f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val rowPaint = Paint().apply {
            color = 0xFF1A1B1F.toInt()
            textSize = 8.5f
            isAntiAlias = true
        }
        val linePaint = Paint().apply {
            color = 0xFFE3E2E7.toInt()
            strokeWidth = 1f
        }

        fun drawPageHeader(pageNum: Int) {
            canvas.drawRect(0f, 0f, pageWidth.toFloat(), 72f, headerBg)
            canvas.drawText(title, 24f, 34f, titlePaint)
            val stamp = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date())
            canvas.drawText("$subtitle  •  Generated $stamp  •  Page $pageNum", 24f, 54f, subPaint)
        }

        var pageNum = 1
        drawPageHeader(pageNum)

        val colW = (pageWidth - 48f) / headers.size.coerceAtLeast(1)
        var y = 100f
        headers.forEachIndexed { idx, h ->
            canvas.drawText(h.take(18), 24f + idx * colW, y, colPaint)
        }
        y += 8f
        canvas.drawLine(24f, y, pageWidth - 24f, y, linePaint)
        y += 16f

        rows.forEach { row ->
            if (y > pageHeight - 48f) {
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                canvas = page.canvas
                drawPageHeader(pageNum)
                y = 100f
                headers.forEachIndexed { idx, h ->
                    canvas.drawText(h.take(18), 24f + idx * colW, y, colPaint)
                }
                y += 22f
            }
            row.forEachIndexed { idx, cell ->
                canvas.drawText(cell.take(20), 24f + idx * colW, y, rowPaint)
            }
            y += 18f
            canvas.drawLine(24f, y - 6f, pageWidth - 24f, y - 6f, linePaint)
        }

        doc.finishPage(page)
        FileOutputStream(file).use { out -> doc.writeTo(out) }
        doc.close()
    }

    fun exportAllReportsBatch(
        context: Context,
        orders: List<OrderItem>,
        dealers: List<UserProfile>,
        stateLabel: String,
        includeDealers: Boolean
    ): Boolean {
        return runCatching {
            val dir = File(context.cacheDir, "exports").apply { mkdirs() }
            val stamp = System.currentTimeMillis()
            val files = mutableListOf<File>()

            val regular = orders.filter { it.insuranceType.equals("Regular", true) }
            val renewed = orders.filter { it.insuranceType.equals("Renewed", true) }

            File(dir, "1_sales_$stamp.csv").apply { writeText(buildSalesCsv(orders)) }.also { files.add(it) }
            File(dir, "2_insurance_regular_$stamp.csv").apply { writeText(buildInsuranceCsv(regular)) }.also { files.add(it) }
            File(dir, "3_insurance_renewed_$stamp.csv").apply { writeText(buildInsuranceCsv(renewed)) }.also { files.add(it) }
            File(dir, "4_pending_payments_$stamp.csv").apply { writeText(buildPendingCsv(orders)) }.also { files.add(it) }
            if (includeDealers) {
                File(dir, "5_dealer_summary_$stamp.csv").apply { writeText(buildDealerSummaryCsv(orders, dealers)) }.also { files.add(it) }
            }

            val uris = ArrayList(files.map { FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", it) })
            val shareIntent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                type = "text/csv"
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
                putExtra(Intent.EXTRA_SUBJECT, "Magic Lock All Reports ($stateLabel)")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share All Reports"))
            true
        }.getOrDefault(false)
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(context: Context): CapturedLocation? {
        return runCatching {
            val client = LocationServices.getFusedLocationProviderClient(context)
            val loc = suspendCancellableCoroutine<android.location.Location?> { cont ->
                val cts = CancellationTokenSource()
                client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token)
                    .addOnSuccessListener { result ->
                        if (result != null) {
                            cont.resume(result)
                        } else {
                            client.lastLocation
                                .addOnSuccessListener { last -> cont.resume(last) }
                                .addOnFailureListener { cont.resume(null) }
                        }
                    }
                    .addOnFailureListener { cont.resume(null) }
                cont.invokeOnCancellation { cts.cancel() }
            } ?: return@runCatching null

            var city = ""
            var state = ""
            var addressLabel = "${String.format(Locale.US, "%.4f", loc.latitude)}, ${String.format(Locale.US, "%.4f", loc.longitude)}"
            runCatching {
                @Suppress("DEPRECATION")
                val addresses = Geocoder(context, Locale.getDefault()).getFromLocation(loc.latitude, loc.longitude, 1)
                val first = addresses?.firstOrNull()
                if (first != null) {
                    city = first.locality ?: first.subAdminArea ?: ""
                    state = first.adminArea ?: ""
                    addressLabel = first.getAddressLine(0) ?: addressLabel
                }
            }
            CapturedLocation(
                latitude = loc.latitude,
                longitude = loc.longitude,
                accuracyMeters = loc.accuracy,
                city = city,
                state = state,
                addressLabel = addressLabel
            )
        }.getOrNull()
    }
}
