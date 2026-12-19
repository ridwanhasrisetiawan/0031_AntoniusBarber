package com.example.antoniusbarber.data.model

data class User(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val role: String,
    val photo: String? = null,
) {
    val isAdmin: Boolean
        get() = role == ROLE_ADMIN

    companion object {
        const val ROLE_ADMIN = "admin"
        const val ROLE_CUSTOMER = "customer"
    }
}
