package com.bohusevich.chefsknife.controller;

import com.bohusevich.chefsknife.service.StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
public class FileController {

    private final StorageService storageService;

    /**
     * Эндпоинт для загрузки сырых данных (Excel, CSV, фото).
     * @param experimentId ID эксперимента, к которому привязан файл (для папки)
     */
    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "experimentId", required = false) String experimentId) {

        String folderPrefix = experimentId != null ? "experiments/" + experimentId + "/" : "misc/";
        String s3Uri = storageService.uploadFile(file, folderPrefix);

        // Возвращаем JSON с ссылкой на файл.
        // Эту ссылку фронтенд потом отправит в массиве attachments при вызове finishExperiment.
        return ResponseEntity.ok(Map.of("url", s3Uri));
    }
}