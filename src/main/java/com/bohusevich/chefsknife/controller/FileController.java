package com.bohusevich.chefsknife.controller;

import com.bohusevich.chefsknife.service.StorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Tag(name = "Files", description = "API for uploading attachments and data files to S3/MinIO")
@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
public class FileController {

    private final StorageService storageService;

    /**
     * Эндпоинт для загрузки сырых данных (Excel, CSV, фото).
     * @param experimentId ID эксперимента, к которому привязан файл (для папки)
     */
    @Operation(summary = "Upload a file", description = "Uploads a file to the configured S3 storage. Returns the S3 URI.")
    @PostMapping(value = "/upload", consumes = "multipart/form-data")
    public ResponseEntity<Map<String, String>> uploadFile(
            @Parameter(description = "The file to upload") @RequestParam("file") MultipartFile file,
            @Parameter(description = "Optional ID of the experiment to place the file in the correct folder") @RequestParam(value = "experimentId", required = false) String experimentId) {

        String folderPrefix = experimentId != null ? "experiments/" + experimentId + "/" : "misc/";
        String s3Uri = storageService.uploadFile(file, folderPrefix);

        // Возвращаем JSON с ссылкой на файл.
        // Эту ссылку фронтенд потом отправит в массиве attachments при вызове finishExperiment.
        return ResponseEntity.ok(Map.of("url", s3Uri));
    }

    @Operation(summary = "Download file", description = "Streams object bytes through the API (s3Uri from upload). Allowed prefixes: experiments/, misc/")
    @GetMapping("/download")
    public ResponseEntity<StreamingResponseBody> download(
            @Parameter(description = "Full s3:// URI returned by upload") @RequestParam String s3Uri) {
        String decoded = URLDecoder.decode(s3Uri, StandardCharsets.UTF_8);
        StreamingResponseBody body = outputStream -> {
            try (var stream = storageService.openDownloadStream(decoded)) {
                stream.transferTo(outputStream);
            }
        };
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(body);
    }
}