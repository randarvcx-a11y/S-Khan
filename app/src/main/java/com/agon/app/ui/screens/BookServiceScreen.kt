package com.agon.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.ElectricRickshaw
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agon.app.data.Job
import com.agon.app.data.Repository
import com.agon.app.data.ServiceDef
import com.agon.app.data.VehicleKind
import com.agon.app.ui.components.CardShape
import com.agon.app.ui.components.ContentPaddingScreen
import com.agon.app.ui.components.HazardStripe
import com.agon.app.ui.components.MechanicAvatar
import com.agon.app.ui.components.SkCard
import com.agon.app.ui.components.StatusChip
import com.agon.app.ui.components.inr
import com.agon.app.viewmodel.CommandViewModel

@Composable
fun BookServiceScreen(
    vm: CommandViewModel,
    urgent: Boolean,
    onTrack: () -> Unit,
) {
    var step by remember { mutableIntStateOf(0) }
    var kind by remember { mutableStateOf<VehicleKind?>(null) }
    var brand by remember { mutableStateOf<String?>(null) }
    var service by remember { mutableStateOf<ServiceDef?>(null) }
    var customer by remember { mutableStateOf("") }
    var regNo by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var docPapers by remember { mutableStateOf(false) }
    var docLicense by remember { mutableStateOf(false) }
    var docRc by remember { mutableStateOf(false) }
    var bookedJobId by remember { mutableStateOf<String?>(null) }

    val bookedJob = vm.jobs.firstOrNull { it.id == bookedJobId }

    fun resetAll() {
        step = 0
        kind = null
        brand = null
        service = null
        customer = ""
        regNo = ""
        district = ""
        docPapers = false
        docLicense = false
        docRc = false
        bookedJobId = null
    }

    if (bookedJob != null) {
        BookingConfirmation(vm, bookedJob, onTrack, ::resetAll)
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = ContentPaddingScreen,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                "BOOK HEAVY / EV SERVICE",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp,
            )
            Text(
                "S Khan dispatch desk • trucks & Toto only",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (urgent) {
            item {
                Surface(
                    shape = CardShape,
                    color = MaterialTheme.colorScheme.errorContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Warning, null, tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "EMERGENCY REQUEST • priority dispatch • mechanic ETA 30–60 min",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    }
                }
            }
        }
        item { StepHeader(step) }
        if (step > 0) {
            item {
                TextButton(onClick = { step-- }) {
                    Icon(Icons.Filled.ArrowBack, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Back")
                }
            }
        }
        when (step) {
            0 -> item {
                VehicleStep(kind) {
                    kind = it
                    brand = null
                    service = null
                    step = 1
                }
            }
            1 -> item {
                val k = kind
                if (k != null) {
                    BrandStep(k, brand) {
                        brand = it
                        step = 2
                    }
                }
            }
            2 -> item {
                val k = kind
                if (k != null) {
                    ServiceStep(k, service) {
                        service = it
                        step = 3
                    }
                }
            }
            3 -> item {
                VerifyStep(
                    customer = customer,
                    regNo = regNo,
                    district = district,
                    docPapers = docPapers,
                    docLicense = docLicense,
                    docRc = docRc,
                    onCustomer = { customer = it },
                    onRegNo = { regNo = it },
                    onDistrict = { district = it },
                    onDocPapers = { docPapers = it },
                    onDocLicense = { docLicense = it },
                    onDocRc = { docRc = it },
                    onNext = { step = 4 },
                )
            }
            4 -> item {
                val k = kind
                val b = brand
                val s = service
                if (k != null && b != null && s != null) {
                    AdvanceStep(
                        vm = vm,
                        kind = k,
                        brand = b,
                        service = s,
                        customer = customer,
                        regNo = regNo,
                        district = district,
                        urgent = urgent,
                        onBooked = { bookedJobId = it },
                    )
                }
            }
        }
    }
}

@Composable
private fun StepHeader(step: Int) {
    val labels = listOf("Vehicle", "Brand", "Service", "Verify", "Advance")
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        labels.forEachIndexed { i, label ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(
                            if (i <= step) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (i < step) {
                        Icon(
                            Icons.Filled.Check,
                            null,
                            Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onPrimary,
                        )
                    } else {
                        Text(
                            "${i + 1}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (i <= step) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (i == step) FontWeight.Bold else FontWeight.Normal,
                    color = if (i <= step) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun VehicleStep(selected: VehicleKind?, onSelect: (VehicleKind) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(shape = CardShape, color = MaterialTheme.colorScheme.errorContainer) {
            Row(Modifier.padding(12.dp)) {
                Icon(Icons.Filled.Warning, null, tint = MaterialTheme.colorScheme.error)
                Spacer(Modifier.width(10.dp))
                Text(
                    "Two-wheelers & standard cars are STRICTLY EXCLUDED. This platform serves only heavy commercial trucks and E-Rickshaws (Toto).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        }
        VehicleOptionCard(
            selected = selected == VehicleKind.HEAVY_TRUCK,
            icon = Icons.Filled.LocalShipping,
            title = "Heavy Commercial Truck",
            sub = "Tata • Ashok Leyland • Mahindra Trucks • Multi-axle cargo",
            onClick = { onSelect(VehicleKind.HEAVY_TRUCK) },
        )
        VehicleOptionCard(
            selected = selected == VehicleKind.E_RICKSHAW,
            icon = Icons.Filled.ElectricRickshaw,
            title = "E-Rickshaw (Toto)",
            sub = "Certified EV platform • controller & battery specialists",
            onClick = { onSelect(VehicleKind.E_RICKSHAW) },
        )
    }
}

@Composable
private fun VehicleOptionCard(
    selected: Boolean,
    icon: ImageVector,
    title: String,
    sub: String,
    onClick: () -> Unit,
) {
    SkCard(
        Modifier.fillMaxWidth(),
        onClick = onClick,
        borderColor = if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.outlineVariant,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceContainerHigh,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    icon,
                    null,
                    tint = if (selected) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    sub,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (selected) {
                Icon(
                    Icons.Filled.CheckCircle,
                    null,
                    Modifier.size(22.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun BrandStep(kind: VehicleKind, selected: String?, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Repository.brandsFor(kind).forEach { option ->
            val isSelected = selected == option.name
            SkCard(
                Modifier.fillMaxWidth(),
                onClick = { onSelect(option.name) },
                borderColor = if (isSelected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outlineVariant,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            option.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp,
                        )
                        Text(
                            option.sub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (isSelected) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            null,
                            Modifier.size(22.dp),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
        SkCard(Modifier.fillMaxWidth(), borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)) {
            Row {
                Icon(Icons.Filled.Lock, null, tint = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.width(10.dp))
                Text(
                    "Brand-match lock: a Tata truck gets only Tata parts, Ashok Leyland gets only Ashok Leyland parts, Toto gets certified original EV parts. No cross-brand, no jugaad — ever.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

private fun serviceIcon(key: String): ImageVector = when (key) {
    "engine" -> Icons.Filled.PrecisionManufacturing
    "wiring" -> Icons.Filled.ElectricBolt
    "body" -> Icons.Filled.Handyman
    "controller" -> Icons.Filled.DeveloperBoard
    else -> Icons.Filled.BatteryChargingFull
}

@Composable
private fun ServiceStep(kind: VehicleKind, selected: ServiceDef?, onSelect: (ServiceDef) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Repository.servicesFor(kind).forEach { def ->
            val isSelected = selected?.id == def.id
            SkCard(
                Modifier.fillMaxWidth(),
                onClick = { onSelect(def) },
                borderColor = if (isSelected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outlineVariant,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceContainerHigh,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            serviceIcon(def.iconKey),
                            null,
                            tint = if (isSelected) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.primary,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            def.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            def.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            MiniChip(def.rateNote, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                            MiniChip("50% ADVANCE", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Labor from ${inr(def.baseLabor)} • industrial-tier rates • punctures & air excluded",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Surface(
            shape = CardShape,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Cancel, null, tint = MaterialTheme.colorScheme.error)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        "Puncture Repair / Air Filling",
                        style = MaterialTheme.typography.titleSmall.copy(textDecoration = TextDecoration.LineThrough),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        "NOT SERVICED — excluded from S Khan Roadways",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniChip(text: String, bg: Color, fg: Color) {
    Surface(shape = RoundedCornerShape(6.dp), color = bg) {
        Text(
            text,
            Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.4.sp),
            color = fg,
        )
    }
}

@Composable
private fun VerifyStep(
    customer: String,
    regNo: String,
    district: String,
    docPapers: Boolean,
    docLicense: Boolean,
    docRc: Boolean,
    onCustomer: (String) -> Unit,
    onRegNo: (String) -> Unit,
    onDistrict: (String) -> Unit,
    onDocPapers: (Boolean) -> Unit,
    onDocLicense: (Boolean) -> Unit,
    onDocRc: (Boolean) -> Unit,
    onNext: () -> Unit,
) {
    val allDocs = docPapers && docLicense && docRc
    val fieldsOk = customer.isNotBlank() && regNo.isNotBlank() && district.isNotBlank()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = customer,
            onValueChange = onCustomer,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Customer / fleet owner name") },
            singleLine = true,
        )
        OutlinedTextField(
            value = regNo,
            onValueChange = onRegNo,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Vehicle registration no. (e.g. BR 01 GB 4421)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
        )
        OutlinedTextField(
            value = district,
            onValueChange = onDistrict,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("District") },
            singleLine = true,
        )
        Text(
            "MANDATORY ANTI-FRAUD VERIFICATION",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black, letterSpacing = 0.8.sp),
            color = MaterialTheme.colorScheme.primary,
        )
        DocToggle(
            icon = Icons.Filled.Description,
            title = "Commercial paper check",
            sub = "Permit, fitness & tax papers verified",
            checked = docPapers,
            onToggle = { onDocPapers(!docPapers) },
        )
        DocToggle(
            icon = Icons.Filled.Badge,
            title = "Commercial driving licence",
            sub = "Heavy-vehicle CDL of the operator verified",
            checked = docLicense,
            onToggle = { onDocLicense(!docLicense) },
        )
        DocToggle(
            icon = Icons.Filled.Assignment,
            title = "Vehicle registration (RC) papers",
            sub = "Registration matched to the exact unit",
            checked = docRc,
            onToggle = { onDocRc(!docRc) },
        )
        Surface(shape = CardShape, color = MaterialTheme.colorScheme.errorContainer) {
            Row(Modifier.padding(12.dp)) {
                Icon(Icons.Filled.VerifiedUser, null, tint = MaterialTheme.colorScheme.error)
                Spacer(Modifier.width(10.dp))
                Text(
                    "Fake documents trigger instant rejection and FIR. Verification exists to eliminate fraud from S Khan's network.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        }
        Button(
            onClick = onNext,
            enabled = fieldsOk && allDocs,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
            Text("NEXT — 50% ADVANCE", fontWeight = FontWeight.Black, letterSpacing = 0.6.sp)
        }
    }
}

@Composable
private fun DocToggle(
    icon: ImageVector,
    title: String,
    sub: String,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    SkCard(
        Modifier.fillMaxWidth(),
        onClick = onToggle,
        borderColor = if (checked) MaterialTheme.colorScheme.tertiary
        else MaterialTheme.colorScheme.outlineVariant,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                icon,
                null,
                Modifier.size(22.dp),
                tint = if (checked) MaterialTheme.colorScheme.tertiary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            AnimatedVisibility(visible = checked) {
                Icon(
                    Icons.Filled.CheckCircle,
                    "Verified",
                    Modifier.size(22.dp),
                    tint = MaterialTheme.colorScheme.tertiary,
                )
            }
        }
    }
}

@Composable
private fun AdvanceStep(
    vm: CommandViewModel,
    kind: VehicleKind,
    brand: String,
    service: ServiceDef,
    customer: String,
    regNo: String,
    district: String,
    urgent: Boolean,
    onBooked: (String) -> Unit,
) {
    val parts = Repository.partsEstimate(service.id, brand)
    val estimate = service.baseLabor + parts
    val advance = estimate / 2
    val paying = vm.payingJobId != null
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SkCard(Modifier.fillMaxWidth()) {
            SummaryRow("Vehicle", kind.label)
            SummaryRow("Brand", brand)
            SummaryRow("Service", service.name)
            SummaryRow("Customer", "$customer • $regNo")
            SummaryRow("District", district)
            HazardStripe(Modifier.padding(vertical = 8.dp).clip(RoundedCornerShape(3.dp)), height = 6.dp)
            SummaryRow("Estimated labor", inr(service.baseLabor))
            SummaryRow("Estimated parts (brand-matched)", inr(parts))
            SummaryRow("Job estimate", inr(estimate))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "MANDATORY 50% ADVANCE",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black, letterSpacing = 0.6.sp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    inr(advance),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Surface(shape = CardShape, color = MaterialTheme.colorScheme.primaryContainer) {
            Row(Modifier.padding(12.dp)) {
                Icon(Icons.Filled.Lock, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(10.dp))
                Text(
                    "The job stays LOCKED and is dispatched only after the 50% advance hits S Khan's secure admin wallet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
        Button(
            onClick = {
                val job = vm.createBooking(kind, brand, service, customer.trim(), regNo.trim(), district.trim(), urgent)
                vm.payAdvance(job.id)
                onBooked(job.id)
            },
            enabled = !paying,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
            if (paying) {
                CircularProgressIndicator(Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                Spacer(Modifier.width(10.dp))
                Text("SECURING ADVANCE…", fontWeight = FontWeight.Black, letterSpacing = 0.6.sp)
            } else {
                Icon(Icons.Filled.AccountBalanceWallet, null)
                Spacer(Modifier.width(8.dp))
                Text("PAY 50% ADVANCE → S KHAN WALLET", fontWeight = FontWeight.Black, letterSpacing = 0.5.sp)
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun BookingConfirmation(
    vm: CommandViewModel,
    job: Job,
    onTrack: () -> Unit,
    onReset: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = ContentPaddingScreen,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item { Spacer(Modifier.height(12.dp)) }
        if (!job.advancePaid) {
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Securing 50% advance (${inr(job.advance)}) into S Khan's secure admin wallet…",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        "Job stays locked until the wallet confirms receipt.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            item {
                Icon(
                    Icons.Filled.TaskAlt,
                    null,
                    Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.tertiary,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "ADVANCE SECURED",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black,
                )
                Text(
                    "Dispatch unlocked • ${job.code}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item {
                SkCard(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Timer, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Estimated arrival window", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("30 – 60 MINUTES", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                        }
                        StatusChip(job.status)
                    }
                }
            }
            item {
                SkCard(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MechanicAvatar(job.mechanic.name, 46.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(job.mechanic.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(job.mechanic.skill, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "${job.mechanic.district} • ₹50 fixed incentive • tips 100% to mechanic",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                            )
                        }
                    }
                }
            }
            item {
                Button(
                    onClick = onTrack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Text("TRACK LIVE DISPATCH", fontWeight = FontWeight.Black, letterSpacing = 0.6.sp)
                }
            }
            item {
                OutlinedButton(
                    onClick = onReset,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    Text("BOOK ANOTHER SERVICE")
                }
            }
        }
    }
}
