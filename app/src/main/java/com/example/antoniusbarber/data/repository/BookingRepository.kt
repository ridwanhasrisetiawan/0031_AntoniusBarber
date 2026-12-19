package com.example.antoniusbarber.data.repository

import com.example.antoniusbarber.data.ApiResult
import com.example.antoniusbarber.data.model.Booking
import com.example.antoniusbarber.data.model.BookingRequest
import com.example.antoniusbarber.data.model.BookingUpdateRequest
import com.example.antoniusbarber.data.remote.ApiService
import com.example.antoniusbarber.data.remote.apiCall

class BookingRepository(private val api: ApiService) {

    suspend fun getAll(
        search: String? = null,
        status: String? = null,
    ): ApiResult<List<Booking>> {
        return when (val result = apiCall { api.getBookings(search, status) }) {
            is ApiResult.Success -> ApiResult.Success(result.data.data)
            is ApiResult.Error -> result
        }
    }

    suspend fun getById(id: String): ApiResult<Booking> {
        return when (val result = apiCall { api.getBooking(id) }) {
            is ApiResult.Success -> ApiResult.Success(result.data.data)
            is ApiResult.Error -> result
        }
    }

    suspend fun create(body: BookingRequest): ApiResult<Booking> {
        return when (val result = apiCall { api.createBooking(body) }) {
            is ApiResult.Success -> ApiResult.Success(result.data.data)
            is ApiResult.Error -> result
        }
    }

    suspend fun update(id: String, body: BookingUpdateRequest): ApiResult<Booking> {
        return when (val result = apiCall { api.updateBooking(id, body) }) {
            is ApiResult.Success -> ApiResult.Success(result.data.data)
            is ApiResult.Error -> result
        }
    }

    suspend fun delete(id: String): ApiResult<Unit> {
        return when (val result = apiCall { api.deleteBooking(id) }) {
            is ApiResult.Success -> ApiResult.Success(Unit)
            is ApiResult.Error -> result
        }
    }
}
