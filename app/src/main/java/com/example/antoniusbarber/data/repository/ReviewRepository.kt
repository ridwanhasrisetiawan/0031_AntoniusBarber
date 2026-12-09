package com.example.antoniusbarber.data.repository

import com.example.antoniusbarber.data.ApiResult
import com.example.antoniusbarber.data.model.Review
import com.example.antoniusbarber.data.model.ReviewRequest
import com.example.antoniusbarber.data.remote.ApiService
import com.example.antoniusbarber.data.remote.apiCall

class ReviewRepository(private val api: ApiService) {

    suspend fun getAll(search: String? = null): ApiResult<List<Review>> {
        return when (val result = apiCall { api.getReviews(search) }) {
            is ApiResult.Success -> ApiResult.Success(result.data.data)
            is ApiResult.Error -> result
        }
    }

    suspend fun create(body: ReviewRequest): ApiResult<Review> {
        return when (val result = apiCall { api.createReview(body) }) {
            is ApiResult.Success -> ApiResult.Success(result.data.data)
            is ApiResult.Error -> result
        }
    }

    suspend fun update(id: String, body: ReviewRequest): ApiResult<Review> {
        return when (val result = apiCall { api.updateReview(id, body) }) {
            is ApiResult.Success -> ApiResult.Success(result.data.data)
            is ApiResult.Error -> result
        }
    }

    suspend fun delete(id: String): ApiResult<Unit> {
        return when (val result = apiCall { api.deleteReview(id) }) {
            is ApiResult.Success -> ApiResult.Success(Unit)
            is ApiResult.Error -> result
        }
    }
}
