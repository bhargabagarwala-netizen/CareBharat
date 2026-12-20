package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.UpiAppTarget
import com.example.ui.theme.BrandBhimGreen
import com.example.ui.theme.BrandBhimSaffron
import com.example.ui.theme.BrandGPayBlue
import com.example.ui.theme.BrandGPayGreen
import com.example.ui.theme.BrandGPayRed
import com.example.ui.theme.BrandGPayYellow
import com.example.ui.theme.BrandPaytmCyan
import com.example.ui.theme.BrandPaytmNavy
import com.example.ui.theme.BrandPhonePePurple
import com.example.ui.theme.CrispWhite
import com.example.util.QrAndUpiHelper

@Composable
fun DirectUpiPaymentSection(
    selectedAmountInr: Int?,
    embedAmountInQr: Boolean,
    hasValidUpi: Boolean,
    installedApps: Set<UpiAppTarget>,
    onSelectApp: (UpiAppTarget) -> Unit,
    modifier: Modifier = Modifier
) {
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.upi_section_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.upi_section_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Primary 2x2 grid for Google Pay, PhonePe, Paytm, BHIM
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                UpiAppButton(
                    target = UpiAppTarget.GOOGLE_PAY,
                    isInstalled = UpiAppTarget.GOOGLE_PAY in installedApps,
                    onClick = { onSelectApp(UpiAppTarget.GOOGLE_PAY) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("upi_button_gpay")
                )
                UpiAppButton(
                    target = UpiAppTarget.PHONE_PE,
                    isInstalled = UpiAppTarget.PHONE_PE in installedApps,
                    onClick = { onSelectApp(UpiAppTarget.PHONE_PE) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("upi_button_phonepe")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                UpiAppButton(
                    target = UpiAppTarget.PAYTM,
                    isInstalled = UpiAppTarget.PAYTM in installedApps,
                    onClick = { onSelectApp(UpiAppTarget.PAYTM) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("upi_button_paytm")
                )
                UpiAppButton(
                    target = UpiAppTarget.BHIM,
                    isInstalled = UpiAppTarget.BHIM in installedApps,
                    onClick = { onSelectApp(UpiAppTarget.BHIM) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("upi_button_bhim")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Full-width "Any other UPI app" chooser pill button
            val amountSuffix = if (embedAmountInQr && selectedAmountInr != null && selectedAmountInr > 0) {
                " • ${QrAndUpiHelper.formatInr(selectedAmountInr)}"
            } else {
                ""
            }
            val buttonLabel = if (hasValidUpi) {
                "${stringResource(R.string.upi_more)}$amountSuffix"
            } else {
                stringResource(R.string.action_set_up_qr)
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(role = Role.Button) {
                        onSelectApp(UpiAppTarget.ANY_UPI)
                    }
                    .testTag("upi_button_more"),
                shape = RoundedCornerShape(14.dp),
                color = if (hasValidUpi) {
                    MaterialTheme.colorScheme.secondary
                } else {
                    MaterialTheme.colorScheme.primary
                }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountBalanceWallet,
                        contentDescription = null,
                        tint = if (hasValidUpi) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = buttonLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (hasValidUpi) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = if (hasValidUpi) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun UpiAppButton(
    target: UpiAppTarget,
    isInstalled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val label = stringResource(target.labelRes)
    Surface(
        modifier = modifier
            .heightIn(min = 60.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = 1.dp,
            color = if (isInstalled) {
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            UpiBrandBadge(target = target, size = 38.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isInstalled) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(BrandBhimGreen)
                        )
                    }
                    Text(
                        text = if (isInstalled) "Installed" else "Direct link",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun UpiBrandBadge(
    target: UpiAppTarget,
    size: Dp = 38.dp,
    modifier: Modifier = Modifier
) {
    when (target) {
        UpiAppTarget.GOOGLE_PAY -> {
            Box(
                modifier = modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(CrispWhite),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(size)) {
                    val strokeW = this.size.minDimension * 0.14f
                    val inset = strokeW * 0.8f
                    val arcSize = androidx.compose.ui.geometry.Size(
                        this.size.width - inset * 2,
                        this.size.height - inset * 2
                    )
                    val topLeft = Offset(inset, inset)
                    // Four-segment color ring evoking Google Pay
                    drawArc(
                        color = BrandGPayBlue,
                        startAngle = -30f,
                        sweepAngle = 95f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Butt)
                    )
                    drawArc(
                        color = BrandGPayGreen,
                        startAngle = 65f,
                        sweepAngle = 100f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Butt)
                    )
                    drawArc(
                        color = BrandGPayYellow,
                        startAngle = 165f,
                        sweepAngle = 70f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Butt)
                    )
                    drawArc(
                        color = BrandGPayRed,
                        startAngle = 235f,
                        sweepAngle = 95f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Butt)
                    )
                }
                Text(
                    text = "G",
                    color = BrandGPayBlue,
                    fontSize = (size.value * 0.45f).sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        UpiAppTarget.PHONE_PE -> {
            Box(
                modifier = modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(BrandPhonePePurple),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "पे",
                    color = CrispWhite,
                    fontSize = (size.value * 0.50f).sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        UpiAppTarget.PAYTM -> {
            Box(
                modifier = modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(CrispWhite),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(size)) {
                    drawCircle(
                        color = BrandPaytmNavy,
                        radius = this.size.minDimension / 2f
                    )
                    // Bottom cyan crescent accent
                    drawArc(
                        color = BrandPaytmCyan,
                        startAngle = 10f,
                        sweepAngle = 160f,
                        useCenter = false,
                        topLeft = Offset(this.size.width * 0.1f, this.size.height * 0.1f),
                        size = androidx.compose.ui.geometry.Size(
                            this.size.width * 0.8f,
                            this.size.height * 0.8f
                        ),
                        style = Stroke(width = this.size.minDimension * 0.11f, cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = "P",
                    color = CrispWhite,
                    fontSize = (size.value * 0.45f).sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        UpiAppTarget.BHIM -> {
            Box(
                modifier = modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(CrispWhite),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(size)) {
                    drawCircle(color = Color(0xFFF3F6F4))
                    val w = this.size.width
                    val h = this.size.height
                    // Stylized twin UPI chevron arrows (Saffron + Green)
                    val saffronPath = Path().apply {
                        moveTo(w * 0.28f, h * 0.24f)
                        lineTo(w * 0.56f, h * 0.50f)
                        lineTo(w * 0.28f, h * 0.76f)
                        close()
                    }
                    drawPath(saffronPath, color = BrandBhimSaffron)

                    val greenPath = Path().apply {
                        moveTo(w * 0.48f, h * 0.24f)
                        lineTo(w * 0.76f, h * 0.50f)
                        lineTo(w * 0.48f, h * 0.76f)
                        close()
                    }
                    drawPath(greenPath, color = BrandBhimGreen)
                }
            }
        }

        UpiAppTarget.ANY_UPI -> {
            Box(
                modifier = modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AccountBalanceWallet,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(size * 0.55f)
                )
            }
        }
    }
}
