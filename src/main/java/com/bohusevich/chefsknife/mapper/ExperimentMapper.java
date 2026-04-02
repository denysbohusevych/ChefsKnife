package com.bohusevich.chefsknife.mapper;

import com.bohusevich.chefsknife.domain.entity.Experiment;
import com.bohusevich.chefsknife.dto.experiment.ExperimentCreateDto;
import com.bohusevich.chefsknife.dto.experiment.ExperimentResponseDto;
import com.bohusevich.chefsknife.dto.experiment.ExperimentSummaryDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

/**
 * Маппер для преобразования сущностей Эксперимента в DTO и обратно.
 * componentModel = "spring" позволяет инжектить маппер через @Autowired / конструктор.
 */
@Mapper(componentModel = "spring", builder = @org.mapstruct.Builder(disableBuilder = true))
public interface ExperimentMapper {

    // Маппинг сущности в DTO (вытаскиваем имена связанных объектов)
    @Mapping(source = "recipe.name", target = "recipeName")
    @Mapping(source = "testMethod.name", target = "testMethodName")
    @Mapping(source = "equipment.name", target = "equipmentName")
    @Mapping(source = "project.name", target = "projectName")
    ExperimentResponseDto toDto(Experiment experiment);

    List<ExperimentResponseDto> toDtoList(List<Experiment> experiments);

    @Mapping(source = "recipe.name", target = "recipeName")
    ExperimentSummaryDto toSummaryDto(Experiment experiment);

    // Маппинг DTO в сущность при создании.
    // ID связанных сущностей (recipeId и т.д.) мы будем сетить руками в Сервисе,
    // поэтому здесь их игнорируем, чтобы MapStruct не ругался.
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "humanReadableId", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "executionDate", ignore = true)
    @Mapping(target = "recipe", ignore = true)
    @Mapping(target = "testMethod", ignore = true)
    @Mapping(target = "equipment", ignore = true)
    @Mapping(target = "project", ignore = true)
    @Mapping(target = "location", ignore = true)
    @Mapping(target = "staticResults", ignore = true)
    @Mapping(target = "attachments", ignore = true)
    @Mapping(target = "batchUsages", ignore = true)
    Experiment toEntity(ExperimentCreateDto dto);
}