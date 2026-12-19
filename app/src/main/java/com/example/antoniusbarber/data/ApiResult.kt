package com.example.antoniusbarber.data

/** Pembungkus hasil pemanggilan API agar UI tidak perlu menangani exception. */
sealed class ApiResult<out T> {

    data class Success<T>(val data: T) : ApiResult<T>()

    data class Error(val message: String) : ApiResult<Nothing>()

    val isSuccess: Boolean
        get() = this is Success

    fun dataOrNull(): T? = (this as? Success)?.data
}
