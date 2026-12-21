package com.example.antoniusbarber.ui.navigation

/** Seluruh route Navigation Compose aplikasi. */
object Routes {

    const val LOGIN = "login"
    const val REGISTER = "register"

    const val CUSTOMER_HOME = "customer/home"
    const val CUSTOMER_SERVICES = "customer/services"
    const val CUSTOMER_BARBERS = "customer/barbers"
    const val CUSTOMER_BOOKINGS = "customer/bookings"
    const val PROFILE = "profile"

    const val BARBER_DETAIL = "customer/barbers/{barberId}"
    const val BOOKING_FORM = "customer/booking-form?barberId={barberId}&serviceId={serviceId}"
    const val BOOKING_EDIT = "customer/booking-edit/{bookingId}"
    const val REVIEW_FORM = "customer/review-form/{bookingId}/{barberId}?reviewId={reviewId}"

    const val ADMIN_HOME = "admin/home"
    const val ADMIN_SERVICES = "admin/services"
    const val ADMIN_BARBERS = "admin/barbers"
    const val ADMIN_BOOKINGS = "admin/bookings"
    const val ADMIN_REVIEWS = "admin/reviews"
    const val ADMIN_CUSTOMERS = "admin/customers"

    fun barberDetail(barberId: String): String = "customer/barbers/$barberId"

    fun bookingForm(barberId: String = "", serviceId: String = ""): String =
        "customer/booking-form?barberId=$barberId&serviceId=$serviceId"

    fun bookingEdit(bookingId: String): String =
        "customer/booking-edit/$bookingId"

    fun reviewForm(bookingId: String, barberId: String, reviewId: String = ""): String =
        "customer/review-form/$bookingId/$barberId?reviewId=$reviewId"
}
