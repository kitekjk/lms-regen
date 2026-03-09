package com.lms.application.auth

import com.lms.domain.common.DomainContext
import com.lms.domain.exception.AuthException
import com.lms.domain.exception.ErrorCode
import com.lms.domain.model.auth.TokenProvider
import com.lms.domain.model.employee.EmployeeRepository
import com.lms.domain.model.user.Email
import com.lms.domain.model.user.UserRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

data class LoginCommand(val email: String, val password: String)

data class LoginResult(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val role: String,
    val userName: String?
)

@Service
@Transactional
class LoginAppService(
    private val userRepository: UserRepository,
    private val employeeRepository: EmployeeRepository,
    private val tokenProvider: TokenProvider,
    private val passwordEncoder: PasswordEncoder
) {
    fun execute(command: LoginCommand): LoginResult {
        val user = userRepository.findByEmail(Email(command.email))
            ?: throw AuthException(ErrorCode.AUTH001)

        if (!passwordEncoder.matches(command.password, user.password.value)) {
            throw AuthException(ErrorCode.AUTH001)
        }

        if (!user.isActive) {
            throw AuthException(ErrorCode.AUTH002)
        }

        val employee = employeeRepository.findByUserId(user.id)
        val storeId = employee?.storeId?.value

        val accessToken = tokenProvider.generateAccessToken(user.id.value, user.role, storeId)
        val refreshToken = tokenProvider.generateRefreshToken(user.id.value, user.role, storeId)

        val context = DomainContext(
            userId = user.id.value,
            userName = employee?.name?.value ?: user.email.value,
            requestedAt = Instant.now()
        )
        val updatedUser = user.updateLastLoginAt(context)
        userRepository.save(updatedUser)

        return LoginResult(
            accessToken = accessToken,
            refreshToken = refreshToken,
            userId = user.id.value,
            role = user.role.name,
            userName = employee?.name?.value
        )
    }
}
