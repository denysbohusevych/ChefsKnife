package com.bohusevich.chefsknife.service;

import com.bohusevich.chefsknife.domain.entity.tsdb.ExperimentTelemetry;
import com.bohusevich.chefsknife.domain.entity.tsdb.TelemetryId;
import com.bohusevich.chefsknife.dto.telemetry.TelemetryPointDto;
import com.bohusevich.chefsknife.repository.tsdb.ExperimentTelemetryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TelemetryService {

    private final ExperimentTelemetryRepository telemetryRepository;

    /**
     * Массовая вставка (Bulk Insert) телеметрии.
     * TimescaleDB отлично справляется с быстрой вставкой тысяч строк за раз.
     */
    @Transactional
    public void saveTelemetryBatch(UUID experimentId, List<TelemetryPointDto> points) {
        log.info("Saving {} telemetry points for experiment {}", points.size(), experimentId);

        List<ExperimentTelemetry> entities = points.stream().map(dto -> {
            TelemetryId id = TelemetryId.builder()
                    .experimentId(experimentId)
                    .time(dto.getTime())
                    .metricName(dto.getMetricName())
                    .build();

            return ExperimentTelemetry.builder()
                    .id(id)
                    .value(dto.getValue())
                    .eventAnnotation(dto.getEventAnnotation())
                    .build();
        }).collect(Collectors.toList());

        telemetryRepository.saveAll(entities);
    }

    /**
     * Получение данных для построения графиков на фронтенде.
     */
    @Transactional(readOnly = true)
    public List<String> listMetricNames(UUID experimentId) {
        List<String> names = telemetryRepository.findDistinctMetricNames(experimentId);
        Collections.sort(names, String.CASE_INSENSITIVE_ORDER);
        return names;
    }

    @Transactional(readOnly = true)
    public List<TelemetryPointDto> getMetricTimeline(UUID experimentId, String metricName) {
        return telemetryRepository.getMetricTimeline(experimentId, metricName).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Получение данных за определенный промежуток (для зумирования графика).
     */
    @Transactional(readOnly = true)
    public List<TelemetryPointDto> getMetricTimelineInRange(UUID experimentId, String metricName, Instant start, Instant end) {
        return telemetryRepository.getMetricTimelineInRange(experimentId, metricName, start, end).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private TelemetryPointDto toDto(ExperimentTelemetry entity) {
        TelemetryPointDto dto = new TelemetryPointDto();
        dto.setTime(entity.getId().getTime());
        dto.setMetricName(entity.getId().getMetricName());
        dto.setValue(entity.getValue());
        dto.setEventAnnotation(entity.getEventAnnotation());
        return dto;
    }
}