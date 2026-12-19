package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Carpenter
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.FormatPaint
import androidx.compose.material.icons.rounded.Plumbing
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

enum class UserRole(val label: String, val subtitle: String) {
    CUSTOMER("Customer", "Book trusted pros for your home"),
    PROVIDER("Service Provider", "Grow your business with verified leads")
}

enum class LocationMode(val label: String) {
    GPS("GPS"),
    PINCODE("Pincode")
}

enum class ServiceProfession(
    val title: String,
    val shortLabel: String,
    val icon: ImageVector,
    val accentColor: Color,
    val startingPrice: Int
) {
    PLUMBER(
        title = "Plumber",
        shortLabel = "Plumber",
        icon = Icons.Rounded.Plumbing,
        accentColor = Color(0xFF0284C7),
        startingPrice = 199
    ),
    ELECTRICIAN(
        title = "Electrician",
        shortLabel = "Electrician",
        icon = Icons.Rounded.Bolt,
        accentColor = Color(0xFFF59E0B),
        startingPrice = 149
    ),
    AC_REPAIR(
        title = "AC Repair",
        shortLabel = "AC Repair",
        icon = Icons.Rounded.AcUnit,
        accentColor = Color(0xFF0EA5E9),
        startingPrice = 499
    ),
    CLEANING(
        title = "Cleaning",
        shortLabel = "Cleaning",
        icon = Icons.Rounded.CleaningServices,
        accentColor = Color(0xFF10B981),
        startingPrice = 399
    ),
    CARPENTER(
        title = "Carpenter",
        shortLabel = "Carpenter",
        icon = Icons.Rounded.Carpenter,
        accentColor = Color(0xFFD97706),
        startingPrice = 249
    ),
    PAINTER(
        title = "Painter",
        shortLabel = "Painter",
        icon = Icons.Rounded.FormatPaint,
        accentColor = Color(0xFFEA580C),
        startingPrice = 699
    )
}

const val UPI_PAYEE_VPA = "7352044504@ptyes"
const val UPI_PAYEE_NAME = "Rishiranjan Kumar"

enum class BookingStatus(val label: String) {
    PAYMENT_VERIFICATION_PENDING("Payment Verification Pending"),
    PENDING("Pending"),
    CONFIRMED("Confirmed"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled")
}

enum class PaymentMethod(
    val title: String,
    val subtitle: String,
    val customerBadge: String,
    val providerBadge: String
) {
    UPI(
        title = "UPI Payment",
        subtitle = "Scan QR or pay via GPay, PhonePe, Paytm",
        customerBadge = "Paid via UPI",
        providerBadge = "Paid via UPI"
    ),
    CASH(
        title = "Cash After Service",
        subtitle = "Pay cash to provider after work done",
        customerBadge = "Pay Cash After Service",
        providerBadge = "Collect Cash"
    )
}

data class ServiceCatalogItem(
    val id: String,
    val name: String,
    val profession: ServiceProfession,
    val price: Int,
    val originalPrice: Int,
    val rating: Double,
    val reviewCount: String,
    val duration: String,
    val summary: String,
    val includes: List<String>,
    @DrawableRes val imageRes: Int,
    val badge: String? = null,
    val isPopular: Boolean = true
)

data class IndianCity(
    val locality: String,
    val city: String,
    val pinCode: String,
    val latitude: Double,
    val longitude: Double
) {
    val displayShort: String get() = "$locality, $city"
}

data class ProviderDirectoryItem(
    val id: String,
    val name: String,
    val profession: ServiceProfession,
    val city: String,
    val locality: String,
    val pinCode: String,
    val latitude: Double,
    val longitude: Double,
    val rating: Double,
    val completedJobs: Int,
    val experienceYears: Int,
    val startingPrice: Int,
    val isAvailableNow: Boolean = true
)

data class ProviderWithDistance(
    val provider: ProviderDirectoryItem,
    val distanceKm: Double
)

fun calculateDistanceKm(
    lat1: Double,
    lon1: Double,
    lat2: Double,
    lon2: Double
): Double {
    val r = 6371.0 // Earth radius in km
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
        sin(dLon / 2) * sin(dLon / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return r * c
}

fun formatDistanceKm(distanceKm: Double): String {
    return if (distanceKm < 0.1) "0.1 km away"
    else String.format(java.util.Locale.US, "%.1f km away", distanceKm)
}

val INDIAN_CITIES = listOf(
    IndianCity("Doraha", "Ludhiana", "141421", 30.7932, 76.0205),
    IndianCity("Model Town", "Ludhiana", "141002", 30.8891, 75.8407),
    IndianCity("Ludhiana Central", "Ludhiana", "141001", 30.9010, 75.8573),
    IndianCity("Model Town", "Delhi", "110009", 28.7059, 77.1912),
    IndianCity("Connaught Place", "Delhi", "110001", 28.6315, 77.2167),
    IndianCity("Rohini", "Delhi", "110085", 28.7041, 77.1025),
    IndianCity("Indiranagar", "Bengaluru", "560038", 12.9784, 77.6408),
    IndianCity("Andheri West", "Mumbai", "400053", 19.1364, 72.8296),
    IndianCity("Sector 62", "Noida", "201309", 28.6279, 77.3649),
    IndianCity("Sector 17", "Chandigarh", "160017", 30.7415, 76.7681),
    IndianCity("Banjara Hills", "Hyderabad", "500034", 17.4156, 78.4347),
    IndianCity("Koregaon Park", "Pune", "411001", 18.5362, 73.8939),
    IndianCity("Salt Lake", "Kolkata", "700091", 22.5867, 88.4171),
    IndianCity("Malviya Nagar", "Jaipur", "302017", 26.8548, 75.8243),
    IndianCity("T. Nagar", "Chennai", "600017", 13.0418, 80.2341)
)

val SERVICE_PROVIDERS_DIRECTORY = listOf(
    // --- Doraha, Punjab (141421) ---
    ProviderDirectoryItem("p_dor_1", "Harpreet Singh", ServiceProfession.PLUMBER, "Doraha", "GT Road, Doraha", "141421", 30.8020, 76.0280, 4.9, 148, 7, 199),
    ProviderDirectoryItem("p_dor_2", "Gurmeet Electric Works", ServiceProfession.ELECTRICIAN, "Doraha", "Railway Road, Doraha", "141421", 30.7852, 76.0130, 4.8, 212, 9, 149),
    ProviderDirectoryItem("p_dor_3", "CoolBreeze AC Service", ServiceProfession.AC_REPAIR, "Doraha", "Payal Road, Doraha", "141421", 30.8180, 76.0020, 4.9, 96, 6, 499),
    ProviderDirectoryItem("p_dor_4", "Punjab Shine Cleaners", ServiceProfession.CLEANING, "Doraha", "Rampur Road, Doraha", "141421", 30.7740, 76.0480, 4.7, 74, 4, 399),
    ProviderDirectoryItem("p_dor_5", "Baldev Wood Crafts", ServiceProfession.CARPENTER, "Doraha", "Main Market, Doraha", "141421", 30.7995, 75.9950, 4.8, 129, 11, 249),
    ProviderDirectoryItem("p_dor_6", "Satnam Wall Painters", ServiceProfession.PAINTER, "Doraha", "NH-44 Bypass, Doraha", "141421", 30.8350, 76.0420, 4.8, 63, 8, 699),

    // --- Ludhiana, Punjab (141001 / 141002) ---
    ProviderDirectoryItem("p_ldh_1", "Sukhdev Plumbing Hub", ServiceProfession.PLUMBER, "Ludhiana", "Model Town", "141002", 30.8850, 75.8450, 4.9, 320, 10, 199),
    ProviderDirectoryItem("p_ldh_2", "Sharma Electrical Care", ServiceProfession.ELECTRICIAN, "Ludhiana", "Sarabha Nagar", "141001", 30.8920, 75.8220, 4.8, 275, 8, 149),
    ProviderDirectoryItem("p_ldh_3", "Arctic AC Experts", ServiceProfession.AC_REPAIR, "Ludhiana", "Civil Lines", "141001", 30.9165, 75.8490, 4.9, 184, 7, 549),
    ProviderDirectoryItem("p_ldh_4", "Sparkle Ludhiana Crew", ServiceProfession.CLEANING, "Ludhiana", "Dugri Phase 2", "141013", 30.8650, 75.8410, 4.8, 142, 5, 449),
    ProviderDirectoryItem("p_ldh_5", "Vishwakarma Interiors", ServiceProfession.CARPENTER, "Ludhiana", "Ferozepur Road", "141001", 30.8980, 75.8050, 4.7, 198, 12, 249),
    ProviderDirectoryItem("p_ldh_6", "Royal Coat Painters", ServiceProfession.PAINTER, "Ludhiana", "BRS Nagar", "141012", 30.8840, 75.8010, 4.9, 110, 9, 699),

    // --- Delhi (110001 / 110085) ---
    ProviderDirectoryItem("p_del_1", "Rajesh Verma Plumbing", ServiceProfession.PLUMBER, "Delhi", "Karol Bagh", "110005", 28.6519, 77.1909, 4.8, 412, 9, 199),
    ProviderDirectoryItem("p_del_2", "VoltFix Delhi Pros", ServiceProfession.ELECTRICIAN, "Delhi", "Connaught Place", "110001", 28.6289, 77.2290, 4.9, 530, 11, 149),
    ProviderDirectoryItem("p_del_3", "Metro Cool AC Care", ServiceProfession.AC_REPAIR, "Delhi", "Lajpat Nagar", "110024", 28.5700, 77.2430, 4.9, 390, 8, 599),
    ProviderDirectoryItem("p_del_4", "UrbanNeat Cleaners", ServiceProfession.CLEANING, "Delhi", "Patel Nagar", "110008", 28.6480, 77.1670, 4.8, 286, 6, 499),
    ProviderDirectoryItem("p_del_5", "Delhi Timber Craft", ServiceProfession.CARPENTER, "Delhi", "Paharganj", "110055", 28.6448, 77.2130, 4.7, 175, 10, 299),
    ProviderDirectoryItem("p_del_6", "Rohini Quick Electric", ServiceProfession.ELECTRICIAN, "Delhi", "Rohini Sector 7", "110085", 28.7115, 77.1150, 4.8, 164, 6, 149),
    ProviderDirectoryItem("p_del_7", "NorthDelhi AC Clinic", ServiceProfession.AC_REPAIR, "Delhi", "Pitampura", "110034", 28.6980, 77.1310, 4.9, 240, 7, 549),
    ProviderDirectoryItem("p_del_8", "Capital Color Painters", ServiceProfession.PAINTER, "Delhi", "Janpath", "110001", 28.6200, 77.2190, 4.8, 128, 9, 699),
    ProviderDirectoryItem("p_del_9", "Model Town Pro Plumbers", ServiceProfession.PLUMBER, "Delhi", "Model Town II", "110009", 28.7081, 77.1865, 4.9, 285, 8, 199),
    ProviderDirectoryItem("p_del_10", "GTB Nagar Spark Clean", ServiceProfession.CLEANING, "Delhi", "Model Town III", "110009", 28.6988, 77.2045, 4.8, 190, 5, 449),

    // --- Bengaluru (560038) ---
    ProviderDirectoryItem("p_blr_1", "Mahesh Plumbing Co.", ServiceProfession.PLUMBER, "Bengaluru", "HAL 2nd Stage", "560038", 12.9675, 77.6485, 4.8, 354, 8, 199),
    ProviderDirectoryItem("p_blr_2", "Rakesh Electricals", ServiceProfession.ELECTRICIAN, "Bengaluru", "Domlur", "560071", 12.9609, 77.6387, 4.9, 298, 7, 149),
    ProviderDirectoryItem("p_blr_3", "CoolFix Pro Team", ServiceProfession.AC_REPAIR, "Bengaluru", "Koramangala", "560034", 12.9352, 77.6245, 4.9, 415, 9, 599),
    ProviderDirectoryItem("p_blr_4", "SparkleHomes Crew", ServiceProfession.CLEANING, "Bengaluru", "Ulsoor", "560008", 12.9817, 77.6284, 4.8, 224, 5, 449),
    ProviderDirectoryItem("p_blr_5", "Deccan Wood Studio", ServiceProfession.CARPENTER, "Bengaluru", "CV Raman Nagar", "560093", 12.9854, 77.6632, 4.7, 160, 10, 249),
    ProviderDirectoryItem("p_blr_6", "Rangoli Wall Pros", ServiceProfession.PAINTER, "Bengaluru", "Jeevanbheema Nagar", "560075", 12.9642, 77.6581, 4.9, 132, 8, 699),

    // --- Mumbai (400053) ---
    ProviderDirectoryItem("p_mum_1", "Konkan Flow Plumbers", ServiceProfession.PLUMBER, "Mumbai", "Versova", "400061", 19.1310, 72.8120, 4.8, 267, 8, 249),
    ProviderDirectoryItem("p_mum_2", "Andheri Power Care", ServiceProfession.ELECTRICIAN, "Mumbai", "Lokhandwala", "400053", 19.1415, 72.8250, 4.9, 340, 10, 199),
    ProviderDirectoryItem("p_mum_3", "SeaBreeze AC Pros", ServiceProfession.AC_REPAIR, "Mumbai", "Oshiwara", "400102", 19.1520, 72.8380, 4.8, 290, 7, 599),
    ProviderDirectoryItem("p_mum_4", "BandraClean Express", ServiceProfession.CLEANING, "Mumbai", "Juhu", "400049", 19.1075, 72.8263, 4.9, 205, 6, 499),

    // --- Noida (201309) ---
    ProviderDirectoryItem("p_noi_1", "Noida Quick Plumbing", ServiceProfession.PLUMBER, "Noida", "Sector 62", "201309", 28.6220, 77.3720, 4.8, 190, 7, 199),
    ProviderDirectoryItem("p_noi_2", "Indirapuram AC Hub", ServiceProfession.AC_REPAIR, "Noida", "Indirapuram", "201014", 28.6410, 77.3710, 4.9, 315, 8, 549),
    ProviderDirectoryItem("p_noi_3", "BrightWire Noida", ServiceProfession.ELECTRICIAN, "Noida", "Sector 58", "201301", 28.6060, 77.3580, 4.8, 224, 6, 149),

    // --- Chandigarh (160017) ---
    ProviderDirectoryItem("p_chd_1", "Tricity Flow Plumbers", ServiceProfession.PLUMBER, "Chandigarh", "Sector 22", "160022", 30.7333, 76.7794, 4.9, 260, 9, 199),
    ProviderDirectoryItem("p_chd_2", "Gill Electricals", ServiceProfession.ELECTRICIAN, "Chandigarh", "Sector 15", "160015", 30.7498, 76.7621, 4.8, 198, 7, 149),
    ProviderDirectoryItem("p_chd_3", "FrostGuard AC Service", ServiceProfession.AC_REPAIR, "Chandigarh", "Sector 35", "160035", 30.7228, 76.7600, 4.9, 175, 6, 499),

    // --- Hyderabad, Pune, Kolkata, Jaipur, Chennai ---
    ProviderDirectoryItem("p_hyd_1", "Deccan Care AC", ServiceProfession.AC_REPAIR, "Hyderabad", "Jubilee Hills", "500033", 17.4326, 78.4071, 4.9, 210, 8, 499),
    ProviderDirectoryItem("p_hyd_2", "Sri Sai Plumbers", ServiceProfession.PLUMBER, "Hyderabad", "Punjagutta", "500082", 17.4265, 78.4510, 4.8, 165, 7, 199),
    ProviderDirectoryItem("p_pun_1", "Kalyani Home Cleaners", ServiceProfession.CLEANING, "Pune", "Kalyani Nagar", "411006", 18.5463, 73.9033, 4.9, 188, 6, 449),
    ProviderDirectoryItem("p_pun_2", "Sahyadri Woodworks", ServiceProfession.CARPENTER, "Pune", "Viman Nagar", "411014", 18.5679, 73.9143, 4.8, 140, 9, 249),
    ProviderDirectoryItem("p_kol_1", "Bengal Spark Electric", ServiceProfession.ELECTRICIAN, "Kolkata", "Sector V", "700091", 22.5726, 88.4310, 4.8, 220, 8, 149),
    ProviderDirectoryItem("p_jai_1", "PinkCity Wall Pros", ServiceProfession.PAINTER, "Jaipur", "Vaishali Nagar", "302021", 26.8680, 75.8020, 4.9, 152, 7, 699),
    ProviderDirectoryItem("p_chn_1", "Chennai Cool Tech", ServiceProfession.AC_REPAIR, "Chennai", "Kodambakkam", "600024", 13.0521, 80.2255, 4.9, 276, 9, 499)
)

val TIME_SLOTS = listOf(
    "09:00 AM",
    "11:00 AM",
    "01:30 PM",
    "03:30 PM",
    "05:30 PM",
    "07:00 PM"
)

val DATE_SLOTS = listOf(
    "Today",
    "Tomorrow",
    "Sun, 21 Dec",
    "Mon, 22 Dec",
    "Tue, 23 Dec"
)

val SERVICE_CATALOG = listOf(
    ServiceCatalogItem(
        id = "ac_foam_jet",
        name = "Foam-Jet AC Service",
        profession = ServiceProfession.AC_REPAIR,
        price = 599,
        originalPrice = 899,
        rating = 4.86,
        reviewCount = "12.4k",
        duration = "45 mins",
        summary = "Deep coil cleaning with foam-jet pressure wash for faster cooling & lower bills.",
        includes = listOf(
            "Filter & cooling coil foam wash",
            "Indoor & outdoor unit inspection",
            "Drain pipe leak flush",
            "30-day cooling warranty"
        ),
        imageRes = R.drawable.img_service_ac_repair,
        badge = "Bestseller"
    ),
    ServiceCatalogItem(
        id = "clean_full_home",
        name = "Full Home Deep Cleaning",
        profession = ServiceProfession.CLEANING,
        price = 1499,
        originalPrice = 2199,
        rating = 4.82,
        reviewCount = "8.9k",
        duration = "3 hrs",
        summary = "Hospital-grade sanitization & deep scrubbing for 1/2 BHK living rooms, kitchen & bath.",
        includes = listOf(
            "Sofa dry vacuum & dusting",
            "Kitchen chimney & counter degrease",
            "Bathroom hard-stain descaling",
            "Eco-safe Indian cleaning solutions"
        ),
        imageRes = R.drawable.img_service_cleaning,
        badge = "32% OFF"
    ),
    ServiceCatalogItem(
        id = "plumb_tap_leak",
        name = "Tap, Mixer & Leak Repair",
        profession = ServiceProfession.PLUMBER,
        price = 199,
        originalPrice = 299,
        rating = 4.78,
        reviewCount = "15.2k",
        duration = "30 mins",
        summary = "Quick fix for dripping taps, kitchen mixers, flush valves, and under-sink leaks.",
        includes = listOf(
            "Expert diagnosis & pressure check",
            "Replacement fitting (spares extra)",
            "Teflon tape & seal check",
            "Clean-up after service"
        ),
        imageRes = R.drawable.img_service_plumbing,
        badge = "Quick Fix"
    ),
    ServiceCatalogItem(
        id = "elec_switch_fan",
        name = "Fan, Switchboard & MCB Check",
        profession = ServiceProfession.ELECTRICIAN,
        price = 249,
        originalPrice = 349,
        rating = 4.84,
        reviewCount = "11.1k",
        duration = "40 mins",
        summary = "Certified wireman service for ceiling fans, tripping MCBs, and modular switchboards.",
        includes = listOf(
            "Short-circuit & earthing check",
            "Switch/socket or regulator fitting",
            "Fan capacitor testing",
            "15-day safety assurance"
        ),
        imageRes = R.drawable.img_hero_services,
        badge = "Verified Pro"
    ),
    ServiceCatalogItem(
        id = "carp_furniture_fix",
        name = "Door Lock, Hinge & Wardrobe Fix",
        profession = ServiceProfession.CARPENTER,
        price = 299,
        originalPrice = 449,
        rating = 4.75,
        reviewCount = "6.3k",
        duration = "50 mins",
        summary = "Precision carpentry for jammed doors, sliding wardrobe channels, and loose hinges.",
        includes = listOf(
            "Alignment & channel lubrication",
            "Door lock/latch replacement labor",
            "Furniture tightening & leveling",
            "Minor drilling included"
        ),
        imageRes = R.drawable.img_hero_services
    ),
    ServiceCatalogItem(
        id = "paint_wall_touchup",
        name = "1-Room Texture & Wall Painting",
        profession = ServiceProfession.PAINTER,
        price = 1899,
        originalPrice = 2499,
        rating = 4.88,
        reviewCount = "4.7k",
        duration = "1 day",
        summary = "Dust-free interior wall repainting with primer, putty touch-up, and washable finish.",
        includes = listOf(
            "Free site shade consultation",
            "Furniture masking & floor cover",
            "2 coats Asian/Berger style emulsion",
            "Post-paint deep clean"
        ),
        imageRes = R.drawable.img_service_cleaning,
        badge = "Top Rated"
    ),
    ServiceCatalogItem(
        id = "ac_gas_refill",
        name = "AC Gas Refill & Checkup",
        profession = ServiceProfession.AC_REPAIR,
        price = 1999,
        originalPrice = 2699,
        rating = 4.79,
        reviewCount = "5.8k",
        duration = "60 mins",
        summary = "Complete leak detection, vacuuming, and R32/R410A gas charging with pressure test.",
        includes = listOf(
            "Leak detection test",
            "Full gas top-up / refill",
            "Compressor amp reading",
            "60-day leak warranty"
        ),
        imageRes = R.drawable.img_service_ac_repair,
        isPopular = false
    ),
    ServiceCatalogItem(
        id = "clean_sofa_spa",
        name = "Sofa & Carpet Shampoo Spa",
        profession = ServiceProfession.CLEANING,
        price = 649,
        originalPrice = 899,
        rating = 4.81,
        reviewCount = "9.4k",
        duration = "75 mins",
        summary = "Wet injection-extraction cleaning to lift stubborn chai stains, dust, and odor.",
        includes = listOf(
            "Fabric-safe foam shampooing",
            "Deep suction extraction",
            "Deodorizing mist finish",
            "Fast 3-hour air drying"
        ),
        imageRes = R.drawable.img_service_cleaning,
        isPopular = false
    ),
    ServiceCatalogItem(
        id = "plumb_bathroom_install",
        name = "Bathroom Fittings & Shower Setup",
        profession = ServiceProfession.PLUMBER,
        price = 349,
        originalPrice = 499,
        rating = 4.74,
        reviewCount = "4.1k",
        duration = "45 mins",
        summary = "Neat installation of rain showers, health faucets, towel rods, and basin traps.",
        includes = listOf(
            "Laser-leveled mounting",
            "Leak-proof sealing",
            "Old fixture removal",
            "30-day fitting warranty"
        ),
        imageRes = R.drawable.img_service_plumbing,
        isPopular = false
    ),
    ServiceCatalogItem(
        id = "elec_inverter_setup",
        name = "Inverter, Geyser & Appliance Wiring",
        profession = ServiceProfession.ELECTRICIAN,
        price = 449,
        originalPrice = 599,
        rating = 4.85,
        reviewCount = "7.6k",
        duration = "55 mins",
        summary = "Safe heavy-load installation for geysers, single-battery inverters, and stabilizers.",
        includes = listOf(
            "Load capacity assessment",
            "Dedicated socket & wiring check",
            "Testing & demo handover",
            "30-day service warranty"
        ),
        imageRes = R.drawable.img_service_ac_repair,
        isPopular = false
    )
)

fun formatInr(amount: Int): String {
    val s = amount.toString()
    if (s.length <= 3) return "₹$s"
    val lastThree = s.takeLast(3)
    val rest = s.dropLast(3)
    val formattedRest = rest.reversed().chunked(2).joinToString(",").reversed()
    return "₹$formattedRest,$lastThree"
}
