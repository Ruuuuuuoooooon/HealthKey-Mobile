package com.example.healthkey.data.repository

import com.example.healthkey.data.model.User
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.auth.auth

class FirebaseAuthRepository : AuthRepository {
    private val auth = Firebase.auth
    private val firestore = FirestoreRepository()

    override suspend fun signIn(email: String, password: String): Result<User> = try {
        val result = auth.signInWithEmailAndPassword(email, password)
        val uid = result.user?.uid ?: return Result.failure(Exception("Authentication failed"))
        val user = firestore.getUser(uid) ?: return Result.failure(Exception("User profile not found"))
        cachedUser = user
        Result.success(user)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun register(user: User, password: String): Result<User> = try {
        val result = auth.createUserWithEmailAndPassword(user.email, password)
        val uid = result.user?.uid ?: return Result.failure(Exception("Registration failed"))
        runCatching { result.user?.sendEmailVerification() }
        firestore.createUser(user.copy(uid = uid))
            .onFailure { return Result.failure(it) }
        signIn(user.email, password)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun signOut() {
        auth.signOut()
        cachedUser = null
    }

    override fun currentUser(): User? = cachedUser

    fun isEmailVerified(): Boolean = auth.currentUser?.isEmailVerified == true

    fun updateCachedProfilePhoto(url: String) {
        cachedUser = cachedUser?.copy(profilePhotoUrl = url)
    }

    fun updateCachedLanguage(code: String) {
        cachedUser = cachedUser?.copy(language = code)
    }

    companion object {
        private var cachedUser: User? = null
    }
}
