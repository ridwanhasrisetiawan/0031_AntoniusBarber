package com.example.antoniusbarber.data.repository

import com.example.antoniusbarber.data.ApiResult
import com.example.antoniusbarber.data.model.Service
import com.example.antoniusbarber.data.model.ServiceRequest
import com.example.antoniusbarber.data.remote.ApiService
import com.example.antoniusbarber.data.remote.apiCall

class ServiceRepository(private val api: ApiService) {

    suspend fun getAll(search: String? = null): ApiResult<List<Service>> {
        return when (val result = apiCall { api.getServices(search) }) {
            is ApiResult.Success -> ApiResult.Success(result.data.data)
            is ApiResult.Error -> result
        }
    }

    suspend fun getById(id: String): ApiResult<Service> {
        return when (val result = apiCall { api.getService(id) }) {
            is ApiResult.Success -> ApiResult.Success(result.data.data)
            is ApiResult.Error -> result
        }
    }

    suspend fun create(body: ServiceRequest): ApiResult<Service> {
        return when (val result = apiCall { api.createService(body) }) {
            is ApiResult.Success -> ApiResult.Success(result.data.data)
            is ApiResult.Error -> result
        }
    }

    suspend fun update(id: String, body: ServiceRequest): ApiResult<Service> {
        return when (val result = apiCall { api.updateService(id, body) }) {
            is ApiResult.Success -> ApiResult.Success(result.data.data)
            is ApiResult.Error -> result
        }
    }

    suspend fun delete(id: String): ApiResult<Unit> {
        return when (val result = apiCall { api.deleteService(id) }) {
            is ApiResult.Success -> ApiResult.Success(Unit)
            is ApiResult.Error -> result
        }
    }
}
