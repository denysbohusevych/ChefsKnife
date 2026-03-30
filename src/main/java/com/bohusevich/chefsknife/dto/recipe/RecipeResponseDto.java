package com.bohusevich.chefsknife.dto.recipe;

import com.bohusevich.chefsknife.domain.enums.RecipeStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
public class RecipeResponseDto {
    private UUID id;
    private String name;
    private RecipeStatus status;
    private String description;
    private List<String> tags;
    private UUID projectId;
    private String projectName; // Для удобства фронтенда

    private List<RecipeStepResponseDto> steps;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer version;
}