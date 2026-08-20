package com.agon.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agon.app.data.Vehicle
import com.agon.app.data.VehicleStatus
import com.agon.app.data.VehicleType
import com.agon.app.ui.theme.StatusAlert
import com.agon.app.ui.theme.StatusCharging
import com.agon.app.ui.theme.StatusIdle
import com.agon.app.ui.theme.StatusMoving
import com.agon.app.viewmodel.CommandCenterViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FleetScreen(viewModel: CommandCenterViewModel = viewModel()) {
    val vehicles by viewModel.vehicles.collectAsState()
    var selectedFilter by remember { mutableStateOf<VehicleType?>(null) }

    val filteredVehicles = if (selectedFilter == null) vehicles else vehicles.filter { it.type == selectedFilter }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Fleet Management", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Filters
            ScrollableTabRow(
                selectedTabIndex = if (selectedFilter == null) 0 else VehicleType.values().indexOf(selectedFilter) + 1,
                edgePadding = 16.dp,
                containerColor = MaterialTheme.colorScheme.background,
                divider = {}
            ) {
                FilterChip(
                    selected = selectedFilter == null,
                    onClick = { selectedFilter = null },
                    label = { Text("All") },
                    modifier = Modifier.padding(end = 8.dp)
                )
                VehicleType.values().forEach { type ->
                    FilterChip(
                        selected = selectedFilter == type,
                        onClick = { selectedFilter = type },
                        label = { Text(type.name) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredVehicles) { vehicle ->
                    FleetVehicleCard(vehicle)
                }
            }
        }
    }
}

@Composable
fun FleetVehicleCard(vehicle: Vehicle) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val icon = when (vehicle.type) {
                    VehicleType.BIKE -> Icons.Default.TwoWheeler
                    VehicleType.CAR -> Icons.Default.DirectionsCar
                    VehicleType.EV -> Icons.Default.ElectricCar
                }
                
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = vehicle.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = vehicle.id,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                
                val (statusColor, statusText) = when (vehicle.status) {
                    VehicleStatus.MOVING -> StatusMoving to "MOVING"
                    VehicleStatus.IDLE -> StatusIdle to "IDLE"
                    VehicleStatus.CHARGING -> StatusCharging to "CHARGING"
                    VehicleStatus.MAINTENANCE -> StatusAlert to "MAINT"
                }
                
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(statusColor.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }
            }
            
            Divider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FleetDetailItem(Icons.Default.Person, vehicle.driverName)
                FleetDetailItem(Icons.Default.LocationOn, vehicle.location)
                FleetDetailItem(
                    if (vehicle.type == VehicleType.EV) Icons.Default.BatteryFull else Icons.Default.LocalGasStation,
                    "${vehicle.batteryOrFuel}%"
                )
            }
        }
    }
}

@Composable
fun FleetDetailItem(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
        )
    }
}
