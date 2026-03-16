package com.example.reposerver.internal.api

import com.example.reposerver.internal.artifact.ArtifactRepository
import com.example.reposerver.internal.artifact.VersionRepository
import com.example.reposerver.internal.metadata.VersionComparator
import org.springframework.stereotype.Service

@Service
class SearchService(
    private val artifactRepository: ArtifactRepository,
    private val versionRepository: VersionRepository
) {
    fun search(query: String): List<SearchResult> {
        return artifactRepository.search(query).map { artifact ->
            val versions = versionRepository.findAllByArtifactId(artifact.id!!)
                .map { it.version }
                .sortedWith { a, b -> VersionComparator.compare(a, b) }
            SearchResult(
                groupId = artifact.groupId,
                artifactId = artifact.artifactId,
                latestVersion = versions.lastOrNull()
            )
        }
    }

    data class SearchResult(
        val groupId: String,
        val artifactId: String,
        val latestVersion: String?
    )
}
