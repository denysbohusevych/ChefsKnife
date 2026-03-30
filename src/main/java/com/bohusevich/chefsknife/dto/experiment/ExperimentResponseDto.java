package com.bohusevich.chefsknife.dto.experiment;

import com.bohusevich.chefsknife.domain.enums.ExperimentStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * DTO для возврата данных об эксперименте клиенту.
 */
@Data
public class ExperimentResponseDto {
    private UUID id;
    private String humanReadableId;

    // Возвращаем не просто ID, а вложенные объекты для удобства фронтенда
    // (MapStruct соберет их автоматически, если мы создадим для них DTO,
    // но для простоты примера оставим названия)
    private String recipeName;
    private String testMethodName;
    private String equipmentName;
    private String projectName;

    private ExperimentStatus status;
    private LocalDateTime executionDate;
    private String description;

    private Map<String, Object> metadata;
    private Map<String, Object> staticResults;
    private List<String> attachments;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}