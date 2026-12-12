package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class BookingRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing bookings.")
    }

    fun observeBookings(userId: String): Flow<List<Booking>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid/bookings"
        emitAll(
            db.collection("users").document(uid).collection("bookings")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Booking::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createBooking(
        category: ServiceCategory,
        subService: String,
        area: ServiceArea,
        providerName: String,
        providerPhone: String,
        fromPlace: String,
        toPlace: String,
        bookingDate: String,
        days: Long,
        peopleCount: Long,
        unitPrice: Long,
        totalPrice: Long,
        customerName: String,
        notes: String,
        whatsappAlertSent: Boolean = true
    ): Result<Booking> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/bookings"
        return try {
            val uid = requireUserId()
            val cleanSubService = subService.trim().take(60)
            val cleanProviderName = providerName.trim().take(80)
            val cleanPhone = providerPhone.filter { it.isDigit() }.take(15)
            val cleanFrom = fromPlace.trim().take(100)
            val cleanTo = toPlace.trim().take(100)
            val cleanDate = bookingDate.trim().take(30)
            val cleanCustomer = customerName.trim().ifBlank { "Mana Seva User" }.take(80)
            val cleanNotes = notes.trim().take(300)

            require(cleanSubService.length in 2..60) { "Please select a valid service type." }
            require(cleanProviderName.length in 2..80) { "Provider name is required." }
            require(cleanPhone.length in 10..15) { "Valid provider phone is required." }
            require(cleanDate.length in 4..30) { "Please select a valid date." }
            require(days in 1L..60L) { "Days must be between 1 and 60." }
            require(peopleCount in 1L..100L) { "People count must be between 1 and 100." }
            require(unitPrice in 0L..500000L) { "Invalid unit price." }
            require(totalPrice in 0L..10000000L) { "Invalid total price." }

            val docRef = db.collection("users").document(uid).collection("bookings").document()
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "category" to category.code,
                "subService" to cleanSubService,
                "area" to area.displayName,
                "providerName" to cleanProviderName,
                "providerPhone" to cleanPhone,
                "fromPlace" to cleanFrom,
                "toPlace" to cleanTo,
                "bookingDate" to cleanDate,
                "days" to days,
                "peopleCount" to peopleCount,
                "unitPrice" to unitPrice,
                "totalPrice" to totalPrice,
                "customerName" to cleanCustomer,
                "notes" to cleanNotes,
                "status" to BookingStatus.CONFIRMED.code,
                "whatsappAlertSent" to whatsappAlertSent,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()

            val created = Booking(
                id = docRef.id,
                userId = uid,
                category = category.code,
                subService = cleanSubService,
                area = area.displayName,
                providerName = cleanProviderName,
                providerPhone = cleanPhone,
                fromPlace = cleanFrom,
                toPlace = cleanTo,
                bookingDate = cleanDate,
                days = days,
                peopleCount = peopleCount,
                unitPrice = unitPrice,
                totalPrice = totalPrice,
                customerName = cleanCustomer,
                notes = cleanNotes,
                status = BookingStatus.CONFIRMED.code,
                whatsappAlertSent = whatsappAlertSent
            )
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markWhatsappAlertSent(bookingId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/bookings/$bookingId"
        return try {
            val uid = requireUserId()
            require(bookingId.isNotBlank()) { "Booking ID is required." }
            val docRef = db.collection("users").document(uid).collection("bookings").document(bookingId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "whatsappAlertSent" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun cancelBooking(bookingId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/bookings/$bookingId"
        return try {
            val uid = requireUserId()
            require(bookingId.isNotBlank()) { "Booking ID is required." }
            val docRef = db.collection("users").document(uid).collection("bookings").document(bookingId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "status" to BookingStatus.CANCELLED.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteBooking(bookingId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/bookings/$bookingId"
        return try {
            val uid = requireUserId()
            require(bookingId.isNotBlank()) { "Booking ID is required." }
            val docRef = db.collection("users").document(uid).collection("bookings").document(bookingId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateJourneyStatus(bookingId: String, journeyStatus: JourneyStatus): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/bookings/$bookingId"
        return try {
            val uid = requireUserId()
            require(bookingId.isNotBlank()) { "Booking ID is required." }
            val docRef = db.collection("users").document(uid).collection("bookings").document(bookingId)
            docPath = docRef.path
            val updates = mutableMapOf<String, Any>(
                "journeyStatus" to journeyStatus.code,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (journeyStatus == JourneyStatus.COMPLETED) {
                updates["status"] = BookingStatus.COMPLETED.code
            }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }
}
