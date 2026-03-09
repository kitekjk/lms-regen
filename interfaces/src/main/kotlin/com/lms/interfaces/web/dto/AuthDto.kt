package com.lms.interfaces.web.dto

import com.lms.application.auth.LoginResult
import com.lms.application.auth.RefreshTokenResult
import com.lms.application.auth.RegisterResult
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank

data class LoginRequest(
    @field:NotBlank(message = "이메일은 필수입니다")
    @field:Email(message = "올바른 이메일 형식이어야 합니다")
    val email: String,
    @field:NotBlank(message = "비밀번호는 필수입니다")
    val password: String
)

data class RegisterRequest(
    @field:NotBlank(message = "이메일은 필수입니다")
    @field:Email(message = "올바른 이메일 형식이어야 합니다")
    val email: String,
    @field:NotBlank(message = "비밀번호는 필수입니다")
    val password: String,
    @field:NotBlank(message = "역할은 필수입니다")
    val role: String
)

data class RefreshTokenRequest(
    @field:NotBlank(message = "리프레시 토큰은 필수입니다")
    val refreshToken: String
)

data class LoginResponse(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val role: String,
    val userName: String?
) {
    companion object {
        fun from(result: LoginResult) = LoginResponse(
            accessToken = result.accessToken,
            refreshToken = result.refreshToken,
            userId = result.userId,
            role = result.role,
            userName = result.userName
        )
    }
}

data class RegisterResponse(val userId: String, val email: String, val role: String) {
    companion object {
        fun from(result: RegisterResult) = RegisterResponse(
            userId = result.userId,
            email = result.email,
            role = result.role
        )
    }
}

data class RefreshTokenResponse(val accessToken: String, val refreshToken: String) {
    companion object {
        fun from(result: RefreshTokenResult) = RefreshTokenResponse(
            accessToken = result.accessToken,
            refreshToken = result.refreshToken
        )
    }
}
