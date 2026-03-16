package com.example.reposerver.internal.auth

import java.util.Optional
import java.util.UUID
import org.springframework.data.jpa.repository.JpaRepository

interface TokenRepository : JpaRepository<TokenEntity, UUID> {
    fun findByIdAndRevokedFalse(id: UUID): Optional<TokenEntity>
}
