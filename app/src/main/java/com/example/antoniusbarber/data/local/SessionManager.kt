package com.example.antoniusbarber.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.antoniusbarber.data.model.User
import com.example.antoniusbarber.data.remote.TokenHolder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "antoniusbarber_session")

/**
 * Menyimpan token dan data pengguna memakai DataStore.
 * Token juga disalin ke TokenHolder agar bisa dibaca interceptor OkHttp.
 */
class SessionManager(private val context: Context) {

    private object Keys {
        val USER_ID = stringPreferencesKey("user_id")
        val NAME = stringPreferencesKey("name")
        val EMAIL = stringPreferencesKey("email")
        val PHONE = stringPreferencesKey("phone")
        val ROLE = stringPreferencesKey("role")
        val PHOTO = stringPreferencesKey("photo")
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
    }

    val session: Flow<User?> = context.sessionDataStore.data.map { preferences ->
        val id = preferences[Keys.USER_ID]

        if (id.isNullOrBlank()) {
            null
        } else {
            User(
                id = id,
                name = preferences[Keys.NAME].orEmpty(),
                email = preferences[Keys.EMAIL].orEmpty(),
                phone = preferences[Keys.PHONE].orEmpty(),
                role = preferences[Keys.ROLE].orEmpty(),
                photo = preferences[Keys.PHOTO],
            )
        }
    }

    suspend fun save(user: User, accessToken: String, refreshToken: String) {
        context.sessionDataStore.edit { preferences ->
            preferences[Keys.USER_ID] = user.id
            preferences[Keys.NAME] = user.name
            preferences[Keys.EMAIL] = user.email
            preferences[Keys.PHONE] = user.phone
            preferences[Keys.ROLE] = user.role
            preferences[Keys.PHOTO] = user.photo.orEmpty()
            preferences[Keys.ACCESS_TOKEN] = accessToken
            preferences[Keys.REFRESH_TOKEN] = refreshToken
        }

        TokenHolder.set(accessToken, refreshToken)
    }

    suspend fun updateUser(user: User) {
        context.sessionDataStore.edit { preferences ->
            preferences[Keys.NAME] = user.name
            preferences[Keys.PHONE] = user.phone
            preferences[Keys.PHOTO] = user.photo.orEmpty()
        }
    }

    suspend fun clear() {
        context.sessionDataStore.edit { preferences ->
            preferences.clear()
        }

        TokenHolder.clear()
    }

    /** Memuat token tersimpan ke memori saat aplikasi dibuka. */
    suspend fun restoreTokens() {
        val preferences = context.sessionDataStore.data.first()
        val access = preferences[Keys.ACCESS_TOKEN]
        val refresh = preferences[Keys.REFRESH_TOKEN]

        if (!access.isNullOrBlank()) {
            TokenHolder.set(access, refresh)
        }
    }

    suspend fun currentUser(): User? = session.first()

    suspend fun refreshToken(): String? {
        return context.sessionDataStore.data.first()[Keys.REFRESH_TOKEN]
    }
}
