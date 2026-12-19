package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE phone = :phone LIMIT 1")
    suspend fun getUserByPhone(phone: String): UserEntity?

    @Query("SELECT * FROM users WHERE phone = :phone LIMIT 1")
    fun observeUserByPhone(phone: String): Flow<UserEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserEntity)

    @Query("UPDATE users SET isAvailableOnline = :online WHERE phone = :phone")
    suspend fun setProviderAvailability(phone: String, online: Boolean)

    @Query("UPDATE users SET city = :city WHERE phone = :phone")
    suspend fun updateUserCity(phone: String, city: String)

    @Query("UPDATE users SET city = :city, pincode = :pincode, latitude = :latitude, longitude = :longitude WHERE phone = :phone")
    suspend fun updateUserLocation(phone: String, city: String, pincode: String, latitude: Double, longitude: Double)

    @Query("UPDATE users SET completedJobs = completedJobs + 1 WHERE phone = :phone")
    suspend fun incrementCompletedJobs(phone: String)
}

@Dao
interface BookingDao {
    @Query("SELECT * FROM bookings WHERE customerPhone = :phone ORDER BY createdAt DESC")
    fun observeBookingsForCustomer(phone: String): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings ORDER BY createdAt DESC")
    fun observeAllBookings(): Flow<List<BookingEntity>>

    @Query("SELECT COUNT(*) FROM bookings")
    suspend fun countBookings(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: BookingEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBookings(bookings: List<BookingEntity>)

    @Query("UPDATE bookings SET status = :status, providerName = :providerName, providerPhone = :providerPhone WHERE id = :bookingId")
    suspend fun updateBookingStatusWithProvider(bookingId: String, status: String, providerName: String, providerPhone: String)

    @Query("UPDATE bookings SET status = :status, isPaymentVerified = 1 WHERE id = :bookingId")
    suspend fun verifyBookingPayment(bookingId: String, status: String)

    @Query("UPDATE bookings SET status = :status WHERE id = :bookingId")
    suspend fun setBookingStatus(bookingId: String, status: String)

    @Query("UPDATE bookings SET userRating = :rating WHERE id = :bookingId")
    suspend fun rateBooking(bookingId: String, rating: Int)
}

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_messages WHERE bookingId = :bookingId ORDER BY timestamp ASC")
    fun observeMessagesForBooking(bookingId: String): Flow<List<ChatMessageEntity>>

    @Query("SELECT COUNT(*) FROM chat_messages WHERE bookingId = :bookingId")
    suspend fun countMessages(bookingId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)
}

@Dao
interface SessionDao {
    @Query("SELECT * FROM app_session WHERE id = 1 LIMIT 1")
    fun observeSession(): Flow<SessionEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSession(session: SessionEntity)

    @Query("DELETE FROM app_session")
    suspend fun clearSession()
}
