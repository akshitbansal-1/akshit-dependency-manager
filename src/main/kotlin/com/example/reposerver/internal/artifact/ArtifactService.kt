package com.example.reposerver.internal.artifact

import com.example.reposerver.config.RepoProperties
import com.example.reposerver.internal.storage.StorageKeyBuilder
import com.example.reposerver.internal.storage.StorageObject
import com.example.reposerver.internal.storage.StorageService
import java.io.InputStream
import java.time.Instant
import java.util.UUID
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException

@Service
class ArtifactService(
    private val artifactRepository: ArtifactRepository,
    private val versionRepository: VersionRepository,
    private val downloadRepository: DownloadRepository,
    private val storageService: StorageService,
    private val proxyService: ProxyService,
    properties: RepoProperties
) {
    private val keyBuilder = StorageKeyBuilder(properties)

    fun upload(
        groupPath: String,
        artifactId: String,
        version: String,
        fileName: String,
        inputStream: InputStream,
        contentLength: Long,
        contentType: String?
    ) {
        val groupId = groupPath.replace('/', '.')
        val key = keyBuilder.artifactKey(groupPath, artifactId, version, fileName)
        if (storageService.exists(key)) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "Artifact already exists")
        }

        val artifact = artifactRepository.findByGroupIdAndArtifactId(groupId, artifactId)
            .orElseGet {
                artifactRepository.save(
                    ArtifactEntity(
                        id = UUID.randomUUID(),
                        groupId = groupId,
                        artifactId = artifactId,
                        createdAt = Instant.now()
                    )
                )
            }

        val versionEntity = versionRepository.findByArtifactIdAndVersion(artifact.id!!, version)
            .orElseGet {
                versionRepository.save(
                    VersionEntity(
                        id = UUID.randomUUID(),
                        artifact = artifact,
                        version = version,
                        createdAt = Instant.now()
                    )
                )
            }

        if (fileName.endsWith(".jar") && versionEntity.hasJar) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "JAR already uploaded")
        }
        if (fileName.endsWith(".pom") && versionEntity.hasPom) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "POM already uploaded")
        }

        storageService.put(key, inputStream, contentLength, contentType)

        if (fileName.endsWith(".jar")) {
            versionEntity.hasJar = true
        }
        if (fileName.endsWith(".pom")) {
            versionEntity.hasPom = true
        }
        versionRepository.save(versionEntity)
    }

    fun fetch(
        groupPath: String,
        artifactId: String,
        version: String,
        fileName: String,
        ipAddress: String?
    ): StorageObject {
        val key = keyBuilder.artifactKey(groupPath, artifactId, version, fileName)
        val objectExists = storageService.exists(key)
        if (!objectExists) {
            val proxyPath = "${groupPath.trimStart('/')}/$artifactId/$version/$fileName"
            val proxyObject = proxyService.fetch(proxyPath)
            if (proxyObject != null) {
                proxyObject.inputStream.use { stream ->
                    storageService.put(key, stream, proxyObject.contentLength, proxyObject.contentType)
                }
            } else {
                throw ResponseStatusException(HttpStatus.NOT_FOUND)
            }
        }

        val stored = storageService.get(key)
        recordDownload(groupPath, artifactId, version, fileName, ipAddress)
        return stored
    }

    private fun recordDownload(
        groupPath: String,
        artifactId: String,
        version: String,
        fileName: String,
        ipAddress: String?
    ) {
        val groupId = groupPath.replace('/', '.')
        val artifact = artifactRepository.findByGroupIdAndArtifactId(groupId, artifactId).orElse(null) ?: return
        val versionEntity = versionRepository.findByArtifactIdAndVersion(artifact.id!!, version).orElse(null) ?: return
        val download = DownloadEntity(
            id = UUID.randomUUID(),
            version = versionEntity,
            user = null,
            fileName = fileName,
            ipAddress = ipAddress,
            downloadedAt = Instant.now()
        )
        downloadRepository.save(download)
    }
}
