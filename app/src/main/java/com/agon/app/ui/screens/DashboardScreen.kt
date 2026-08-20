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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BuildCircle
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agon.app.data.Job
import com.agon.app.data.JobStatus
import com.agon.app.data.Mechanic
import com.agon.app.ui.components.BrandMark
import com.agon.app.ui.components.ContentPaddingScreen
import com.agon.app.ui.components.EmptyState
import com.agon.app.ui.components.HazardStripe
import com.agon.app.ui.components.HelplineCard
import com.agon.app.ui.components.MechanicAvatar
import com.agon.app.ui.components.SectionTitle
import com.agon.app.ui.components.SkCard
import com.agon.app.ui.components.StatCard
import com.agon.app.ui.components.StatusChip
import com.agon.app.ui.components.inr
import com.agon.app.viewmodel.CommandViewModel

@Composable
fun DashboardScreen(
    vm: CommandViewModel,
    onEmergency: () -> Unit,
    onTrack: () -> Unit,
    onCall: () -> Unit,
) {
    val activeJobs = vm.jobs.filter { it.status != JobStatus.COMPLETED }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = ContentPaddingScreen,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { DashboardHeader() }
        item { HazardStripe(Modifier.clip(RoundedCornerShape(4.dp))) }
        item { HelplineCard(onCall) }
        item { EmergencyCard(onEmergency) }
        item { StatsGrid(vm, activeJobs.size) }
        item { SectionTitle(Icons.Filled.LocalShipping, "Live Dispatch Feed", "Zero-downtime protocol • ETA 30–60 min") }
        if (activeJobs.isEmpty()) {
            item { EmptyState(Icons.Filled.LocalShipping, "No active dispatches", "Book a heavy/EV service to dispatch a mechanic") }
        } else {
            items(activeJobs.take(3), key = { it.id }) { job -> LiveJobRow(job, onTrack) }
        }
        item { SectionTitle(Icons.Filled.Policy, "Platform Directives", "Non-negotiable rules of S Khan Roadways") }
        item { DirectivesGrid() }
        item { SectionTitle(Icons.Filled.Engineering, "Trusted Mechanic Staff", "District-wide network • no middleman shop-owners") }
        item { MechanicStrip(vm.mechanics) }
        item { AuthorityCard() }
    }
}

@Composable
private fun DashboardHeader() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        BrandMark()
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                "APPS S KHAN",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp,
            )
            Text(
                "Heavy & EV Roadways Command Center",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primaryContainer) {
            Column(
                Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    "S KHAN",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 0.8.sp),
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    "SOLE OWNER",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

@Composable
private fun EmergencyCard(onEmergency: () -> Unit) {
    androidx.compose.foundation.layout.Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(Color(0xFFFFC93C), Color(0xFFE07B00))))
            .padding(18.dp),
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Filled.Speed, null, tint = Color(0xFF1B1200))
                Text(
                    "ZERO-DOWNTIME EMERGENCY DISPATCH",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF1B1200),
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Stranded truck or Toto? A verified heavy/EV mechanic reaches you in 30–60 minutes — any district, any job. Punctures & air filling excluded.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF3A2A00),
            )
            Spacer(Modifier.height(14.dp))
            Surface(
                onClick = onEmergency,
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF1B1200),
            ) {
                Row(
                    Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Filled.BuildCircle, null, tint = Color(0xFFFFB300))
                    Text(
                        "REQUEST EMERGENCY SERVICE",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black, letterSpacing = 0.6.sp),
                        color = Color(0xFFFFB300),
                    )
                }
            }
        }
    }
}

@Composable
private fun StatsGrid(vm: CommandViewModel, activeCount: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.LocalShipping,
                value = activeCount.toString(),
                label = "Active Jobs",
            )
            StatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Engineering,
                value = vm.mechanics.size.toString(),
                label = "Mechanics On Duty",
                tint = MaterialTheme.colorScheme.secondary,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.AccountBalanceWallet,
                value = inr(vm.walletBalance),
                label = "S Khan Admin Wallet",
                tint = MaterialTheme.colorScheme.tertiary,
            )
            StatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Recycling,
                value = "${vm.scrap.size} lots",
                label = "Scrap Vaulted",
                tint = MaterialTheme.colorScheme.secondary,
            )
        }
    }
}

@Composable
private fun LiveJobRow(job: Job, onTrack: () -> Unit) {
    SkCard(Modifier.fillMaxWidth(), onClick = onTrack) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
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
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    job.serviceName,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "${job.customer} • ${job.regNo} • ${job.district}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(Icons.Filled.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun DirectivesGrid() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DirectiveCard(Modifier.weight(1f), Icons.Filled.Cancel, "No Punctures • No Air", "Strictly out of platform scope")
            DirectiveCard(Modifier.weight(1f), Icons.Filled.Lock, "50% Advance Lock", "Dispatch unlocks after advance hits S Khan wallet")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DirectiveCard(Modifier.weight(1f), Icons.Filled.Verified, "100% Original Parts", "Brand-matched only • zero jugaad")
            DirectiveCard(Modifier.weight(1f), Icons.Filled.Videocam, "Video Audit", "Opening & closing video on every job")
        }
    }
}

@Composable
private fun DirectiveCard(modifier: Modifier, icon: ImageVector, title: String, sub: String) {
    SkCard(modifier) {
        Icon(icon, null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(8.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun MechanicStrip(mechanics: List<Mechanic>) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(mechanics, key = { it.id }) { m -> MechanicCard(m) }
    }
}

@Composable
private fun MechanicCard(m: Mechanic) {
    SkCard(Modifier.width(220.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MechanicAvatar(m.name)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(m.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    m.district,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(Icons.Filled.Stars, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(3.dp))
            Text("${m.rating}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            m.skill,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "₹50/job incentive • tips 100% to mechanic • ${m.jobsDone} jobs",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.tertiary,
        )
    }
}

@Composable
private fun AuthorityCard() {
    SkCard(
        Modifier.fillMaxWidth(),
        borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.6f),
    ) {
        Row {
            Icon(
                Icons.Filled.MilitaryTech,
                null,
                Modifier.size(26.dp),
                tint = MaterialTheme.colorScheme.error,
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    "SUPREME AUTHORITY NOTICE",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black, letterSpacing = 0.6.sp),
                    color = MaterialTheme.colorScheme.error,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "S Khan is the sole owner, administrator and supreme controller of this heavy & EV platform. " +
                        "Any attempt to bypass S Khan's absolute authority results in immediate system shutdown and legal action.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
