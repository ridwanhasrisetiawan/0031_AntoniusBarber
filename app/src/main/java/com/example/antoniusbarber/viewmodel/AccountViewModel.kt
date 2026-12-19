package com.example.antoniusbarber.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.antoniusbarber.ServiceLocator
import com.example.antoniusbarber.data.ApiResult
import com.example.antoniusbarber.data.model.CustomerRequest
import com.example.antoniusbarber.data.model.ProfileRequest
import com.example.antoniusbarber.data.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AccountUiState(
    val customers: List<User> = emptyList(),
    val profile: User? = null,
    val query: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val message: String? = null,
    val saved: Boolean = false,
)

class AccountViewModel : ViewModel() {

    private val repository = ServiceLocator.accountRepository

    private val _state = MutableStateFlow(AccountUiState())
    val state: StateFlow<AccountUiState> = _state.asStateFlow()

    // ---------- Profil ----------

    fun loadProfile() {
        _state.value = _state.value.copy(isLoading = true)

        viewModelScope.launch {
            when (val result = repository.getProfile()) {
                is ApiResult.Success -> {
                    _state.value = _state.value.copy(profile = result.data, isLoading = false)
                }

                is ApiResult.Error -> {
                    _state.value = _state.value.copy(isLoading = false, message = result.message)
                }
            }
        }
    }

    fun updateProfile(request: ProfileRequest) {
        _state.value = _state.value.copy(isSaving = true)

        viewModelScope.launch {
            when (val result = repository.updateProfile(request)) {
                is ApiResult.Success -> {
                    _state.value = _state.value.copy(
                        profile = result.data,
                        isSaving = false,
                        saved = true,
                        message = "Profil berhasil diperbarui",
                    )
                }

                is ApiResult.Error -> {
                    _state.value = _state.value.copy(isSaving = false, message = result.message)
                }
            }
        }
    }

    // ---------- Pelanggan (Admin) ----------

    fun loadCustomers(query: String = _state.value.query) {
        _state.value = _state.value.copy(query = query, isLoading = true)

        viewModelScope.launch {
            when (val result = repository.getCustomers(query.ifBlank { null })) {
                is ApiResult.Success -> {
                    _state.value = _state.value.copy(customers = result.data, isLoading = false)
                }

                is ApiResult.Error -> {
                    _state.value = _state.value.copy(isLoading = false, message = result.message)
                }
            }
        }
    }

    fun saveCustomer(existing: User?, request: CustomerRequest) {
        _state.value = _state.value.copy(isSaving = true)

        viewModelScope.launch {
            val result = if (existing == null) {
                repository.createCustomer(request)
            } else {
                repository.updateCustomer(existing.id, request)
            }

            _state.value = when (result) {
                is ApiResult.Success -> _state.value.copy(isSaving = false, saved = true)
                is ApiResult.Error -> _state.value.copy(isSaving = false, message = result.message)
            }

            if (result is ApiResult.Success) {
                loadCustomers()
            }
        }
    }

    fun deleteCustomer(customer: User) {
        viewModelScope.launch {
            when (val result = repository.deleteCustomer(customer.id)) {
                is ApiResult.Success -> loadCustomers()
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
