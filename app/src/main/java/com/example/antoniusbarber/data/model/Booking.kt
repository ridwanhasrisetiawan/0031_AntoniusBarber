package com.example.antoniusbarber.data.model

import com.google.gson.annotations.SerializedName

data class Booking(
    val id: String,
    @SerializedName("user_id")
    val userId: String,
    @SerializedName("barber_id")
    val barberId: String,
    @SerializedName("service_id")
    val serviceId: String,
    @SerializedName("booking_date")
    val bookingDate: String,
    @SerializedName("booking_time")
    val bookingTime: String,
    val notes: String = "",
    val status: String,
    @SerializedName("customer_name")
    val customerName: String? = null,
    @SerializedName("barber_name")
    val barberName: String? = null,
    @SerializedName("service_name")
    val serviceName: String? = null,
    @SerializedName("service_price")
    val servicePrice: String? = null,
) {
    companion object {
        const val STATUS_MENUNGGU = "menunggu"
        const val STATUS_DIKONFIRMASI = "dikonfirmasi"
        const val STATUS_SELESAI = "selesai"
        const val STATUS_DIBATALKAN = "dibatalkan"

        val ALL_STATUS = listOf(
            STATUS_MENUNGGU,
            STATUS_DIKONFIRMASI,
            STATUS_SELESAI,
            STATUS_DIBATALKAN,
        )
    }
}
