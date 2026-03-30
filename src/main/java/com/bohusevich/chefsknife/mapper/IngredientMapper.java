package com.bohusevich.chefsknife.mapper;

import com.bohusevich.chefsknife.domain.entity.Ingredient;
import com.bohusevich.chefsknife.dto.ingredient.IngredientDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", builder = @org.mapstruct.Builder(disableBuilder = true))
public interface IngredientMapper {

    IngredientDto.Response toDto(Ingredient ingredient);

    List<IngredientDto.Response> toDtoList(List<Ingredient> ingredients);

    @Mapping(target = "id", ignore = true)
    Ingredient toEntity(IngredientDto.Create dto);
}