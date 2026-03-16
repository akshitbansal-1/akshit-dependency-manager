package com.example.reposerver.internal.storage

import com.example.reposerver.config.RepoProperties

class StorageKeyBuilder(properties: RepoProperties) {
    private val props = properties.s3

    fun artifactKey(groupPath: String, artifactId: String, version: String, fileName: String): String {
        val prefix = trimSlashes(props.prefix)
        val base = "${trimSlashes(groupPath)}/$artifactId/$version/$fileName"
        return if (prefix.isBlank()) base else "$prefix/$base"
    }

    private fun trimSlashes(value: String?): String {
        if (value.isNullOrBlank()) return ""
        val nonNull = value ?: return ""
        var trimmed: String = nonNull
        while (trimmed.startsWith("/")) {
            trimmed = trimmed.substring(1)
        }
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length - 1)
        }
        return trimmed
    }
}
