package com.example.antoniusbarber

import android.app.Application
import android.content.Context
import com.example.antoniusbarber.data.local.PhotoStorage
import com.example.antoniusbarber.data.local.SessionManager
import com.example.antoniusbarber.data.remote.ApiClient
import com.example.antoniusbarber.data.repository.AccountRepository
import com.example.antoniusbarber.data.repository.AuthRepository
import com.example.antoniusbarber.data.repository.BarberRepository
import com.example.antoniusbarber.data.repository.BookingRepository
import com.example.antoniusbarber.data.repository.ReviewRepository
import com.example.antoniusbarber.data.repository.ServiceRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Menyediakan satu instance repository untuk seluruh aplikasi.
 * Dipanggil sekali dari [AntoniusBarberApp.onCreate].
 */
object ServiceLocator {

    private var initialized = false

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var sessionManager: SessionManager
        private set

    lateinit var photoStorage: PhotoStorage
        private set

    lateinit var authRepository: AuthRepository
        private set

    lateinit var serviceRepository: ServiceRepository
        private set

    lateinit var barberRepository: BarberRepository
        private set

    lateinit var bookingRepository: BookingRepository
        private set

    lateinit var reviewRepository: ReviewRepository
        private set

    lateinit var accountRepository: AccountRepository
        private set

    fun init(context: Context) {
        if (initialized) return
        initialized = true

        val appContext = context.applicationContext
        sessionManager = SessionManager(appContext)
        photoStorage = PhotoStorage(appContext)

        val api = ApiClient.create(
            onSessionExpired = {
                scope.launch { sessionManager.clear() }
            }
        )

        authRepository = AuthRepository(api, sessionManager)
        serviceRepository = ServiceRepository(api)
        barberRepository = BarberRepository(api)
        bookingRepository = BookingRepository(api)
        reviewRepository = ReviewRepository(api)
        accountRepository = AccountRepository(api, sessionManager)
    }
}

class AntoniusBarberApp : Application() {

    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
    }
}
