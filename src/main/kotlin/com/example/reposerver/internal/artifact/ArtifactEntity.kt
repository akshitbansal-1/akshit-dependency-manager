package com.example.reposerver.internal.artifact

import java.time.Instant
import java.util.UUID
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "artifacts")
class ArtifactEntity(
    @Id
    var id: UUID? = null,

    @Column(name = "group_id", nullable = false)
    var groupId: String = "",

    @Column(name = "artifact_id", nullable = false)
    var artifactId: String = "",

    @Column(name = "created_at", nullable = false)
    var createdAt: Instant = Instant.now()
)
