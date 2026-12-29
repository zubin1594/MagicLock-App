package com.example.data.repo

import com.example.data.api.BroadcastItem
import com.example.data.api.KnowledgeItem
import com.example.data.api.LocationPingRecord
import com.example.data.api.OrderItem
import com.example.data.api.ProductItem
import com.example.data.api.UserProfile

object DemoData {
    val demoDistributor = UserProfile(
        id = 101,
        userCode = "ML-DIST-014",
        fullName = "Rajesh Verma",
        email = "rajesh.dist@magiclockdc.com",
        phone = "9820411220",
        role = "Distributor",
        parentId = 1,
        parentName = "Magic Lock India HQ",
        state = "Maharashtra",
        city = "Mumbai",
        aadhaar = "4821 9034 6118",
        address = "Shop 14, Lamington Road Security Hub",
        pinCode = "400007",
        dob = "1986-05-14",
        bloodGroup = "O+"
    )

    val demoDealer = UserProfile(
        id = 204,
        userCode = "ML-DLR-204",
        fullName = "Amit Sharma",
        email = "amit.dealer@magiclockdc.com",
        phone = "9819223344",
        role = "Dealer",
        parentId = 101,
        parentName = "Rajesh Verma (West Zone Dist.)",
        state = "Maharashtra",
        city = "Pune",
        aadhaar = "7312 5509 8421",
        address = "FC Road Hardware Plaza, Shop 8",
        pinCode = "411004",
        dob = "1991-09-22",
        bloodGroup = "B+"
    )

    val demoTelecaller = UserProfile(
        id = 309,
        userCode = "ML-TEL-009",
        fullName = "Priya Deshmukh",
        email = "priya.tele@magiclockdc.com",
        phone = "9867004411",
        role = "Telecaller",
        parentId = 1,
        parentName = "Magic Lock India HQ",
        state = "Maharashtra",
        city = "Navi Mumbai",
        aadhaar = "6219 4012 7734",
        address = "Sector 19 Vashi Support Desk",
        pinCode = "400703",
        dob = "1995-02-11",
        bloodGroup = "A+"
    )

    val dealers: MutableList<UserProfile> = mutableListOf(
        demoDealer,
        UserProfile(
            id = 205,
            userCode = "ML-DLR-205",
            fullName = "Suresh Patel",
            email = "suresh.patel@magiclockdc.com",
            phone = "9825109922",
            role = "Dealer",
            parentId = 101,
            parentName = "Rajesh Verma",
            state = "Gujarat",
            city = "Ahmedabad",
            aadhaar = "5501 2298 1143",
            address = "CG Road Safe Centre",
            pinCode = "380009"
        ),
        UserProfile(
            id = 206,
            userCode = "ML-DLR-206",
            fullName = "Vikram Nair",
            email = "vikram.nair@magiclockdc.com",
            phone = "9845112299",
            role = "Dealer",
            parentId = 101,
            parentName = "Rajesh Verma",
            state = "Karnataka",
            city = "Bengaluru",
            aadhaar = "8891 3402 5567",
            address = "SP Road Locking Solutions",
            pinCode = "560002"
        ),
        UserProfile(
            id = 207,
            userCode = "ML-DLR-207",
            fullName = "Neha Kulkarni",
            email = "neha.k@magiclockdc.com",
            phone = "9765441100",
            role = "Dealer",
            parentId = 101,
            parentName = "Rajesh Verma",
            state = "Maharashtra",
            city = "Nagpur",
            aadhaar = "3319 8820 4412",
            address = "Sitabuldi Main Hardware Market",
            pinCode = "440012"
        )
    )

    val products: List<ProductItem> = listOf(
        ProductItem(
            id = 1,
            sku = "ML-SD-PRO9",
            name = "Magic Lock Biometric Pro X9",
            category = "Smart Door Locks",
            description = "Fingerprint, PIN, RFID & mobile unlock with hardened steel mortise and 3-year theft cover.",
            price = 14999.0,
            mrp = 18999.0,
            gstPercent = 18.0,
            warrantyMonths = 36,
            insuranceEligible = true,
            insuranceCoverAmount = 150000.0,
            stockQty = 48,
            certification = "ISO 9001 • New India Assurance"
        ),
        ProductItem(
            id = 2,
            sku = "ML-SH-700",
            name = "Magic Lock Shutter Guard 700",
            category = "Shutter Locks",
            description = "Heavy-duty anti-cut shop shutter siren lock with drill-proof brass cylinder & SMS alert.",
            price = 6499.0,
            mrp = 8299.0,
            gstPercent = 18.0,
            warrantyMonths = 24,
            insuranceEligible = true,
            insuranceCoverAmount = 100000.0,
            stockQty = 92,
            certification = "IS 1210 • Anti-Theft Certified"
        ),
        ProductItem(
            id = 3,
            sku = "ML-SF-DIGITAL",
            name = "Magic Lock VaultSafe Digital 35L",
            category = "Home & Office Safes",
            description = "Fire-resistant steel digital safe with dual locking bolts and emergency override key.",
            price = 11499.0,
            mrp = 14999.0,
            gstPercent = 18.0,
            warrantyMonths = 24,
            insuranceEligible = true,
            insuranceCoverAmount = 200000.0,
            stockQty = 27,
            certification = "Fire Rated • NIA Cover Eligible"
        ),
        ProductItem(
            id = 4,
            sku = "ML-MD-BRASS",
            name = "Magic Lock Ultra Brass Mortise",
            category = "Smart Door Locks",
            description = "6-lever solid brass main door lock with laser-dimple keys and tamper shield.",
            price = 3899.0,
            mrp = 4999.0,
            gstPercent = 18.0,
            warrantyMonths = 24,
            insuranceEligible = true,
            insuranceCoverAmount = 75000.0,
            stockQty = 134,
            certification = "BIS Marked"
        )
    )

    val orders: MutableList<OrderItem> = mutableListOf(
        OrderItem(
            id = 5001,
            orderNumber = "ML-2026-5001",
            productName = "Magic Lock Biometric Pro X9",
            sku = "ML-SD-PRO9",
            amountCharged = 17699.0,
            orderDate = "2026-12-28",
            createdBy = 101,
            createdByName = "Rajesh Verma",
            createdByRole = "Distributor",
            customerName = "Rohan Mehta",
            customerPhone = "9820112233",
            customerEmail = "rohan.mehta@example.com",
            customerAddress = "402 Sea View Residency, Bandra West",
            customerCity = "Mumbai",
            customerPin = "400050",
            customerState = "Maharashtra",
            customerAadhaarMasked = "XXXX XXXX 4109",
            paymentMode = "UPI",
            paymentStatus = "Paid",
            policyNumber = "NIA-ML-26-88412",
            insuranceType = "Regular",
            coverageAmount = 150000.0,
            startDate = "2026-12-28",
            endDate = "2027-12-27",
            warrantyEndDate = "2029-12-27",
            pdfUrl = "https://magiclockdc.com/api/v1/insurance_pdf.php?id=5001"
        ),
        OrderItem(
            id = 5002,
            orderNumber = "ML-2026-5002",
            productName = "Magic Lock Shutter Guard 700",
            sku = "ML-SH-700",
            amountCharged = 7669.0,
            orderDate = "2026-12-26",
            createdBy = 204,
            createdByName = "Amit Sharma",
            createdByRole = "Dealer",
            customerName = "Ganesh Jewellers",
            customerPhone = "9819776655",
            customerEmail = "ganesh.j@example.com",
            customerAddress = "Shop 3, Laxmi Road",
            customerCity = "Pune",
            customerPin = "411030",
            customerState = "Maharashtra",
            customerAadhaarMasked = "XXXX XXXX 9231",
            paymentMode = "Bank Transfer",
            paymentStatus = "Paid",
            policyNumber = "NIA-ML-26-87901",
            insuranceType = "Renewed",
            coverageAmount = 100000.0,
            startDate = "2026-12-26",
            endDate = "2027-12-25",
            warrantyEndDate = "2028-12-25",
            pdfUrl = "https://magiclockdc.com/api/v1/insurance_pdf.php?id=5002"
        ),
        OrderItem(
            id = 5003,
            orderNumber = "ML-2026-5003",
            productName = "Magic Lock VaultSafe Digital 35L",
            sku = "ML-SF-DIGITAL",
            amountCharged = 13569.0,
            orderDate = "2026-12-22",
            createdBy = 205,
            createdByName = "Suresh Patel",
            createdByRole = "Dealer",
            customerName = "Kiran Desai",
            customerPhone = "9825334455",
            customerEmail = "kiran.d@example.com",
            customerAddress = "B-12 Navrangpura Heights",
            customerCity = "Ahmedabad",
            customerPin = "380009",
            customerState = "Gujarat",
            customerAadhaarMasked = "XXXX XXXX 6640",
            paymentMode = "Cash",
            paymentStatus = "Pending",
            policyNumber = "NIA-ML-26-87544",
            insuranceType = "Regular",
            coverageAmount = 200000.0,
            startDate = "2026-12-22",
            endDate = "2027-12-21",
            warrantyEndDate = "2028-12-21",
            pdfUrl = "https://magiclockdc.com/api/v1/insurance_pdf.php?id=5003"
        ),
        OrderItem(
            id = 5004,
            orderNumber = "ML-2026-5004",
            productName = "Magic Lock Biometric Pro X9",
            sku = "ML-SD-PRO9",
            amountCharged = 17699.0,
            orderDate = "2026-12-19",
            createdBy = 206,
            createdByName = "Vikram Nair",
            createdByRole = "Dealer",
            customerName = "Meera Rao",
            customerPhone = "9845667788",
            customerEmail = "meera.rao@example.com",
            customerAddress = "18 Indiranagar 100ft Rd",
            customerCity = "Bengaluru",
            customerPin = "560038",
            customerState = "Karnataka",
            customerAadhaarMasked = "XXXX XXXX 1187",
            paymentMode = "UPI",
            paymentStatus = "Paid",
            policyNumber = "NIA-ML-26-87219",
            insuranceType = "Renewed",
            coverageAmount = 150000.0,
            startDate = "2026-12-19",
            endDate = "2027-12-18",
            warrantyEndDate = "2029-12-18",
            pdfUrl = "https://magiclockdc.com/api/v1/insurance_pdf.php?id=5004"
        ),
        OrderItem(
            id = 5005,
            orderNumber = "ML-2026-5005",
            productName = "Magic Lock Shutter Guard 700",
            sku = "ML-SH-700",
            amountCharged = 7669.0,
            orderDate = "2026-12-14",
            createdBy = 207,
            createdByName = "Neha Kulkarni",
            createdByRole = "Dealer",
            customerName = "Apex Medical Store",
            customerPhone = "9765001122",
            customerEmail = "apex.med@example.com",
            customerAddress = "Dharampeth Main Square",
            customerCity = "Nagpur",
            customerPin = "440010",
            customerState = "Maharashtra",
            customerAadhaarMasked = "XXXX XXXX 7723",
            paymentMode = "Card",
            paymentStatus = "Partial",
            policyNumber = "NIA-ML-26-86992",
            insuranceType = "Regular",
            coverageAmount = 100000.0,
            startDate = "2026-12-14",
            endDate = "2027-12-13",
            warrantyEndDate = "2028-12-13",
            pdfUrl = "https://magiclockdc.com/api/v1/insurance_pdf.php?id=5005"
        ),
        OrderItem(
            id = 5006,
            orderNumber = "ML-2026-5006",
            productName = "Magic Lock Ultra Brass Mortise",
            sku = "ML-MD-BRASS",
            amountCharged = 4601.0,
            orderDate = "2026-12-10",
            createdBy = 101,
            createdByName = "Rajesh Verma",
            createdByRole = "Distributor",
            customerName = "Prakash Joshi",
            customerPhone = "9821998877",
            customerEmail = "prakash.j@example.com",
            customerAddress = "101 Shivaji Park, Dadar",
            customerCity = "Mumbai",
            customerPin = "400028",
            customerState = "Maharashtra",
            customerAadhaarMasked = "XXXX XXXX 3054",
            paymentMode = "UPI",
            paymentStatus = "Paid",
            policyNumber = "NIA-ML-26-86510",
            insuranceType = "Regular",
            coverageAmount = 75000.0,
            startDate = "2026-12-10",
            endDate = "2027-12-09",
            warrantyEndDate = "2028-12-09",
            pdfUrl = "https://magiclockdc.com/api/v1/insurance_pdf.php?id=5006"
        )
    )

    val broadcasts: MutableList<BroadcastItem> = mutableListOf(
        BroadcastItem(
            id = 1,
            title = "Festive Partner Bonus Scheme Live!",
            message = "Punch 10+ Biometric Pro X9 orders this month to unlock 4% extra distributor margin plus priority dispatch across India.",
            linkUrl = "https://magiclockdc.com",
            linkLabel = "View Scheme",
            priority = "Urgent",
            isRead = false,
            createdAt = "2 hrs ago"
        ),
        BroadcastItem(
            id = 2,
            title = "New India Assurance Renewal Rate Updated",
            message = "Annual theft cover renewal now starts at Rs 999 for Shutter Guard 700 and Rs 1,299 for Biometric Pro X9 with instant PDF certificate.",
            linkUrl = "https://magiclockdc.com",
            linkLabel = "Policy Details",
            priority = "High",
            isRead = false,
            createdAt = "Yesterday"
        ),
        BroadcastItem(
            id = 3,
            title = "Updated Brass Mortise Installation Guide",
            message = "Follow the new 6-lever alignment video on our YouTube channel to prevent latch drag and ensure full warranty compliance.",
            linkUrl = "https://www.youtube.com/@magiclockdc",
            linkLabel = "Watch Video",
            priority = "Normal",
            isRead = true,
            createdAt = "3 days ago"
        )
    )

    val knowledgeBase: List<KnowledgeItem> = listOf(
        KnowledgeItem(
            id = 1,
            title = "How to Renew Theft Insurance Policy",
            answer = "Open the app, tap the + button or Guest Renew card, select the order/policy number, choose Razorpay or PayU payment, and enter your transaction ID. The renewed New India Assurance certificate PDF is generated immediately.",
            category = "Insurance",
            lang = "en",
            sourceUrl = "https://magiclockdc.com/insurance"
        ),
        KnowledgeItem(
            id = 2,
            title = "New India Assurance Claim Steps",
            answer = "In case of burglary or forced lock damage: (1) File an FIR within 24 hours, (2) Take clear photos of the damaged Magic Lock and door/shutter, (3) Share policy PDF, invoice, and FIR on WhatsApp +91 9167320962 within 48 hours.",
            category = "Claims",
            lang = "en",
            sourceUrl = "https://magiclockdc.com/claims"
        ),
        KnowledgeItem(
            id = 3,
            title = "Warranty Duration & Registration",
            answer = "Biometric Pro X9 carries 36 months warranty while Shutter Guard 700, VaultSafe Digital 35L, and Ultra Brass Mortise include 24 months warranty. Customers can register using their invoice photo under Guest Warranty Registration.",
            category = "Warranty",
            lang = "en",
            sourceUrl = "https://magiclockdc.com/warranty"
        ),
        KnowledgeItem(
            id = 4,
            title = "Distributor & Sub-Dealer Order Scoping",
            answer = "Distributors view their own direct orders plus all sub-dealer orders with filter chips (All Network, My Direct, or Specific Dealer). Dealers only view and export their own orders and invoices.",
            category = "Portal",
            lang = "en",
            sourceUrl = "https://magiclockdc.com/partners"
        ),
        KnowledgeItem(
            id = 5,
            title = "Magic Lock Biometric Pro X9 Reset & Battery",
            answer = "Pro X9 uses 4 AA alkaline batteries with low-battery voice alert. If drained, use the external USB-C emergency port. To reset fingerprints, press and hold the interior reset button for 5 seconds until two beeps sound.",
            category = "Technical",
            lang = "en",
            sourceUrl = "https://magiclockdc.com/support"
        ),
        KnowledgeItem(
            id = 6,
            title = "Official Support & WhatsApp Helpline",
            answer = "Reach Magic Lock DC Customer & Partner Support on WhatsApp at +91 9167320962 (Mon-Sat, 9:30 AM to 7:00 PM IST) or visit magiclockdc.com.",
            category = "Support",
            lang = "en",
            sourceUrl = "https://magiclockdc.com/contact"
        )
    )

    val locations: MutableList<LocationPingRecord> = mutableListOf(
        LocationPingRecord(
            id = 1,
            userName = "Rajesh Verma",
            latitude = 18.9582,
            longitude = 72.8170,
            accuracyMeters = 12f,
            city = "Mumbai",
            state = "Maharashtra",
            addressLabel = "Lamington Road Hub",
            activityType = "CheckIn",
            createdAt = "Today, 09:42 AM"
        )
    )

    val monthlySales: List<Pair<String, Float>> = listOf(
        "Jul" to 62f,
        "Aug" to 78f,
        "Sep" to 71f,
        "Oct" to 96f,
        "Nov" to 112f,
        "Dec" to 138f
    )
}
