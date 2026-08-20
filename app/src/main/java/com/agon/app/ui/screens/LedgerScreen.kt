package com.agon.app.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agon.app.data.Invoice
import com.agon.app.data.Repository
import com.agon.app.ui.components.CardShape
import com.agon.app.ui.components.ContentPaddingScreen
import com.agon.app.ui.components.HazardStripe
import com.agon.app.ui.components.SectionTitle
import com.agon.app.ui.components.SkCard
import com.agon.app.ui.components.StatCard
import com.agon.app.ui.components.inr
import com.agon.app.viewmodel.CommandViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun LedgerScreen(vm: CommandViewModel) {
    var selectedId by remember { mutableStateOf<String?>(null) }
    val totalBilled = vm.invoices.sumOf { it.grandTotal }
    val gstCollected = vm.invoices.sumOf { it.gst }
    val mechPayout = vm.invoices.sumOf { it.mechanicIncentive + it.tip }
    val skhanNet = vm.invoices.sumOf { it.skhanShare }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = ContentPaddingScreen,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                "DIGITAL LEDGER",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp,
            )
            Text(
                "Itemized invoicing • wholesale GST bills • complete records",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Filled.ReceiptLong,
                        value = inr(totalBilled),
                        label = "Total Billed",
                    )
                    StatCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Filled.LocalAtm,
                        value = inr(gstCollected),
                        label = "S Khan GST ${Repository.GST_PCT}%",
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Filled.Engineering,
                        value = inr(mechPayout),
                        label = "Mechanic Payouts",
                        tint = MaterialTheme.colorScheme.secondary,
                    )
                    StatCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Filled.AccountBalanceWallet,
                        value = inr(skhanNet),
                        label = "S Khan Net Share",
                        tint = MaterialTheme.colorScheme.tertiary,
                    )
                }
            }
        }
        item { SectionTitle(Icons.Filled.ReceiptLong, "GST Invoices", "Tap an invoice to print or share on WhatsApp") }
        items(vm.invoices, key = { it.id }) { inv ->
            InvoiceRow(inv) { selectedId = inv.id }
        }
    }

    val sheetInv = vm.invoices.firstOrNull { it.id == selectedId }
    if (sheetInv != null) {
        InvoiceDetailSheet(vm, sheetInv) { selectedId = null }
    }
}

@Composable
private fun InvoiceRow(inv: Invoice, onClick: () -> Unit) {
    val dateFmt = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    SkCard(Modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(inv.id, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Black)
                    Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                        Text(
                            inv.jobCode,
                            Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text("${inv.customer} • ${inv.vehicleLabel}", style = MaterialTheme.typography.bodySmall)
                Text(
                    dateFmt.format(inv.date),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(inr(inv.grandTotal), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                Text(
                    "incl. GST ${inr(inv.gst)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InvoiceDetailSheet(vm: CommandViewModel, inv: Invoice, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var printing by remember { mutableStateOf(false) }
    val dateFmt = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

    LaunchedEffect(printing) {
        if (printing) {
            delay(2200)
            printing = false
            vm.notify("Receipt ${inv.id} printed via Bluetooth portable printer")
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(inv.id, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                    Text(
                        "Job ${inv.jobCode} • ${dateFmt.format(inv.date)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, "Close") }
            }

            SkCard(Modifier.fillMaxWidth()) {
                Text("APPS S KHAN — HEAVY & EV ROADWAYS", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Black, letterSpacing = 0.6.sp, color = MaterialTheme.colorScheme.primary)
                Text("Wholesale commercial GST bill", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                Text("Customer: ${inv.customer}", style = MaterialTheme.typography.bodySmall)
                Text("Vehicle: ${inv.vehicleLabel}", style = MaterialTheme.typography.bodySmall)
            }

            SkCard(Modifier.fillMaxWidth()) {
                inv.items.forEach { item ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text(item.desc, style = MaterialTheme.typography.bodySmall)
                            Text("Qty ${item.qty}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(inr(item.price), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    }
                }
                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                    Text("Specialized heavy labor charges", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    Text(inr(inv.laborTotal), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                HazardStripe(Modifier.height(5.dp))
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                    Text("Subtotal (parts + labor)", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    Text(inr(inv.subtotal), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                }
                Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                    Text(
                        "S Khan customized GST/tax (${Repository.GST_PCT}%)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                    Text(inr(inv.gst), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("GRAND TOTAL", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
                    Text(inr(inv.grandTotal), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                }
            }

            Surface(shape = CardShape, color = MaterialTheme.colorScheme.tertiaryContainer) {
                Column(Modifier.padding(12.dp)) {
                    Text(
                        "Mechanic: ₹${inv.mechanicIncentive} fixed incentive + ${inr(inv.tip)} customer tip → 100% to the mechanic",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        "Remaining labor share + parts revenue → S Khan: ${inr(inv.skhanShare)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                }
            }

            Button(
                onClick = { printing = true },
                enabled = !printing,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                if (printing) {
                    CircularProgressIndicator(Modifier.size(18.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("SENDING TO BLUETOOTH PRINTER…", fontWeight = FontWeight.Black, letterSpacing = 0.4.sp)
                } else {
                    Icon(Icons.Filled.Print, null)
                    Spacer(Modifier.width(8.dp))
                    Text("PRINT RECEIPT (BLUETOOTH)", fontWeight = FontWeight.Black, letterSpacing = 0.4.sp)
                }
            }

            Button(
                onClick = {
                    val text = buildString {
                        append("*APPS S KHAN — HEAVY & EV ROADWAYS*\n")
                        append("GST Invoice ${inv.id} (Job ${inv.jobCode})\n")
                        append("Customer: ${inv.customer}\n")
                        append("Vehicle: ${inv.vehicleLabel}\n")
                        append("------------------------------\n")
                        inv.items.forEach { append("• ${it.desc} x${it.qty} — ${inr(it.price)}\n") }
                        append("• Specialized heavy labor — ${inr(inv.laborTotal)}\n")
                        append("Subtotal: ${inr(inv.subtotal)}\n")
                        append("S Khan GST (${Repository.GST_PCT}%): ${inr(inv.gst)}\n")
                        append("*GRAND TOTAL: ${inr(inv.grandTotal)}*\n")
                        append("------------------------------\n")
                        append("24/7 Helpline: ${Repository.HELPLINE_DISPLAY}\n")
                        append("Sole Authority: S Khan")
                    }
                    try {
                        context.startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://api.whatsapp.com/send?text=${Uri.encode(text)}"),
                            ),
                        )
                    } catch (e: Exception) {
                        vm.notify("WhatsApp is not available on this device")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1FA855),
                    contentColor = Color.White,
                ),
            ) {
                Icon(Icons.Filled.Share, null)
                Spacer(Modifier.width(8.dp))
                Text("SHARE ON WHATSAPP", fontWeight = FontWeight.Black, letterSpacing = 0.4.sp)
            }
        }
    }
}
