package com.example.antoniusbarber.data.model

import com.google.gson.annotations.SerializedName

data class Barber(
    val id: String,
    val name: String,
    val specialty: String,
    @SerializedName("experience_years")
    val experienceYears: Int,
    val phone: String,
    val photo: String? = null,
    @SerializedName("average_rating")
    val averageRating: String? = null,
    @SerializedName("review_count")
    val reviewCount: Int? = null,
    val reviews: List<Review>? = null,
)
