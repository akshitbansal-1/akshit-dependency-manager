package com.example.reposerver.internal.storage

import java.io.InputStream

data class StorageObject(
    val inputStream: InputStream,
    val contentLength: Long,
    val contentType: String?
)
