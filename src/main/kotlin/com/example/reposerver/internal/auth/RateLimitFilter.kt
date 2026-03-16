package com.example.reposerver.internal.auth

import io.github.bucket4j.Bandwidth
import io.github.bucket4j.Bucket
import io.github.bucket4j.Refill
import com.example.reposerver.config.RepoProperties
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import java.time.Duration
import java.util.concurrent.ConcurrentHashMap
import org.springframework.http.HttpStatus
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class RateLimitFilter(properties: RepoProperties) : OncePerRequestFilter() {
    private val capacity = properties.rateLimit.capacity
    private val refillSeconds = properties.rateLimit.refillSeconds
    private val buckets = ConcurrentHashMap<String, Bucket>()

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val path = request.requestURI ?: ""
        if (path.startsWith("/auth")) {
            filterChain.doFilter(request, response)
            return
        }
        val key = resolveKey(request)
        val bucket = buckets.computeIfAbsent(key) { newBucket() }
        if (!bucket.tryConsume(1)) {
            response.status = HttpStatus.TOO_MANY_REQUESTS.value()
            return
        }
        filterChain.doFilter(request, response)
    }

    private fun resolveKey(request: HttpServletRequest): String {
        val auth = SecurityContextHolder.getContext().authentication
        val principal = auth?.principal
        return if (principal is AuthService.AuthenticatedUser) {
            "user:${principal.id}"
        } else {
            "ip:${request.remoteAddr}"
        }
    }

    private fun newBucket(): Bucket {
        val refill = Refill.intervally(capacity, Duration.ofSeconds(refillSeconds))
        val limit = Bandwidth.classic(capacity, refill)
        return Bucket.builder().addLimit(limit).build()
    }
}
