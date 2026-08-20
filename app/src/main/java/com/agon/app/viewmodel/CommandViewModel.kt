package com.agon.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agon.app.data.AuditVerdict
import com.agon.app.data.FirCase
import com.agon.app.data.Invoice
import com.agon.app.data.InvoiceItem
import com.agon.app.data.Job
import com.agon.app.data.JobStatus
import com.agon.app.data.Mechanic
import com.agon.app.data.Repository
import com.agon.app.data.ScrapCategory
import com.agon.app.data.ScrapItem
import com.agon.app.data.ServiceDef
import com.agon.app.data.VehicleKind
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.abs
import kotlin.math.roundToInt

class CommandViewModel : ViewModel() {

    private val _jobs = mutableStateListOf(*Repository.seedJobs().toTypedArray())
    val jobs: List<Job> get() = _jobs

    private val _invoices = mutableStateListOf(*Repository.seedInvoices().toTypedArray())
    val invoices: List<Invoice> get() = _invoices

    private val _scrap = mutableStateListOf(*Repository.scrapItems().toTypedArray())
    val scrap: List<ScrapItem> get() = _scrap

    val firCases = mutableStateListOf(*Repository.firCases().toTypedArray())

    val suppliers = Repository.suppliers
    val mechanics = Repository.mechanics

    var walletBalance by mutableStateOf(124500)
        private set

    var payingJobId by mutableStateOf<String?>(null)
        private set

    var recordingJobId by mutableStateOf<String?>(null)
        private set

    private var nextJobNo = 2480
    private var nextInvNo = 1039
    private var nextFirNo = 143

    val events = MutableSharedFlow<String>(extraBufferCapacity = 32)

    fun notify(msg: String) {
        events.tryEmit(msg)
    }

    private fun updateJob(id: String, transform: (Job) -> Job) {
        val idx = _jobs.indexOfFirst { it.id == id }
        if (idx >= 0) _jobs[idx] = transform(_jobs[idx])
    }

    private fun pickMechanic(serviceId: String): Mechanic = when (serviceId) {
        "t_engine" -> mechanics[0]
        "t_wiring" -> mechanics[1]
        "t_body" -> mechanics[5]
        "e_controller" -> mechanics[3]
        else -> mechanics[4]
    }

    fun createBooking(
        kind: VehicleKind,
        brand: String,
        service: ServiceDef,
        customer: String,
        regNo: String,
        district: String,
        urgent: Boolean,
    ): Job {
        val parts = Repository.partsEstimate(service.id, brand)
        val job = Job(
            id = UUID.randomUUID().toString(),
            code = "SK-${nextJobNo++}",
            kind = kind,
            brand = brand,
            serviceId = service.id,
            serviceName = service.name,
            customer = customer,
            regNo = regNo.uppercase(),
            district = district,
            mechanic = pickMechanic(service.id),
            status = JobStatus.ADVANCE_PENDING,
            labor = service.baseLabor,
            parts = parts,
            advancePaid = false,
            urgent = urgent,
            createdAt = System.currentTimeMillis(),
            etaEndMillis = 0L,
            audit = AuditVerdict.NONE,
            flagged = false,
            events = listOf(
                "Booking registered • commercial papers verified",
                "Job LOCKED • awaiting 50% advance in S Khan Admin Wallet",
            ),
        )
        _jobs.add(0, job)
        notify("Booking ${job.code} registered • pay 50% advance to unlock dispatch")
        return job
    }

    fun payAdvance(jobId: String) {
        val job = _jobs.firstOrNull { it.id == jobId } ?: return
        if (job.advancePaid || payingJobId != null) return
        payingJobId = jobId
        viewModelScope.launch {
            delay(2200)
            walletBalance += job.advance
            val etaMinutes = (30..60).random()
            val etaEnd = System.currentTimeMillis() + etaMinutes * 60_000L
            updateJob(jobId) {
                it.copy(
                    status = JobStatus.DISPATCH_LOCKED,
                    advancePaid = true,
                    etaEndMillis = etaEnd,
                    events = it.events +
                        "50% advance secured in S Khan Admin Wallet • dispatch UNLOCKED" +
                        "${it.mechanic.name} assigned • ETA window 30–60 min",
                )
            }
            payingJobId = null
            notify("Advance secured • ${job.code} dispatched • ETA 30–60 min")
            delay(4000)
            updateJob(jobId) {
                it.copy(
                    status = JobStatus.MECHANIC_EN_ROUTE,
                    events = it.events + "Mechanic en route • zero-downtime protocol active",
                )
            }
            delay(7000)
            updateJob(jobId) {
                it.copy(
                    status = JobStatus.ON_SITE,
                    events = it.events + "Mechanic on site • opening video audit required before any part is opened",
                )
            }
            delay(5000)
            updateJob(jobId) {
                it.copy(
                    status = JobStatus.VIDEO_AUDIT,
                    events = it.events + "Video audit stage active • record the opening video",
                )
            }
        }
    }

    fun startOpeningVideo(jobId: String) {
        val job = _jobs.firstOrNull { it.id == jobId } ?: return
        if (job.audit != AuditVerdict.NONE || recordingJobId != null) return
        recordingJobId = jobId
        updateJob(jobId) {
            it.copy(
                audit = AuditVerdict.RECORDING,
                events = it.events + "Opening video recording started (live)",
            )
        }
        viewModelScope.launch {
            delay(2600)
            updateJob(jobId) {
                it.copy(
                    audit = AuditVerdict.AWAITING_VERDICT,
                    events = it.events + "Opening video uploaded • brand-match review in progress",
                )
            }
            recordingJobId = null
            notify("Opening video uploaded for ${job.code} • issue the verdict")
        }
    }

    fun submitVerdict(jobId: String, original: Boolean) {
        val job = _jobs.firstOrNull { it.id == jobId } ?: return
        if (job.audit != AuditVerdict.AWAITING_VERDICT) return
        if (original) {
            updateJob(jobId) {
                it.copy(
                    audit = AuditVerdict.BLUE_TICK,
                    status = JobStatus.IN_PROGRESS,
                    events = it.events + "BLUE TICK • 100% original brand-matched parts approved • work proceeding",
                )
            }
            notify("Blue Tick granted • work proceeding on ${job.code}")
        } else {
            val caseNo = "FIR-0${nextFirNo++}/2025"
            firCases.add(
                0,
                FirCase(
                    id = UUID.randomUUID().toString(),
                    caseNo = caseNo,
                    against = "Supplier + field staff + manufacturing source (${job.brand} job ${job.code})",
                    offence = "Sub-standard / duplicate part detected in opening video audit — part rejected & returned",
                    date = System.currentTimeMillis(),
                    status = "FIR AUTO-FILED",
                ),
            )
            updateJob(jobId) {
                it.copy(
                    audit = AuditVerdict.RED_TICK,
                    flagged = true,
                    events = it.events +
                        "RED TICK • duplicate part detected" +
                        "Part rejected • returned • $caseNo auto-filed under S Khan's authority",
                )
            }
            notify("RED TICK on ${job.code} • FIR auto-filed under S Khan's authority")
        }
    }

    fun reauditWithGenuineParts(jobId: String) {
        val job = _jobs.firstOrNull { it.id == jobId } ?: return
        if (job.audit != AuditVerdict.RED_TICK) return
        updateJob(jobId) {
            it.copy(
                audit = AuditVerdict.NONE,
                status = JobStatus.VIDEO_AUDIT,
                events = it.events + "Genuine ${it.brand} parts re-dispatched from authorized agency • re-audit",
            )
        }
        notify("Genuine ${job.brand} parts re-dispatched for ${job.code}")
    }

    fun completeJob(jobId: String) {
        val job = _jobs.firstOrNull { it.id == jobId } ?: return
        if (job.status == JobStatus.COMPLETED || job.audit != AuditVerdict.BLUE_TICK) return
        val invoice = buildInvoice(job)
        _invoices.add(0, invoice)
        updateJob(jobId) {
            it.copy(
                status = JobStatus.COMPLETED,
                events = it.events +
                    "Closing video recorded • job closed" +
                    "GST invoice ${invoice.id} issued • scrap recovered to S Khan vault",
            )
        }
        _scrap.add(0, scrapFromJob(job))
        notify("${job.code} completed • invoice ${invoice.id} • scrap deposited to S Khan vault")
    }

    private fun scrapFromJob(job: Job): ScrapItem = when (job.serviceId) {
        "t_engine" -> ScrapItem(
            id = UUID.randomUUID().toString(),
            label = "Old ${job.brand} engine components (recovered)",
            category = ScrapCategory.OLD_PART,
            qty = "1 set",
            videoProof = true,
            sourceJob = job.code,
            date = System.currentTimeMillis(),
        )
        "t_wiring" -> ScrapItem(
            id = UUID.randomUUID().toString(),
            label = "Old alternator + harness copper (${job.brand})",
            category = ScrapCategory.OLD_PART,
            qty = "1 set",
            videoProof = true,
            sourceJob = job.code,
            date = System.currentTimeMillis(),
        )
        "t_body" -> ScrapItem(
            id = UUID.randomUUID().toString(),
            label = "Commercial iron / steel scrap (${job.brand})",
            category = ScrapCategory.IRON_STEEL,
            qty = "${(40..90).random()} kg",
            videoProof = true,
            sourceJob = job.code,
            date = System.currentTimeMillis(),
        )
        "e_controller" -> ScrapItem(
            id = UUID.randomUUID().toString(),
            label = "Old Toto controller unit",
            category = ScrapCategory.OLD_PART,
            qty = "1 unit",
            videoProof = true,
            sourceJob = job.code,
            date = System.currentTimeMillis(),
        )
        else -> ScrapItem(
            id = UUID.randomUUID().toString(),
            label = "Dead Toto battery pack",
            category = ScrapCategory.DEAD_BATTERY,
            qty = "1 pack",
            videoProof = true,
            sourceJob = job.code,
            date = System.currentTimeMillis(),
        )
    }

    private fun buildInvoice(job: Job): Invoice {
        val items = Repository.partsBreakdown(job.serviceId, job.brand)
        val partsTotal = items.sumOf { it.price }
        val subtotal = partsTotal + job.labor
        val gst = (subtotal * Repository.GST_PCT / 100.0).roundToInt()
        val grandTotal = subtotal + gst
        val tip = 20 + abs(job.id.hashCode()) % 81
        return Invoice(
            id = "INV-${nextInvNo++}",
            jobCode = job.code,
            customer = job.customer,
            vehicleLabel = "${job.brand} • ${job.regNo}",
            date = System.currentTimeMillis(),
            items = items,
            laborTotal = job.labor,
            partsTotal = partsTotal,
            subtotal = subtotal,
            gst = gst,
            grandTotal = grandTotal,
            mechanicIncentive = Repository.MECHANIC_INCENTIVE,
            tip = tip,
            skhanShare = grandTotal - Repository.MECHANIC_INCENTIVE - tip,
        )
    }
}
