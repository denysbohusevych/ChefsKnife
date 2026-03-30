package com.bohusevich.chefsknife.controller;

import com.bohusevich.chefsknife.dto.telemetry.TelemetryPointDto;
import com.bohusevich.chefsknife.service.TelemetryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/experiments/{experimentId}/telemetry")
@RequiredArgsConstructor
public class TelemetryController {

    private final TelemetryService telemetryService;

    /**
     * Эндпоинт для приборов (или IoT шлюзов), чтобы пушить данные массивами.
     */
    @PostMapping("/batch")
    public ResponseEntity<Void> uploadTelemetryBatch(
            @PathVariable UUID experimentId,
            @RequestBody List<TelemetryPointDto> points) {

        telemetryService.saveTelemetryBatch(experimentId, points);
        return ResponseEntity.ok().build();
    }

    /**
     * Эндпоинт для фронтенда, чтобы рисовать график конкретной метрики (например, "force").
     */
    @GetMapping("/metrics/{metricName}")
    public ResponseEntity<List<TelemetryPointDto>> getMetricTimeline(
            @PathVariable UUID experimentId,
            @PathVariable String metricName,
            @RequestParam(required = false) Instant startTime,
            @RequestParam(required = false) Instant endTime) {

        List<TelemetryPointDto> timeline;

        if (startTime != null && endTime != null) {
            // Если юзер выделил область на графике (Zoom in)
            timeline = telemetryService.getMetricTimelineInRange(experimentId, metricName, startTime, endTime);
        } else {
            // Загрузить весь график
            timeline = telemetryService.getMetricTimeline(experimentId, metricName);
        }

        return ResponseEntity.ok(timeline);
    }
}