package com.agon.app.viewmodel

import androidx.lifecycle.ViewModel
import com.agon.app.data.Alert
import com.agon.app.data.Vehicle
import com.agon.app.data.VehicleStatus
import com.agon.app.data.VehicleType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CommandCenterViewModel : ViewModel() {
    private val _vehicles = MutableStateFlow<List<Vehicle>>(emptyList())
    val vehicles: StateFlow<List<Vehicle>> = _vehicles.asStateFlow()

    private val _alerts = MutableStateFlow<List<Alert>>(emptyList())
    val alerts: StateFlow<List<Alert>> = _alerts.asStateFlow()

    init {
        loadMockData()
    }

    private fun loadMockData() {
        _vehicles.value = listOf(
            Vehicle("V-101", "Bike Alpha", VehicleType.BIKE, VehicleStatus.MOVING, "Downtown Ave", 45, 80, "John Doe"),
            Vehicle("V-102", "Car Bravo", VehicleType.CAR, VehicleStatus.IDLE, "Main St Depot", 0, 45, "Sarah Smith"),
            Vehicle("V-103", "EV Charlie", VehicleType.EV, VehicleStatus.CHARGING, "Station 4", 0, 15, "Mike Johnson"),
            Vehicle("V-104", "Bike Delta", VehicleType.BIKE, VehicleStatus.MOVING, "Uptown Blvd", 55, 60, "Emma Davis"),
            Vehicle("V-105", "EV Echo", VehicleType.EV, VehicleStatus.MOVING, "Highway 1", 85, 42, "Chris Lee"),
            Vehicle("V-106", "Car Foxtrot", VehicleType.CAR, VehicleStatus.MAINTENANCE, "Garage B", 0, 10, "N/A"),
            Vehicle("V-107", "Bike Gamma", VehicleType.BIKE, VehicleStatus.MOVING, "Westside", 30, 90, "Tom Hanks"),
            Vehicle("V-108", "EV Horizon", VehicleType.EV, VehicleStatus.CHARGING, "Station 2", 0, 99, "Alice Wong")
        )

        _alerts.value = listOf(
            Alert("A-001", "Low Battery Warning (15%)", "V-103", "10:42 AM", true),
            Alert("A-002", "Speed Limit Exceeded", "V-105", "10:40 AM", true),
            Alert("A-003", "Maintenance Scheduled", "V-106", "09:00 AM", false)
        )
    }
}
