package com.example.util

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.location.Geocoder
import android.net.Uri
import android.os.BatteryManager
import android.os.Environment
import android.util.Base64
import androidx.core.content.FileProvider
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

    fun nowIsoTimestamp(): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())

    fun nowDisplayTime(): String =
        SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date())

    private fun isSafeHttpUrl(url: String): Boolean {
        val trimmed = url.trim()
        return trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("http://", ignoreCase = true)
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
     * Downloads the live invoice/insurance PDF to app cache and launches FileProvider share sheet
     * so users can share the actual PDF directly on WhatsApp. Falls back to WhatsApp URL share if needed.
     */
    suspend fun downloadAndSharePdf(
        context: Context,
        pdfUrl: String,
        fileName: String,
        subject: String,
        authToken: String? = null,
        fallbackPhone: String = ApiConfig.COMPANY_WHATSAPP,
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
                // Fallback to WhatsApp message with direct PDF link
                openWhatsApp(
                    context = context,
                    phone = fallbackPhone,
                    message = fallbackMessage.ifBlank { "$subject\n$trimmed" }
                )
                true
            }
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

        val headerBg = Paint().apply { color = 0xFF002555.toInt() }
        val titlePaint = Paint().apply {
            color = 0xFFFFFFFF.toInt()
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val subPaint = Paint().apply {
            color = 0xFFD8E2FF.toInt()
            textSize = 10f
            isAntiAlias = true
        }
        val colPaint = Paint().apply {
            color = 0xFF002555.toInt()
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
