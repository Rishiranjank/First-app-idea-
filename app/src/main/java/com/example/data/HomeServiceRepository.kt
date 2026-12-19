package com.example.data

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import java.util.UUID
import kotlin.random.Random

class HomeServiceRepository(
    private val userDao: UserDao,
    private val bookingDao: BookingDao,
    private val chatDao: ChatDao,
    private val sessionDao: SessionDao
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    val currentUser: Flow<UserEntity?> = sessionDao.observeSession().flatMapLatest { session ->
        if (session == null) flowOf(null) else userDao.observeUserByPhone(session.activePhone)
    }

    val allBookings: Flow<List<BookingEntity>> = bookingDao.observeAllBookings()

    fun observeCustomerBookings(phone: String): Flow<List<BookingEntity>> =
        bookingDao.observeBookingsForCustomer(phone)

    fun observeChatMessages(bookingId: String): Flow<List<ChatMessageEntity>> =
        chatDao.observeMessagesForBooking(bookingId)

    suspend fun ensureSeedData() {
        if (bookingDao.countBookings() == 0) {
            val now = System.currentTimeMillis()
            val sampleJobs = listOf(
                BookingEntity(
                    id = "BHS-1041",
                    serviceId = "ac_foam_jet",
                    serviceName = "Foam-Jet AC Service",
                    profession = ServiceProfession.AC_REPAIR.name,
                    price = 599,
                    convenienceFee = 49,
                    discount = 100,
                    totalAmount = 548,
                    customerPhone = "9820112233",
                    customerName = "Ananya Sharma",
                    address = "Flat 402, Palm Grove Residency, GT Road",
                    city = "Doraha, Ludhiana",
                    scheduledDate = "Today",
                    scheduledSlot = "03:30 PM",
                    notes = "Master bedroom split AC blowing warm air",
                    status = BookingStatus.PAYMENT_VERIFICATION_PENDING.name,
                    providerName = "CoolBreeze Pro Team",
                    providerPhone = "9814303033",
                    paymentMethod = PaymentMethod.UPI.name,
                    utrNumber = "435678901234",
                    isPaymentVerified = false,
                    createdAt = now - 1000L * 60 * 35
                ),
                BookingEntity(
                    id = "BHS-1042",
                    serviceId = "plumb_tap_leak",
                    serviceName = "Tap, Mixer & Leak Repair",
                    profession = ServiceProfession.PLUMBER.name,
                    price = 199,
                    convenienceFee = 49,
                    discount = 0,
                    totalAmount = 248,
                    customerPhone = "9811445566",
                    customerName = "Rohan Verma",
                    address = "House 18, Main Market Lane 4",
                    city = "Doraha, Ludhiana",
                    scheduledDate = "Today",
                    scheduledSlot = "05:30 PM",
                    notes = "Kitchen sink mixer dripping continuously",
                    status = BookingStatus.PENDING.name,
                    providerName = "Assigning pro…",
                    providerPhone = "",
                    paymentMethod = PaymentMethod.CASH.name,
                    createdAt = now - 1000L * 60 * 80
                ),
                BookingEntity(
                    id = "BHS-1043",
                    serviceId = "elec_switch_fan",
                    serviceName = "Fan, Switchboard & MCB Check",
                    profession = ServiceProfession.ELECTRICIAN.name,
                    price = 249,
                    convenienceFee = 49,
                    discount = 50,
                    totalAmount = 248,
                    customerPhone = "9900778899",
                    customerName = "Meera Nair",
                    address = "B-204, Model Town Extension",
                    city = "Ludhiana",
                    scheduledDate = "Tomorrow",
                    scheduledSlot = "11:00 AM",
                    notes = "Hall ceiling fan regulator sparking",
                    status = BookingStatus.CONFIRMED.name,
                    providerName = "Rajesh Kumar",
                    providerPhone = "9876500001",
                    paymentMethod = PaymentMethod.UPI.name,
                    createdAt = now - 1000L * 60 * 240
                ),
                BookingEntity(
                    id = "BHS-1044",
                    serviceId = "clean_full_home",
                    serviceName = "Full Home Deep Cleaning",
                    profession = ServiceProfession.CLEANING.name,
                    price = 1499,
                    convenienceFee = 49,
                    discount = 200,
                    totalAmount = 1348,
                    customerPhone = "9845001122",
                    customerName = "Vikramaditya Rao",
                    address = "7th Main, Rampur Road",
                    city = "Doraha, Ludhiana",
                    scheduledDate = "Tomorrow",
                    scheduledSlot = "09:00 AM",
                    notes = "2 BHK apartment deep clean before guests arrive",
                    status = BookingStatus.PENDING.name,
                    providerName = "Assigning pro…",
                    providerPhone = "",
                    paymentMethod = PaymentMethod.CASH.name,
                    createdAt = now - 1000L * 60 * 300
                ),
                BookingEntity(
                    id = "BHS-1045",
                    serviceId = "carp_furniture_fix",
                    serviceName = "Door Lock, Hinge & Wardrobe Fix",
                    profession = ServiceProfession.CARPENTER.name,
                    price = 299,
                    convenienceFee = 49,
                    discount = 0,
                    totalAmount = 348,
                    customerPhone = "9765123456",
                    customerName = "Priya Deshmukh",
                    address = "12, Kalyani Nagar Enclave",
                    city = "Ludhiana",
                    scheduledDate = "Sun, 21 Dec",
                    scheduledSlot = "01:30 PM",
                    notes = "Sliding wardrobe door derailed from bottom track",
                    status = BookingStatus.PENDING.name,
                    providerName = "Assigning pro…",
                    providerPhone = "",
                    paymentMethod = PaymentMethod.UPI.name,
                    createdAt = now - 1000L * 60 * 420
                ),
                BookingEntity(
                    id = "BHS-1046",
                    serviceId = "paint_wall_touchup",
                    serviceName = "1-Room Texture & Wall Painting",
                    profession = ServiceProfession.PAINTER.name,
                    price = 1899,
                    convenienceFee = 49,
                    discount = 250,
                    totalAmount = 1698,
                    customerPhone = "9830998877",
                    customerName = "Siddharth Joshi",
                    address = "Plot 9, Green Valley Apts",
                    city = "Ludhiana",
                    scheduledDate = "Mon, 22 Dec",
                    scheduledSlot = "09:00 AM",
                    notes = "Warm ivory accent wall repainting",
                    status = BookingStatus.COMPLETED.name,
                    providerName = "Suresh Painter",
                    providerPhone = "9814002299",
                    paymentMethod = PaymentMethod.UPI.name,
                    userRating = 5,
                    createdAt = now - 1000L * 60 * 1440
                )
            )
            bookingDao.insertBookings(sampleJobs)
        }
    }

    fun generateOtp(): String = Random.nextInt(1000, 9999).toString()

    suspend fun findUserByPhone(phone: String): UserEntity? = userDao.getUserByPhone(phone)

    suspend fun loginExistingUser(phone: String): UserEntity? {
        val user = userDao.getUserByPhone(phone)
        if (user != null) {
            sessionDao.saveSession(SessionEntity(activePhone = phone))
        }
        return user
    }

    suspend fun registerUser(
        phone: String,
        fullName: String,
        role: UserRole,
        professions: Set<ServiceProfession>,
        city: String,
        pincode: String,
        latitude: Double,
        longitude: Double,
        experienceYears: Int
    ): UserEntity {
        val user = UserEntity(
            phone = phone,
            fullName = fullName.trim(),
            role = role.name,
            professionsCsv = if (role == UserRole.PROVIDER) professions.joinToString(",") { it.name } else "",
            city = city.trim(),
            pincode = pincode.trim(),
            latitude = latitude,
            longitude = longitude,
            experienceYears = if (role == UserRole.PROVIDER) experienceYears else 0,
            isAvailableOnline = true,
            rating = if (role == UserRole.PROVIDER) 4.9 else 5.0,
            completedJobs = if (role == UserRole.PROVIDER) 24 else 0
        )
        userDao.upsertUser(user)
        sessionDao.saveSession(SessionEntity(activePhone = phone))
        return user
    }

    suspend fun switchDemoRole(currentUser: UserEntity, targetRole: UserRole) {
        val updatedProfessions = if (targetRole == UserRole.PROVIDER && currentUser.professionsCsv.isBlank()) {
            listOf(ServiceProfession.PLUMBER, ServiceProfession.AC_REPAIR).joinToString(",") { it.name }
        } else currentUser.professionsCsv
        val updated = currentUser.copy(
            role = targetRole.name,
            professionsCsv = updatedProfessions,
            experienceYears = if (targetRole == UserRole.PROVIDER && currentUser.experienceYears == 0) 4 else currentUser.experienceYears
        )
        userDao.upsertUser(updated)
    }

    suspend fun logout() {
        sessionDao.clearSession()
    }

    suspend fun updateUserLocation(
        phone: String,
        city: String,
        pincode: String,
        latitude: Double,
        longitude: Double
    ) {
        userDao.updateUserLocation(phone, city, pincode, latitude, longitude)
    }

    suspend fun setProviderAvailability(phone: String, online: Boolean) {
        userDao.setProviderAvailability(phone, online)
    }

    suspend fun createBooking(
        service: ServiceCatalogItem,
        user: UserEntity,
        address: String,
        date: String,
        slot: String,
        notes: String,
        paymentMethod: PaymentMethod,
        utrNumber: String = "",
        paymentScreenshotUri: String = ""
    ): BookingEntity {
        val fee = 49
        val discount = if (service.price >= 500) 100 else 0
        val total = (service.price + fee - discount).coerceAtLeast(service.price)
        val (assignedName, assignedPhone) = when (service.profession) {
            ServiceProfession.PLUMBER -> "Harpreet Plumbing Co." to "9814101011"
            ServiceProfession.ELECTRICIAN -> "Rakesh Electricals" to "9814202022"
            ServiceProfession.AC_REPAIR -> "CoolBreeze Pro Team" to "9814303033"
            ServiceProfession.CLEANING -> "SparkleHomes Crew" to "9814404044"
            ServiceProfession.CARPENTER -> "Baldev Wood Crafts" to "9814505055"
            ServiceProfession.PAINTER -> "Satnam Wall Pros" to "9814606066"
        }
        val shortId = "BHS-" + UUID.randomUUID().toString().take(4).uppercase()
        val initialStatus = if (paymentMethod == PaymentMethod.UPI) {
            BookingStatus.PAYMENT_VERIFICATION_PENDING.name
        } else {
            BookingStatus.CONFIRMED.name
        }
        val booking = BookingEntity(
            id = shortId,
            serviceId = service.id,
            serviceName = service.name,
            profession = service.profession.name,
            price = service.price,
            convenienceFee = fee,
            discount = discount,
            totalAmount = total,
            customerPhone = user.phone,
            customerName = user.fullName,
            address = address.trim(),
            city = user.city,
            scheduledDate = date,
            scheduledSlot = slot,
            notes = notes.trim(),
            status = initialStatus,
            providerName = assignedName,
            providerPhone = assignedPhone,
            paymentMethod = paymentMethod.name,
            utrNumber = if (paymentMethod == PaymentMethod.UPI) utrNumber.trim() else "",
            paymentScreenshotUri = if (paymentMethod == PaymentMethod.UPI) paymentScreenshotUri else "",
            isPaymentVerified = false
        )
        bookingDao.insertBooking(booking)
        val introText = if (paymentMethod == PaymentMethod.UPI) {
            "Namaste ${user.fullName.substringBefore(" ")}! We received your UPI payment details (UTR: ${utrNumber.trim()}) for booking ${booking.id}. Status is Payment Verification Pending until approved."
        } else {
            "Namaste ${user.fullName.substringBefore(" ")}! Booking ${booking.id} confirmed for $date, $slot. Pay cash after service is completed."
        }
        chatDao.insertMessage(
            ChatMessageEntity(
                bookingId = booking.id,
                senderPhone = assignedPhone,
                senderName = assignedName,
                senderRole = UserRole.PROVIDER.name,
                text = introText
            )
        )
        return booking
    }

    suspend fun verifyPayment(bookingId: String) {
        bookingDao.verifyBookingPayment(bookingId, BookingStatus.CONFIRMED.name)
    }

    suspend fun acceptJob(bookingId: String, provider: UserEntity) {
        bookingDao.updateBookingStatusWithProvider(
            bookingId = bookingId,
            status = BookingStatus.CONFIRMED.name,
            providerName = provider.fullName,
            providerPhone = provider.phone
        )
        if (chatDao.countMessages(bookingId) == 0) {
            chatDao.insertMessage(
                ChatMessageEntity(
                    bookingId = bookingId,
                    senderPhone = provider.phone,
                    senderName = provider.fullName,
                    senderRole = UserRole.PROVIDER.name,
                    text = "Namaste! I have accepted your job ($bookingId). I will reach on time—feel free to message or call me here."
                )
            )
        }
    }

    suspend fun completeJob(bookingId: String, provider: UserEntity) {
        bookingDao.updateBookingStatusWithProvider(
            bookingId = bookingId,
            status = BookingStatus.COMPLETED.name,
            providerName = provider.fullName,
            providerPhone = provider.phone
        )
        userDao.incrementCompletedJobs(provider.phone)
    }

    suspend fun cancelBooking(bookingId: String) {
        bookingDao.setBookingStatus(bookingId, BookingStatus.CANCELLED.name)
    }

    suspend fun rateBooking(bookingId: String, stars: Int) {
        bookingDao.rateBooking(bookingId, stars.coerceIn(1, 5))
    }

    suspend fun sendChatMessage(bookingId: String, sender: UserEntity, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        chatDao.insertMessage(
            ChatMessageEntity(
                bookingId = bookingId,
                senderPhone = sender.phone,
                senderName = sender.fullName,
                senderRole = sender.role,
                text = trimmed
            )
        )
    }
}
