package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ServiceCategory(val code: String, val displayName: String, val teluguSubtitle: String) {
    DRIVERS("DRIVERS", "Drivers", "Car, Truck, Auto & JCB"),
    LABOURERS("LABOURERS", "Labourers", "Construction, Farm, Loading & Shifting"),
    AYYAGARU("AYYAGARU", "Ayyagaru / Purohit", "Pelli, Gruha Pravesam, Vratam & Pooja"),
    ELECTRICIANS("ELECTRICIANS", "Electricians", "House Wiring, Fan, AC & MCB Repair"),
    CONSTRUCTION("CONSTRUCTION", "Construction & Labour", "Masons, Painters, Contractors & Heavy Machinery");

    companion object {
        fun fromCode(raw: String): ServiceCategory =
            entries.firstOrNull { it.code == raw } ?: DRIVERS
    }
}

enum class ServiceArea(val displayName: String) {
    KOTHAGUDEM("Kothagudem"),
    BHADRACHALAM("Bhadrachalam"),
    PALONCHA("Paloncha");

    companion object {
        fun fromName(raw: String): ServiceArea =
            entries.firstOrNull { it.displayName == raw } ?: KOTHAGUDEM
    }
}

enum class BookingStatus(val code: String, val label: String) {
    CONFIRMED("CONFIRMED", "Confirmed"),
    CANCELLED("CANCELLED", "Cancelled"),
    COMPLETED("COMPLETED", "Completed");

    companion object {
        fun fromCode(raw: String): BookingStatus =
            entries.firstOrNull { it.code == raw } ?: CONFIRMED
    }
}

enum class JourneyStatus(val code: String, val label: String) {
    NOT_STARTED("NOT_STARTED", "Not Started"),
    STARTED("STARTED", "Journey Started"),
    ARRIVED("ARRIVED", "Arrived at Location"),
    SERVICE_STARTED("SERVICE_STARTED", "Service in Progress"),
    COMPLETED("COMPLETED", "Service Completed");

    companion object {
        fun fromCode(raw: String): JourneyStatus =
            entries.firstOrNull { it.code == raw } ?: NOT_STARTED
    }
}

@Keep
@IgnoreExtraProperties
data class Booking(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = ServiceCategory.DRIVERS.code,
    val subService: String = "",
    val area: String = ServiceArea.KOTHAGUDEM.displayName,
    val providerName: String = "",
    val providerPhone: String = "",
    val fromPlace: String = "",
    val toPlace: String = "",
    val bookingDate: String = "",
    val days: Long = 1L,
    val peopleCount: Long = 1L,
    val unitPrice: Long = 0L,
    val totalPrice: Long = 0L,
    val customerName: String = "",
    val notes: String = "",
    val status: String = BookingStatus.CONFIRMED.code,
    val journeyStatus: String = JourneyStatus.NOT_STARTED.code,
    val providerLat: Double = 17.5535,
    val providerLng: Double = 80.6206,
    val commissionAmount: Long = 0L,
    val materialIncluded: Boolean = false,
    val advancePaid: Long = 0L,
    val whatsappAlertSent: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun categoryEnum(): ServiceCategory = ServiceCategory.fromCode(category)
    fun statusEnum(): BookingStatus = BookingStatus.fromCode(status)
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
