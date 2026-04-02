package com.bohusevich.chefsknife.controller;

import com.bohusevich.chefsknife.domain.enums.RecipeStatus;
import com.bohusevich.chefsknife.dto.recipe.RecipeCreateDto;
import com.bohusevich.chefsknife.dto.recipe.RecipeResponseDto;
import com.bohusevich.chefsknife.dto.recipe.RecipeSummaryDto;
import com.bohusevich.chefsknife.service.RecipeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Recipes", description = "API for managing recipes and their operational steps")
@RestController
@RequestMapping("/api/v1/recipes")
@RequiredArgsConstructor
public class RecipeController {

    private final RecipeService recipeService;

    @Operation(summary = "List recipes", description = "Paginated summaries (id, name, status); optional status filter (e.g. ACTIVE for pickers)")
    @GetMapping
    public ResponseEntity<Page<RecipeSummaryDto>> listRecipes(
            @Parameter(description = "When set, only recipes in this status are returned") @RequestParam(required = false) RecipeStatus status,
            @Parameter(hidden = true) Pageable pageable) {
        return ResponseEntity.ok(recipeService.listRecipes(status, pageable));
    }

    @Operation(summary = "Get recipe by ID", description = "Retrieves a recipe alongside all of its ordered steps")
    @GetMapping("/{id}")
    public ResponseEntity<RecipeResponseDto> getRecipe(
            @Parameter(description = "UUID of the recipe") @PathVariable UUID id) {
        return ResponseEntity.ok(recipeService.getRecipeById(id));
    }

    @Operation(summary = "Create a recipe", description = "Creates a new recipe and its nested steps in DRAFT status")
    @PostMapping
    public ResponseEntity<RecipeResponseDto> createRecipe(@RequestBody RecipeCreateDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(recipeService.createRecipe(dto));
    }

    @Operation(summary = "Change recipe status", description = "Updates the lifecycle status of a recipe (e.g., from DRAFT to ACTIVE)")
    @PatchMapping("/{id}/status")
    public ResponseEntity<Void> changeStatus(
            @Parameter(description = "UUID of the recipe") @PathVariable UUID id,
            @Parameter(description = "The new status to apply") @RequestParam RecipeStatus status) {
        recipeService.changeStatus(id, status);
        return ResponseEntity.ok().build();
    }
}