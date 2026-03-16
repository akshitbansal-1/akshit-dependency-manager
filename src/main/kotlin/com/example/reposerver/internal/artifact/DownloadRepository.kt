package com.example.reposerver.internal.artifact

import java.util.UUID
import org.springframework.data.jpa.repository.JpaRepository

interface DownloadRepository : JpaRepository<DownloadEntity, UUID>
