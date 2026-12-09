package com.example.antoniusbarber.data.repository

import com.example.antoniusbarber.data.ApiResult
import com.example.antoniusbarber.data.local.SessionManager
import com.example.antoniusbarber.data.model.CustomerRequest
import com.example.antoniusbarber.data.model.ProfileRequest
import com.example.antoniusbarber.data.model.User
import com.example.antoniusbarber.data.remote.ApiService
import com.example.antoniusbarber.data.remote.apiCall

/** Menangani data pelanggan (Admin) dan profil pengguna yang sedang login. */
class AccountRepository(
    private val api: ApiService,
    private val sessionManager: SessionManager,
) {

    // ---------- Pelanggan (Admin) ----------

    suspend fun getCustomers(search: String? = null): ApiResult<List<User>> {
        return when (val result = apiCall { api.getCustomers(search) }) {
            is ApiResult.Success -> ApiResult.Success(result.data.data)
            is ApiResult.Error -> result
        }
    }

    suspend fun createCustomer(body: CustomerRequest): ApiResult<User> {
        return when (val result = apiCall { api.createCustomer(body) }) {
            is ApiResult.Success -> ApiResult.Success(result.data.data)
            is ApiResult.Error -> result
        }
    }

    suspend fun updateCustomer(id: String, body: CustomerRequest): ApiResult<User> {
        return when (val result = apiCall { api.updateCustomer(id, body) }) {
            is ApiResult.Success -> ApiResult.Success(result.data.data)
            is ApiResult.Error -> result
        }
    }

    suspend fun deleteCustomer(id: String): ApiResult<Unit> {
        return when (val result = apiCall { api.deleteCustomer(id) }) {
            is ApiResult.Success -> ApiResult.Success(Unit)
            is ApiResult.Error -> result
        }
    }

    // ---------- Profil ----------

    suspend fun getProfile(): ApiResult<User> {
        return when (val result = apiCall { api.getProfile() }) {
            is ApiResult.Success -> ApiResult.Success(result.data.data)
            is ApiResult.Error -> result
        }
    }

    suspend fun updateProfile(body: ProfileRequest): ApiResult<User> {
        return when (val result = apiCall { api.updateProfile(body) }) {
            is ApiResult.Success -> {
                sessionManager.updateUser(result.data.data)
                ApiResult.Success(result.data.data)
            }

            is ApiResult.Error -> result
        }
    }
}
