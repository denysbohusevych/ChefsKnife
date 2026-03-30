package com.bohusevich.chefsknife.controller;

import com.bohusevich.chefsknife.dto.experiment.ExperimentCreateDto;
import com.bohusevich.chefsknife.dto.experiment.ExperimentResponseDto;
import com.bohusevich.chefsknife.service.ExperimentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/experiments")
@RequiredArgsConstructor
public class ExperimentController {

    private final ExperimentService experimentService;

    @GetMapping("/{id}")
    public ResponseEntity<ExperimentResponseDto> getExperiment(@PathVariable UUID id) {
        return ResponseEntity.ok(experimentService.getExperimentById(id));
    }

    @PostMapping
    public ResponseEntity<ExperimentResponseDto> createExperiment(@RequestBody ExperimentCreateDto createDto) {
        ExperimentResponseDto response = experimentService.createExperiment(createDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<Void> startExperiment(@PathVariable UUID id) {
        experimentService.startExperiment(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/finish")
    public ResponseEntity<ExperimentResponseDto> finishExperiment(
            @PathVariable UUID id,
            @RequestParam boolean success,
            @RequestBody Map<String, Object> results) {

        ExperimentResponseDto response = experimentService.finishExperiment(id, results, success);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/analytics/top")
    public ResponseEntity<List<ExperimentResponseDto>> getTopExperiments(
            @RequestParam UUID recipeId,
            @RequestParam String metricKey,
            @RequestParam(defaultValue = "5") int limit) {

        return ResponseEntity.ok(experimentService.getTopExperiments(recipeId, metricKey, limit));
    }
}