package com.example.antoniusbarber.data.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String,
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val phone: String,
    val password: String,
    val confirmPassword: String,
)

data class RefreshRequest(
    @SerializedName("refreshToken")
    val refreshToken: String,
)

data class LogoutRequest(
    @SerializedName("refreshToken")
    val refreshToken: String?,
)

data class ServiceRequest(
    val name: String,
    val description: String,
    val price: Double,
    @SerializedName("duration_minutes")
    val durationMinutes: Int,
    val category: String,
)

data class BarberRequest(
    val name: String,
    val specialty: String,
    @SerializedName("experience_years")
    val experienceYears: Int,
    val phone: String,
    val photo: String? = null,
)

data class BookingRequest(
    @SerializedName("barber_id")
    val barberId: String,
    @SerializedName("service_id")
    val serviceId: String,
    @SerializedName("booking_date")
    val bookingDate: String,
    @SerializedName("booking_time")
    val bookingTime: String,
    val notes: String = "",
)

data class BookingUpdateRequest(
    @SerializedName("booking_date")
    val bookingDate: String? = null,
    @SerializedName("booking_time")
    val bookingTime: String? = null,
    val notes: String? = null,
    val status: String? = null,
)

data class ReviewRequest(
    @SerializedName("booking_id")
    val bookingId: String,
    val rating: Int,
    val comment: String,
)

data class CustomerRequest(
    val name: String,
    val email: String,
    val phone: String,
    val password: String? = null,
)

data class ProfileRequest(
    val name: String,
    val phone: String,
    val photo: String? = null,
)
