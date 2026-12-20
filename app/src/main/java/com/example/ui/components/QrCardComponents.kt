package com.example.ui.components

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.DEFAULT_DONATION_TIERS
import com.example.model.DonationConfig
import com.example.model.DonationTier
import com.example.model.QrDisplayMode
import com.example.ui.theme.CrispWhite
import com.example.util.QrAndUpiHelper

@Composable
fun DonationQrCard(
    config: DonationConfig,
    qrBitmap: android.graphics.Bitmap?,
    selectedAmountInr: Int?,
    isSharing: Boolean,
    onCopyUpi: () -> Unit,
    onShareCard: () -> Unit,
    onOpenFullscreen: () -> Unit,
    onOpenEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 4.dp,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Status / Setup Banner Pill
            if (!config.isConfigured) {
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(role = Role.Button, onClick = onOpenEdit)
                        .testTag("demo_setup_pill"),
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = stringResource(R.string.demo_preview_badge),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            } else if (config.embedAmountInQr && selectedAmountInr != null && selectedAmountInr > 0 && config.mode == QrDisplayMode.UPI_GENERATED) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "Donate ${QrAndUpiHelper.formatInr(selectedAmountInr)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            } else {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = stringResource(R.string.trust_badge_direct),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Always pure crisp white quiet zone for reliable camera scanning (even in dark theme!)
            val accentColor = MaterialTheme.colorScheme.primary
            val cornerColor = MaterialTheme.colorScheme.secondary
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(CrispWhite)
                    .clickable(role = Role.Button, onClick = onOpenFullscreen)
                    .padding(14.dp)
                    .testTag("qr_code_box"),
                contentAlignment = Alignment.Center
            ) {
                // Decorative refined viewfinder corners
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cornerLen = 22.dp.toPx()
                    val strokeW = 3.dp.toPx()
                    val c = if (config.isConfigured) cornerColor else accentColor
                    // Top-Left
                    drawLine(c, Offset(0f, 0f), Offset(cornerLen, 0f), strokeW, StrokeCap.Round)
                    drawLine(c, Offset(0f, 0f), Offset(0f, cornerLen), strokeW, StrokeCap.Round)
                    // Top-Right
                    drawLine(c, Offset(size.width, 0f), Offset(size.width - cornerLen, 0f), strokeW, StrokeCap.Round)
                    drawLine(c, Offset(size.width, 0f), Offset(size.width, cornerLen), strokeW, StrokeCap.Round)
                    // Bottom-Left
                    drawLine(c, Offset(0f, size.height), Offset(cornerLen, size.height), strokeW, StrokeCap.Round)
                    drawLine(c, Offset(0f, size.height), Offset(0f, size.height - cornerLen), strokeW, StrokeCap.Round)
                    // Bottom-Right
                    drawLine(c, Offset(size.width, size.height), Offset(size.width - cornerLen, size.height), strokeW, StrokeCap.Round)
                    drawLine(c, Offset(size.width, size.height), Offset(size.width, size.height - cornerLen), strokeW, StrokeCap.Round)
                }

                if (qrBitmap != null) {
                    val imageBitmap = remember(qrBitmap) { qrBitmap.asImageBitmap() }
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = stringResource(
                            if (config.mode == QrDisplayMode.CUSTOM_IMAGE) R.string.cd_uploaded_qr else R.string.cd_qr_code
                        ),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.secondary,
                        strokeWidth = 3.dp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Payee Name
            Text(
                text = config.payeeName.ifBlank { stringResource(R.string.campaign_default_title) },
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (config.upiId.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(role = Role.Button, onClick = onCopyUpi)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = config.upiId,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(R.string.cd_copy_upi_id),
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = config.donationNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(12.dp))

            // Secondary Quick Action Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickActionChip(
                    icon = Icons.Rounded.ContentCopy,
                    label = stringResource(R.string.action_copy_upi),
                    onClick = onCopyUpi,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("copy_upi_button")
                )
                QuickActionChip(
                    icon = Icons.Rounded.Share,
                    label = stringResource(R.string.action_share_card),
                    isLoading = isSharing,
                    onClick = onShareCard,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("share_qr_button")
                )
                QuickActionChip(
                    icon = Icons.Rounded.Fullscreen,
                    label = stringResource(R.string.action_fullscreen_qr),
                    onClick = onOpenFullscreen,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("fullscreen_qr_button")
                )
            }
        }
    }
}

@Composable
private fun QuickActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isLoading: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = !isLoading, role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.secondary
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun DonationAmountSection(
    selectedAmountInr: Int?,
    embedAmountInQr: Boolean,
    showEmbedToggle: Boolean,
    onSelectAmount: (Int?) -> Unit,
    onOpenCustomAmount: () -> Unit,
    onToggleEmbed: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val presetAmounts = remember { DEFAULT_DONATION_TIERS.map { it.amountInr } }
    val isCustomSelected = selectedAmountInr != null && selectedAmountInr !in presetAmounts

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Text(
                text = stringResource(R.string.impact_section_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.impact_section_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 2x2 Grid of tactile donation tiers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TierCard(
                    tier = DEFAULT_DONATION_TIERS[0],
                    icon = Icons.Rounded.Restaurant,
                    selected = selectedAmountInr == DEFAULT_DONATION_TIERS[0].amountInr,
                    onClick = { onSelectAmount(DEFAULT_DONATION_TIERS[0].amountInr) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tier_101")
                )
                TierCard(
                    tier = DEFAULT_DONATION_TIERS[1],
                    icon = Icons.Rounded.VolunteerActivism,
                    selected = selectedAmountInr == DEFAULT_DONATION_TIERS[1].amountInr,
                    onClick = { onSelectAmount(DEFAULT_DONATION_TIERS[1].amountInr) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tier_501")
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TierCard(
                    tier = DEFAULT_DONATION_TIERS[2],
                    icon = Icons.Rounded.MenuBook,
                    selected = selectedAmountInr == DEFAULT_DONATION_TIERS[2].amountInr,
                    onClick = { onSelectAmount(DEFAULT_DONATION_TIERS[2].amountInr) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tier_1101")
                )
                TierCard(
                    tier = DEFAULT_DONATION_TIERS[3],
                    icon = Icons.Rounded.WaterDrop,
                    selected = selectedAmountInr == DEFAULT_DONATION_TIERS[3].amountInr,
                    onClick = { onSelectAmount(DEFAULT_DONATION_TIERS[3].amountInr) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tier_2501")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Custom + Any Amount pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenCustomAmount,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("custom_amount_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isCustomSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Text(
                        text = if (isCustomSelected && selectedAmountInr != null) {
                            QrAndUpiHelper.formatInr(selectedAmountInr)
                        } else {
                            stringResource(R.string.label_custom_amount)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isCustomSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }

                OutlinedButton(
                    onClick = { onSelectAmount(null) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("open_amount_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        if (selectedAmountInr == null) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Text(
                        text = stringResource(R.string.label_open_amount),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selectedAmountInr == null) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            AnimatedVisibility(visible = showEmbedToggle) {
                Column {
                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = stringResource(R.string.toggle_embed_amount),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.toggle_embed_amount_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = embedAmountInQr,
                            onCheckedChange = onToggleEmbed,
                            modifier = Modifier.testTag("embed_amount_switch")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TierCard(
    tier: DonationTier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "tier_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.outlineVariant
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "tier_border"
    )

    Surface(
        modifier = modifier
            .heightIn(min = 68.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Column {
                Text(
                    text = QrAndUpiHelper.formatInr(tier.amountInr),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(tier.impactLabelRes),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun FullscreenQrOverlay(
    config: DonationConfig,
    qrBitmap: android.graphics.Bitmap?,
    selectedAmountInr: Int?,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    // Boost screen brightness temporarily for effortless outdoor scanning
    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        val originalBrightness = window?.attributes?.screenBrightness
            ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        window?.let {
            val params = it.attributes
            params.screenBrightness = 1.0f
            it.attributes = params
        }
        onDispose {
            window?.let {
                val params = it.attributes
                params.screenBrightness = originalBrightness
                it.attributes = params
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BackHandler(onBack = onDismiss)
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = CrispWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BrightnessHigh,
                            contentDescription = null,
                            tint = Color(0xFFD9820B),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.label_brightness_hint),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF5D4D42)
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_fullscreen_qr_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close_fullscreen),
                            tint = Color(0xFF281F1A)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = config.payeeName.ifBlank { config.campaignTitle },
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFF281F1A),
                        textAlign = TextAlign.Center
                    )
                    if (config.upiId.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = config.upiId,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFF0F4C4C),
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))

                    if (qrBitmap != null) {
                        val imageBitmap = remember(qrBitmap) { qrBitmap.asImageBitmap() }
                        Image(
                            bitmap = imageBitmap,
                            contentDescription = stringResource(R.string.cd_qr_code),
                            modifier = Modifier
                                .fillMaxWidth(0.92f)
                                .aspectRatio(1f),
                            contentScale = ContentScale.Fit
                        )
                    }

                    if (config.embedAmountInQr && selectedAmountInr != null && selectedAmountInr > 0 && config.mode == QrDisplayMode.UPI_GENERATED) {
                        Spacer(modifier = Modifier.height(20.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFC2571A)
                        ) {
                            Text(
                                text = QrAndUpiHelper.formatInr(selectedAmountInr),
                                style = MaterialTheme.typography.headlineSmall,
                                color = CrispWhite,
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(text = stringResource(R.string.action_close))
                }
            }
        }
    }
}

@Composable
fun CustomAmountDialog(
    initialAmount: Int?,
    onDismiss: () -> Unit,
    onApply: (Int) -> Unit
) {
    var inputText by remember(initialAmount) {
        mutableStateOf(initialAmount?.toString() ?: "")
    }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.custom_amount_dialog_title),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { value ->
                        if (value.all { it.isDigit() } && value.length <= 6) {
                            inputText = value
                            showError = false
                        }
                    },
                    label = { Text(stringResource(R.string.custom_amount_hint)) },
                    prefix = { Text("₹ ") },
                    singleLine = true,
                    isError = showError,
                    supportingText = if (showError) {
                        { Text(stringResource(R.string.custom_amount_error)) }
                    } else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_amount_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = inputText.toIntOrNull()
                    if (amount != null && amount in 1..100000) {
                        onApply(amount)
                    } else {
                        showError = true
                    }
                },
                modifier = Modifier.testTag("custom_amount_apply_button")
            ) {
                Text(stringResource(R.string.custom_amount_apply))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}
