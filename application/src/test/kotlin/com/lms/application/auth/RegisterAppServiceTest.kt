package com.lms.application.auth

import com.lms.domain.exception.ErrorCode
import com.lms.domain.exception.RegistrationException
import com.lms.domain.model.user.Email
import com.lms.domain.model.user.UserRepository
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Tag
import org.springframework.security.crypto.password.PasswordEncoder

@Tag("TC-USER-002")
class RegisterAppServiceTest :
    StringSpec({

        val userRepository = mockk<UserRepository>()
        val passwordEncoder = mockk<PasswordEncoder>()

        val service = RegisterAppService(userRepository, passwordEncoder)

        @Tag("TC-USER-002-01")
        "MANAGER 역할 사용자 등록 성공" {
            every { userRepository.existsByEmail(Email("manager@example.com")) } returns false
            every { passwordEncoder.encode("password123") } returns "encoded-password"
            every { userRepository.save(any()) } answers { firstArg() }

            val result = service.execute(
                RegisterCommand(
                    email = "manager@example.com",
                    password = "password123",
                    role = "MANAGER"
                )
            )

            result.email shouldBe "manager@example.com"
            result.role shouldBe "MANAGER"

            verify { userRepository.save(any()) }
        }

        @Tag("TC-USER-002-02")
        "중복 이메일 등록 실패" {
            every { userRepository.existsByEmail(Email("duplicate@example.com")) } returns true

            val exception = shouldThrow<RegistrationException> {
                service.execute(
                    RegisterCommand(
                        email = "duplicate@example.com",
                        password = "password123",
                        role = "MANAGER"
                    )
                )
            }
            exception.errorCode shouldBe ErrorCode.REG001
        }
    })
