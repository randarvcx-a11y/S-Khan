package com.agon.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agon.app.data.FirCase
import com.agon.app.data.ScrapCategory
import com.agon.app.data.ScrapItem
import com.agon.app.data.Supplier
import com.agon.app.data.SupplierStatus
import com.agon.app.ui.components.ContentPaddingScreen
import com.agon.app.ui.components.HazardStripe
import com.agon.app.ui.components.SectionTitle
import com.agon.app.ui.components.SkCard
import com.agon.app.viewmodel.CommandViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun PartsScreen(vm: CommandViewModel) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = ContentPaddingScreen,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                "PARTS & SUPPLY COMMAND",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp,
            )
            Text(
                "Authorized wholesale agencies • industrial distributors",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item { SectionTitle(Icons.Filled.Lock, "Strict Brand Matching Rule", "Vehicle matches part — no exceptions") }
        item { BrandMatchCard() }
        item { SectionTitle(Icons.Filled.Storefront, "Authorized Wholesale Network", "Direct OEM integration • no middlemen") }
        items(vm.suppliers, key = { it.id }) { supplier -> SupplierRow(supplier) }
        item { SectionTitle(Icons.Filled.Gavel, "Legal Action Register", "Auto-FIR under S Khan's direct authority") }
        items(vm.firCases, key = { it.id }) { case -> FirRow(case) }
        item { SectionTitle(Icons.Filled.Recycling, "Scrap Recovery Vault", "Recovered parts • iron/steel • dead batteries") }
        item { ScrapBanner() }
        items(vm.scrap, key = { it.id }) { item -> ScrapRow(item) }
    }
}

@Composable
private fun BrandMatchCard() {
    SkCard(Modifier.fillMaxWidth()) {
        MatchRow("TATA trucks", "TATA genuine parts only")
        MatchRow("ASHOK LEYLAND", "Ashok Leyland OEM only")
        MatchRow("MAHINDRA TRUCKS", "Mahindra OEM only")
        MatchRow("TOTO (EV)", "Certified original EV parts only")
        Spacer(Modifier.height(10.dp))
        HazardStripe(Modifier.clip(RoundedCornerShape(3.dp)), height = 6.dp)
        Spacer(Modifier.height(10.dp))
        Text(
            "Cross-brand or jugaad parts ⇒ instant rejection + automatic FIR and criminal fraud case against the supplier, staff member and manufacturing source.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun MatchRow(vehicle: String, part: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            vehicle,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
        )
        Icon(Icons.Filled.ArrowForward, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(8.dp))
        Icon(Icons.Filled.Verified, null, Modifier.size(16.dp), tint = Color(0xFF4C9AFF))
        Spacer(Modifier.width(6.dp))
        Text(
            part,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SupplierRow(supplier: Supplier) {
    val flagged = supplier.status == SupplierStatus.FLAGGED
    SkCard(
        Modifier.fillMaxWidth(),
        borderColor = if (flagged) MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
        else MaterialTheme.colorScheme.outlineVariant,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                supplier.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (flagged) MaterialTheme.colorScheme.errorContainer
                else MaterialTheme.colorScheme.tertiaryContainer,
            ) {
                Text(
                    if (flagged) "FLAGGED" else "AUTHORIZED",
                    Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 0.5.sp),
                    color = if (flagged) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.tertiary,
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            "${supplier.brandServe} • ${supplier.detail}",
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            supplier.gstin,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 0.5.sp,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            supplier.note,
            style = MaterialTheme.typography.labelSmall,
            color = if (flagged) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun FirRow(case: FirCase) {
    val dateFmt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    SkCard(Modifier.fillMaxWidth(), borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Gavel, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.error)
            Spacer(Modifier.width(8.dp))
            Text(
                case.caseNo,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Black,
                modifier = Modifier.weight(1f),
            )
            Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.errorContainer) {
                Text(
                    case.status,
                    Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(case.against, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
        Text(
            case.offence,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            dateFmt.format(case.date),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ScrapBanner() {
    Surface(
        shape = com.agon.app.ui.components.CardShape,
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Row(Modifier.padding(12.dp)) {
            Icon(Icons.Filled.Lock, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(10.dp))
            Text(
                "Replaced heavy truck parts, commercial iron/steel scrap and dead Toto batteries belong 100% to S Khan. Mechanics cannot keep or sell them — every recovery is physically deposited to inventory backed by video proof.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

@Composable
private fun ScrapRow(item: ScrapItem) {
    val icon: ImageVector = when (item.category) {
        ScrapCategory.IRON_STEEL -> Icons.Filled.Recycling
        ScrapCategory.OLD_PART -> Icons.Filled.Handyman
        ScrapCategory.DEAD_BATTERY -> Icons.Filled.BatteryAlert
    }
    val dateFmt = SimpleDateFormat("dd MMM", Locale.getDefault())
    SkCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.secondary)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(item.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    "${item.qty} • from ${item.sourceJob} • ${dateFmt.format(item.date)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (item.videoProof) MaterialTheme.colorScheme.tertiaryContainer
                else MaterialTheme.colorScheme.primaryContainer,
            ) {
                Row(
                    Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        if (item.videoProof) Icons.Filled.VideoFile else Icons.Filled.CloudUpload,
                        null,
                        Modifier.size(13.dp),
                        tint = if (item.videoProof) MaterialTheme.colorScheme.tertiary
                        else MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        if (item.videoProof) "VIDEO PROOF" else "AWAITING VIDEO",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 0.4.sp),
                        color = if (item.videoProof) MaterialTheme.colorScheme.tertiary
                        else MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}
