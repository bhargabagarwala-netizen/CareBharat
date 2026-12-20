package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.QrDisplayMode
import com.example.ui.components.CustomAmountDialog
import com.example.ui.components.DirectUpiPaymentSection
import com.example.ui.components.DonationAmountSection
import com.example.ui.components.DonationQrCard
import com.example.ui.components.EditQrSheet
import com.example.ui.components.FullscreenQrOverlay
import kotlinx.coroutines.flow.collectLatest

@Composable
fun DonationScreen(
    viewModel: DonationViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collectLatest { message ->
            when (message) {
                is UiMessage.FromRes -> {
                    snackbarHostState.showSnackbar(context.getString(message.resId))
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.navigationBarsPadding()
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isExpanded = maxWidth >= 700.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Warm Editorial Banner Header (immediately dignified & welcoming)
                EditorialHeroHeader(
                    campaignTitle = uiState.config.campaignTitle,
                    onEditClick = viewModel::openEditSheet,
                    modifier = Modifier.fillMaxWidth()
                )

                val contentMaxWidth = if (isExpanded) 1040.dp else 560.dp

                if (isExpanded) {
                    // Two-pane layout on tablets / foldables: QR anchored on left, UPI Links & Amount Tiers on right
                    Row(
                        modifier = Modifier
                            .widthIn(max = contentMaxWidth)
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .padding(top = 4.dp, bottom = 32.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            DonationQrCard(
                                config = uiState.config,
                                qrBitmap = uiState.activeDisplayBitmap,
                                selectedAmountInr = uiState.selectedAmountInr,
                                isSharing = uiState.isSharing,
                                onCopyUpi = { viewModel.copyUpiId(context) },
                                onShareCard = { viewModel.shareDonationCard(context) },
                                onOpenFullscreen = viewModel::openFullscreenQr,
                                onOpenEdit = viewModel::openEditSheet
                            )
                            VerifiedSafetyNote()
                        }

                        Column(
                            modifier = Modifier.weight(1.05f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            DirectUpiPaymentSection(
                                selectedAmountInr = uiState.selectedAmountInr,
                                embedAmountInQr = uiState.config.embedAmountInQr,
                                hasValidUpi = uiState.config.hasValidUpi,
                                installedApps = uiState.installedUpiApps,
                                onSelectApp = { target ->
                                    viewModel.launchUpiPayment(context, target)
                                }
                            )
                            DonationAmountSection(
                                selectedAmountInr = uiState.selectedAmountInr,
                                embedAmountInQr = uiState.config.embedAmountInQr,
                                showEmbedToggle = uiState.config.mode == QrDisplayMode.UPI_GENERATED,
                                onSelectAmount = viewModel::selectAmount,
                                onOpenCustomAmount = viewModel::openCustomAmountDialog,
                                onToggleEmbed = viewModel::toggleEmbedAmount
                            )
                        }
                    }
                } else {
                    // Phone layout: QR card immediately visible on launch + Direct UPI App buttons directly below
                    Column(
                        modifier = Modifier
                            .widthIn(max = contentMaxWidth)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 32.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        DonationQrCard(
                            config = uiState.config,
                            qrBitmap = uiState.activeDisplayBitmap,
                            selectedAmountInr = uiState.selectedAmountInr,
                            isSharing = uiState.isSharing,
                            onCopyUpi = { viewModel.copyUpiId(context) },
                            onShareCard = { viewModel.shareDonationCard(context) },
                            onOpenFullscreen = viewModel::openFullscreenQr,
                            onOpenEdit = viewModel::openEditSheet
                        )

                        DirectUpiPaymentSection(
                            selectedAmountInr = uiState.selectedAmountInr,
                            embedAmountInQr = uiState.config.embedAmountInQr,
                            hasValidUpi = uiState.config.hasValidUpi,
                            installedApps = uiState.installedUpiApps,
                            onSelectApp = { target ->
                                viewModel.launchUpiPayment(context, target)
                            }
                        )

                        DonationAmountSection(
                            selectedAmountInr = uiState.selectedAmountInr,
                            embedAmountInQr = uiState.config.embedAmountInQr,
                            showEmbedToggle = uiState.config.mode == QrDisplayMode.UPI_GENERATED,
                            onSelectAmount = viewModel::selectAmount,
                            onOpenCustomAmount = viewModel::openCustomAmountDialog,
                            onToggleEmbed = viewModel::toggleEmbedAmount
                        )

                        VerifiedSafetyNote()
                    }
                }
            }
        }
    }

    if (uiState.isFullscreenQrOpen) {
        FullscreenQrOverlay(
            config = uiState.config,
            qrBitmap = uiState.activeDisplayBitmap,
            selectedAmountInr = uiState.selectedAmountInr,
            onDismiss = viewModel::closeFullscreenQr
        )
    }

    if (uiState.isEditSheetOpen) {
        EditQrSheet(
            currentConfig = uiState.config,
            onDismiss = viewModel::closeEditSheet,
            onImportImage = viewModel::importQrImage,
            onClearCustomImage = viewModel::clearCustomImage,
            onSave = viewModel::saveConfig
        )
    }

    if (uiState.isCustomAmountDialogOpen) {
        CustomAmountDialog(
            initialAmount = uiState.selectedAmountInr,
            onDismiss = viewModel::closeCustomAmountDialog,
            onApply = { amount ->
                viewModel.selectAmount(amount)
                viewModel.closeCustomAmountDialog()
            }
        )
    }
}

@Composable
private fun EditorialHeroHeader(
    campaignTitle: String,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .clip(RoundedCornerShape(24.dp))
    ) {
        // Generated warm editorial artwork banner
        Image(
            painter = painterResource(id = R.drawable.img_cause_banner_1797771159178),
            contentDescription = stringResource(R.string.cd_cause_banner),
            modifier = Modifier
                .fillMaxWidth()
                .height(106.dp),
            contentScale = ContentScale.Crop
        )

        // Subtle warm gradient scrim so text stays effortlessly crisp
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(106.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xD80F4C4C),
                            Color(0xBA0F4C4C),
                            Color(0x880F4C4C)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(106.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VolunteerActivism,
                        contentDescription = null,
                        tint = Color(0xFFFFD380),
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = stringResource(R.string.trust_badge_india),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFFE7BA)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = campaignTitle.ifBlank { stringResource(R.string.campaign_default_title) },
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.campaign_default_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFE0F2F1),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                shape = CircleShape,
                color = Color(0x38FFFFFF)
            ) {
                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier.testTag("edit_qr_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = stringResource(R.string.cd_edit_qr),
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun VerifiedSafetyNote() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.VerifiedUser,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = stringResource(R.string.label_verified_notice),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
