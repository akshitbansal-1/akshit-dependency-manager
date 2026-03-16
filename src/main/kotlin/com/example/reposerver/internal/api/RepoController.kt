package com.example.reposerver.internal.api

import com.example.reposerver.internal.artifact.ArtifactService
import com.example.reposerver.internal.metadata.MetadataService
import com.example.reposerver.internal.storage.StorageObject
import jakarta.servlet.http.HttpServletRequest
import java.io.InputStream
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody

@RestController
class RepoController(
    private val artifactService: ArtifactService,
    private val metadataService: MetadataService
) {

    @GetMapping("/repo/**")
    fun get(request: HttpServletRequest): ResponseEntity<Any> {
        val repoPath = parseRepoPath(request)
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid repository path")

        return if (repoPath.isMetadata) {
            val xml = metadataService.buildMetadataXml(repoPath.groupId, repoPath.artifactId)
            ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_XML)
                .body(xml)
        } else {
            val stored = artifactService.fetch(
                repoPath.groupPath,
                repoPath.artifactId,
                repoPath.version!!,
                repoPath.fileName!!,
                request.remoteAddr
            )
            buildArtifactResponse(stored, repoPath.fileName)
        }
    }

    @PutMapping("/repo/**")
    fun put(request: HttpServletRequest): ResponseEntity<Void> {
        val repoPath = parseRepoPath(request)
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid repository path")
        if (repoPath.isMetadata) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Metadata is generated")
        }
        val contentLength = request.getHeader(HttpHeaders.CONTENT_LENGTH)?.toLongOrNull() ?: 0L
        if (contentLength <= 0) {
            throw ResponseStatusException(HttpStatus.LENGTH_REQUIRED, "Content-Length required")
        }
        val contentType = request.contentType ?: MediaType.APPLICATION_OCTET_STREAM_VALUE
        val inputStream: InputStream = request.inputStream
        artifactService.upload(
            repoPath.groupPath,
            repoPath.artifactId,
            repoPath.version!!,
            repoPath.fileName!!,
            inputStream,
            contentLength,
            contentType
        )
        return ResponseEntity.status(HttpStatus.CREATED).build()
    }

    private fun parseRepoPath(request: HttpServletRequest): RepoPath? {
        val path = request.requestURI ?: return null
        val prefix = request.contextPath + "/repo/"
        if (!path.startsWith(prefix)) return null
        val repoPath = path.removePrefix(prefix)
        val segments = repoPath.split("/").filter { it.isNotBlank() }
        if (segments.size < 3) return null
        val last = segments.last()
        return if (last == "maven-metadata.xml") {
            if (segments.size < 2) return null
            val artifactId = segments[segments.size - 2]
            val groupPath = segments.dropLast(2).joinToString("/")
            if (groupPath.isBlank()) null else RepoPath(groupPath, groupPath.replace('/', '.'), artifactId, null, null, true)
        } else {
            if (segments.size < 4) return null
            val fileName = segments.last()
            val version = segments[segments.size - 2]
            val artifactId = segments[segments.size - 3]
            val groupPath = segments.dropLast(3).joinToString("/")
            if (groupPath.isBlank()) null else RepoPath(groupPath, groupPath.replace('/', '.'), artifactId, version, fileName, false)
        }
    }

    private fun buildArtifactResponse(stored: StorageObject, fileName: String): ResponseEntity<Any> {
        val contentType = when {
            fileName.endsWith(".pom") -> MediaType.APPLICATION_XML_VALUE
            fileName.endsWith(".jar") -> "application/java-archive"
            else -> stored.contentType ?: MediaType.APPLICATION_OCTET_STREAM_VALUE
        }
        val body = StreamingResponseBody { output ->
            stored.inputStream.use { input -> input.copyTo(output) }
        }
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_TYPE, contentType)
            .header(HttpHeaders.CONTENT_LENGTH, stored.contentLength.toString())
            .body(body)
    }

    data class RepoPath(
        val groupPath: String,
        val groupId: String,
        val artifactId: String,
        val version: String?,
        val fileName: String?,
        val isMetadata: Boolean
    )
}
