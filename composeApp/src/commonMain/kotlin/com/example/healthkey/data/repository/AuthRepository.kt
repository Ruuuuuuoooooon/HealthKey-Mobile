package com.example.healthkey.data.repository

import com.example.healthkey.data.model.User

interface AuthRepository {
    suspend fun signIn(email: String, password: String): Result<User>
    suspend fun register(user: User, password: String): Result<User>
    suspend fun signOut()
    fun currentUser(): User?
}
