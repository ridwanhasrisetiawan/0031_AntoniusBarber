package com.example.antoniusbarber.data.remote

import com.example.antoniusbarber.data.model.ApiEnvelope
import com.example.antoniusbarber.data.model.Barber
import com.example.antoniusbarber.data.model.Booking
import com.example.antoniusbarber.data.model.BookingRequest
import com.example.antoniusbarber.data.model.BookingUpdateRequest
import com.example.antoniusbarber.data.model.BarberRequest
import com.example.antoniusbarber.data.model.CustomerRequest
import com.example.antoniusbarber.data.model.LoginRequest
import com.example.antoniusbarber.data.model.LoginResponse
import com.example.antoniusbarber.data.model.LogoutRequest
import com.example.antoniusbarber.data.model.MessageResponse
import com.example.antoniusbarber.data.model.ProfileRequest
import com.example.antoniusbarber.data.model.RefreshRequest
import com.example.antoniusbarber.data.model.RegisterRequest
import com.example.antoniusbarber.data.model.Review
import com.example.antoniusbarber.data.model.ReviewRequest
import com.example.antoniusbarber.data.model.Service
import com.example.antoniusbarber.data.model.ServiceRequest
import com.example.antoniusbarber.data.model.TokenResponse
import com.example.antoniusbarber.data.model.User
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Seluruh endpoint REST API AntoniusBarber. */
interface ApiService {

    // ---------- Authentication ----------

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): MessageResponse

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshRequest): TokenResponse

    @POST("auth/logout")
    suspend fun logout(@Body body: LogoutRequest): MessageResponse

    // ---------- Layanan ----------

    @GET("services")
    suspend fun getServices(@Query("search") search: String? = null): ApiEnvelope<List<Service>>

    @GET("services/{id}")
    suspend fun getService(@Path("id") id: String): ApiEnvelope<Service>

    @POST("services")
    suspend fun createService(@Body body: ServiceRequest): ApiEnvelope<Service>

    @PUT("services/{id}")
    suspend fun updateService(
        @Path("id") id: String,
        @Body body: ServiceRequest,
    ): ApiEnvelope<Service>

    @DELETE("services/{id}")
    suspend fun deleteService(@Path("id") id: String): MessageResponse

    // ---------- Barber ----------

    @GET("barbers")
    suspend fun getBarbers(@Query("search") search: String? = null): ApiEnvelope<List<Barber>>

    @GET("barbers/{id}")
    suspend fun getBarber(@Path("id") id: String): ApiEnvelope<Barber>

    @POST("barbers")
    suspend fun createBarber(@Body body: BarberRequest): ApiEnvelope<Barber>

    @PUT("barbers/{id}")
    suspend fun updateBarber(
        @Path("id") id: String,
        @Body body: BarberRequest,
    ): ApiEnvelope<Barber>

    @DELETE("barbers/{id}")
    suspend fun deleteBarber(@Path("id") id: String): MessageResponse

    // ---------- Booking ----------

    @GET("bookings")
    suspend fun getBookings(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null,
    ): ApiEnvelope<List<Booking>>

    @GET("bookings/{id}")
    suspend fun getBooking(@Path("id") id: String): ApiEnvelope<Booking>

    @POST("bookings")
    suspend fun createBooking(@Body body: BookingRequest): ApiEnvelope<Booking>

    @PUT("bookings/{id}")
    suspend fun updateBooking(
        @Path("id") id: String,
        @Body body: BookingUpdateRequest,
    ): ApiEnvelope<Booking>

    @DELETE("bookings/{id}")
    suspend fun deleteBooking(@Path("id") id: String): MessageResponse

    // ---------- Ulasan ----------

    @GET("reviews")
    suspend fun getReviews(@Query("search") search: String? = null): ApiEnvelope<List<Review>>

    @POST("reviews")
    suspend fun createReview(@Body body: ReviewRequest): ApiEnvelope<Review>

    @PUT("reviews/{id}")
    suspend fun updateReview(
        @Path("id") id: String,
        @Body body: ReviewRequest,
    ): ApiEnvelope<Review>

    @DELETE("reviews/{id}")
    suspend fun deleteReview(@Path("id") id: String): MessageResponse

    // ---------- Pelanggan (Admin) ----------

    @GET("users")
    suspend fun getCustomers(@Query("search") search: String? = null): ApiEnvelope<List<User>>

    @GET("users/{id}")
    suspend fun getCustomer(@Path("id") id: String): ApiEnvelope<User>

    @POST("users")
    suspend fun createCustomer(@Body body: CustomerRequest): ApiEnvelope<User>

    @PUT("users/{id}")
    suspend fun updateCustomer(
        @Path("id") id: String,
        @Body body: CustomerRequest,
    ): ApiEnvelope<User>

    @DELETE("users/{id}")
    suspend fun deleteCustomer(@Path("id") id: String): MessageResponse

    // ---------- Profil ----------

    @GET("profile")
    suspend fun getProfile(): ApiEnvelope<User>

    @PUT("profile")
    suspend fun updateProfile(@Body body: ProfileRequest): ApiEnvelope<User>
}
