package com.example.reposerver.internal.metadata

import com.example.reposerver.internal.artifact.ArtifactRepository
import com.example.reposerver.internal.artifact.VersionRepository
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException

@Service
class MetadataService(
    private val artifactRepository: ArtifactRepository,
    private val versionRepository: VersionRepository
) {

    fun buildMetadataXml(groupId: String, artifactId: String): String {
        val artifact = artifactRepository.findByGroupIdAndArtifactId(groupId, artifactId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        val versions = versionRepository.findAllByArtifactId(artifact.id!!)
            .map { it.version }
            .sortedWith { a, b -> VersionComparator.compare(a, b) }
        val latest = versions.lastOrNull()
        val release = latest
        val versionsXml = versions.joinToString("") { "<version>$it</version>" }
        return """
            <metadata>
              <groupId>$groupId</groupId>
              <artifactId>$artifactId</artifactId>
              <versioning>
                <latest>${latest ?: ""}</latest>
                <release>${release ?: ""}</release>
                <versions>
                  $versionsXml
                </versions>
              </versioning>
            </metadata>
        """.trimIndent()
    }
}
