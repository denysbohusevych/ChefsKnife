package com.bohusevich.chefsknife.controller;

import com.bohusevich.chefsknife.dto.ingredient.IngredientDto;
import com.bohusevich.chefsknife.service.IngredientService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ingredients")
@RequiredArgsConstructor
public class IngredientController {

    private final IngredientService ingredientService;

    @GetMapping
    public ResponseEntity<List<IngredientDto.Response>> getAll() {
        return ResponseEntity.ok(ingredientService.getAllIngredients());
    }

    @GetMapping("/{id}")
    public ResponseEntity<IngredientDto.Response> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ingredientService.getIngredientById(id));
    }

    @PostMapping
    public ResponseEntity<IngredientDto.Response> create(@RequestBody IngredientDto.Create dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ingredientService.createIngredient(dto));
    }

    @GetMapping("/search")
    public ResponseEntity<List<IngredientDto.Response>> search(@RequestParam String query) {
        return ResponseEntity.ok(ingredientService.searchIngredients(query));
    }
}