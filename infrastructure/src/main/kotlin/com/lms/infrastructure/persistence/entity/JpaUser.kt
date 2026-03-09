package com.lms.infrastructure.persistence.entity

import com.lms.domain.model.user.Email
import com.lms.domain.model.user.Password
import com.lms.domain.model.user.Role
import com.lms.domain.model.user.User
import com.lms.domain.model.user.UserId
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.PrePersist
import jakarta.persistence.PreUpdate
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "users")
class JpaUser(
    @Id
    @Column(name = "user_id")
    val userId: String = "",

    @Column(name = "email", nullable = false, unique = true)
    val email: String = "",

    @Column(name = "password", nullable = false)
    val password: String = "",

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    val role: Role = Role.EMPLOYEE,

    @Column(name = "is_active", nullable = false)
    val isActive: Boolean = true,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant = Instant.now(),
) {
    @PrePersist
    fun onPrePersist() {
        updatedAt = Instant.now()
    }

    @PreUpdate
    fun onPreUpdate() {
        updatedAt = Instant.now()
    }

    fun toDomain(): User = User.reconstruct(
        id = UserId(userId),
        email = Email(email),
        password = Password(password),
        role = role,
        isActive = isActive,
        createdAt = createdAt,
        lastLoginAt = null,
    )

    companion object {
        fun fromDomain(user: User): JpaUser = JpaUser(
            userId = user.id.value,
            email = user.email.value,
            password = user.password.value,
            role = user.role,
            isActive = user.isActive,
            createdAt = user.createdAt,
        )
    }
}
