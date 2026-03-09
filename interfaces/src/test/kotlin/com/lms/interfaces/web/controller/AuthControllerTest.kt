package com.lms.interfaces.web.controller

import com.lms.application.auth.LoginAppService
import com.lms.application.auth.LoginResult
import com.lms.application.auth.RefreshTokenAppService
import com.lms.application.auth.RefreshTokenResult
import com.lms.application.auth.RegisterAppService
import com.lms.application.auth.RegisterResult
import com.lms.domain.exception.AuthException
import com.lms.domain.exception.ErrorCode
import com.lms.infrastructure.security.JwtTokenProvider
import com.ninjasquad.springmockk.MockkBean
import io.kotest.core.spec.style.StringSpec
import io.kotest.extensions.spring.SpringExtension
import io.mockk.every
import org.junit.jupiter.api.Tag
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@WebMvcTest(AuthController::class)
@Import(GlobalExceptionHandler::class)
@Tag("Integration")
class AuthControllerTest : StringSpec() {

    override fun extensions() = listOf(SpringExtension)

    @Autowired
    lateinit var mockMvc: MockMvc

    @MockkBean
    lateinit var jwtTokenProvider: JwtTokenProvider

    @MockkBean
    lateinit var loginAppService: LoginAppService

    @MockkBean
    lateinit var registerAppService: RegisterAppService

    @MockkBean
    lateinit var refreshTokenAppService: RefreshTokenAppService

    init {
        "TC-USER-001-01: 로그인 성공" {
            every { loginAppService.execute(any()) } returns LoginResult(
                accessToken = "access-token-123",
                refreshToken = "refresh-token-456",
                userId = "user-001",
                role = "MANAGER",
                userName = "홍길동",
            )

            mockMvc.perform(
                post("/api/auth/login")
                    .with(csrf())
                    .with(user("anonymous").roles("ANONYMOUS"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {
                            "email": "test@example.com",
                            "password": "password123"
                        }
                        """.trimIndent(),
                    ),
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.accessToken").value("access-token-123"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token-456"))
                .andExpect(jsonPath("$.userId").value("user-001"))
                .andExpect(jsonPath("$.role").value("MANAGER"))
                .andExpect(jsonPath("$.userName").value("홍길동"))
        }

        "TC-USER-001-02: 존재하지 않는 이메일 로그인 실패" {
            every { loginAppService.execute(any()) } throws AuthException(ErrorCode.AUTH001)

            mockMvc.perform(
                post("/api/auth/login")
                    .with(csrf())
                    .with(user("anonymous").roles("ANONYMOUS"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {
                            "email": "nonexistent@example.com",
                            "password": "wrongpassword"
                        }
                        """.trimIndent(),
                    ),
            )
                .andExpect(status().isUnauthorized)
                .andExpect(jsonPath("$.error").value("AUTH001"))
        }

        "TC-USER-002-01: SUPER_ADMIN 회원가입 성공" {
            every { registerAppService.execute(any()) } returns RegisterResult(
                userId = "user-002",
                email = "newuser@example.com",
                role = "MANAGER",
            )

            mockMvc.perform(
                post("/api/auth/register")
                    .with(csrf())
                    .with(user("admin-user").roles("SUPER_ADMIN"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {
                            "email": "newuser@example.com",
                            "password": "securePassword123",
                            "role": "MANAGER"
                        }
                        """.trimIndent(),
                    ),
            )
                .andExpect(status().isCreated)
                .andExpect(jsonPath("$.userId").value("user-002"))
                .andExpect(jsonPath("$.email").value("newuser@example.com"))
                .andExpect(jsonPath("$.role").value("MANAGER"))
        }

        "TC-USER-003-01: 토큰 갱신 성공" {
            every { refreshTokenAppService.execute(any()) } returns RefreshTokenResult(
                accessToken = "new-access-token",
                refreshToken = "new-refresh-token",
            )

            mockMvc.perform(
                post("/api/auth/refresh")
                    .with(csrf())
                    .with(user("anonymous").roles("ANONYMOUS"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {
                            "refreshToken": "valid-refresh-token"
                        }
                        """.trimIndent(),
                    ),
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.accessToken").value("new-access-token"))
                .andExpect(jsonPath("$.refreshToken").value("new-refresh-token"))
        }
    }
}
