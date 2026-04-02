package com.bohusevich.chefsknife.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class StorageService {

    private final S3Client s3Client;

    @Value("${minio.bucket-name:chefsknife-data}")
    private String bucketName;

    /**
     * Загружает файл в MinIO и возвращает путь (S3 URI).
     *
     * @param file Файл из HTTP запроса
     * @param pathPrefix Префикс папки (например, "experiments/EXP-26-0001/")
     * @return s3 ссылка на файл
     */
    public String uploadFile(MultipartFile file, String pathPrefix) {
        String originalFilename = file.getOriginalFilename();
        // Генерируем уникальное имя, чтобы избежать перезаписи файлов с одинаковыми именами
        String uniqueFileName = UUID.randomUUID() + "_" + (originalFilename != null ? originalFilename : "unknown");

        String objectKey = pathPrefix != null ? pathPrefix + uniqueFileName : uniqueFileName;

        try {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectKey)
                    .contentType(file.getContentType())
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(file.getInputStream(), file.getSize()));

            String s3Uri = String.format("s3://%s/%s", bucketName, objectKey);
            log.info("Successfully uploaded file to {}", s3Uri);
            return s3Uri;

        } catch (IOException e) {
            log.error("Failed to upload file to S3", e);
            throw new RuntimeException("Failed to upload file to storage", e);
        }
    }

    /**
     * Opens a stream for GET from storage. Caller must close the stream.
     * Only keys under {@code experiments/} or {@code misc/} in the configured bucket are allowed.
     */
    public ResponseInputStream<GetObjectResponse> openDownloadStream(String s3Uri) {
        S3Location location = parseS3Uri(s3Uri);
        if (!bucketName.equals(location.bucket())) {
            throw new IllegalArgumentException("Bucket does not match configured bucket");
        }
        if (!location.key().startsWith("experiments/") && !location.key().startsWith("misc/")) {
            throw new IllegalArgumentException("Object key is not in an allowed prefix");
        }

        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(location.bucket())
                .key(location.key())
                .build();

        return s3Client.getObject(getObjectRequest);
    }

    private static S3Location parseS3Uri(String s3Uri) {
        if (s3Uri == null || s3Uri.isBlank()) {
            throw new IllegalArgumentException("s3Uri is required");
        }
        String trimmed = s3Uri.trim();
        if (!trimmed.startsWith("s3://")) {
            throw new IllegalArgumentException("Expected s3:// URI");
        }
        String withoutScheme = trimmed.substring("s3://".length());
        int slash = withoutScheme.indexOf('/');
        if (slash < 1 || slash >= withoutScheme.length() - 1) {
            throw new IllegalArgumentException("Invalid s3 URI format");
        }
        String bucket = withoutScheme.substring(0, slash);
        String key = withoutScheme.substring(slash + 1);
        if (key.isBlank()) {
            throw new IllegalArgumentException("Invalid s3 URI: empty key");
        }
        return new S3Location(bucket, key);
    }

    private record S3Location(String bucket, String key) {
    }
}