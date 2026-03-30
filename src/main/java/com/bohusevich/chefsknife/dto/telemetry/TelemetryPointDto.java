package com.bohusevich.chefsknife.dto.telemetry;

import lombok.Data;

import java.time.Instant;

/**
 * DTO для одной точки телеметрии (Time-Series data)
 */
@Data
public class TelemetryPointDto {
    private Instant time;           // Точное время замера (UTC)
    private String metricName;      // Название (например: "force", "temperature", "displacement")
    private Double value;           // Значение датчика
    private String eventAnnotation; // Опциональная текстовая отметка (например: "Начало разрушения")
}