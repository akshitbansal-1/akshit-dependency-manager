package com.example.reposerver.internal.storage

import com.example.reposerver.config.RepoProperties
import org.springframework.stereotype.Service
import software.amazon.awssdk.core.ResponseInputStream
import software.amazon.awssdk.core.sync.RequestBody
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.model.GetObjectRequest
import software.amazon.awssdk.services.s3.model.GetObjectResponse
import software.amazon.awssdk.services.s3.model.HeadObjectRequest
import software.amazon.awssdk.services.s3.model.NoSuchKeyException
import software.amazon.awssdk.services.s3.model.PutObjectRequest
import software.amazon.awssdk.services.s3.model.S3Exception

@Service
class S3StorageService(
    private val s3Client: S3Client,
    properties: RepoProperties
) : StorageService {
    private val props = properties.s3

    override fun exists(key: String): Boolean {
        return try {
            s3Client.headObject(
                HeadObjectRequest.builder()
                    .bucket(props.bucket)
                    .key(key)
                    .build()
            )
            true
        } catch (ex: NoSuchKeyException) {
            false
        } catch (ex: S3Exception) {
            if (ex.statusCode() == 404) false else false
        }
    }

    override fun put(key: String, data: java.io.InputStream, contentLength: Long, contentType: String?) {
        val request = PutObjectRequest.builder()
            .bucket(props.bucket)
            .key(key)
            .contentType(contentType)
            .contentLength(contentLength)
            .build()
        s3Client.putObject(request, RequestBody.fromInputStream(data, contentLength))
    }

    override fun get(key: String): StorageObject {
        val request = GetObjectRequest.builder()
            .bucket(props.bucket)
            .key(key)
            .build()
        val response: ResponseInputStream<GetObjectResponse> = s3Client.getObject(request)
        return StorageObject(response, response.response().contentLength(), response.response().contentType())
    }
}
