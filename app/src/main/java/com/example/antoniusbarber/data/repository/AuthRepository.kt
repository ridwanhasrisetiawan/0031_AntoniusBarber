package com.example.antoniusbarber.data.repository

import com.example.antoniusbarber.data.ApiResult
import com.example.antoniusbarber.data.local.SessionManager
import com.example.antoniusbarber.data.model.LoginRequest
import com.example.antoniusbarber.data.model.LogoutRequest
import com.example.antoniusbarber.data.model.RegisterRequest
import com.example.antoniusbarber.data.model.User
import com.example.antoniusbarber.data.remote.ApiService
import com.example.antoniusbarber.data.remote.apiCall
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val api: ApiService,
    private val sessionManager: SessionManager,
) {

    val session: Flow<User?> = sessionManager.session

    suspend fun register(
        name: String,
        email: String,
        phone: String,
        password: String,
        confirmPassword: String,
    ): ApiResult<Unit> {
        val body = RegisterRequest(name, email, phone, password, confirmPassword)

        return when (val result = apiCall { api.register(body) }) {
            is ApiResult.Success -> ApiResult.Success(Unit)
            is ApiResult.Error -> result
        }
    }

    suspend fun login(email: String, password: String): ApiResult<User> {
        val result = apiCall { api.login(LoginRequest(email, password)) }

        return when (result) {
            is ApiResult.Success -> {
                val data = result.data.data
                sessionManager.save(data.user, data.accessToken, data.refreshToken)
                ApiResult.Success(data.user)
            }

            is ApiResult.Error -> result
        }
    }

    suspend fun logout(): ApiResult<Unit> {
        val refreshToken = sessionManager.refreshToken()

        val result = apiCall { api.logout(LogoutRequest(refreshToken)) }
        sessionManager.clear()

        return when (result) {
            is ApiResult.Success -> ApiResult.Success(Unit)
            is ApiResult.Error -> ApiResult.Success(Unit)
        }
    }

    /** Memulihkan sesi saat aplikasi dibuka kembali. */
    suspend fun restoreSession(): User? {
        sessionManager.restoreTokens()
        return sessionManager.currentUser()
    }

    suspend fun clearSession() {
        sessionManager.clear()
    }
}
