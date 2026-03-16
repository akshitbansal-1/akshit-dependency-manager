package com.example.reposerver.internal.artifact

import com.example.reposerver.internal.auth.UserEntity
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
@Table(name = "downloads")
class DownloadEntity(
    @Id
    var id: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "version_id")
    var version: VersionEntity? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    var user: UserEntity? = null,

    @Column(name = "file_name", nullable = false)
    var fileName: String = "",

    @Column(name = "ip_address")
    var ipAddress: String? = null,

    @Column(name = "downloaded_at", nullable = false)
    var downloadedAt: Instant = Instant.now()
)
