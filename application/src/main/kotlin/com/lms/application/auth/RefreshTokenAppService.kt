package com.lms.application.auth

import com.lms.domain.exception.AuthException
import com.lms.domain.exception.ErrorCode
import com.lms.domain.model.auth.TokenProvider
import com.lms.domain.model.employee.EmployeeRepository
import com.lms.domain.model.user.UserId
import com.lms.domain.model.user.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

data class RefreshTokenCommand(val refreshToken: String)

data class RefreshTokenResult(val accessToken: String, val refreshToken: String)

@Service
@Transactional(readOnly = true)
class RefreshTokenAppService(
    private val tokenProvider: TokenProvider,
    private val userRepository: UserRepository,
    private val employeeRepository: EmployeeRepository
) {
    fun execute(command: RefreshTokenCommand): RefreshTokenResult {
        if (!tokenProvider.validateToken(command.refreshToken)) {
            throw AuthException(ErrorCode.TOKEN002)
        }

        val userId = tokenProvider.extractUserId(command.refreshToken)
        val user = userRepository.findById(UserId(userId))
            ?: throw AuthException(ErrorCode.TOKEN002)

        if (!user.isActive) {
            throw AuthException(ErrorCode.AUTH002)
        }

        val employee = employeeRepository.findByUserId(user.id)
        val storeId = employee?.storeId?.value

        val accessToken = tokenProvider.generateAccessToken(user.id.value, user.role, storeId)
        val refreshToken = tokenProvider.generateRefreshToken(user.id.value, user.role, storeId)

        return RefreshTokenResult(
            accessToken = accessToken,
            refreshToken = refreshToken
        )
    }
}
