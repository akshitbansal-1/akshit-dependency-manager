package com.example.reposerver.internal.storage

import java.io.InputStream

interface StorageService {
    fun exists(key: String): Boolean

    fun put(key: String, data: InputStream, contentLength: Long, contentType: String?)

    fun get(key: String): StorageObject
}
