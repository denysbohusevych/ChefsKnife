package com.bohusevich.chefsknife.service;

import com.bohusevich.chefsknife.domain.entity.Ingredient;
import com.bohusevich.chefsknife.domain.entity.Project;
import com.bohusevich.chefsknife.domain.entity.Recipe;
import com.bohusevich.chefsknife.domain.enums.RecipeStatus;
import com.bohusevich.chefsknife.dto.recipe.RecipeCreateDto;
import com.bohusevich.chefsknife.dto.recipe.RecipeResponseDto;
import com.bohusevich.chefsknife.dto.recipe.RecipeSummaryDto;
import com.bohusevich.chefsknife.mapper.RecipeMapper;
import com.bohusevich.chefsknife.repository.IngredientRepository;
import com.bohusevich.chefsknife.repository.ProjectRepository;
import com.bohusevich.chefsknife.repository.RecipeRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bohusevich.chefsknife.dto.recipe.RecipeStepCreateDto;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecipeService {

    private final RecipeRepository recipeRepository;
    private final ProjectRepository projectRepository;
    private final IngredientRepository ingredientRepository;
    private final RecipeMapper recipeMapper;

    @Transactional(readOnly = true)
    public Page<RecipeSummaryDto> listRecipes(RecipeStatus status, Pageable pageable) {
        Page<Recipe> page = status == null
                ? recipeRepository.findAllByOrderByNameAsc(pageable)
                : recipeRepository.findByStatusOrderByNameAsc(status, pageable);
        return page.map(recipeMapper::toSummaryDto);
    }

    @Transactional(readOnly = true)
    public RecipeResponseDto getRecipeById(UUID id) {
        Recipe recipe = recipeRepository.findDetailedById(id)
                .orElseThrow(() -> new EntityNotFoundException("Recipe not found"));
        return recipeMapper.toDto(recipe);
    }

    @Transactional
    public RecipeResponseDto createRecipe(RecipeCreateDto dto) {
        log.info("Creating new recipe: {}", dto.getName());

        Recipe recipe = recipeMapper.toEntity(dto);
        recipe.setStatus(RecipeStatus.DRAFT); // Новый рецепт всегда DRAFT

        // Привязываем проект
        if (dto.getProjectId() != null) {
            Project project = projectRepository.findById(dto.getProjectId())
                    .orElseThrow(() -> new EntityNotFoundException("Project not found"));
            recipe.setProject(project);
        }

        // Привязываем ингредиенты к шагам
        List<RecipeStepCreateDto> stepDtos = dto.getSteps() != null ? dto.getSteps() : Collections.emptyList();
        for (int i = 0; i < stepDtos.size(); i++) {
            UUID ingredientId = stepDtos.get(i).getIngredientId();
            if (ingredientId != null) {
                Ingredient ingredient = ingredientRepository.findById(ingredientId)
                        .orElseThrow(() -> new EntityNotFoundException("Ingredient not found for step"));
                recipe.getSteps().get(i).setIngredient(ingredient);
            }
        }

        Recipe savedRecipe = recipeRepository.save(recipe);
        return recipeMapper.toDto(savedRecipe);
    }

    @Transactional
    public void changeStatus(UUID id, RecipeStatus newStatus) {
        Recipe recipe = recipeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Recipe not found"));
        recipe.setStatus(newStatus);
        recipeRepository.save(recipe);
    }
}