package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.model.DonationConfig
import com.example.model.UpiAppTarget
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.util.Locale

sealed interface UpiLaunchResult {
    data object Launched : UpiLaunchResult
    data object FallbackChooserOpened : UpiLaunchResult
    data object NoUpiAppFound : UpiLaunchResult
}

object QrAndUpiHelper {

    fun formatInr(amount: Int): String {
        val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
        return "₹${formatter.format(amount)}"
    }

    fun buildUpiUri(
        upiId: String,
        payeeName: String,
        note: String,
        amountInr: Int?,
        includeAmount: Boolean
    ): Uri {
        val cleanUpi = upiId.trim()
        val cleanName = payeeName.trim().ifBlank { "Seva Donation" }
        val encodedName = Uri.encode(cleanName)
        val params = mutableListOf(
            "pa=$cleanUpi",
            "pn=$encodedName",
            "cu=INR"
        )
        val cleanNote = note.trim()
        if (cleanNote.isNotEmpty()) {
            params.add("tn=${Uri.encode(cleanNote)}")
        }
        if (includeAmount && amountInr != null && amountInr > 0) {
            params.add("am=${String.format(Locale.US, "%.2f", amountInr.toDouble())}")
        }
        return Uri.parse("upi://pay?${params.joinToString("&")}")
    }

    suspend fun generateQrBitmap(content: String, sizePx: Int = 960): Bitmap? =
        withContext(Dispatchers.Default) {
            runCatching {
                val hints = mapOf(
                    EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.H,
                    EncodeHintType.MARGIN to 2,
                    EncodeHintType.CHARACTER_SET to "UTF-8"
                )
                val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
                val width = matrix.width
                val height = matrix.height
                val pixels = IntArray(width * height)
                val black = Color.BLACK
                val white = Color.WHITE
                for (y in 0 until height) {
                    val offset = y * width
                    for (x in 0 until width) {
                        pixels[offset + x] = if (matrix.get(x, y)) black else white
                    }
                }
                Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
                    setPixels(pixels, 0, width, 0, 0, width, height)
                }
            }.getOrNull()
        }

    fun getInstalledUpiApps(context: Context): Set<UpiAppTarget> {
        val pm = context.packageManager
        val installed = mutableSetOf<UpiAppTarget>()
        for (target in UpiAppTarget.entries) {
            val pkg = target.packageName ?: continue
            val isPresent = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(pkg, 0)
                }
                true
            }.getOrDefault(false)
            if (isPresent) installed.add(target)
        }
        return installed
    }

    fun launchUpiApp(
        context: Context,
        upiUri: Uri,
        target: UpiAppTarget,
        chooserTitle: String
    ): UpiLaunchResult {
        val pkg = target.packageName
        if (pkg != null) {
            val directIntent = Intent(Intent.ACTION_VIEW, upiUri).apply {
                setPackage(pkg)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(directIntent)
                return UpiLaunchResult.Launched
            } catch (_: ActivityNotFoundException) {
                // Fall through to generic chooser
            }
        }

        val genericIntent = Intent(Intent.ACTION_VIEW, upiUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val resolveInfo = context.packageManager.queryIntentActivities(genericIntent, 0)
        if (resolveInfo.isEmpty()) {
            return UpiLaunchResult.NoUpiAppFound
        }
        return try {
            val chooser = Intent.createChooser(genericIntent, chooserTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            if (pkg != null) UpiLaunchResult.FallbackChooserOpened else UpiLaunchResult.Launched
        } catch (_: ActivityNotFoundException) {
            UpiLaunchResult.NoUpiAppFound
        }
    }

    suspend fun renderShareableCard(
        context: Context,
        qrBitmap: Bitmap,
        config: DonationConfig,
        selectedAmountInr: Int?,
        includeAmount: Boolean
    ): Result<File> = withContext(Dispatchers.Default) {
        runCatching {
            val width = 1080
            val height = 1480
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            // Warm ivory background
            canvas.drawColor(Color.parseColor("#FBF7F2"))

            val paint = Paint(Paint.ANTI_ALIAS_FLAG)

            // Top deep peacock-teal banner band
            paint.color = Color.parseColor("#0F4C4C")
            canvas.drawRect(0f, 0f, width.toFloat(), 260f, paint)

            // Saffron marigold accent stripe
            paint.color = Color.parseColor("#D9820B")
            canvas.drawRect(0f, 250f, width.toFloat(), 268f, paint)

            // Title text in header
            val headerTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 56f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(
                config.campaignTitle.ifBlank { "Nourish & Support India" },
                width / 2f,
                130f,
                headerTitlePaint
            )

            val headerSubPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#D2ECEA")
                textSize = 30f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(
                "Scan with any UPI app to donate directly",
                width / 2f,
                195f,
                headerSubPaint
            )

            // Elevated white QR card
            val cardRect = RectF(96f, 326f, width - 96f, 1270f)
            paint.color = Color.parseColor("#18000000")
            canvas.drawRoundRect(
                RectF(cardRect.left, cardRect.top + 8f, cardRect.right, cardRect.bottom + 8f),
                44f, 44f, paint
            )
            paint.color = Color.WHITE
            canvas.drawRoundRect(cardRect, 44f, 44f, paint)

            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 3f
            paint.color = Color.parseColor("#E8DDD2")
            canvas.drawRoundRect(cardRect, 44f, 44f, paint)
            paint.style = Paint.Style.FILL

            // Draw QR image cleanly inside white card preserving aspect ratio
            val qrBoxSize = 680
            val qrLeft = (width - qrBoxSize) / 2
            val qrTop = 390
            val srcRatio = qrBitmap.width.toFloat() / qrBitmap.height.toFloat().coerceAtLeast(1f)
            val dstRect = if (srcRatio >= 1f) {
                val drawH = (qrBoxSize / srcRatio).toInt()
                val topOffset = qrTop + (qrBoxSize - drawH) / 2
                Rect(qrLeft, topOffset, qrLeft + qrBoxSize, topOffset + drawH)
            } else {
                val drawW = (qrBoxSize * srcRatio).toInt()
                val leftOffset = qrLeft + (qrBoxSize - drawW) / 2
                Rect(leftOffset, qrTop, leftOffset + drawW, qrTop + qrBoxSize)
            }
            canvas.drawBitmap(qrBitmap, null, dstRect, Paint(Paint.FILTER_BITMAP_FLAG))

            // Payee Name
            val payeePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#281F1A")
                textSize = 44f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val displayPayee = config.payeeName.ifBlank { "Community Donation" }
            canvas.drawText(displayPayee, width / 2f, 1140f, payeePaint)

            // UPI ID
            if (config.upiId.isNotBlank()) {
                val upiPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#0F4C4C")
                    textSize = 32f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText("UPI: ${config.upiId}", width / 2f, 1196f, upiPaint)
            }

            // Optional amount pill
            if (includeAmount && selectedAmountInr != null && selectedAmountInr > 0) {
                val pillRect = RectF(width / 2f - 180f, 1314f, width / 2f + 180f, 1384f)
                paint.color = Color.parseColor("#C2571A")
                canvas.drawRoundRect(pillRect, 35f, 35f, paint)
                val pillText = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    textSize = 34f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText(formatInr(selectedAmountInr), width / 2f, 1361f, pillText)
            } else {
                val footerNotePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#6B5D54")
                    textSize = 28f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                }
                val noteText = "GPay  •  PhonePe  •  Paytm  •  BHIM  •  Any UPI App"
                val noteLayout = StaticLayout.Builder.obtain(
                    noteText, 0, noteText.length, footerNotePaint, width - 160
                ).setAlignment(Layout.Alignment.ALIGN_CENTER).build()
                canvas.save()
                canvas.translate(80f, 1326f)
                noteLayout.draw(canvas)
                canvas.restore()
            }

            val subFooterPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#8A7B70")
                textSize = 24f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("Shared via Seva QR • Supporting India", width / 2f, 1435f, subFooterPaint)

            val cacheFolder = File(context.cacheDir, "shared_qr").apply { mkdirs() }
            val outFile = File(cacheFolder, "seva_donation_qr.png")
            FileOutputStream(outFile).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }
            bitmap.recycle()
            outFile
        }
    }

    fun shareImageFile(context: Context, file: File, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "Support families in need across India — scan this UPI QR code to donate directly.")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
