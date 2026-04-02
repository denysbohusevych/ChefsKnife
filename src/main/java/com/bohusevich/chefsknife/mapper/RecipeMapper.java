package com.bohusevich.chefsknife.mapper;

import com.bohusevich.chefsknife.domain.entity.Recipe;
import com.bohusevich.chefsknife.domain.entity.RecipeStep;
import com.bohusevich.chefsknife.dto.recipe.RecipeCreateDto;
import com.bohusevich.chefsknife.dto.recipe.RecipeResponseDto;
import com.bohusevich.chefsknife.dto.recipe.RecipeSummaryDto;
import com.bohusevich.chefsknife.dto.recipe.RecipeStepCreateDto;
import com.bohusevich.chefsknife.dto.recipe.RecipeStepResponseDto;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.ArrayList;

@Mapper(componentModel = "spring", builder = @org.mapstruct.Builder(disableBuilder = true))
public interface RecipeMapper {

    // --- Recipe Mappings ---
    @Mapping(source = "project.name", target = "projectName")
    @Mapping(source = "project.id", target = "projectId")
    RecipeResponseDto toDto(Recipe recipe);

    RecipeSummaryDto toSummaryDto(Recipe recipe);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "project", ignore = true)
    Recipe toEntity(RecipeCreateDto dto);

    // --- Recipe Step Mappings ---
    @Mapping(source = "ingredient.name", target = "ingredientName")
    @Mapping(source = "ingredient.id", target = "ingredientId")
    RecipeStepResponseDto stepToDto(RecipeStep step);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "recipe", ignore = true)
    @Mapping(target = "ingredient", ignore = true)
    RecipeStep stepToEntity(RecipeStepCreateDto dto);

    // Связываем шаги с родителем (рецептом) после автоматического маппинга
    @AfterMapping
    default void linkSteps(@MappingTarget Recipe recipe) {
        if (recipe.getSteps() == null) {
            recipe.setSteps(new ArrayList<>());
        } else {
            recipe.getSteps().forEach(step -> step.setRecipe(recipe));
        }
    }
}