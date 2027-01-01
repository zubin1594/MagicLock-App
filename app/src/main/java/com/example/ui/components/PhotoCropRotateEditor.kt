package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Matrix
import android.graphics.Paint
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Rotate90DegreesCcw
import androidx.compose.material.icons.rounded.Rotate90DegreesCw
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.example.ui.i18n.AppLocale
import com.example.ui.theme.ClayTheme
import com.example.ui.theme.FieryOrange
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import kotlin.math.max
import kotlin.math.min

/**
 * Full-featured, crash-safe in-app Photo Crop & Rotate Editor:
 * - Safely downsamples large camera photos and catches OutOfMemoryError / SecurityException
 * - Pinch to zoom & drag to pan smoothly
 * - 90-degree Rotate Left / Rotate Right & Reset controls
 * - Circle or Square crop framing guide toggle
 * - Exports crisp 720x720 cropped JPEG via FileProvider (falling back cleanly to file:// URI)
 */
@Composable
fun PhotoCropRotateDialog(
    sourceUri: Uri,
    onCancel: () -> Unit,
    onCropped: (Uri) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palette = ClayTheme.colors
    val s = AppLocale.strings

    var sourceBitmap by remember(sourceUri) { mutableStateOf<Bitmap?>(null) }
    var isLoading by remember(sourceUri) { mutableStateOf(true) }
    var loadError by remember(sourceUri) { mutableStateOf<String?>(null) }
    var isExporting by remember { mutableStateOf(false) }

    var rotationSteps by remember(sourceUri) { mutableIntStateOf(0) } // 0, 1, 2, 3 (* 90 deg)
    var scale by remember(sourceUri) { mutableFloatStateOf(1f) }
    var offsetX by remember(sourceUri) { mutableFloatStateOf(0f) }
    var offsetY by remember(sourceUri) { mutableFloatStateOf(0f) }
    var isCircleGuide by remember { mutableStateOf(true) }
    var cropBoxSize by remember { mutableStateOf(IntSize.Zero) }

    LaunchedEffect(sourceUri) {
        isLoading = true
        loadError = null
        val (loaded, errMsg) = withContext(Dispatchers.IO) {
            loadSampledBitmapSafe(context, sourceUri, maxDim = 1080)
        }
        sourceBitmap = loaded
        loadError = errMsg
        isLoading = false
    }

    val rotatedBitmap = remember(sourceBitmap, rotationSteps) {
        val bmp = sourceBitmap ?: return@remember null
        if (bmp.isRecycled) return@remember null
        val deg = ((rotationSteps % 4) + 4) % 4 * 90f
        if (deg == 0f) bmp else rotateBitmapSafe(bmp, deg)
    }

    Dialog(
        onDismissRequest = { if (!isExporting) onCancel() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = !isExporting,
            dismissOnClickOutside = false
        )
    ) {
        BackHandler(enabled = !isExporting, onBack = onCancel)
        ApplyDialogBlurEffect()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(FrostedModalDefaults.ScrimColor)
                .padding(horizontal = 16.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .clip(FrostedModalDefaults.DialogShape)
                    .background(FrostedModalDefaults.surfaceColor(palette.isDark))
                    .border(
                        width = 1.25.dp,
                        brush = FrostedModalDefaults.borderBrush(
                            isDark = palette.isDark,
                            accentRing = palette.accentRing,
                            frameBorder = palette.frameBorder,
                            useAccentBorder = true
                        ),
                        shape = FrostedModalDefaults.DialogShape
                    )
                    .padding(18.dp)
                    .testTag("photo_crop_rotate_dialog"),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.cropRotateTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.inkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = s.cropRotateSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary
                        )
                    }
                    ClayCircleIconButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = s.cancel,
                        onClick = { if (!isExporting) onCancel() },
                        testTag = "crop_close_button"
                    )
                }

                // Interactive Square Crop Viewport
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF0A0A0A))
                        .border(1.dp, palette.rimBorder, RoundedCornerShape(20.dp))
                        .onSizeChanged { cropBoxSize = it }
                        .pointerInput(rotatedBitmap) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val newScale = (scale * zoom).coerceIn(1f, 4f)
                                val maxPanX = (cropBoxSize.width * (newScale - 1f) / 2f) + (cropBoxSize.width * 0.35f)
                                val maxPanY = (cropBoxSize.height * (newScale - 1f) / 2f) + (cropBoxSize.height * 0.35f)
                                scale = newScale
                                offsetX = (offsetX + pan.x).coerceIn(-maxPanX, maxPanX)
                                offsetY = (offsetY + pan.y).coerceIn(-maxPanY, maxPanY)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        isLoading -> {
                            CircularProgressIndicator(color = FieryOrange)
                        }
                        rotatedBitmap == null || rotatedBitmap.isRecycled -> {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = loadError ?: if (s.langCode == "hi") {
                                        "चयनित फ़ोटो लोड नहीं हो सकी। कृपया दूसरी फ़ोटो चुनें।"
                                    } else {
                                        "Could not open the selected image. Please try another photo."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        else -> {
                            Image(
                                bitmap = rotatedBitmap.asImageBitmap(),
                                contentDescription = s.cropRotateTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        scaleX = scale
                                        scaleY = scale
                                        translationX = offsetX
                                        translationY = offsetY
                                    }
                            )

                            // Crop Guide Mask Overlay (Circle or Square)
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val pad = size.minDimension * 0.06f
                                val cropRect = Rect(
                                    left = pad,
                                    top = pad,
                                    right = size.width - pad,
                                    bottom = size.height - pad
                                )
                                val guidePath = Path().apply {
                                    if (isCircleGuide) {
                                        addOval(cropRect)
                                    } else {
                                        addRect(cropRect)
                                    }
                                }
                                clipPath(guidePath, clipOp = ClipOp.Difference) {
                                    drawRect(Color.Black.copy(alpha = 0.56f))
                                }
                                if (isCircleGuide) {
                                    drawOval(
                                        color = Color.White.copy(alpha = 0.92f),
                                        topLeft = Offset(cropRect.left, cropRect.top),
                                        size = cropRect.size,
                                        style = Stroke(width = 2.dp.toPx())
                                    )
                                } else {
                                    drawRect(
                                        color = Color.White.copy(alpha = 0.92f),
                                        topLeft = Offset(cropRect.left, cropRect.top),
                                        size = cropRect.size,
                                        style = Stroke(width = 2.dp.toPx())
                                    )
                                }
                                val thirdW = cropRect.width / 3f
                                val thirdH = cropRect.height / 3f
                                val gridColor = Color.White.copy(alpha = 0.25f)
                                for (i in 1..2) {
                                    drawLine(
                                        color = gridColor,
                                        start = Offset(cropRect.left + thirdW * i, cropRect.top),
                                        end = Offset(cropRect.left + thirdW * i, cropRect.bottom),
                                        strokeWidth = 1.dp.toPx()
                                    )
                                    drawLine(
                                        color = gridColor,
                                        start = Offset(cropRect.left, cropRect.top + thirdH * i),
                                        end = Offset(cropRect.right, cropRect.top + thirdH * i),
                                        strokeWidth = 1.dp.toPx()
                                    )
                                }
                            }
                        }
                    }
                }

                // Rotate & Guide Controls Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ClayCircleIconButton(
                        icon = Icons.Rounded.Rotate90DegreesCcw,
                        contentDescription = s.rotateLeft,
                        onClick = {
                            rotationSteps = (rotationSteps + 3) % 4
                            offsetX = 0f
                            offsetY = 0f
                        },
                        testTag = "crop_rotate_left"
                    )
                    ClayCircleIconButton(
                        icon = Icons.Rounded.Rotate90DegreesCw,
                        contentDescription = s.rotateRight,
                        onClick = {
                            rotationSteps = (rotationSteps + 1) % 4
                            offsetX = 0f
                            offsetY = 0f
                        },
                        iconTint = palette.accentPrimary,
                        testTag = "crop_rotate_right"
                    )
                    ClayCircleIconButton(
                        icon = if (isCircleGuide) Icons.Rounded.CropSquare else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = if (isCircleGuide) s.squareGuide else s.circleGuide,
                        onClick = { isCircleGuide = !isCircleGuide },
                        testTag = "crop_toggle_shape"
                    )
                    ClayCircleIconButton(
                        icon = Icons.Rounded.Refresh,
                        contentDescription = s.resetCrop,
                        onClick = {
                            scale = 1f
                            offsetX = 0f
                            offsetY = 0f
                            rotationSteps = 0
                        },
                        testTag = "crop_reset"
                    )
                }

                // Cancel / Apply Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ClaySecondaryButton(
                        text = s.cancel,
                        onClick = onCancel,
                        enabled = !isExporting,
                        modifier = Modifier.weight(1f),
                        testTag = "crop_cancel_button"
                    )
                    ClayPrimaryButton(
                        text = s.apply,
                        icon = Icons.Rounded.Check,
                        isLoading = isExporting,
                        enabled = !isLoading && !isExporting && rotatedBitmap != null && !rotatedBitmap.isRecycled,
                        onClick = {
                            val bmp = rotatedBitmap ?: return@ClayPrimaryButton
                            if (bmp.isRecycled) return@ClayPrimaryButton
                            scope.launch {
                                isExporting = true
                                val outputUri = withContext(Dispatchers.IO) {
                                    exportCroppedBitmapSafe(
                                        context = context,
                                        bitmap = bmp,
                                        viewportSize = cropBoxSize,
                                        scale = scale,
                                        offsetX = offsetX,
                                        offsetY = offsetY
                                    )
                                }
                                isExporting = false
                                onCropped(outputUri ?: sourceUri)
                            }
                        },
                        modifier = Modifier.weight(1.3f),
                        testTag = "crop_apply_button"
                    )
                }
            }
        }
    }
}

private fun openUriInputStreamSafe(context: Context, uri: Uri): InputStream? {
    return try {
        if (uri.scheme.equals("file", ignoreCase = true)) {
            val path = uri.path ?: return null
            val f = File(path)
            if (f.exists() && f.canRead()) FileInputStream(f) else null
        } else {
            context.contentResolver.openInputStream(uri)
        }
    } catch (_: SecurityException) {
        null
    } catch (_: Throwable) {
        null
    }
}

private fun loadSampledBitmapSafe(
    context: Context,
    uri: Uri,
    maxDim: Int
): Pair<Bitmap?, String?> {
    return try {
        val optsBounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        openUriInputStreamSafe(context, uri)?.use {
            BitmapFactory.decodeStream(it, null, optsBounds)
        } ?: return null to "Unable to access the selected photo."

        val origW = optsBounds.outWidth
        val origH = optsBounds.outHeight
        if (origW <= 0 || origH <= 0) {
            return null to "Unsupported or empty image file."
        }

        var sample = 1
        while (origW / sample > maxDim * 2 || origH / sample > maxDim * 2) {
            sample *= 2
        }

        val decoded = try {
            val optsDecode = BitmapFactory.Options().apply { inSampleSize = sample }
            openUriInputStreamSafe(context, uri)?.use {
                BitmapFactory.decodeStream(it, null, optsDecode)
            }
        } catch (_: OutOfMemoryError) {
            val fallbackDecode = BitmapFactory.Options().apply {
                inSampleSize = sample * 2
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            openUriInputStreamSafe(context, uri)?.use {
                BitmapFactory.decodeStream(it, null, fallbackDecode)
            }
        }
        if (decoded != null) decoded to null else null to "Could not decode image."
    } catch (_: SecurityException) {
        null to "Photo permission was denied by the system."
    } catch (_: OutOfMemoryError) {
        null to "Photo is too large for memory. Please choose a smaller image."
    } catch (_: Throwable) {
        null to "Could not open the selected image."
    }
}

private fun rotateBitmapSafe(source: Bitmap, degrees: Float): Bitmap {
    if (source.isRecycled) return source
    val matrix = Matrix().apply { postRotate(degrees) }
    return try {
        Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    } catch (_: OutOfMemoryError) {
        source
    } catch (_: Throwable) {
        source
    }
}

private fun exportCroppedBitmapSafe(
    context: Context,
    bitmap: Bitmap,
    viewportSize: IntSize,
    scale: Float,
    offsetX: Float,
    offsetY: Float
): Uri? {
    var outBitmap: Bitmap? = null
    return try {
        if (bitmap.isRecycled) return null
        val outSize = 720
        val vw = viewportSize.width.coerceAtLeast(1).toFloat()
        val vh = viewportSize.height.coerceAtLeast(1).toFloat()
        val pad = min(vw, vh) * 0.06f
        val cropWidthPx = (vw - pad * 2f).coerceAtLeast(1f)

        outBitmap = try {
            Bitmap.createBitmap(outSize, outSize, Bitmap.Config.ARGB_8888)
        } catch (_: OutOfMemoryError) {
            Bitmap.createBitmap(512, 512, Bitmap.Config.RGB_565)
        }
        val actualSize = outBitmap.width
        val canvas = AndroidCanvas(outBitmap)
        canvas.drawColor(android.graphics.Color.WHITE)

        val bw = bitmap.width.coerceAtLeast(1).toFloat()
        val bh = bitmap.height.coerceAtLeast(1).toFloat()
        val baseFitScale = max(vw / bw, vh / bh)
        val totalScaleInViewport = baseFitScale * scale
        val outFactor = actualSize.toFloat() / cropWidthPx

        val matrix = Matrix().apply {
            postTranslate(-bw / 2f, -bh / 2f)
            postScale(totalScaleInViewport, totalScaleInViewport)
            postTranslate(offsetX, offsetY)
            postScale(outFactor, outFactor)
            postTranslate(actualSize / 2f, actualSize / 2f)
        }

        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(bitmap, matrix, paint)

        val file = File(context.cacheDir, "ml_profile_crop_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { out ->
            outBitmap.compress(Bitmap.CompressFormat.JPEG, 86, out)
        }
        // Prefer FileProvider URI, gracefully falling back to file:// URI if provider is unavailable
        runCatching {
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }.getOrElse {
            Uri.fromFile(file)
        }
    } catch (_: OutOfMemoryError) {
        null
    } catch (_: SecurityException) {
        null
    } catch (_: Throwable) {
        null
    } finally {
        runCatching {
            if (outBitmap != null && !outBitmap.isRecycled) outBitmap.recycle()
        }
    }
}
