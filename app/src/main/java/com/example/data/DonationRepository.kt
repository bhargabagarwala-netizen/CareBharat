package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.DonationConfig
import com.example.model.QrDisplayMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

private val Context.donationDataStore: DataStore<Preferences> by preferencesDataStore(name = "seva_qr_prefs")

class DonationRepository(private val context: Context) {

    private object Keys {
        val MODE = stringPreferencesKey("qr_mode")
        val PAYEE_NAME = stringPreferencesKey("payee_name")
        val UPI_ID = stringPreferencesKey("upi_id")
        val CAMPAIGN_TITLE = stringPreferencesKey("campaign_title")
        val DONATION_NOTE = stringPreferencesKey("donation_note")
        val CUSTOM_IMAGE_PATH = stringPreferencesKey("custom_image_path")
        val EMBED_AMOUNT = booleanPreferencesKey("embed_amount_in_qr")
    }

    private val qrStorageFile: File
        get() = File(context.filesDir, "custom_donation_qr.jpg")

    val configFlow: Flow<DonationConfig> = context.donationDataStore.data.map { prefs ->
        val modeRaw = prefs[Keys.MODE]
        val mode = runCatching { QrDisplayMode.valueOf(modeRaw ?: "") }.getOrDefault(QrDisplayMode.UPI_GENERATED)
        val savedPath = prefs[Keys.CUSTOM_IMAGE_PATH]
        val validPath = if (!savedPath.isNullOrBlank() && File(savedPath).exists()) savedPath else null

        DonationConfig(
            mode = mode,
            payeeName = prefs[Keys.PAYEE_NAME]?.ifBlank { DonationConfig.DEFAULT_PAYEE_NAME }
                ?: DonationConfig.DEFAULT_PAYEE_NAME,
            upiId = prefs[Keys.UPI_ID]?.ifBlank { DonationConfig.DEFAULT_UPI_ID }
                ?: DonationConfig.DEFAULT_UPI_ID,
            campaignTitle = prefs[Keys.CAMPAIGN_TITLE]?.ifBlank { DonationConfig.DEFAULT_CAMPAIGN_TITLE }
                ?: DonationConfig.DEFAULT_CAMPAIGN_TITLE,
            donationNote = prefs[Keys.DONATION_NOTE]?.ifBlank { DonationConfig.DEFAULT_DONATION_NOTE }
                ?: DonationConfig.DEFAULT_DONATION_NOTE,
            customImagePath = validPath,
            embedAmountInQr = prefs[Keys.EMBED_AMOUNT] ?: true
        )
    }

    suspend fun saveConfig(config: DonationConfig) {
        context.donationDataStore.edit { prefs ->
            prefs[Keys.MODE] = config.mode.name
            prefs[Keys.PAYEE_NAME] = config.payeeName.trim()
            prefs[Keys.UPI_ID] = config.upiId.trim()
            prefs[Keys.CAMPAIGN_TITLE] = config.campaignTitle.trim().ifBlank { "Nourish & Support India" }
            prefs[Keys.DONATION_NOTE] = config.donationNote.trim().ifBlank { "Donation for community support in India" }
            if (config.customImagePath != null) {
                prefs[Keys.CUSTOM_IMAGE_PATH] = config.customImagePath
            } else {
                prefs.remove(Keys.CUSTOM_IMAGE_PATH)
            }
            prefs[Keys.EMBED_AMOUNT] = config.embedAmountInQr
        }
    }

    suspend fun setEmbedAmount(embed: Boolean) {
        context.donationDataStore.edit { prefs ->
            prefs[Keys.EMBED_AMOUNT] = embed
        }
    }

    suspend fun importQrImage(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val decoded = resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: error("Unable to read image")

            // Scale down overly large photos while preserving crisp QR edges
            val maxDim = 1400
            val scaled = if (decoded.width > maxDim || decoded.height > maxDim) {
                val scale = maxDim.toFloat() / maxOf(decoded.width, decoded.height).toFloat()
                val targetW = (decoded.width * scale).toInt().coerceAtLeast(1)
                val targetH = (decoded.height * scale).toInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(decoded, targetW, targetH, true).also {
                    if (it != decoded) decoded.recycle()
                }
            } else {
                decoded
            }

            val dest = qrStorageFile
            FileOutputStream(dest).use { out ->
                scaled.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            scaled.recycle()
            dest.absolutePath
        }
    }

    suspend fun loadCustomQrBitmap(path: String?): Bitmap? = withContext(Dispatchers.IO) {
        if (path.isNullOrBlank()) return@withContext null
        val file = File(path)
        if (!file.exists()) return@withContext null
        runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
    }

    suspend fun clearCustomQrImage() = withContext(Dispatchers.IO) {
        if (qrStorageFile.exists()) {
            qrStorageFile.delete()
        }
    }
}
