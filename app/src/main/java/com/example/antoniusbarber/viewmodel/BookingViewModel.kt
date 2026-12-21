package com.example.antoniusbarber.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.antoniusbarber.ServiceLocator
import com.example.antoniusbarber.data.ApiResult
import com.example.antoniusbarber.data.model.Booking
import com.example.antoniusbarber.data.model.BookingRequest
import com.example.antoniusbarber.data.model.BookingUpdateRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BookingUiState(
    val items: List<Booking> = emptyList(),
    val selected: Booking? = null,
    val query: String = "",
    val statusFilter: String? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val message: String? = null,
    val saved: Boolean = false,
)

class BookingViewModel : ViewModel() {

    private val repository = ServiceLocator.bookingRepository

    private val _state = MutableStateFlow(BookingUiState())
    val state: StateFlow<BookingUiState> = _state.asStateFlow()

    fun load(
        query: String = _state.value.query,
        status: String? = _state.value.statusFilter,
    ) {
        _state.value = _state.value.copy(query = query, statusFilter = status, isLoading = true)

        viewModelScope.launch {
            val result = repository.getAll(query.ifBlank { null }, status)

            _state.value = when (result) {
                is ApiResult.Success -> _state.value.copy(items = result.data, isLoading = false)
                is ApiResult.Error -> _state.value.copy(isLoading = false, message = result.message)
            }
        }
    }

    fun loadDetail(id: String) {
        _state.value = _state.value.copy(isLoading = true, selected = null)

        viewModelScope.launch {
            when (val result = repository.getById(id)) {
                is ApiResult.Success -> {
                    _state.value = _state.value.copy(selected = result.data, isLoading = false)
                }

                is ApiResult.Error -> {
                    _state.value = _state.value.copy(isLoading = false, message = result.message)
                }
            }
        }
    }

    /** Customer mengubah jadwal dan catatan selama status masih menunggu. */
    fun updateSchedule(
        bookingId: String,
        date: String,
        time: String,
        notes: String,
    ) {
        _state.value = _state.value.copy(isSaving = true)

        viewModelScope.launch {
            val result = repository.update(
                bookingId,
                BookingUpdateRequest(bookingDate = date, bookingTime = time, notes = notes),
            )

            _state.value = when (result) {
                is ApiResult.Success -> _state.value.copy(isSaving = false, saved = true)
                is ApiResult.Error -> _state.value.copy(isSaving = false, message = result.message)
            }

            if (result is ApiResult.Success) {
                load()
            }
        }
    }

    fun create(request: BookingRequest) {
        _state.value = _state.value.copy(isSaving = true)

        viewModelScope.launch {
            val result = repository.create(request)

            _state.value = when (result) {
                is ApiResult.Success -> _state.value.copy(isSaving = false, saved = true)
                is ApiResult.Error -> _state.value.copy(isSaving = false, message = result.message)
            }

            if (result is ApiResult.Success) {
                load()
            }
        }
    }

    fun updateStatus(booking: Booking, status: String) {
        viewModelScope.launch {
            val result = repository.update(booking.id, BookingUpdateRequest(status = status))

            when (result) {
                is ApiResult.Success -> load()
                is ApiResult.Error -> {
                    _state.value = _state.value.copy(message = result.message)
                }
            }
        }
    }

    fun delete(booking: Booking) {
        viewModelScope.launch {
            when (val result = repository.delete(booking.id)) {
                is ApiResult.Success -> load()
                is ApiResult.Error -> {
                    _state.value = _state.value.copy(message = result.message)
                }
            }
        }
    }

    fun consumeSaved() {
        _state.value = _state.value.copy(saved = false)
    }

    fun consumeMessage() {
        _state.value = _state.value.copy(message = null)
    }
}
