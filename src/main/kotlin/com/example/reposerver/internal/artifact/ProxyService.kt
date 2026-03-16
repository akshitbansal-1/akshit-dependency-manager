package com.example.reposerver.internal.artifact

import com.example.reposerver.config.RepoProperties
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import org.springframework.stereotype.Service

@Service
class ProxyService(properties: RepoProperties) {
    private val enabled = properties.proxy.enabled
    private val baseUrl = properties.proxy.baseUrl.trimEnd('/')

    fun fetch(path: String): ProxyObject? {
        if (!enabled) return null
        val url = URL("$baseUrl/${path.trimStart('/')}")
        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connectTimeout = 5000
        connection.readTimeout = 15000
        return try {
            if (connection.responseCode != 200) {
                null
            } else {
                val length = connection.contentLengthLong
                val contentType = connection.contentType
                if (length > 0) {
                    ProxyObject(connection.inputStream, length, contentType)
                } else {
                    val bytes = connection.inputStream.readBytes()
                    ProxyObject(ByteArrayInputStream(bytes), bytes.size.toLong(), contentType)
                }
            }
        } finally {
            if (connection.responseCode != 200) {
                connection.errorStream?.close()
            }
        }
    }

    data class ProxyObject(
        val inputStream: InputStream,
        val contentLength: Long,
        val contentType: String?
    )
}
