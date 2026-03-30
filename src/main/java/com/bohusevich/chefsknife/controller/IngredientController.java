package com.bohusevich.chefsknife.controller;

import com.bohusevich.chefsknife.dto.ingredient.IngredientDto;
import com.bohusevich.chefsknife.service.IngredientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Ingredients", description = "API for managing the catalog of ingredients")
@RestController
@RequestMapping("/api/v1/ingredients")
@RequiredArgsConstructor
public class IngredientController {

    private final IngredientService ingredientService;

    @Operation(summary = "Get all ingredients", description = "Retrieves a list of all ingredients in the catalog")
    @GetMapping
    public ResponseEntity<List<IngredientDto.Response>> getAll() {
        return ResponseEntity.ok(ingredientService.getAllIngredients());
    }

    @Operation(summary = "Get ingredient by ID", description = "Retrieves details of a specific ingredient")
    @GetMapping("/{id}")
    public ResponseEntity<IngredientDto.Response> getById(
            @Parameter(description = "UUID of the ingredient") @PathVariable UUID id) {
        return ResponseEntity.ok(ingredientService.getIngredientById(id));
    }

    @Operation(summary = "Create an ingredient", description = "Adds a new ingredient to the catalog")
    @PostMapping
    public ResponseEntity<IngredientDto.Response> create(@RequestBody IngredientDto.Create dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ingredientService.createIngredient(dto));
    }

    @Operation(summary = "Search ingredients", description = "Searches for ingredients by their primary name or JSONB aliases")
    @GetMapping("/search")
    public ResponseEntity<List<IngredientDto.Response>> search(
            @Parameter(description = "Search query string") @RequestParam String query) {
        return ResponseEntity.ok(ingredientService.searchIngredients(query));
    }
}