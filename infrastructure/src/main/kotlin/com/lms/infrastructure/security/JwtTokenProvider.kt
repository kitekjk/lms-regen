package com.lms.infrastructure.security

import com.lms.domain.model.auth.TokenProvider
import com.lms.domain.model.user.Role
import com.lms.infrastructure.config.JwtProperties
import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.stereotype.Component
import java.util.Date
import javax.crypto.SecretKey

@Component
class JwtTokenProvider(private val jwtProperties: JwtProperties,) : TokenProvider {

    private val secretKey: SecretKey by lazy {
        Keys.hmacShaKeyFor(jwtProperties.secret.toByteArray())
    }

    override fun generateAccessToken(userId: String, role: Role, storeId: String?): String =
        generateToken(userId, role, storeId, jwtProperties.accessTokenExpiration)

    override fun generateRefreshToken(userId: String, role: Role, storeId: String?): String =
        generateToken(userId, role, storeId, jwtProperties.refreshTokenExpiration)

    override fun validateToken(token: String): Boolean = try {
        val claims = parseClaims(token)
        !claims.expiration.before(Date())
    } catch (_: Exception) {
        false
    }

    override fun extractUserId(token: String): String = parseClaims(token).subject

    fun extractRole(token: String): String = parseClaims(token)["role"] as String

    fun extractStoreId(token: String): String? = parseClaims(token)["storeId"] as? String

    private fun generateToken(userId: String, role: Role, storeId: String?, expirationMs: Long,): String {
        val now = Date()
        val expiration = Date(now.time + expirationMs)

        val builder = Jwts.builder()
            .subject(userId)
            .claim("role", role.name)
            .issuer(jwtProperties.issuer)
            .issuedAt(now)
            .expiration(expiration)
            .signWith(secretKey, Jwts.SIG.HS256)

        if (storeId != null) {
            builder.claim("storeId", storeId)
        }

        return builder.compact()
    }

    private fun parseClaims(token: String): Claims = Jwts.parser()
        .verifyWith(secretKey)
        .build()
        .parseSignedClaims(token)
        .payload
}
