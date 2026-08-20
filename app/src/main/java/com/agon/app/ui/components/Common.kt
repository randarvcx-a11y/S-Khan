package com.agon.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Canvas
import com.agon.app.data.AuditVerdict
import com.agon.app.data.JobStatus
import com.agon.app.data.Repository
import java.text.NumberFormat
import java.util.Locale

val CardShape = RoundedCornerShape(18.dp)

private val inrFormat = NumberFormat.getNumberInstance(Locale("en_IN"))

fun inr(n: Int): String = "₹" + inrFormat.format(n)

@Composable
fun SkCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = CardShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, borderColor),
        ) {
            Column(Modifier.padding(14.dp), content = content)
        }
    } else {
        Surface(
            modifier = modifier,
            shape = CardShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, borderColor),
        ) {
            Column(Modifier.padding(14.dp), content = content)
        }
    }
}

@Composable
fun HazardStripe(modifier: Modifier = Modifier, height: Dp = 8.dp) {
    Canvas(modifier = modifier.fillMaxWidth().height(height)) {
        val stripe = size.height * 1.7f
        var x = -size.height
        var amber = true
        while (x < size.width) {
            val p = Path().apply {
                moveTo(x, size.height)
                lineTo(x + size.height, 0f)
                lineTo(x + size.height + stripe, 0f)
                lineTo(x + stripe, size.height)
                close()
            }
            drawPath(p, if (amber) Color(0xFFFFB300) else Color(0xFF171A1F))
            x += stripe
            amber = !amber
        }
    }
}

@Composable
fun BrandMark(modifier: Modifier = Modifier, size: Dp = 46.dp) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.24f))
            .background(Brush.linearGradient(listOf(Color(0xFFFFC93C), Color(0xFFE07B00)))),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "SK",
            fontWeight = FontWeight.Black,
            fontSize = (size.value * 0.38f).sp,
            color = Color(0xFF1B1200),
            letterSpacing = (-0.5).sp,
        )
    }
}

@Composable
fun SectionTitle(icon: ImageVector, title: String, subtitle: String? = null) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(8.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun StatusChip(status: JobStatus) {
    val (bg, fg) = when (status) {
        JobStatus.ADVANCE_PENDING -> Color(0xFF3D2E00) to Color(0xFFFFDEA6)
        JobStatus.DISPATCH_LOCKED -> Color(0xFF16324C) to Color(0xFFBBDCFA)
        JobStatus.MECHANIC_EN_ROUTE -> Color(0xFF123C5C) to Color(0xFF9CD2FF)
        JobStatus.ON_SITE -> Color(0xFF2A2450) to Color(0xFFC9B8FF)
        JobStatus.VIDEO_AUDIT -> Color(0xFF4A2A00) to Color(0xFFFFC97A)
        JobStatus.IN_PROGRESS -> Color(0xFF0B4A33) to Color(0xFFB8F5DC)
        JobStatus.COMPLETED -> Color(0xFF123B26) to Color(0xFF8FE6AE)
    }
    Surface(shape = RoundedCornerShape(8.dp), color = bg) {
        Text(
            text = status.label.uppercase(),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
            color = fg,
        )
    }
}

@Composable
private fun TickPill(
    modifier: Modifier,
    icon: ImageVector,
    label: String,
    bg: Color,
    fg: Color,
) {
    Surface(modifier = modifier, shape = RoundedCornerShape(10.dp), color = bg) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(icon, null, Modifier.size(16.dp), tint = fg)
            Text(
                label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black, letterSpacing = 0.6.sp),
                color = fg,
            )
        }
    }
}

@Composable
fun VerdictBadge(verdict: AuditVerdict, modifier: Modifier = Modifier) {
    when (verdict) {
        AuditVerdict.BLUE_TICK -> TickPill(modifier, Icons.Filled.Verified, "BLUE TICK • ORIGINAL", Color(0xFF123C6E), Color(0xFF7FC0FF))
        AuditVerdict.RED_TICK -> TickPill(modifier, Icons.Filled.Cancel, "RED TICK • DUPLICATE", Color(0xFF5C1512), Color(0xFFFF8A80))
        AuditVerdict.RECORDING -> TickPill(modifier, Icons.Filled.FiberManualRecord, "RECORDING LIVE", Color(0xFF5C1512), Color(0xFFFF8A80))
        AuditVerdict.AWAITING_VERDICT -> TickPill(modifier, Icons.Filled.CloudUpload, "VIDEO UPLOADED", Color(0xFF3D2E00), Color(0xFFFFDEA6))
        AuditVerdict.NONE -> {}
    }
}

@Composable
fun HelplineCard(onCall: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onCall,
        modifier = modifier,
        shape = CardShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
    ) {
        Row(
            Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.SupportAgent, null, tint = MaterialTheme.colorScheme.onPrimary)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "24/7 HEAVY & EV HELPLINE",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    Repository.HELPLINE_DISPLAY,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    "Tap to call • S Khan command desk",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
                )
            }
            Icon(Icons.Filled.PhoneInTalk, null, tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    value: String,
    label: String,
    tint: Color = MaterialTheme.colorScheme.primary,
) {
    SkCard(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, Modifier.size(22.dp), tint = tint)
            Spacer(Modifier.width(10.dp))
            Column {
                Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                Text(
                    label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.6.sp,
                )
            }
        }
    }
}

@Composable
fun MechanicAvatar(name: String, size: Dp = 40.dp) {
    val initials = name.split(" ").take(2).mapNotNull { it.firstOrNull()?.toString() }.joinToString("")
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(Color(0xFF33475C), Color(0xFF1E2A38))), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            initials,
            color = Color(0xFFDCE8F5),
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.34f).sp,
        )
    }
}

@Composable
fun EmptyState(icon: ImageVector, title: String, sub: String) {
    SkCard(Modifier.fillMaxWidth()) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(icon, null, Modifier.size(36.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(
                sub,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

val ContentPaddingScreen = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 110.dp)
