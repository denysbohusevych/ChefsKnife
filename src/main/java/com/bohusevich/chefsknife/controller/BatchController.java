package com.bohusevich.chefsknife.controller;

import com.bohusevich.chefsknife.dto.batch.BatchDto;
import com.bohusevich.chefsknife.service.BatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/batches")
@RequiredArgsConstructor
public class BatchController {

    private final BatchService batchService;

    @PostMapping("/receive")
    public ResponseEntity<BatchDto.Response> receiveBatch(@RequestBody BatchDto.Create dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(batchService.receiveBatch(dto));
    }

    @GetMapping("/ingredient/{ingredientId}/available")
    public ResponseEntity<List<BatchDto.Response>> getAvailableBatches(@PathVariable UUID ingredientId) {
        return ResponseEntity.ok(batchService.getAvailableBatches(ingredientId));
    }
}