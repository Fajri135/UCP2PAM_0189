package com.example.ternakku.data.model

/** Body request POST /auth/login */
data class LoginRequest(
    val email: String,
    val password: String
)

/** Body request POST /auth/register */
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

/** Data user yang dikirim backend (tanpa password) */
data class UserDto(
    val id: String,
    val username: String,
    val email: String?
)

/** Respons login: { message, token, user } */
data class LoginResponse(
    val message: String?,
    val token: String?,
    val user: UserDto?
)

/** Respons register: { message, data } */
data class RegisterResponse(
    val message: String?,
    val data: UserDto?
)
