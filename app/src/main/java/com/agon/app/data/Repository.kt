package com.agon.app.data

object Repository {

    const val HELPLINE_DISPLAY = "+91 8651522418"
    const val HELPLINE_TEL = "tel:+918651522418"
    const val GST_PCT = 5
    const val MECHANIC_INCENTIVE = 50

    val mechanics = listOf(
        Mechanic("m1", "Rahim Khan", "Patna", "Heavy diesel engine specialist", 4.9, 312),
        Mechanic("m2", "Sunil Yadav", "Gaya", "Commercial electrical & alternator", 4.8, 268),
        Mechanic("m3", "Arjun Prasad", "Muzaffarpur", "Multi-axle & structural repair", 4.9, 190),
        Mechanic("m4", "Imran Ali", "Darbhanga", "EV controller & motor wiring", 4.8, 224),
        Mechanic("m5", "Deepak Kumar", "Nalanda", "Toto battery specialist", 4.7, 176),
        Mechanic("m6", "Vijay Singh", "Bhagalpur", "Heavy body & denting", 4.8, 205),
    )

    val truckServices = listOf(
        ServiceDef(
            id = "t_engine",
            kind = VehicleKind.HEAVY_TRUCK,
            name = "Engine Work — Heavy Diesel / Commercial",
            subtitle = "Overhaul • injection pump • turbo • clutch",
            rateNote = "Industrial-tier custom labor",
            baseLabor = 12000,
            iconKey = "engine",
        ),
        ServiceDef(
            id = "t_wiring",
            kind = VehicleKind.HEAVY_TRUCK,
            name = "Wiring Work — Electrical • Dash • Alternator",
            subtitle = "Full commercial harness, dashboard & alternator",
            rateNote = "Heavy-duty specialized labor",
            baseLabor = 4500,
            iconKey = "wiring",
        ),
        ServiceDef(
            id = "t_body",
            kind = VehicleKind.HEAVY_TRUCK,
            name = "Body Parts & Structural Repair",
            subtitle = "Accidental denting • body part replacement",
            rateNote = "Heavy accidental rates",
            baseLabor = 8000,
            iconKey = "body",
        ),
    )

    val totoServices = listOf(
        ServiceDef(
            id = "e_controller",
            kind = VehicleKind.E_RICKSHAW,
            name = "Controller & Motor Wiring",
            subtitle = "EV diagnostics • controller • motor harness",
            rateNote = "Specialized EV wiring labor",
            baseLabor = 1800,
            iconKey = "controller",
        ),
        ServiceDef(
            id = "e_battery",
            kind = VehicleKind.E_RICKSHAW,
            name = "Battery Management & Replacement",
            subtitle = "Health check • charging • certified replacement",
            rateNote = "Dedicated battery rates",
            baseLabor = 6500,
            iconKey = "battery",
        ),
    )

    fun servicesFor(kind: VehicleKind): List<ServiceDef> =
        if (kind == VehicleKind.HEAVY_TRUCK) truckServices else totoServices

    data class BrandOption(val name: String, val sub: String)

    fun brandsFor(kind: VehicleKind): List<BrandOption> =
        if (kind == VehicleKind.HEAVY_TRUCK) {
            listOf(
                BrandOption("TATA", "Prima • Signa • Ultra"),
                BrandOption("ASHOK LEYLAND", "AVTR • Boss • Ecomet"),
                BrandOption("MAHINDRA TRUCKS", "Blazo • Jayo"),
                BrandOption("MULTI-AXLE CARGO", "18-wheeler • trailer rigs"),
            )
        } else {
            listOf(BrandOption("CERTIFIED EV TOTO", "Lithium & lead-acid Toto units"))
        }

    fun partsBreakdown(serviceId: String, brand: String): List<InvoiceItem> = when (serviceId) {
        "t_engine" -> listOf(InvoiceItem("$brand genuine engine overhaul kit (OEM)", 1, 9500))
        "t_wiring" -> listOf(InvoiceItem("$brand OEM harness + alternator components", 1, 2200))
        "t_body" -> listOf(InvoiceItem("$brand genuine body panels & structural steel", 1, 11000))
        "e_controller" -> listOf(InvoiceItem("Certified EV controller + wiring kit", 1, 1400))
        "e_battery" -> listOf(
            InvoiceItem("Certified Toto lithium battery pack", 1, 24000),
            InvoiceItem("Battery health check & fast charging", 1, 600),
        )
        else -> emptyList()
    }

    fun partsEstimate(serviceId: String, brand: String): Int =
        partsBreakdown(serviceId, brand).sumOf { it.price }

    val suppliers = listOf(
        Supplier(
            id = "s1",
            name = "Tata Commercial Genuine Parts Agency",
            brandServe = "TATA",
            detail = "OEM heavy truck parts • wholesale",
            gstin = "GSTIN 10AAACT2210F1Z5",
            status = SupplierStatus.AUTHORIZED,
            note = "Direct integration • sealed brand-matched crates",
        ),
        Supplier(
            id = "s2",
            name = "Ashok Leyland OEM Distributor",
            brandServe = "ASHOK LEYLAND",
            detail = "AVTR / Boss genuine components",
            gstin = "GSTIN 10AABCA4412K1Z3",
            status = SupplierStatus.AUTHORIZED,
            note = "Direct integration • sealed brand-matched crates",
        ),
        Supplier(
            id = "s3",
            name = "Mahindra Truck Parts Hub",
            brandServe = "MAHINDRA TRUCKS",
            detail = "Blazo / Jayo original parts",
            gstin = "GSTIN 10AAHCM8821P1Z9",
            status = SupplierStatus.AUTHORIZED,
            note = "Direct integration • sealed brand-matched crates",
        ),
        Supplier(
            id = "s4",
            name = "Certified EV Toto & Battery Supply Co.",
            brandServe = "EV / TOTO",
            detail = "Certified cells • controllers • chargers",
            gstin = "GSTIN 10AAJCE6614Q1Z2",
            status = SupplierStatus.AUTHORIZED,
            note = "Certified battery supply with serial-locked packs",
        ),
        Supplier(
            id = "s5",
            name = "Bharat Road Spares Traders",
            brandServe = "MIXED",
            detail = "Former vendor • blacklisted",
            gstin = "GSTIN 10AADCB9932L1Z7",
            status = SupplierStatus.FLAGGED,
            note = "Duplicate filters supplied to a Tata unit — FIR auto-filed",
        ),
    )

    fun seedJobs(): List<Job> {
        val now = System.currentTimeMillis()
        return listOf(
            Job(
                id = "seed1",
                code = "SK-2479",
                kind = VehicleKind.E_RICKSHAW,
                brand = "CERTIFIED EV TOTO",
                serviceId = "e_battery",
                serviceName = "Battery Management & Replacement",
                customer = "Md. Salim",
                regNo = "BR 09 EV 1123",
                district = "Nalanda",
                mechanic = mechanics[4],
                status = JobStatus.MECHANIC_EN_ROUTE,
                labor = 6500,
                parts = 24600,
                advancePaid = true,
                urgent = true,
                createdAt = now - 22 * 60_000L,
                etaEndMillis = now + 26 * 60_000L,
                audit = AuditVerdict.NONE,
                flagged = false,
                events = listOf(
                    "Booking registered • verification cleared",
                    "50% advance ₹15,550 secured in S Khan Admin Wallet",
                    "Dispatch unlocked • Deepak Kumar assigned",
                    "Mechanic en route • zero-downtime protocol",
                ),
            ),
            Job(
                id = "seed2",
                code = "SK-2478",
                kind = VehicleKind.HEAVY_TRUCK,
                brand = "TATA",
                serviceId = "t_engine",
                serviceName = "Engine Work — Heavy Diesel / Commercial",
                customer = "Prakash Transport Co.",
                regNo = "BR 01 GB 4421",
                district = "Patna",
                mechanic = mechanics[0],
                status = JobStatus.IN_PROGRESS,
                labor = 12000,
                parts = 9500,
                advancePaid = true,
                urgent = false,
                createdAt = now - 3 * 3600_000L,
                etaEndMillis = 0L,
                audit = AuditVerdict.BLUE_TICK,
                flagged = false,
                events = listOf(
                    "Booking registered • verification cleared",
                    "50% advance ₹10,750 secured in S Khan Admin Wallet",
                    "Rahim Khan reached site • Patna",
                    "Opening video uploaded • TATA OEM kit verified",
                    "BLUE TICK • 100% original brand-matched parts approved",
                ),
            ),
            Job(
                id = "seed3",
                code = "SK-2476",
                kind = VehicleKind.HEAVY_TRUCK,
                brand = "ASHOK LEYLAND",
                serviceId = "t_wiring",
                serviceName = "Wiring Work — Electrical • Dash • Alternator",
                customer = "Singh Logistics",
                regNo = "BR 05 GC 8874",
                district = "Gaya",
                mechanic = mechanics[1],
                status = JobStatus.COMPLETED,
                labor = 4500,
                parts = 2200,
                advancePaid = true,
                urgent = false,
                createdAt = now - 26 * 3600_000L,
                etaEndMillis = 0L,
                audit = AuditVerdict.BLUE_TICK,
                flagged = false,
                events = listOf(
                    "Booking registered • verification cleared",
                    "50% advance ₹3,350 secured in S Khan Admin Wallet",
                    "BLUE TICK • OEM harness verified",
                    "Closing video recorded • job closed • INV-1038 issued",
                ),
            ),
        )
    }

    fun seedInvoices(): List<Invoice> {
        val now = System.currentTimeMillis()
        return listOf(
            Invoice(
                id = "INV-1038",
                jobCode = "SK-2476",
                customer = "Singh Logistics",
                vehicleLabel = "ASHOK LEYLAND • BR 05 GC 8874",
                date = now - 25 * 3600_000L,
                items = listOf(InvoiceItem("ASHOK LEYLAND OEM harness + alternator components", 1, 2200)),
                laborTotal = 4500,
                partsTotal = 2200,
                subtotal = 6700,
                gst = 335,
                grandTotal = 7035,
                mechanicIncentive = MECHANIC_INCENTIVE,
                tip = 60,
                skhanShare = 6925,
            ),
            Invoice(
                id = "INV-1037",
                jobCode = "SK-2470",
                customer = "Rina Devi",
                vehicleLabel = "CERTIFIED EV TOTO • BR 09 EV 0912",
                date = now - 49 * 3600_000L,
                items = listOf(
                    InvoiceItem("Certified Toto lithium battery pack", 1, 24000),
                    InvoiceItem("Battery health check & fast charging", 1, 600),
                ),
                laborTotal = 6500,
                partsTotal = 24600,
                subtotal = 31100,
                gst = 1555,
                grandTotal = 32655,
                mechanicIncentive = MECHANIC_INCENTIVE,
                tip = 80,
                skhanShare = 32525,
            ),
        )
    }

    fun scrapItems(): List<ScrapItem> {
        val now = System.currentTimeMillis()
        return listOf(
            ScrapItem(
                id = "sc1",
                label = "Commercial iron / steel scrap",
                category = ScrapCategory.IRON_STEEL,
                qty = "240 kg",
                videoProof = true,
                sourceJob = "SK-2471",
                date = now - 2 * 86400_000L,
            ),
            ScrapItem(
                id = "sc2",
                label = "Old TATA differential housing",
                category = ScrapCategory.OLD_PART,
                qty = "1 unit",
                videoProof = true,
                sourceJob = "SK-2468",
                date = now - 3 * 86400_000L,
            ),
            ScrapItem(
                id = "sc3",
                label = "Dead Toto lithium battery packs",
                category = ScrapCategory.DEAD_BATTERY,
                qty = "6 packs",
                videoProof = true,
                sourceJob = "SK-2465",
                date = now - 4 * 86400_000L,
            ),
            ScrapItem(
                id = "sc4",
                label = "Old brake drum set (heavy truck)",
                category = ScrapCategory.OLD_PART,
                qty = "4 pcs",
                videoProof = false,
                sourceJob = "SK-2479",
                date = now - 5 * 3600_000L,
            ),
        )
    }

    fun firCases(): List<FirCase> = listOf(
        FirCase(
            id = "f1",
            caseNo = "FIR-0142/2025",
            against = "Bharat Road Spares Traders + field staff + manufacturing source",
            offence = "Duplicate oil filters pushed into a TATA unit — caught in opening video audit",
            date = System.currentTimeMillis() - 6 * 86400_000L,
            status = "CHARGESHEET FILED",
        ),
    )
}
