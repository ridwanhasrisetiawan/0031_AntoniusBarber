package com.example.antoniusbarber.data.repository

import com.example.antoniusbarber.data.ApiResult
import com.example.antoniusbarber.data.model.Barber
import com.example.antoniusbarber.data.model.BarberRequest
import com.example.antoniusbarber.data.remote.ApiService
import com.example.antoniusbarber.data.remote.apiCall

class BarberRepository(private val api: ApiService) {

    suspend fun getAll(search: String? = null): ApiResult<List<Barber>> {
        return when (val result = apiCall { api.getBarbers(search) }) {
            is ApiResult.Success -> ApiResult.Success(result.data.data)
            is ApiResult.Error -> result
        }
    }

    suspend fun getById(id: String): ApiResult<Barber> {
        return when (val result = apiCall { api.getBarber(id) }) {
            is ApiResult.Success -> ApiResult.Success(result.data.data)
            is ApiResult.Error -> result
        }
    }

    suspend fun create(body: BarberRequest): ApiResult<Barber> {
        return when (val result = apiCall { api.createBarber(body) }) {
            is ApiResult.Success -> ApiResult.Success(result.data.data)
            is ApiResult.Error -> result
        }
    }

    suspend fun update(id: String, body: BarberRequest): ApiResult<Barber> {
        return when (val result = apiCall { api.updateBarber(id, body) }) {
            is ApiResult.Success -> ApiResult.Success(result.data.data)
            is ApiResult.Error -> result
        }
    }

    suspend fun delete(id: String): ApiResult<Unit> {
        return when (val result = apiCall { api.deleteBarber(id) }) {
            is ApiResult.Success -> ApiResult.Success(Unit)
            is ApiResult.Error -> result
        }
    }
}
