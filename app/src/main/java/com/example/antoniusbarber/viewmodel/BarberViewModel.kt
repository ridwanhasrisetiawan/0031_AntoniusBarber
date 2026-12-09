package com.example.antoniusbarber.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.antoniusbarber.ServiceLocator
import com.example.antoniusbarber.data.ApiResult
import com.example.antoniusbarber.data.model.Barber
import com.example.antoniusbarber.data.model.BarberRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BarberUiState(
    val items: List<Barber> = emptyList(),
    val selected: Barber? = null,
    val query: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val message: String? = null,
    val saved: Boolean = false,
)

class BarberViewModel : ViewModel() {

    private val repository = ServiceLocator.barberRepository

    private val _state = MutableStateFlow(BarberUiState())
    val state: StateFlow<BarberUiState> = _state.asStateFlow()

    fun load(query: String = _state.value.query) {
        _state.value = _state.value.copy(query = query, isLoading = true)

        viewModelScope.launch {
            when (val result = repository.getAll(query.ifBlank { null })) {
                is ApiResult.Success -> {
                    _state.value = _state.value.copy(items = result.data, isLoading = false)
                }

                is ApiResult.Error -> {
                    _state.value = _state.value.copy(isLoading = false, message = result.message)
                }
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

    fun save(existing: Barber?, request: BarberRequest) {
        _state.value = _state.value.copy(isSaving = true)

        viewModelScope.launch {
            val result = if (existing == null) {
                repository.create(request)
            } else {
                repository.update(existing.id, request)
            }

            _state.value = when (result) {
                is ApiResult.Success -> _state.value.copy(isSaving = false, saved = true)
                is ApiResult.Error -> _state.value.copy(isSaving = false, message = result.message)
            }

            if (result is ApiResult.Success) {
                load()
            }
        }
    }

    fun delete(barber: Barber) {
        viewModelScope.launch {
            when (val result = repository.delete(barber.id)) {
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
