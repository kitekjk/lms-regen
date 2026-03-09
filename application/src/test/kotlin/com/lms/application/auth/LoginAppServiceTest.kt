package com.lms.application.auth

import com.lms.domain.exception.AuthException
import com.lms.domain.exception.ErrorCode
import com.lms.domain.model.auth.TokenProvider
import com.lms.domain.model.employee.Employee
import com.lms.domain.model.employee.EmployeeId
import com.lms.domain.model.employee.EmployeeName
import com.lms.domain.model.employee.EmployeeRepository
import com.lms.domain.model.employee.EmployeeType
import com.lms.domain.model.employee.RemainingLeave
import com.lms.domain.model.store.StoreId
import com.lms.domain.model.user.Email
import com.lms.domain.model.user.Password
import com.lms.domain.model.user.Role
import com.lms.domain.model.user.User
import com.lms.domain.model.user.UserId
import com.lms.domain.model.user.UserRepository
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Tag
import org.springframework.security.crypto.password.PasswordEncoder
import java.math.BigDecimal
import java.time.Instant

@Tag("TC-USER-001")
class LoginAppServiceTest :
    StringSpec({

        val userRepository = mockk<UserRepository>()
        val employeeRepository = mockk<EmployeeRepository>()
        val tokenProvider = mockk<TokenProvider>()
        val passwordEncoder = mockk<PasswordEncoder>()

        val service = LoginAppService(userRepository, employeeRepository, tokenProvider, passwordEncoder)

        val userId = UserId("user-001")
        val email = Email("test@example.com")
        val password = Password("encoded-password")
        val storeId = StoreId("store-001")

        val activeUser = User.reconstruct(
            id = userId,
            email = email,
            password = password,
            role = Role.MANAGER,
            isActive = true,
            createdAt = Instant.now(),
            lastLoginAt = null
        )

        val inactiveUser = User.reconstruct(
            id = userId,
            email = email,
            password = password,
            role = Role.MANAGER,
            isActive = false,
            createdAt = Instant.now(),
            lastLoginAt = null
        )

        val employee = Employee.reconstruct(
            id = EmployeeId("emp-001"),
            userId = userId,
            name = EmployeeName("홍길동"),
            employeeType = EmployeeType.REGULAR,
            storeId = storeId,
            remainingLeave = RemainingLeave(BigDecimal("15.0")),
            isActive = true,
            createdAt = Instant.now()
        )

        @Tag("TC-USER-001-01")
        "유효한 자격증명으로 로그인 성공" {
            every { userRepository.findByEmail(email) } returns activeUser
            every { passwordEncoder.matches("raw-password", password.value) } returns true
            every { employeeRepository.findByUserId(userId) } returns employee
            every {
                tokenProvider.generateAccessToken(userId.value, Role.MANAGER, storeId.value)
            } returns "access-token"
            every {
                tokenProvider.generateRefreshToken(userId.value, Role.MANAGER, storeId.value)
            } returns "refresh-token"
            every { userRepository.save(any()) } answers { firstArg() }

            val result = service.execute(LoginCommand("test@example.com", "raw-password"))

            result.accessToken shouldBe "access-token"
            result.refreshToken shouldBe "refresh-token"
            result.userId shouldBe userId.value
            result.role shouldBe "MANAGER"
            result.userName shouldBe "홍길동"

            verify { userRepository.save(any()) }
        }

        @Tag("TC-USER-001-02")
        "존재하지 않는 이메일로 로그인 실패" {
            every { userRepository.findByEmail(email) } returns null

            val exception = shouldThrow<AuthException> {
                service.execute(LoginCommand("test@example.com", "raw-password"))
            }
            exception.errorCode shouldBe ErrorCode.AUTH001
        }

        @Tag("TC-USER-001-03")
        "비활성화된 사용자 로그인 실패" {
            every { userRepository.findByEmail(email) } returns inactiveUser
            every { passwordEncoder.matches("raw-password", password.value) } returns true

            val exception = shouldThrow<AuthException> {
                service.execute(LoginCommand("test@example.com", "raw-password"))
            }
            exception.errorCode shouldBe ErrorCode.AUTH002
        }

        @Tag("TC-USER-001-04")
        "잘못된 비밀번호 로그인 실패" {
            every { userRepository.findByEmail(email) } returns activeUser
            every { passwordEncoder.matches("wrong-password", password.value) } returns false

            val exception = shouldThrow<AuthException> {
                service.execute(LoginCommand("test@example.com", "wrong-password"))
            }
            exception.errorCode shouldBe ErrorCode.AUTH001
        }
    })
