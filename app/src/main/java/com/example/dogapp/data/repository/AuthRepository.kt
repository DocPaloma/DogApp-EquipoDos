package com.example.dogapp.data.repository

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<Unit>
    suspend fun register(email: String, password: String): Result<Unit>
    fun isUserLoggedIn(): Boolean
    fun getCurrentUserEmail(): String?
    fun logout()
}
