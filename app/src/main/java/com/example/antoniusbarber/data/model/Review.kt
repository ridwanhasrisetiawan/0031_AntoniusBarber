package com.example.antoniusbarber.data.model

import com.google.gson.annotations.SerializedName

data class Review(
    val id: String,
    @SerializedName("user_id")
    val userId: String,
    @SerializedName("barber_id")
    val barberId: String,
    @SerializedName("booking_id")
    val bookingId: String,
    val rating: Int,
    val comment: String,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("customer_name")
    val customerName: String? = null,
    @SerializedName("barber_name")
    val barberName: String? = null,
)
