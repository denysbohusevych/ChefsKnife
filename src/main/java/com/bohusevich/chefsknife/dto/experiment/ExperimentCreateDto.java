package com.bohusevich.chefsknife.dto.experiment;

import lombok.Data;

import java.util.Map;
import java.util.UUID;

/**
 * DTO для создания нового эксперимента.
 * Клиент передает только ID связанных сущностей и стартовые метаданные.
 */
@Data
public class ExperimentCreateDto {
    private UUID recipeId;
    private UUID testMethodId;
    private UUID equipmentId;
    private UUID projectId;

    private String description;

    // Стартовые условия (например, температура в лаборатории)
    private Map<String, Object> metadata;
}