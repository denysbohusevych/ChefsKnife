package com.bohusevich.chefsknife.service;

import com.bohusevich.chefsknife.domain.entity.Ingredient;
import com.bohusevich.chefsknife.dto.ingredient.IngredientDto;
import com.bohusevich.chefsknife.mapper.IngredientMapper;
import com.bohusevich.chefsknife.repository.IngredientRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class IngredientService {

    private final IngredientRepository ingredientRepository;
    private final IngredientMapper ingredientMapper;

    @Transactional(readOnly = true)
    public List<IngredientDto.Response> getAllIngredients() {
        return ingredientMapper.toDtoList(ingredientRepository.findAll());
    }

    @Transactional(readOnly = true)
    public IngredientDto.Response getIngredientById(UUID id) {
        Ingredient ingredient = ingredientRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Ingredient not found with id: " + id));
        return ingredientMapper.toDto(ingredient);
    }

    @Transactional
    public IngredientDto.Response createIngredient(IngredientDto.Create dto) {
        log.info("Creating new ingredient: {}", dto.getName());
        Ingredient saved = ingredientRepository.save(ingredientMapper.toEntity(dto));
        return ingredientMapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<IngredientDto.Response> searchIngredients(String query) {
        // Ищем и по официальному имени, и по JSONB массиву синонимов
        List<Ingredient> byName = ingredientRepository.findByNameContainingIgnoreCase(query);
        List<Ingredient> byAlias = ingredientRepository.findByAliasILike(query);

        // Объединяем результаты (в реальном проекте лучше сделать это одним SQL запросом)
        byName.removeAll(byAlias);
        byName.addAll(byAlias);

        return ingredientMapper.toDtoList(byName);
    }
}