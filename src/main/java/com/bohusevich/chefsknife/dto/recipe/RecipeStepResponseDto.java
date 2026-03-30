package com.bohusevich.chefsknife.dto.recipe;

import com.bohusevich.chefsknife.domain.enums.ActionType;
import lombok.Data;

import java.util.Map;
import java.util.UUID;

@Data
public class RecipeStepResponseDto {
    private UUID id;
    private Integer stepOrder;
    private ActionType actionType;
    private UUID ingredientId;
    private String ingredientName; // Вытягиваем имя ингредиента для UI
    private Map<String, Object> actionParameters;
    private String description;
}