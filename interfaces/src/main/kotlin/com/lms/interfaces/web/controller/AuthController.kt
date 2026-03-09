package com.lms.interfaces.web.controller

import com.lms.application.auth.*
import com.lms.interfaces.web.dto.*
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val loginAppService: LoginAppService,
    private val registerAppService: RegisterAppService,
    private val refreshTokenAppService: RefreshTokenAppService
) {
    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequest): ResponseEntity<LoginResponse> {
        val result = loginAppService.execute(LoginCommand(request.email, request.password))
        return ResponseEntity.ok(LoginResponse.from(result))
    }

    @PostMapping("/register")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    fun register(@Valid @RequestBody request: RegisterRequest): ResponseEntity<RegisterResponse> {
        val result = registerAppService.execute(
            RegisterCommand(request.email, request.password, request.role)
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(RegisterResponse.from(result))
    }

    @PostMapping("/refresh")
    fun refresh(@Valid @RequestBody request: RefreshTokenRequest): ResponseEntity<RefreshTokenResponse> {
        val result = refreshTokenAppService.execute(RefreshTokenCommand(request.refreshToken))
        return ResponseEntity.ok(RefreshTokenResponse.from(result))
    }
}
