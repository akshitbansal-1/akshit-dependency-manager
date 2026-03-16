package com.example.reposerver.internal.auth

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import java.nio.charset.StandardCharsets
import java.util.Base64
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtAuthenticationFilter(
    private val authService: AuthService
) : OncePerRequestFilter() {

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val header = request.getHeader(HttpHeaders.AUTHORIZATION)
        val token = extractToken(header)
        if (token != null) {
            try {
                val user = authService.authenticate(token)
                val auth = UsernamePasswordAuthenticationToken(
                    user,
                    token,
                    listOf(SimpleGrantedAuthority("ROLE_USER"))
                )
                SecurityContextHolder.getContext().authentication = auth
            } catch (ex: Exception) {
                SecurityContextHolder.clearContext()
                response.status = HttpStatus.UNAUTHORIZED.value()
                return
            }
        }
        filterChain.doFilter(request, response)
    }

    private fun extractToken(header: String?): String? {
        if (header.isNullOrBlank()) return null
        val parts = header.split(" ", limit = 2)
        if (parts.size != 2) return null
        return when (parts[0]) {
            "Bearer" -> parts[1].trim()
            "Basic" -> decodeBasic(parts[1])
            else -> null
        }
    }

    private fun decodeBasic(encoded: String): String? {
        return try {
            val decoded = String(Base64.getDecoder().decode(encoded), StandardCharsets.UTF_8)
            val index = decoded.indexOf(':')
            if (index <= 0) return null
            val username = decoded.substring(0, index)
            val password = decoded.substring(index + 1)
            if (username != "token") null else password
        } catch (ex: IllegalArgumentException) {
            null
        }
    }
}
