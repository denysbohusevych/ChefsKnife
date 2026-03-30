package com.bohusevich.chefsknife.controller;

import com.bohusevich.chefsknife.domain.enums.RecipeStatus;
import com.bohusevich.chefsknife.dto.recipe.RecipeCreateDto;
import com.bohusevich.chefsknife.dto.recipe.RecipeResponseDto;
import com.bohusevich.chefsknife.service.RecipeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/recipes")
@RequiredArgsConstructor
public class RecipeController {

    private final RecipeService recipeService;

    @GetMapping("/{id}")
    public ResponseEntity<RecipeResponseDto> getRecipe(@PathVariable UUID id) {
        return ResponseEntity.ok(recipeService.getRecipeById(id));
    }

    @PostMapping
    public ResponseEntity<RecipeResponseDto> createRecipe(@RequestBody RecipeCreateDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(recipeService.createRecipe(dto));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Void> changeStatus(@PathVariable UUID id, @RequestParam RecipeStatus status) {
        recipeService.changeStatus(id, status);
        return ResponseEntity.ok().build();
    }
}