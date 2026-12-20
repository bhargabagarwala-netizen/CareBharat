package com.example.model

import android.graphics.Bitmap
import androidx.annotation.StringRes
import com.example.R

enum class QrDisplayMode {
    UPI_GENERATED,
    CUSTOM_IMAGE
}

data class DonationConfig(
    val mode: QrDisplayMode = QrDisplayMode.UPI_GENERATED,
    val payeeName: String = DEFAULT_PAYEE_NAME,
    val upiId: String = DEFAULT_UPI_ID,
    val campaignTitle: String = DEFAULT_CAMPAIGN_TITLE,
    val donationNote: String = DEFAULT_DONATION_NOTE,
    val customImagePath: String? = null,
    val embedAmountInQr: Boolean = false
) {
    companion object {
        const val DEFAULT_UPI_ID = "9365677731@fam"
        const val DEFAULT_PAYEE_NAME = "Bhargab Agarwala"
        const val DEFAULT_CAMPAIGN_TITLE = "Nourish & Support India"
        const val DEFAULT_DONATION_NOTE = "Donation for community support in India"
    }
    val hasValidUpi: Boolean
        get() = upiId.isNotBlank() && upiId.contains("@") && upiId.indexOf("@") in 1 until (upiId.length - 1)

    val isConfigured: Boolean
        get() = when (mode) {
            QrDisplayMode.UPI_GENERATED -> hasValidUpi && payeeName.isNotBlank()
            QrDisplayMode.CUSTOM_IMAGE -> !customImagePath.isNullOrBlank()
        }
}

data class DonationTier(
    val amountInr: Int,
    @StringRes val impactLabelRes: Int
)

val DEFAULT_DONATION_TIERS = listOf(
    DonationTier(101, R.string.tier_1_impact),
    DonationTier(501, R.string.tier_2_impact),
    DonationTier(1101, R.string.tier_3_impact),
    DonationTier(2501, R.string.tier_4_impact)
)

enum class UpiAppTarget(
    val packageName: String?,
    @StringRes val labelRes: Int
) {
    GOOGLE_PAY("com.google.android.apps.nbu.paisa.user", R.string.upi_gpay),
    PHONE_PE("com.phonepe.app", R.string.upi_phonepe),
    PAYTM("net.one97.paytm", R.string.upi_paytm),
    BHIM("in.org.npci.upiapp", R.string.upi_bhim),
    ANY_UPI(null, R.string.upi_more)
}

data class DonationUiState(
    val isLoading: Boolean = true,
    val config: DonationConfig = DonationConfig(),
    val selectedAmountInr: Int? = null,
    val qrBitmap: Bitmap? = null,
    val customQrBitmap: Bitmap? = null,
    val isFullscreenQrOpen: Boolean = false,
    val isEditSheetOpen: Boolean = false,
    val isCustomAmountDialogOpen: Boolean = false,
    val installedUpiApps: Set<UpiAppTarget> = emptySet(),
    val isSharing: Boolean = false
) {
    val activeDisplayBitmap: Bitmap?
        get() = if (config.mode == QrDisplayMode.CUSTOM_IMAGE && customQrBitmap != null) {
            customQrBitmap
        } else {
            qrBitmap
        }
}
