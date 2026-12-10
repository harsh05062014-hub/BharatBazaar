package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.IndiaValidators
import com.example.data.remote.CourierQuote
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.SaffronAccent

@Composable
fun StatusPill(
    text: String,
    tone: StatusTone = StatusTone.NEUTRAL,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (tone) {
        StatusTone.SUCCESS -> EmeraldContainer to EmeraldVerified
        StatusTone.WARNING -> AmberContainer to AmberWarning
        StatusTone.ERROR -> CrimsonContainer to CrimsonAlert
        StatusTone.GOLD -> Color(0xFFFFF1D6) to Color(0xFF6B4200)
        StatusTone.NEUTRAL -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(50),
        border = BorderStroke(0.8.dp, fg.copy(alpha = 0.25f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

enum class StatusTone { SUCCESS, WARNING, ERROR, GOLD, NEUTRAL }

fun statusToneFor(status: String): StatusTone = when (status.uppercase()) {
    "APPROVED", "PAID", "DELIVERED", "VERIFIED", "PARCEL_PICKED_UP", "SENT", "COD_COLLECTED", "RESOLVED" -> StatusTone.SUCCESS
    "PENDING", "SUBMITTED", "PLACED", "CONFIRMED", "PACKED", "PICKUP_PENDING", "PICKUP_SCHEDULED", "PICKUP_ASSIGNED", "PICKUP_ARRIVED", "COD_PENDING", "SANDBOX_LOGGED", "OPEN", "IN_REVIEW" -> StatusTone.WARNING
    "REJECTED", "SUSPENDED", "FAILED", "CANCELLED", "PICKUP_FAILED", "RTO", "ABANDONED", "PAYMENT_FAILED" -> StatusTone.ERROR
    else -> StatusTone.GOLD
}

@Composable
fun EditorialSectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun MetricKpiCard(
    label: String,
    value: String,
    icon: ImageVector,
    accentColor: Color = MarigoldGold,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = label, tint = accentColor, modifier = Modifier.size(16.dp))
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun CourierQuoteRow(
    quote: CourierQuote,
    selected: Boolean,
    recommended: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MarigoldGold else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    Icons.Default.LocalShipping,
                    contentDescription = quote.partner.displayName,
                    tint = if (selected) SaffronAccent else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(quote.partner.displayName, style = MaterialTheme.typography.titleSmall)
                        if (recommended) {
                            StatusPill("AUTO BEST", StatusTone.GOLD)
                        }
                    }
                    Text(
                        "${quote.zoneLabel} • ${quote.estimatedDays}d ETA • SLA ${quote.slaScore}★ • ${quote.apiMode}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    IndiaValidators.formatInr(quote.estimatedRateInr),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                if (selected) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Selected", tint = EmeraldVerified, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

/**
 * Deterministic scannable-style UPI QR Matrix visual rendered cleanly on Canvas
 * bound to the exact UPI payment payload (upi://pay?pa=...&am=...).
 */
@Composable
fun UpiQrCodeView(
    upiPayload: String,
    amountInr: Double,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(Color.White)
            .border(1.5.dp, MarigoldGold, MaterialTheme.shapes.medium)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Default.Verified, contentDescription = "UPI Verified", tint = EmeraldVerified, modifier = Modifier.size(18.dp))
            Text(
                "BHIM UPI • GPay • PhonePe • Paytm",
                style = MaterialTheme.typography.labelMedium,
                color = RoyalIndigo,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(10.dp))
        Canvas(modifier = Modifier.size(156.dp)) {
            val modules = 21
            val cell = size.width / modules
            val seed = upiPayload.hashCode()
            for (r in 0 until modules) {
                for (c in 0 until modules) {
                    val isFinder = (r < 7 && c < 7) || (r < 7 && c >= modules - 7) || (r >= modules - 7 && c < 7)
                    val dark = if (isFinder) {
                        val lr = if (r >= modules - 7) r - (modules - 7) else r
                        val lc = if (c >= modules - 7) c - (modules - 7) else c
                        lr == 0 || lr == 6 || lc == 0 || lc == 6 || (lr in 2..4 && lc in 2..4)
                    } else {
                        (((r * 31 + c * 17) xor seed) and 3) == 0 || ((r + c) % 3 == 0 && ((seed shr (r % 16)) and 1) == 1)
                    }
                    if (dark) {
                        drawRect(
                            color = Color(0xFF131C2B),
                            topLeft = Offset(c * cell, r * cell),
                            size = Size(cell, cell)
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Pay ${IndiaValidators.formatInr(amountInr)} to bharatbazaar@icici",
            style = MaterialTheme.typography.labelSmall,
            color = RoyalIndigo
        )
    }
}

fun storeThemeBrush(preset: String): Brush = when (preset) {
    "SAFFRON_GOLD" -> Brush.linearGradient(listOf(Color(0xFF7C2D12), Color(0xFFD97706)))
    "EMERALD_SILK" -> Brush.linearGradient(listOf(Color(0xFF064E3B), Color(0xFF0E8A5F)))
    "OBSIDIAN_LUXE" -> Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF334155)))
    else -> Brush.linearGradient(listOf(Color(0xFF131C2B), Color(0xFF2B3F61)))
}

@Composable
fun EmptyMarketplaceState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    action: (@Composable () -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(26.dp))
            }
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (action != null) {
                Spacer(Modifier.height(4.dp))
                action()
            }
        }
    }
}
