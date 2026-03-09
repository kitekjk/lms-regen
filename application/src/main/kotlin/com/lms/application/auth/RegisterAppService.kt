package com.lms.application.auth

import com.lms.domain.exception.ErrorCode
import com.lms.domain.exception.RegistrationException
import com.lms.domain.model.user.*
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

data class RegisterCommand(val email: String, val password: String, val role: String)

data class RegisterResult(val userId: String, val email: String, val role: String)

@Service
@Transactional
class RegisterAppService(private val userRepository: UserRepository, private val passwordEncoder: PasswordEncoder) {
    fun execute(command: RegisterCommand): RegisterResult {
        if (userRepository.existsByEmail(Email(command.email))) {
            throw RegistrationException(ErrorCode.REG001)
        }

        val encodedPassword = passwordEncoder.encode(command.password)
        val user = User.create(
            email = Email(command.email),
            password = Password(encodedPassword),
            role = Role.valueOf(command.role),
            createdAt = Instant.now()
        )

        val saved = userRepository.save(user)

        return RegisterResult(
            userId = saved.id.value,
            email = saved.email.value,
            role = saved.role.name
        )
    }
}
