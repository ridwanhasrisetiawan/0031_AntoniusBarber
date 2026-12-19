package com.example.antoniusbarber.data.model

import com.google.gson.annotations.SerializedName

data class Service(
    val id: String,
    val name: String,
    val description: String,
    val price: String,
    @SerializedName("duration_minutes")
    val durationMinutes: Int,
    val category: String,
)
