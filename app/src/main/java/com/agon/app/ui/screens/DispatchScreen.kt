package com.agon.app.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agon.app.data.Job
import com.agon.app.data.JobStatus
import com.agon.app.ui.components.ContentPaddingScreen
import com.agon.app.ui.components.EmptyState
import com.agon.app.ui.components.MechanicAvatar
import com.agon.app.ui.components.SectionTitle
import com.agon.app.ui.components.SkCard
import com.agon.app.ui.components.StatusChip
import com.agon.app.ui.components.VerdictBadge
import com.agon.app.ui.components.inr
import com.agon.app.viewmodel.CommandViewModel
import kotlinx.coroutines.delay

@Composable
fun DispatchScreen(vm: CommandViewModel) {
    var filter by remember { mutableIntStateOf(0) }
    var selectedId by remember { mutableStateOf<String?>(null) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            now = System.currentTimeMillis()
        }
    }

    val filtered = when (filter) {
        1 -> vm.jobs.filter { it.status != JobStatus.COMPLETED }
        2 -> vm.jobs.filter { it.status == JobStatus.COMPLETED }
        3 -> vm.jobs.filter { it.flagged }
        else -> vm.jobs
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = ContentPaddingScreen,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                "DISPATCH CONTROL",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp,
            )
            Text(
                "Live heavy & EV job tracking • zero downtime",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChipItem("All", filter == 0) { filter = 0 }
                FilterChipItem("Active", filter == 1) { filter = 1 }
                FilterChipItem("Completed", filter == 2) { filter = 2 }
                FilterChipItem("Flagged", filter == 3) { filter = 3 }
            }
        }
        if (filtered.isEmpty()) {
            item { EmptyState(Icons.Filled.FilterList, "No jobs in this view", "Switch filters to see other dispatches") }
        }
        items(filtered, key = { it.id }) { job ->
            JobCard(job, now) { selectedId = job.id }
        }
    }

    val sheetJob = vm.jobs.firstOrNull { it.id == selectedId }
    if (sheetJob != null) {
        JobDetailSheet(vm, sheetJob, now, onDismiss = { selectedId = null })
    }
}

@Composable
private fun FilterChipItem(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            )
        },
    )
}

private fun etaText(job: Job, now: Long): String? {
    if (job.etaEndMillis <= 0L) return null
    return when (job.status) {
        JobStatus.MECHANIC_EN_ROUTE -> {
            val remain = job.etaEndMillis - now
            if (remain <= 0L) "Arriving now" else {
                val m = (remain / 60000L).toInt()
                val s = ((remain % 60000L) / 1000L).toInt()
                "ETA %02d:%02d".format(m, s)
            }
        }
        JobStatus.DISPATCH_LOCKED, JobStatus.ON_SITE, JobStatus.VIDEO_AUDIT -> "Window 30–60 min"
        else -> null
    }
}

@Composable
private fun JobCard(job: Job, now: Long, onClick: () -> Unit) {
    SkCard(
        Modifier.fillMaxWidth(),
        onClick = onClick,
        borderColor = if (job.flagged) MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
        else MaterialTheme.colorScheme.outlineVariant,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(job.code, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Black)
            if (job.urgent) {
                Text(
                    "URGENT",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                    color = MaterialTheme.colorScheme.error,
                )
            }
            StatusChip(job.status)
            Spacer(Modifier.weight(1f))
            VerdictBadge(job.audit)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            job.serviceName,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            "${job.brand} • ${job.customer} • ${job.regNo} • ${job.district}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            MechanicAvatar(job.mechanic.name, 30.dp)
            Spacer(Modifier.width(8.dp))
            Text(
                "${job.mechanic.name} • ₹50 incentive • tips 100% to mechanic",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val eta = etaText(job, now)
            if (eta != null) {
                Icon(Icons.Filled.Timer, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(4.dp))
                Text(
                    eta,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JobDetailSheet(
    vm: CommandViewModel,
    job: Job,
    now: Long,
    onDismiss: () -> Unit,
) {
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
                    Text(
                        job.code,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                    )
                    Text(
                        job.serviceName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                StatusChip(job.status)
                Spacer(Modifier.width(6.dp))
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, "Close")
                }
            }

            SkCard(Modifier.fillMaxWidth()) {
                InfoRow("Vehicle", "${job.brand} (${job.kind.short})")
                InfoRow("Registration", job.regNo)
                InfoRow("Customer", job.customer)
                InfoRow("District", job.district)
                InfoRow("Job estimate", inr(job.estimate))
                InfoRow(
                    "50% advance",
                    if (job.advancePaid) "${inr(job.advance)} • secured in S Khan wallet" else "${inr(job.advance)} • pending",
                )
                val eta = etaText(job, now)
                if (eta != null) InfoRow("Arrival", eta)
            }

            SkCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MechanicAvatar(job.mechanic.name, 44.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(job.mechanic.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            job.mechanic.skill,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            "Fixed incentive ₹50/job • customer tips go 100% to the mechanic",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                    }
                }
            }

            SectionTitle(Icons.Filled.Videocam, "Opening & Closing Video Audit", "Mandatory before opening any part box, container or engine assembly")
            AuditBlock(vm, job)

            SectionTitle(Icons.Filled.LocalShipping, "Dispatch Timeline", null)
            SkCard(Modifier.fillMaxWidth()) {
                job.events.forEach { ev ->
                    Row(Modifier.padding(vertical = 3.dp)) {
                        Box(
                            Modifier
                                .padding(top = 6.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(ev, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            if (job.status == JobStatus.IN_PROGRESS && job.audit == com.agon.app.data.AuditVerdict.BLUE_TICK) {
                Button(
                    onClick = { vm.completeJob(job.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Icon(Icons.Filled.ReceiptLong, null)
                    Spacer(Modifier.width(8.dp))
                    Text("CLOSE JOB • ISSUE GST INVOICE", fontWeight = FontWeight.Black, letterSpacing = 0.5.sp)
                }
            }
            if (job.status == JobStatus.COMPLETED) {
                Surface(
                    shape = com.agon.app.ui.components.CardShape,
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Verified, null, tint = MaterialTheme.colorScheme.tertiary)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Job closed • closing video on file • invoice in digital ledger • scrap recovered to S Khan vault",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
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
private fun AuditBlock(vm: CommandViewModel, job: Job) {
    when (job.audit) {
        com.agon.app.data.AuditVerdict.NONE -> {
            if (job.status.step >= JobStatus.VIDEO_AUDIT.step && job.status != JobStatus.COMPLETED) {
                Button(
                    onClick = { vm.startOpeningVideo(job.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Icon(Icons.Filled.Videocam, null)
                    Spacer(Modifier.width(8.dp))
                    Text("RECORD OPENING VIDEO", fontWeight = FontWeight.Black, letterSpacing = 0.5.sp)
                }
            } else {
                SkCard(Modifier.fillMaxWidth()) {
                    Text(
                        "Audit unlocks when the mechanic is on site. Every part box, container and engine assembly must be opened on live video.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        com.agon.app.data.AuditVerdict.RECORDING -> {
            val transition = rememberInfiniteTransition(label = "rec")
            val alpha by transition.animateFloat(
                initialValue = 0.25f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
                label = "recAlpha",
            )
            SkCard(Modifier.fillMaxWidth(), borderColor = MaterialTheme.colorScheme.error) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(14.dp)
                            .alpha(alpha)
                            .clip(CircleShape)
                            .background(Color(0xFFFF3B30)),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("LIVE — recording opening video", fontWeight = FontWeight.Bold)
                        Text(
                            "Uploading to S Khan audit vault…",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        com.agon.app.data.AuditVerdict.AWAITING_VERDICT -> {
            SkCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CloudUpload, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Opening video uploaded. Are the parts 100% original and brand-matched?",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { vm.submitVerdict(job.id, original = true) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1D5FBF),
                            contentColor = Color.White,
                        ),
                    ) {
                        Icon(Icons.Filled.Verified, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("BLUE TICK", fontWeight = FontWeight.Black)
                    }
                    Button(
                        onClick = { vm.submitVerdict(job.id, original = false) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFB3261E),
                            contentColor = Color.White,
                        ),
                    ) {
                        Icon(Icons.Filled.Cancel, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("RED TICK", fontWeight = FontWeight.Black)
                    }
                }
            }
        }
        com.agon.app.data.AuditVerdict.BLUE_TICK -> {
            SkCard(Modifier.fillMaxWidth(), borderColor = Color(0xFF4C9AFF)) {
                VerdictBadge(job.audit)
                Spacer(Modifier.height(8.dp))
                Text(
                    "100% original brand-matched parts verified on opening video. Work proceeds under S Khan quality lock. Closing video required before handover.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        com.agon.app.data.AuditVerdict.RED_TICK -> {
            SkCard(Modifier.fillMaxWidth(), borderColor = MaterialTheme.colorScheme.error) {
                VerdictBadge(job.audit)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Sub-standard / duplicate part detected. The part is instantly rejected and returned, and an FIR is auto-filed against the supplier, the staff member and the manufacturing source under S Khan's direct authority.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { vm.reauditWithGenuineParts(job.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Icon(Icons.Filled.Refresh, null)
                    Spacer(Modifier.width(8.dp))
                    Text("RE-DISPATCH GENUINE PARTS", fontWeight = FontWeight.Black)
                }
            }
        }
    }
}
