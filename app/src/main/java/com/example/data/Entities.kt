package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val phone: String,
    val fullName: String,
    val role: String, // "CUSTOMER" or "PROVIDER"
    val professionsCsv: String = "", // Comma-separated ServiceProfession names
    val city: String = "Doraha, Ludhiana",
    val pincode: String = "141421",
    val latitude: Double = 30.7932,
    val longitude: Double = 76.0205,
    val experienceYears: Int = 0,
    val isAvailableOnline: Boolean = true,
    val rating: Double = 4.8,
    val completedJobs: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun getRoleEnum(): UserRole = runCatching { UserRole.valueOf(role) }.getOrDefault(UserRole.CUSTOMER)

    fun getProfessionsList(): List<ServiceProfession> =
        professionsCsv.split(",")
            .mapNotNull { raw -> raw.trim().takeIf { it.isNotEmpty() }?.let { runCatching { ServiceProfession.valueOf(it) }.getOrNull() } }
}

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey val id: String,
    val serviceId: String,
    val serviceName: String,
    val profession: String,
    val price: Int,
    val convenienceFee: Int,
    val discount: Int,
    val totalAmount: Int,
    val customerPhone: String,
    val customerName: String,
    val address: String,
    val city: String,
    val scheduledDate: String,
    val scheduledSlot: String,
    val notes: String,
    val status: String, // BookingStatus name
    val providerName: String,
    val providerPhone: String = "",
    val paymentMethod: String = PaymentMethod.CASH.name, // "UPI" or "CASH"
    val utrNumber: String = "",
    val paymentScreenshotUri: String = "",
    val isPaymentVerified: Boolean = false,
    val userRating: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun getStatusEnum(): BookingStatus =
        runCatching { BookingStatus.valueOf(status) }.getOrDefault(BookingStatus.PENDING)

    fun getProfessionEnum(): ServiceProfession =
        runCatching { ServiceProfession.valueOf(profession) }.getOrDefault(ServiceProfession.PLUMBER)

    fun getPaymentMethodEnum(): PaymentMethod =
        runCatching { PaymentMethod.valueOf(paymentMethod) }.getOrDefault(PaymentMethod.CASH)
}

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookingId: String,
    val senderPhone: String,
    val senderName: String,
    val senderRole: String, // "CUSTOMER" or "PROVIDER"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_session")
data class SessionEntity(
    @PrimaryKey val id: Int = 1,
    val activePhone: String
)
