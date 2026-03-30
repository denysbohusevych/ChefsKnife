package com.bohusevich.chefsknife.mapper;

import com.bohusevich.chefsknife.domain.entity.Batch;
import com.bohusevich.chefsknife.dto.batch.BatchDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", builder = @org.mapstruct.Builder(disableBuilder = true))
public interface BatchMapper {

    @Mapping(source = "ingredient.id", target = "ingredientId")
    @Mapping(source = "ingredient.name", target = "ingredientName")
    @Mapping(source = "ingredient.unit", target = "unit")
    @Mapping(source = "location.id", target = "locationId")
    @Mapping(source = "location.name", target = "locationName")
    BatchDto.Response toDto(Batch batch);

    List<BatchDto.Response> toDtoList(List<Batch> batches);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ingredient", ignore = true)
    @Mapping(target = "location", ignore = true)
    Batch toEntity(BatchDto.Create dto);
}