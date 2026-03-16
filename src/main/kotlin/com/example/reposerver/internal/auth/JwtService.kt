package com.example.reposerver.internal.auth

import com.example.reposerver.config.RepoProperties
import io.jsonwebtoken.Claims
import io.jsonwebtoken.JwtException
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.time.Instant
import java.util.Date
import java.util.UUID
import javax.crypto.SecretKey
import org.springframework.stereotype.Service

@Service
class JwtService(properties: RepoProperties) {
    private val jwtProps = properties.jwt
    private val secretKey: SecretKey = buildKey(jwtProps.secret)

    fun issueToken(user: UserEntity, token: TokenEntity, expiresAt: Instant): String {
        return Jwts.builder()
            .setIssuer(jwtProps.issuer)
            .setSubject(user.id.toString())
            .claim("email", user.email)
            .claim("token_id", token.id.toString())
            .setIssuedAt(Date.from(Instant.now()))
            .setExpiration(Date.from(expiresAt))
            .signWith(secretKey)
            .compact()
    }

    fun parse(token: String): JwtClaims? {
        return try {
            val parsed = Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
            val claims: Claims = parsed.body
            JwtClaims(
                UUID.fromString(claims.subject),
                claims.get("email", String::class.java),
                UUID.fromString(claims.get("token_id", String::class.java)),
                claims.expiration.toInstant()
            )
        } catch (ex: JwtException) {
            null
        } catch (ex: IllegalArgumentException) {
            null
        }
    }

    fun computeExpiry(): Instant = Instant.now().plusSeconds(jwtProps.ttl)

    private fun buildKey(secret: String): SecretKey {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(secret.toByteArray(StandardCharsets.UTF_8))
        return Keys.hmacShaKeyFor(hash)
    }

    data class JwtClaims(
        val userId: UUID,
        val email: String?,
        val tokenId: UUID,
        val expiresAt: Instant
    )
}
