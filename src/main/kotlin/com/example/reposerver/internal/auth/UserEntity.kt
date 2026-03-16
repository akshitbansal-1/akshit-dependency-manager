package com.example.reposerver.internal.auth

import java.time.Instant
import java.util.UUID
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "users")
class UserEntity(
    @Id
    var id: UUID? = null,

    @Column(nullable = false, unique = true)
    var email: String = "",

    var name: String? = null,

    @Column(nullable = false)
    var provider: String = "",

    @Column(name = "created_at", nullable = false)
    var createdAt: Instant = Instant.now()
)
