package com.example.antoniusbarber.data.model

import com.google.gson.annotations.SerializedName

/** Bentuk balasan umum backend: { "data": ... } */
data class ApiEnvelope<T>(
    val data: T,
)

/** Bentuk balasan backend untuk pesan saja: { "message": "..." } */
data class MessageResponse(
    val message: String? = null,
)

data class LoginData(
    val user: User,
    @SerializedName("accessToken")
    val accessToken: String,
    @SerializedName("refreshToken")
    val refreshToken: String,
)

data class LoginResponse(
    val data: LoginData,
)

data class TokenData(
    @SerializedName("accessToken")
    val accessToken: String,
)

data class TokenResponse(
    val data: TokenData,
)
