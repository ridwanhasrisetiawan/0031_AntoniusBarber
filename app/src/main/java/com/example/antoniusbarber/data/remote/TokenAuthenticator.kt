package com.example.antoniusbarber.data.remote

import com.example.antoniusbarber.data.model.RefreshRequest
import com.example.antoniusbarber.data.model.TokenResponse
import okhttp3.Authenticator
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Meminta access token baru saat server membalas 401,
 * lalu mengulang request sekali. Jika refresh gagal, sesi diakhiri.
 */
class TokenAuthenticator(
    private val onSessionExpired: () -> Unit,
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.request.header("Authorization") == null) {
            return null
        }

        // Hanya mencoba satu kali agar tidak terjadi perulangan tanpa akhir.
        if (response.responseCount() >= 2) {
            TokenHolder.clear()
            onSessionExpired()
            return null
        }

        val refreshToken = TokenHolder.refreshToken

        if (refreshToken.isNullOrBlank()) {
            TokenHolder.clear()
            onSessionExpired()
            return null
        }

        val newToken = requestNewAccessToken(refreshToken)

        if (newToken.isNullOrBlank()) {
            TokenHolder.clear()
            onSessionExpired()
            return null
        }

        TokenHolder.accessToken = newToken

        return response.request
            .newBuilder()
            .header("Authorization", "Bearer $newToken")
            .build()
    }

    private fun requestNewAccessToken(refreshToken: String): String? {
        return try {
            val retrofit = Retrofit.Builder()
                .baseUrl(ApiClient.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .client(OkHttpClient())
                .build()

            val service = retrofit.create(ApiService::class.java)
            val result: TokenResponse = retrofitCall(service, refreshToken)
            result.data.accessToken
        } catch (error: Exception) {
            null
        }
    }

    private fun retrofitCall(service: ApiService, refreshToken: String): TokenResponse {
        return kotlinx.coroutines.runBlocking {
            service.refresh(RefreshRequest(refreshToken))
        }
    }

    private fun Response.responseCount(): Int {
        var count = 1
        var current = priorResponse

        while (current != null) {
            count += 1
            current = current.priorResponse
        }

        return count
    }
}
