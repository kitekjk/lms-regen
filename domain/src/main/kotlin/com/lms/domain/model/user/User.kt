package com.lms.domain.model.user

import com.lms.domain.common.DomainContext
import com.lms.domain.exception.ErrorCode
import com.lms.domain.exception.RegistrationException
import java.time.Instant

data class User private constructor(
    val id: UserId,
    val email: Email,
    val password: Password,
    val role: Role,
    val isActive: Boolean,
    val createdAt: Instant,
    val lastLoginAt: Instant?
) {
    companion object {
        fun create(email: Email, password: Password, role: Role, createdAt: Instant): User {
            if (role == Role.SUPER_ADMIN) {
                throw RegistrationException(ErrorCode.REG002)
            }
            return User(
                id = UserId.generate(),
                email = email,
                password = password,
                role = role,
                isActive = true,
                createdAt = createdAt,
                lastLoginAt = null
            )
        }

        fun reconstruct(
            id: UserId,
            email: Email,
            password: Password,
            role: Role,
            isActive: Boolean,
            createdAt: Instant,
            lastLoginAt: Instant?
        ): User = User(
            id = id,
            email = email,
            password = password,
            role = role,
            isActive = isActive,
            createdAt = createdAt,
            lastLoginAt = lastLoginAt
        )
    }

    fun updateLastLoginAt(context: DomainContext): User = copy(lastLoginAt = context.requestedAt)

    fun deactivate(context: DomainContext): User = copy(isActive = false)
}
