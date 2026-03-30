package com.bohusevich.chefsknife.service;

import com.bohusevich.chefsknife.domain.entity.Experiment;
import com.bohusevich.chefsknife.domain.entity.Recipe;
import com.bohusevich.chefsknife.domain.enums.ExperimentStatus;
import com.bohusevich.chefsknife.dto.experiment.ExperimentCreateDto;
import com.bohusevich.chefsknife.dto.experiment.ExperimentResponseDto;
import com.bohusevich.chefsknife.mapper.ExperimentMapper;
import com.bohusevich.chefsknife.repository.ExperimentRepository;
import com.bohusevich.chefsknife.repository.RecipeRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExperimentService {

    private final ExperimentRepository experimentRepository;
    private final RecipeRepository recipeRepository;
    private final InventoryService inventoryService;
    private final ExperimentMapper experimentMapper;

    @Transactional(readOnly = true)
    public ExperimentResponseDto getExperimentById(UUID id) {
        // Используем метод с @EntityGraph, чтобы избежать проблемы N+1
        Experiment experiment = experimentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Experiment not found with id: " + id));
        return experimentMapper.toDto(experiment);
    }

    @Transactional
    public ExperimentResponseDto createExperiment(ExperimentCreateDto dto) {
        log.info("Creating new experiment for recipe ID: {}", dto.getRecipeId());

        Recipe recipe = recipeRepository.findById(dto.getRecipeId())
                .orElseThrow(() -> new EntityNotFoundException("Recipe not found"));

        Experiment experiment = experimentMapper.toEntity(dto);
        experiment.setRecipe(recipe);

        // Генерация красивого ID (в реальном проекте лучше использовать sequence из БД)
        experiment.setHumanReadableId("EXP-" + LocalDateTime.now().getYear() + "-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase());
        experiment.setStatus(ExperimentStatus.PLANNED);

        // Soft check склада: просто предупреждаем, если материалов нет, но сохранять разрешаем
        boolean hasMaterials = inventoryService.checkMaterialAvailability(experiment);
        if (!hasMaterials) {
            log.warn("Experiment {} created, but materials are insufficient on stock!", experiment.getHumanReadableId());
            // Здесь можно кинуть event или добавить warning в metadata
        }

        Experiment savedExperiment = experimentRepository.save(experiment);
        return experimentMapper.toDto(savedExperiment);
    }

    /**
     * Запуск эксперимента в работу. Списываем материалы жестко (Hard Check).
     */
    @Transactional
    public void startExperiment(UUID experimentId) {
        Experiment experiment = experimentRepository.findById(experimentId)
                .orElseThrow(() -> new EntityNotFoundException("Experiment not found"));

        if (experiment.getStatus() != ExperimentStatus.PLANNED) {
            throw new IllegalStateException("Only PLANNED experiments can be started");
        }

        // Вызываем жесткое списание по FEFO. Если упадет ошибка - транзакция откатится.
        inventoryService.consumeMaterialsFEFO(experiment);

        experiment.setStatus(ExperimentStatus.IN_PROGRESS);
        experiment.setExecutionDate(LocalDateTime.now());
        experimentRepository.save(experiment);

        log.info("Experiment {} successfully started and materials consumed.", experiment.getHumanReadableId());
    }

    /**
     * Завершение эксперимента и сохранение результатов (JSONB).
     */
    @Transactional
    public ExperimentResponseDto finishExperiment(UUID experimentId, Map<String, Object> results, boolean isSuccess) {
        Experiment experiment = experimentRepository.findById(experimentId)
                .orElseThrow(() -> new EntityNotFoundException("Experiment not found"));

        if (experiment.getStatus() != ExperimentStatus.IN_PROGRESS) {
            throw new IllegalStateException("Experiment must be IN_PROGRESS to finish");
        }

        experiment.setStaticResults(results);
        experiment.setStatus(isSuccess ? ExperimentStatus.SUCCESS : ExperimentStatus.FAILED_FATAL);

        Experiment savedExperiment = experimentRepository.save(experiment);
        return experimentMapper.toDto(savedExperiment);
    }

    // Пример работы с аналитикой JSONB
    @Transactional(readOnly = true)
    public List<ExperimentResponseDto> getTopExperiments(UUID recipeId, String metricKey, int limit) {
        List<Experiment> topExperiments = experimentRepository.findTopExperimentsByMetricDesc(recipeId, metricKey, limit);
        return experimentMapper.toDtoList(topExperiments);
    }
}