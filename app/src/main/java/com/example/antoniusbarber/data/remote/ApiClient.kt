package com.example.antoniusbarber.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {

    /**
     * Emulator diakses melalui adb reverse:
     *   adb reverse tcp:4000 tcp:4000
     * sehingga localhost perangkat diteruskan ke port 4000 di komputer.
     *
     * Untuk perangkat fisik, ganti dengan IP komputer di jaringan lokal,
     * misalnya "http://192.168.1.10:4000/api/".
     */
    const val BASE_URL = "http://127.0.0.1:4000/api/"

    private const val TIMEOUT_SECONDS = 30L

    fun create(onSessionExpired: () -> Unit = {}): ApiService {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val token = TokenHolder.accessToken
                val request = if (token.isNullOrBlank()) {
                    chain.request()
                } else {
                    chain.request()
                        .newBuilder()
                        .header("Authorization", "Bearer $token")
                        .build()
                }
                chain.proceed(request)
            }
            .addInterceptor(logging)
            .authenticator(TokenAuthenticator(onSessionExpired))
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
