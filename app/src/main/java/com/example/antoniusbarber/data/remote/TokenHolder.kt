package com.example.antoniusbarber.data.remote

/** Menyimpan token aktif di memori agar bisa dipakai interceptor OkHttp. */
object TokenHolder {

    @Volatile
    var accessToken: String? = null

    @Volatile
    var refreshToken: String? = null

    fun set(access: String?, refresh: String?) {
        accessToken = access
        if (refresh != null) {
            refreshToken = refresh
        }
    }

    fun clear() {
        accessToken = null
        refreshToken = null
    }
}
