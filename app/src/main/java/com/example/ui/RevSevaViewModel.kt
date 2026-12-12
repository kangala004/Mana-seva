package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Booking
import com.example.data.BookingRepository
import com.example.data.ServiceArea
import com.example.data.ServiceCategory
import com.example.data.JourneyStatus
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RevSevaViewModel(
    private val repository: BookingRepository,
    private val currentUserId: String,
    val currentUserName: String
) : ViewModel() {

    private val _selectedHomeArea = MutableStateFlow<ServiceArea?>(null)
    val selectedHomeArea: StateFlow<ServiceArea?> = _selectedHomeArea.asStateFlow()

    private val _bookingAreaFilter = MutableStateFlow<ServiceArea?>(null)
    val bookingAreaFilter: StateFlow<ServiceArea?> = _bookingAreaFilter.asStateFlow()

    private val _bookingCategoryFilter = MutableStateFlow<ServiceCategory?>(null)
    val bookingCategoryFilter: StateFlow<ServiceCategory?> = _bookingCategoryFilter.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError.asStateFlow()

    private val _whatsappAlertBooking = MutableStateFlow<Booking?>(null)
    val whatsappAlertBooking: StateFlow<Booking?> = _whatsappAlertBooking.asStateFlow()

    val bookingsState: StateFlow<UiState<List<Booking>>> = repository.observeBookings(currentUserId)
        .map<List<Booking>, UiState<List<Booking>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing bookings", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Failed to load bookings"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val filteredBookingsState: StateFlow<UiState<List<Booking>>> = combine(
        bookingsState,
        _bookingAreaFilter,
        _bookingCategoryFilter
    ) { state, areaFilter, categoryFilter ->
        when (state) {
            is UiState.Loading -> UiState.Loading
            is UiState.Error -> state
            is UiState.Success -> {
                val filtered = state.data.filter { booking ->
                    val areaMatches = areaFilter == null || booking.area == areaFilter.displayName
                    val catMatches = categoryFilter == null || booking.category == categoryFilter.code
                    areaMatches && catMatches
                }
                UiState.Success(filtered)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading
    )

    fun setHomeArea(area: ServiceArea?) {
        _selectedHomeArea.value = area
    }

    fun setBookingAreaFilter(area: ServiceArea?) {
        _bookingAreaFilter.value = area
    }

    fun setBookingCategoryFilter(category: ServiceCategory?) {
        _bookingCategoryFilter.value = category
    }

    fun clearError() {
        _actionError.value = null
    }

    fun dismissWhatsAppDialog() {
        _whatsappAlertBooking.value = null
    }

    fun showWhatsAppDialog(booking: Booking) {
        _whatsappAlertBooking.value = booking
    }

    fun submitBooking(
        category: ServiceCategory,
        subService: String,
        area: ServiceArea,
        providerName: String,
        providerPhone: String,
        fromPlace: String = "",
        toPlace: String = "",
        bookingDate: String,
        days: Long = 1L,
        peopleCount: Long = 1L,
        unitPrice: Long,
        totalPrice: Long,
        customerName: String,
        notes: String,
        onBooked: (Booking) -> Unit
    ) {
        if (_isSubmitting.value) return
        viewModelScope.launch {
            _isSubmitting.value = true
            _actionError.value = null
            val result = repository.createBooking(
                category = category,
                subService = subService,
                area = area,
                providerName = providerName,
                providerPhone = providerPhone,
                fromPlace = fromPlace,
                toPlace = toPlace,
                bookingDate = bookingDate,
                days = days,
                peopleCount = peopleCount,
                unitPrice = unitPrice,
                totalPrice = totalPrice,
                customerName = customerName,
                notes = notes,
                whatsappAlertSent = true
            )
            _isSubmitting.value = false
            result.onSuccess { created ->
                _whatsappAlertBooking.value = created
                onBooked(created)
            }.onFailure { error ->
                _actionError.value = error.localizedMessage ?: "Booking failed. Please try again."
            }
        }
    }

    fun markWhatsappAlertSent(bookingId: String) {
        viewModelScope.launch {
            repository.markWhatsappAlertSent(bookingId).onFailure { error ->
                _actionError.value = error.localizedMessage ?: "Could not update WhatsApp status."
            }
        }
    }

    fun cancelBooking(bookingId: String) {
        viewModelScope.launch {
            repository.cancelBooking(bookingId).onFailure { error ->
                _actionError.value = error.localizedMessage ?: "Could not cancel booking."
            }
        }
    }

    fun deleteBooking(bookingId: String) {
        viewModelScope.launch {
            repository.deleteBooking(bookingId).onFailure { error ->
                _actionError.value = error.localizedMessage ?: "Could not delete booking."
            }
        }
    }

    fun updateJourneyStatus(bookingId: String, journeyStatus: JourneyStatus) {
        viewModelScope.launch {
            repository.updateJourneyStatus(bookingId, journeyStatus).onFailure { error ->
                _actionError.value = error.localizedMessage ?: "Could not update journey status."
            }
        }
    }

    private companion object {
        const val TAG = "RevSevaVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
