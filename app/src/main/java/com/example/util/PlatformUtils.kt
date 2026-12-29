package com.example.util

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.location.Geocoder
import android.net.Uri
import android.os.BatteryManager
import androidx.core.content.FileProvider
import com.example.data.api.ApiConfig
import com.example.data.api.OrderItem
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.File
import java.net.URLEncoder
import java.text.NumberFormat
import java.util.Locale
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

    fun formatInr(amount: Double): String = inrFormat.format(amount)

    fun openUrl(context: Context, url: String) {
        runCatching {
            val safeUrl = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun openWhatsApp(context: Context, phone: String = ApiConfig.COMPANY_WHATSAPP, message: String) {
        runCatching {
            val digits = phone.filter { it.isDigit() }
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

    fun exportOrdersCsvAndShare(context: Context, orders: List<OrderItem>): Boolean {
        return runCatching {
            val csv = buildString {
                appendLine("OrderNumber,Date,Product,SKU,Customer,Phone,City,State,PaymentMode,PaymentStatus,AmountINR,PolicyNumber,InsuranceType,CreatedBy")
                orders.forEach { o ->
                    fun esc(v: String) = "\"${v.replace("\"", "\"\"")}\""
                    appendLine(
                        listOf(
                            esc(o.orderNumber),
                            esc(o.orderDate),
                            esc(o.productName),
                            esc(o.sku),
                            esc(o.customerName),
                            esc(o.customerPhone),
                            esc(o.customerCity),
                            esc(o.customerState),
                            esc(o.paymentMode),
                            esc(o.paymentStatus),
                            o.amountCharged.toString(),
                            esc(o.policyNumber),
                            esc(o.insuranceType),
                            esc(o.createdByName)
                        ).joinToString(",")
                    )
                }
            }
            val dir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(dir, "magiclock_orders_${System.currentTimeMillis()}.csv")
            file.writeText(csv)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Magic Lock Orders Report")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Orders CSV"))
            true
        }.getOrDefault(false)
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(context: Context): CapturedLocation? {
        return runCatching {
            val client = LocationServices.getFusedLocationProviderClient(context)
            val loc = suspendCancellableCoroutine<android.location.Location?> { cont ->
                val cts = CancellationTokenSource()
                client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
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

            var city = "Mumbai"
            var state = "Maharashtra"
            var addressLabel = "${String.format(Locale.US, "%.4f", loc.latitude)}, ${String.format(Locale.US, "%.4f", loc.longitude)}"
            runCatching {
                @Suppress("DEPRECATION")
                val addresses = Geocoder(context, Locale.getDefault()).getFromLocation(loc.latitude, loc.longitude, 1)
                val first = addresses?.firstOrNull()
                if (first != null) {
                    city = first.locality ?: first.subAdminArea ?: city
                    state = first.adminArea ?: state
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
