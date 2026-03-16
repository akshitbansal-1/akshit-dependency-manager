package com.example.reposerver.internal.artifact

import java.util.Optional
import java.util.UUID
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface ArtifactRepository : JpaRepository<ArtifactEntity, UUID> {
    fun findByGroupIdAndArtifactId(groupId: String, artifactId: String): Optional<ArtifactEntity>

    @Query(
        "select a from ArtifactEntity a where lower(a.artifactId) like lower(concat('%', :query, '%')) " +
            "or lower(a.groupId) like lower(concat('%', :query, '%'))"
    )
    fun search(query: String): List<ArtifactEntity>
}
