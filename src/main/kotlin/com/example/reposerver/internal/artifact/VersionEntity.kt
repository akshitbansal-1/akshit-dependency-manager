package com.example.reposerver.internal.artifact

import java.time.Instant
import java.util.UUID
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table

@Entity
@Table(name = "versions")
class VersionEntity(
    @Id
    var id: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "artifact_id", nullable = false)
    var artifact: ArtifactEntity? = null,

    @Column(nullable = false)
    var version: String = "",

    @Column(name = "has_jar", nullable = false)
    var hasJar: Boolean = false,

    @Column(name = "has_pom", nullable = false)
    var hasPom: Boolean = false,

    @Column(name = "created_at", nullable = false)
    var createdAt: Instant = Instant.now()
)
