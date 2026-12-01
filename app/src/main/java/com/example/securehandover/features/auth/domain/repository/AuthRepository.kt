package com.example.securehandover.features.auth.domain.repository

import com.example.securehandover.features.auth.data.model.AuthDto
import com.example.securehandover.features.auth.data.model.ProfileDto
import com.example.securehandover.features.auth.domain.model.User

interface AuthRepository {
    suspend fun singIn(email: String, password: String) : Result<User>
    suspend fun singUp(username: String, email: String, password: String) : Result<User>
    suspend fun verifyOtp(email: String, code: String): AuthDto
    suspend fun signInWithGoogle() : Result<Unit>
    suspend fun getCurrentUsersession() : Result<User>
    suspend fun logout()

    suspend fun getCurrentUser(): AuthDto?
    suspend fun getProfile(userId: String = "", email: String = ""): Result<ProfileDto?>
    suspend fun getIdentityStatus(): Result<Pair<Boolean, String>>
    suspend fun updateProfile(username: String, phone: String = "", locationZone: String = ""): Result<Unit>
}