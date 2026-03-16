package com.example.reposerver.internal.auth

import com.example.reposerver.config.RepoProperties
import org.springframework.http.ResponseEntity
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/auth")
class AuthController(
    private val authService: AuthService,
    private val properties: RepoProperties
) {

    @GetMapping("/login/google")
    fun loginGoogle(): ResponseEntity<Void> {
        return ResponseEntity.status(302)
            .header("Location", "/oauth2/authorization/google")
            .build()
    }

    @PostMapping("/token")
    fun token(authentication: Authentication): ResponseEntity<Map<String, String>> {
        val principal = authentication.principal
        val user = if (principal is AuthService.AuthenticatedUser) principal else null
            ?: return ResponseEntity.status(401).build()
        val tokenResponse = authService.issueTokenForUserId(user.id)
        val ttlSeconds = properties.jwt.ttl
        val expires = if (ttlSeconds % 3600L == 0L) "${ttlSeconds / 3600}h" else "${ttlSeconds}s"
        return ResponseEntity.ok(
            mapOf(
                "token" to tokenResponse.token,
                "expires" to expires
            )
        )
    }
}
