package com.example.ui

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.DonationRepository
import com.example.model.DonationConfig
import com.example.model.DonationUiState
import com.example.model.QrDisplayMode
import com.example.model.UpiAppTarget
import com.example.util.QrAndUpiHelper
import com.example.util.UpiLaunchResult
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface UiMessage {
    data class FromRes(@StringRes val resId: Int) : UiMessage
}

class DonationViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DonationRepository(application.applicationContext)
    private val _uiState = MutableStateFlow(DonationUiState())
    val uiState: StateFlow<DonationUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<UiMessage>(extraBufferCapacity = 4)
    val messages: SharedFlow<UiMessage> = _messages.asSharedFlow()

    private var lastLoadedImagePath: String? = null

    init {
        refreshInstalledUpiApps()
        observeConfig()
    }

    fun refreshInstalledUpiApps() {
        val installed = QrAndUpiHelper.getInstalledUpiApps(getApplication())
        _uiState.update { it.copy(installedUpiApps = installed) }
    }

    private fun observeConfig() {
        viewModelScope.launch {
            repository.configFlow.collectLatest { config ->
                val customBitmap = if (config.customImagePath != lastLoadedImagePath) {
                    lastLoadedImagePath = config.customImagePath
                    repository.loadCustomQrBitmap(config.customImagePath)
                } else {
                    _uiState.value.customQrBitmap
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        config = config,
                        customQrBitmap = customBitmap
                    )
                }
                regenerateQrBitmap(config, _uiState.value.selectedAmountInr)
            }
        }
    }

    private fun regenerateQrBitmap(config: DonationConfig, amountInr: Int?) {
        viewModelScope.launch {
            val qrPayload = if (config.hasValidUpi) {
                QrAndUpiHelper.buildUpiUri(
                    upiId = config.upiId,
                    payeeName = config.payeeName,
                    note = config.donationNote,
                    amountInr = amountInr,
                    includeAmount = config.embedAmountInQr
                ).toString()
            } else {
                // Safe non-payment preview QR before user configures their own UPI ID
                "Seva QR Preview: Open the app and tap 'Set Up My QR' to add your real UPI ID or upload your donation QR image."
            }
            val generated = QrAndUpiHelper.generateQrBitmap(qrPayload, sizePx = 960)
            _uiState.update { it.copy(qrBitmap = generated) }
        }
    }

    fun selectAmount(amountInr: Int?) {
        _uiState.update { it.copy(selectedAmountInr = amountInr) }
        regenerateQrBitmap(_uiState.value.config, amountInr)
    }

    fun toggleEmbedAmount(embed: Boolean) {
        val updatedConfig = _uiState.value.config.copy(embedAmountInQr = embed)
        _uiState.update { it.copy(config = updatedConfig) }
        regenerateQrBitmap(updatedConfig, _uiState.value.selectedAmountInr)
        viewModelScope.launch {
            repository.setEmbedAmount(embed)
        }
    }

    fun openEditSheet() {
        _uiState.update { it.copy(isEditSheetOpen = true) }
    }

    fun closeEditSheet() {
        _uiState.update { it.copy(isEditSheetOpen = false) }
    }

    fun openFullscreenQr() {
        _uiState.update { it.copy(isFullscreenQrOpen = true) }
    }

    fun closeFullscreenQr() {
        _uiState.update { it.copy(isFullscreenQrOpen = false) }
    }

    fun openCustomAmountDialog() {
        _uiState.update { it.copy(isCustomAmountDialogOpen = true) }
    }

    fun closeCustomAmountDialog() {
        _uiState.update { it.copy(isCustomAmountDialogOpen = false) }
    }

    fun saveConfig(
        mode: QrDisplayMode,
        payeeName: String,
        upiId: String,
        campaignTitle: String,
        donationNote: String,
        customImagePath: String?
    ) {
        viewModelScope.launch {
            val current = _uiState.value.config
            val newConfig = current.copy(
                mode = mode,
                payeeName = payeeName.trim(),
                upiId = upiId.trim(),
                campaignTitle = campaignTitle.trim().ifBlank { "Nourish & Support India" },
                donationNote = donationNote.trim().ifBlank { "Donation for community support in India" },
                customImagePath = customImagePath
            )
            repository.saveConfig(newConfig)
            _uiState.update { it.copy(isEditSheetOpen = false) }
            _messages.emit(UiMessage.FromRes(R.string.msg_saved_qr))
        }
    }

    suspend fun importQrImage(uri: Uri): String? {
        val result = repository.importQrImage(uri)
        return result.fold(
            onSuccess = { path ->
                lastLoadedImagePath = null // Force reload next collect
                path
            },
            onFailure = {
                _messages.emit(UiMessage.FromRes(R.string.msg_image_load_failed))
                null
            }
        )
    }

    fun clearCustomImage() {
        viewModelScope.launch {
            repository.clearCustomQrImage()
            lastLoadedImagePath = null
            _uiState.update { it.copy(customQrBitmap = null) }
        }
    }

    fun copyUpiId(context: Context) {
        val upiId = _uiState.value.config.upiId
        if (upiId.isBlank()) {
            _messages.tryEmit(UiMessage.FromRes(R.string.msg_setup_first_upi))
            openEditSheet()
            return
        }
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("UPI ID", upiId))
        _messages.tryEmit(UiMessage.FromRes(R.string.msg_upi_copied))
    }

    fun launchUpiPayment(context: Context, target: UpiAppTarget) {
        val state = _uiState.value
        val config = state.config
        if (!config.hasValidUpi) {
            _messages.tryEmit(UiMessage.FromRes(R.string.msg_setup_first_upi))
            openEditSheet()
            return
        }
        val upiUri = QrAndUpiHelper.buildUpiUri(
            upiId = config.upiId,
            payeeName = config.payeeName,
            note = config.donationNote,
            amountInr = state.selectedAmountInr,
            includeAmount = config.embedAmountInQr
        )
        val result = QrAndUpiHelper.launchUpiApp(
            context = context,
            upiUri = upiUri,
            target = target,
            chooserTitle = context.getString(R.string.upi_chooser_title)
        )
        when (result) {
            UpiLaunchResult.Launched -> Unit
            UpiLaunchResult.FallbackChooserOpened -> {
                _messages.tryEmit(UiMessage.FromRes(R.string.msg_app_fallback_chooser))
            }
            UpiLaunchResult.NoUpiAppFound -> {
                _messages.tryEmit(UiMessage.FromRes(R.string.msg_no_upi_app))
            }
        }
    }

    fun shareDonationCard(context: Context) {
        val state = _uiState.value
        val bitmap = state.activeDisplayBitmap ?: return
        if (state.isSharing) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSharing = true) }
            val result = QrAndUpiHelper.renderShareableCard(
                context = context,
                qrBitmap = bitmap,
                config = state.config,
                selectedAmountInr = state.selectedAmountInr,
                includeAmount = state.config.embedAmountInQr
            )
            _uiState.update { it.copy(isSharing = false) }
            result.fold(
                onSuccess = { file ->
                    runCatching {
                        QrAndUpiHelper.shareImageFile(
                            context = context,
                            file = file,
                            chooserTitle = context.getString(R.string.share_chooser_title)
                        )
                    }.onFailure {
                        _messages.emit(UiMessage.FromRes(R.string.msg_share_failed))
                    }
                },
                onFailure = {
                    _messages.emit(UiMessage.FromRes(R.string.msg_share_failed))
                }
            )
        }
    }
}
