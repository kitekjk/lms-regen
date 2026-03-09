package com.lms.domain.model.auth

import com.lms.domain.model.user.Role

interface TokenProvider {
    fun generateAccessToken(userId: String, role: Role, storeId: String?): String
    fun generateRefreshToken(userId: String, role: Role, storeId: String?): String
    fun validateToken(token: String): Boolean
    fun extractUserId(token: String): String
}
