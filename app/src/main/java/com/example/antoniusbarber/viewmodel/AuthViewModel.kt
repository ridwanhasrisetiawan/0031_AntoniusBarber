package com.example.antoniusbarber.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.antoniusbarber.ServiceLocator
import com.example.antoniusbarber.data.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val repository = ServiceLocator.authRepository

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    init {
        restoreSession()
    }

    private fun restoreSession() {
        viewModelScope.launch {
            _user.value = repository.restoreSession()
            _isLoading.value = false
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _message.value = "Email dan password wajib diisi"
            return
        }

        viewModelScope.launch {
            _isSubmitting.value = true

            when (val result = repository.login(email.trim(), password)) {
                is com.example.antoniusbarber.data.ApiResult.Success -> {
                    _user.value = result.data
                    _message.value = null
                }

                is com.example.antoniusbarber.data.ApiResult.Error -> {
                    _message.value = result.message
                }
            }

            _isSubmitting.value = false
        }
    }

    fun register(
        name: String,
        email: String,
        phone: String,
        password: String,
        confirmPassword: String,
        onSuccess: () -> Unit,
    ) {
        when {
            name.isBlank() -> {
                _message.value = "Nama wajib diisi"
                return
            }

            !email.contains("@") -> {
                _message.value = "Format email tidak valid"
                return
            }

            phone.isBlank() -> {
                _message.value = "Nomor HP wajib diisi"
                return
            }

            password.length < 8 -> {
                _message.value = "Password minimal 8 karakter"
                return
            }

            password != confirmPassword -> {
                _message.value = "Konfirmasi password tidak sama"
                return
            }
        }

        viewModelScope.launch {
            _isSubmitting.value = true

            when (val result = repository.register(name, email, phone, password, confirmPassword)) {
                is com.example.antoniusbarber.data.ApiResult.Success -> {
                    _message.value = "Registrasi berhasil, silakan login"
                    onSuccess()
                }

                is com.example.antoniusbarber.data.ApiResult.Error -> {
                    _message.value = result.message
                }
            }

            _isSubmitting.value = false
        }
    }

    fun logout(onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.logout()
            _user.value = null
            onDone()
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}
