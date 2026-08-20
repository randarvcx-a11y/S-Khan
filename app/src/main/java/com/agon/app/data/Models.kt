package com.agon.app.data

enum class VehicleKind(val label: String, val short: String) {
    HEAVY_TRUCK("Heavy Commercial Truck", "TRUCK"),
    E_RICKSHAW("E-Rickshaw (Toto)", "TOTO"),
}

data class ServiceDef(
    val id: String,
    val kind: VehicleKind,
    val name: String,
    val subtitle: String,
    val rateNote: String,
    val baseLabor: Int,
    val iconKey: String,
)

enum class JobStatus(val label: String, val step: Int) {
    ADVANCE_PENDING("Advance Pending", 0),
    DISPATCH_LOCKED("Dispatch Queued", 1),
    MECHANIC_EN_ROUTE("Mechanic En Route", 2),
    ON_SITE("On Site", 3),
    VIDEO_AUDIT("Video Audit", 4),
    IN_PROGRESS("Work In Progress", 5),
    COMPLETED("Completed", 6),
}

enum class AuditVerdict { NONE, RECORDING, AWAITING_VERDICT, BLUE_TICK, RED_TICK }

data class Mechanic(
    val id: String,
    val name: String,
    val district: String,
    val skill: String,
    val rating: Double,
    val jobsDone: Int,
)

enum class SupplierStatus { AUTHORIZED, FLAGGED }

data class Supplier(
    val id: String,
    val name: String,
    val brandServe: String,
    val detail: String,
    val gstin: String,
    val status: SupplierStatus,
    val note: String,
)

data class Job(
    val id: String,
    val code: String,
    val kind: VehicleKind,
    val brand: String,
    val serviceId: String,
    val serviceName: String,
    val customer: String,
    val regNo: String,
    val district: String,
    val mechanic: Mechanic,
    val status: JobStatus,
    val labor: Int,
    val parts: Int,
    val advancePaid: Boolean,
    val urgent: Boolean,
    val createdAt: Long,
    val etaEndMillis: Long,
    val audit: AuditVerdict,
    val flagged: Boolean,
    val events: List<String>,
) {
    val estimate: Int get() = labor + parts
    val advance: Int get() = (labor + parts) / 2
}

data class InvoiceItem(val desc: String, val qty: Int, val price: Int)

data class Invoice(
    val id: String,
    val jobCode: String,
    val customer: String,
    val vehicleLabel: String,
    val date: Long,
    val items: List<InvoiceItem>,
    val laborTotal: Int,
    val partsTotal: Int,
    val subtotal: Int,
    val gst: Int,
    val grandTotal: Int,
    val mechanicIncentive: Int,
    val tip: Int,
    val skhanShare: Int,
)

enum class ScrapCategory { IRON_STEEL, OLD_PART, DEAD_BATTERY }

data class ScrapItem(
    val id: String,
    val label: String,
    val category: ScrapCategory,
    val qty: String,
    val videoProof: Boolean,
    val sourceJob: String,
    val date: Long,
)

data class FirCase(
    val id: String,
    val caseNo: String,
    val against: String,
    val offence: String,
    val date: Long,
    val status: String,
)
