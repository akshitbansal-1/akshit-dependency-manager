package com.example.reposerver.config

import java.net.URI
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3Client

@Configuration
@EnableConfigurationProperties(RepoProperties::class)
class AppConfig {

    @Bean
    fun s3Client(properties: RepoProperties): S3Client {
        val s3 = properties.s3
        return S3Client.builder()
            .endpointOverride(URI.create(s3.endpoint))
            .region(Region.of(s3.region))
            .credentialsProvider(
                StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(s3.accessKey, s3.secretKey)
                )
            )
            .forcePathStyle(true)
            .build()
    }
}
