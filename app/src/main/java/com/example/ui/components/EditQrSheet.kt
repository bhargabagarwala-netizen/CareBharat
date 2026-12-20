package com.example.ui.components

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DonationConfig
import com.example.model.QrDisplayMode
import com.example.ui.theme.CrispWhite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditQrSheet(
    currentConfig: DonationConfig,
    onDismiss: () -> Unit,
    onImportImage: suspend (android.net.Uri) -> String?,
    onClearCustomImage: () -> Unit,
    onSave: (
        mode: QrDisplayMode,
        payeeName: String,
        upiId: String,
        campaignTitle: String,
        donationNote: String,
        customImagePath: String?
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    var selectedMode by remember(currentConfig) { mutableStateOf(currentConfig.mode) }
    var payeeName by remember(currentConfig) { mutableStateOf(currentConfig.payeeName) }
    var upiId by remember(currentConfig) { mutableStateOf(currentConfig.upiId) }
    var campaignTitle by remember(currentConfig) { mutableStateOf(currentConfig.campaignTitle) }
    var donationNote by remember(currentConfig) { mutableStateOf(currentConfig.donationNote) }
    var customImagePath by remember(currentConfig) { mutableStateOf(currentConfig.customImagePath) }
    var previewBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }

    var nameError by remember { mutableStateOf(false) }
    var upiError by remember { mutableStateOf(false) }
    var imageError by remember { mutableStateOf(false) }

    LaunchedEffect(customImagePath) {
        previewBitmap = withContext(Dispatchers.IO) {
            customImagePath?.takeIf { File(it).exists() }?.let {
                runCatching { BitmapFactory.decodeFile(it) }.getOrNull()
            }
        }
    }

    // Zero-permission Android Photo Picker (Google Play policy compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val savedPath = onImportImage(uri)
                if (savedPath != null) {
                    customImagePath = savedPath
                    imageError = false
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.setup_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.action_close)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Mode segmented toggle
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ModeSegmentButton(
                        icon = Icons.Rounded.QrCode2,
                        label = stringResource(R.string.setup_mode_upi),
                        selected = selectedMode == QrDisplayMode.UPI_GENERATED,
                        onClick = { selectedMode = QrDisplayMode.UPI_GENERATED },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mode_upi_tab")
                    )
                    ModeSegmentButton(
                        icon = Icons.Rounded.AddPhotoAlternate,
                        label = stringResource(R.string.setup_mode_image),
                        selected = selectedMode == QrDisplayMode.CUSTOM_IMAGE,
                        onClick = { selectedMode = QrDisplayMode.CUSTOM_IMAGE },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mode_image_tab")
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            if (selectedMode == QrDisplayMode.CUSTOM_IMAGE) {
                // Upload QR Image Preview Card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (previewBitmap != null) CrispWhite else MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(
                        1.dp,
                        if (imageError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (previewBitmap != null) {
                            val bmp = remember(previewBitmap) { previewBitmap!!.asImageBitmap() }
                            Image(
                                bitmap = bmp,
                                contentDescription = stringResource(R.string.cd_uploaded_qr),
                                modifier = Modifier
                                    .size(180.dp)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Fit
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.AddPhotoAlternate,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.action_upload_qr),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (imageError) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.setup_error_image_required),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("pick_qr_image_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = stringResource(
                                if (customImagePath != null) R.string.action_replace_qr else R.string.action_upload_qr
                            )
                        )
                    }
                    if (customImagePath != null) {
                        IconButton(
                            onClick = {
                                customImagePath = null
                                previewBitmap = null
                                onClearCustomImage()
                            },
                            modifier = Modifier.testTag("remove_qr_image_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.action_remove_qr),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }

            OutlinedTextField(
                value = payeeName,
                onValueChange = {
                    payeeName = it
                    nameError = false
                },
                label = { Text(stringResource(R.string.setup_payee_label)) },
                singleLine = true,
                isError = nameError,
                supportingText = if (nameError) {
                    { Text(stringResource(R.string.setup_error_name_required)) }
                } else null,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_payee_name")
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = upiId,
                onValueChange = {
                    upiId = it.trim()
                    upiError = false
                },
                label = {
                    Text(
                        stringResource(
                            if (selectedMode == QrDisplayMode.UPI_GENERATED) {
                                R.string.setup_upi_id_label
                            } else {
                                R.string.setup_optional_upi_label
                            }
                        )
                    )
                },
                singleLine = true,
                isError = upiError,
                supportingText = if (upiError) {
                    { Text(stringResource(R.string.setup_error_upi_invalid)) }
                } else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_upi_id")
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = campaignTitle,
                onValueChange = { campaignTitle = it },
                label = { Text(stringResource(R.string.setup_campaign_title_label)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_campaign_title")
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = donationNote,
                onValueChange = { donationNote = it },
                label = { Text(stringResource(R.string.setup_note_label)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_donation_note")
            )

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
                Button(
                    onClick = {
                        val trimmedName = payeeName.trim()
                        val trimmedUpi = upiId.trim()
                        val validUpi = trimmedUpi.contains("@") &&
                            trimmedUpi.indexOf("@") in 1 until (trimmedUpi.length - 1)

                        nameError = trimmedName.isEmpty()
                        upiError = when (selectedMode) {
                            QrDisplayMode.UPI_GENERATED -> !validUpi
                            QrDisplayMode.CUSTOM_IMAGE -> trimmedUpi.isNotEmpty() && !validUpi
                        }
                        imageError = selectedMode == QrDisplayMode.CUSTOM_IMAGE && customImagePath.isNullOrBlank()

                        if (!nameError && !upiError && !imageError) {
                            onSave(
                                selectedMode,
                                trimmedName,
                                trimmedUpi,
                                campaignTitle,
                                donationNote,
                                customImagePath
                            )
                        }
                    },
                    modifier = Modifier
                        .weight(1.5f)
                        .heightIn(min = 50.dp)
                        .testTag("save_qr_config_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(stringResource(R.string.action_save))
                }
            }
        }
    }
}

@Composable
private fun ModeSegmentButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(role = Role.Tab, onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
