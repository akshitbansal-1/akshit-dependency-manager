package com.example.reposerver.internal.auth

import com.example.reposerver.internal.auth.JwtService.JwtClaims
import java.time.Instant
import java.util.UUID
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val tokenRepository: TokenRepository,
    private val jwtService: JwtService
) {
    fun getOrCreateUser(email: String, name: String?, provider: String): UserEntity {
        val existing = userRepository.findByEmail(email)
        if (existing.isPresent) {
            val user = existing.get()
            if (name != null && user.name != name) {
                user.name = name
                userRepository.save(user)
            }
            return user
        }
        val user = UserEntity(
            id = UUID.randomUUID(),
            email = email,
            name = name,
            provider = provider,
            createdAt = Instant.now()
        )
        return userRepository.save(user)
    }

    fun issueToken(user: UserEntity): TokenResponse {
        val expiresAt = jwtService.computeExpiry()
        val tokenEntity = TokenEntity(
            id = UUID.randomUUID(),
            user = user,
            issuedAt = Instant.now(),
            expiresAt = expiresAt,
            revoked = false
        )
        tokenRepository.save(tokenEntity)
        val token = jwtService.issueToken(user, tokenEntity, expiresAt)
        return TokenResponse(token, expiresAt)
    }

    fun issueTokenForUserId(userId: UUID): TokenResponse {
        val user = userRepository.findById(userId)
            .orElseThrow { ResponseStatusException(HttpStatus.UNAUTHORIZED) }
        return issueToken(user)
    }

    fun authenticate(rawToken: String): AuthenticatedUser {
        val claims = jwtService.parse(rawToken) ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED)
        if (claims.expiresAt.isBefore(Instant.now())) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token expired")
        }
        val tokenEntity = tokenRepository.findByIdAndRevokedFalse(claims.tokenId)
            .orElseThrow { ResponseStatusException(HttpStatus.UNAUTHORIZED) }
        val user = tokenEntity.user ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED)
        if (user.id != claims.userId) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED)
        }
        if (tokenEntity.expiresAt.isBefore(Instant.now())) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token expired")
        }
        tokenEntity.lastUsedAt = Instant.now()
        tokenRepository.save(tokenEntity)
        return AuthenticatedUser(user.id!!, user.email, user.name, claims)
    }

    data class AuthenticatedUser(
        val id: UUID,
        val email: String,
        val name: String?,
        val claims: JwtClaims
    )

    data class TokenResponse(
        val token: String,
        val expiresAt: Instant
    )
}
