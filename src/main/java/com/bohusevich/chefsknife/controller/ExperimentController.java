package com.bohusevich.chefsknife.controller;

import com.bohusevich.chefsknife.domain.enums.ExperimentStatus;
import com.bohusevich.chefsknife.dto.experiment.ExperimentAttachmentsPatchDto;
import com.bohusevich.chefsknife.dto.experiment.ExperimentCreateDto;
import com.bohusevich.chefsknife.dto.experiment.ExperimentResponseDto;
import com.bohusevich.chefsknife.dto.experiment.ExperimentSummaryDto;
import com.bohusevich.chefsknife.service.ExperimentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Tag(name = "Experiments", description = "API for managing and executing experiments")
@RestController
@RequestMapping("/api/v1/experiments")
@RequiredArgsConstructor
public class ExperimentController {

    private final ExperimentService experimentService;

    @Operation(summary = "List experiments", description = "Paginated list with optional status filter")
    @GetMapping
    public ResponseEntity<Page<ExperimentSummaryDto>> listExperiments(
            @Parameter(description = "Filter by experiment status") @RequestParam(required = false) ExperimentStatus status,
            @Parameter(hidden = true) Pageable pageable) {
        return ResponseEntity.ok(experimentService.listExperiments(status, pageable));
    }

    @Operation(summary = "Get top experiments", description = "Retrieves the best successful experiments for a specific recipe, sorted by a JSONB metric")
    @GetMapping("/analytics/top")
    public ResponseEntity<List<ExperimentResponseDto>> getTopExperiments(
            @Parameter(description = "UUID of the recipe") @RequestParam UUID recipeId,
            @Parameter(description = "The JSON key representing the metric to sort by (e.g., 'max_force_kn')") @RequestParam String metricKey,
            @Parameter(description = "Maximum number of experiments to return") @RequestParam(defaultValue = "5") int limit) {

        return ResponseEntity.ok(experimentService.getTopExperiments(recipeId, metricKey, limit));
    }

    @Operation(summary = "Get experiment by ID", description = "Retrieves full details of a specific experiment")
    @GetMapping("/{id}")
    public ResponseEntity<ExperimentResponseDto> getExperiment(
            @Parameter(description = "UUID of the experiment") @PathVariable UUID id) {
        return ResponseEntity.ok(experimentService.getExperimentById(id));
    }

    @Operation(summary = "Append attachment URLs", description = "Appends storage URIs to the experiment (de-duplicated); use after file upload")
    @PatchMapping("/{id}/attachments")
    public ResponseEntity<ExperimentResponseDto> appendAttachments(
            @Parameter(description = "UUID of the experiment") @PathVariable UUID id,
            @RequestBody ExperimentAttachmentsPatchDto body) {
        return ResponseEntity.ok(experimentService.appendAttachments(id, body.getAttachmentUrls()));
    }

    @Operation(summary = "Create a new experiment", description = "Creates a new experiment in PLANNED status based on a recipe")
    @PostMapping
    public ResponseEntity<ExperimentResponseDto> createExperiment(@RequestBody ExperimentCreateDto createDto) {
        ExperimentResponseDto response = experimentService.createExperiment(createDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Start an experiment", description = "Starts a PLANNED experiment and consumes the necessary inventory materials")
    @PostMapping("/{id}/start")
    public ResponseEntity<Void> startExperiment(
            @Parameter(description = "UUID of the experiment to start") @PathVariable UUID id) {
        experimentService.startExperiment(id);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Finish an experiment", description = "Finishes an IN_PROGRESS experiment, saving the final results and status")
    @PostMapping("/{id}/finish")
    public ResponseEntity<ExperimentResponseDto> finishExperiment(
            @Parameter(description = "UUID of the experiment") @PathVariable UUID id,
            @Parameter(description = "Indicates whether the experiment was successful") @RequestParam boolean success,
            @Parameter(description = "JSON object containing static result metrics") @RequestBody Map<String, Object> results) {

        ExperimentResponseDto response = experimentService.finishExperiment(id, results, success);
        return ResponseEntity.ok(response);
    }
}