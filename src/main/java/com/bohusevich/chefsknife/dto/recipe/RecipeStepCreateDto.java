package com.bohusevich.chefsknife.dto.recipe;

import com.bohusevich.chefsknife.domain.enums.ActionType;
import lombok.Data;

import java.util.Map;
import java.util.UUID;

@Data
public class RecipeStepCreateDto {
    private Integer stepOrder;
    private ActionType actionType;
    private UUID ingredientId; // Может быть null, если это шаг нагрева/ожидания
    private Map<String, Object> actionParameters;
    private String description;
}