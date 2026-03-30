package com.bohusevich.chefsknife.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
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
}