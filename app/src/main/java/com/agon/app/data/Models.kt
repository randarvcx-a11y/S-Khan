package com.agon.app.data

enum class VehicleType {
    BIKE, CAR, EV
}

enum class VehicleStatus {
    MOVING, IDLE, CHARGING, MAINTENANCE
}

data class Vehicle(
    val id: String,
    val name: String,
    val type: VehicleType,
    val status: VehicleStatus,
    val location: String,
    val speed: Int, // km/h
    val batteryOrFuel: Int, // percentage
    val driverName: String
)

data class Alert(
    val id: String,
    val message: String,
    val vehicleId: String,
    val timestamp: String,
    val isCritical: Boolean
)
