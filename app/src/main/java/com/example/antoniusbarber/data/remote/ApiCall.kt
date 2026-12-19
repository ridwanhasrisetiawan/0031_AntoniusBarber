package com.example.antoniusbarber.data.remote

import com.example.antoniusbarber.data.ApiResult

/** Menjalankan pemanggilan API dan mengubah exception menjadi ApiResult.Error. */
suspend fun <T> apiCall(block: suspend () -> T): ApiResult<T> {
    return try {
        ApiResult.Success(block())
    } catch (error: Exception) {
        ApiResult.Error(error.toUserMessage())
    }
}
