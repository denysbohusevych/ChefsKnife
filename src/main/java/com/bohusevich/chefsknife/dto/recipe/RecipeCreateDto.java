package com.bohusevich.chefsknife.dto.recipe;

import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class RecipeCreateDto {
    private String name;
    private String description;
    private List<String> tags;
    private UUID projectId;

    // Вложенные шаги рецепта, которые создаются вместе с ним
    private List<RecipeStepCreateDto> steps;
}