package com.bohusevich.chefsknife.controller;

import com.bohusevich.chefsknife.dto.batch.BatchDto;
import com.bohusevich.chefsknife.service.BatchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Inventory Batches", description = "API for managing ingredient inventory batches")
@RestController
@RequestMapping("/api/v1/batches")
@RequiredArgsConstructor
public class BatchController {

    private final BatchService batchService;

    @Operation(summary = "Receive a new batch", description = "Registers a new batch of ingredients into the inventory")
    @PostMapping("/receive")
    public ResponseEntity<BatchDto.Response> receiveBatch(@RequestBody BatchDto.Create dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(batchService.receiveBatch(dto));
    }

    @Operation(summary = "Get available batches", description = "Retrieves a list of available batches for a specific ingredient, ordered by FEFO (First Expired, First Out)")
    @GetMapping("/ingredient/{ingredientId}/available")
    public ResponseEntity<List<BatchDto.Response>> getAvailableBatches(
            @Parameter(description = "UUID of the ingredient") @PathVariable UUID ingredientId) {
        return ResponseEntity.ok(batchService.getAvailableBatches(ingredientId));
    }
}