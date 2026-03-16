package com.example.reposerver.internal.auth

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.MediaType
import org.springframework.security.core.Authentication
import org.springframework.security.oauth2.core.user.OAuth2User
import org.springframework.security.web.authentication.AuthenticationSuccessHandler
import org.springframework.stereotype.Component
import com.example.reposerver.config.RepoProperties

@Component
class OAuth2SuccessHandler(
    private val authService: AuthService,
    private val objectMapper: ObjectMapper,
    private val properties: RepoProperties
) : AuthenticationSuccessHandler {

    override fun onAuthenticationSuccess(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authentication: Authentication
    ) {
        val oauthUser = authentication.principal as OAuth2User
        val email = oauthUser.getAttribute<String>("email")
            ?: throw IllegalStateException("Email not present in Google profile")
        val name = oauthUser.getAttribute<String>("name")
        val user = authService.getOrCreateUser(email, name, "google")
        val tokenResponse = authService.issueToken(user)
        val ttlSeconds = properties.jwt.ttl
        val expires = if (ttlSeconds % 3600L == 0L) "${ttlSeconds / 3600}h" else "${ttlSeconds}s"

        response.status = HttpServletResponse.SC_OK
        response.contentType = MediaType.APPLICATION_JSON_VALUE
        val payload = mapOf(
            "token" to tokenResponse.token,
            "expires" to expires
        )
        response.writer.write(objectMapper.writeValueAsString(payload))
    }
}
