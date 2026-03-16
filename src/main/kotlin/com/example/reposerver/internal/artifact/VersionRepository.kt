package com.example.reposerver.internal.artifact

import java.util.Optional
import java.util.UUID
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface VersionRepository : JpaRepository<VersionEntity, UUID> {
    fun findByArtifactIdAndVersion(artifactId: UUID, version: String): Optional<VersionEntity>

    @Query("select v from VersionEntity v where v.artifact.id = :artifactId")
    fun findAllByArtifactId(artifactId: UUID): List<VersionEntity>
}
