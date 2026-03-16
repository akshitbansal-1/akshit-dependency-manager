package com.example.reposerver.config

import com.example.reposerver.internal.auth.JwtAuthenticationFilter
import com.example.reposerver.internal.auth.OAuth2SuccessHandler
import com.example.reposerver.internal.auth.RateLimitFilter
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.security.config.Customizer
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter

@Configuration
class SecurityConfig(
    private val jwtAuthenticationFilter: JwtAuthenticationFilter,
    private val rateLimitFilter: RateLimitFilter,
    private val successHandler: OAuth2SuccessHandler
) {

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http.csrf { it.disable() }
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED) }
            .authorizeHttpRequests { auth ->
                auth.requestMatchers(
                    "/auth/login/google",
                    "/auth/callback",
                    "/auth/callback/**",
                    "/oauth2/**",
                    "/v3/api-docs/**",
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/actuator/health"
                ).permitAll()
                auth.requestMatchers(HttpMethod.GET, "/repo/**").authenticated()
                auth.requestMatchers(HttpMethod.PUT, "/repo/**").authenticated()
                auth.requestMatchers(HttpMethod.POST, "/auth/token").authenticated()
                auth.requestMatchers(HttpMethod.GET, "/search").authenticated()
                auth.anyRequest().authenticated()
            }
            .oauth2Login { oauth ->
                oauth.redirectionEndpoint { it.baseUri("/auth/callback") }
                oauth.successHandler(successHandler)
            }
            .exceptionHandling {
                it.authenticationEntryPoint { _, response, _ ->
                    response.status = HttpStatus.UNAUTHORIZED.value()
                }
            }
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter::class.java)
        http.addFilterAfter(rateLimitFilter, JwtAuthenticationFilter::class.java)
        return http.build()
    }
}
