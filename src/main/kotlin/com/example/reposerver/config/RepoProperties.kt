package com.example.reposerver.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "repo")
class RepoProperties {
    val jwt = Jwt()
    val s3 = S3()
    val rateLimit = RateLimit()
    val proxy = Proxy()

    class Jwt {
        var issuer: String = "repo-server"
        var secret: String = "change-me"
        var ttl: Long = 86400
    }

    class S3 {
        var endpoint: String = "http://localhost:9000"
        var region: String = "us-east-1"
        var accessKey: String = "minioadmin"
        var secretKey: String = "minioadmin"
        var bucket: String = "repo"
        var prefix: String = "artifacts"
    }

    class RateLimit {
        var capacity: Long = 200
        var refillSeconds: Long = 60
    }

    class Proxy {
        var enabled: Boolean = false
        var baseUrl: String = "https://repo1.maven.org/maven2"
    }
}
