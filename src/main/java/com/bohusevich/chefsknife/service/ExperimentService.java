package com.bohusevich.chefsknife.service;

import com.bohusevich.chefsknife.domain.entity.Equipment;
import com.bohusevich.chefsknife.domain.entity.Experiment;
import com.bohusevich.chefsknife.domain.entity.Project;
import com.bohusevich.chefsknife.domain.entity.Recipe;
import com.bohusevich.chefsknife.domain.entity.TestMethod;
import com.bohusevich.chefsknife.domain.enums.ExperimentStatus;
import com.bohusevich.chefsknife.dto.experiment.ExperimentCreateDto;
import com.bohusevich.chefsknife.dto.experiment.ExperimentResponseDto;
import com.bohusevich.chefsknife.dto.experiment.ExperimentSummaryDto;
import com.bohusevich.chefsknife.mapper.ExperimentMapper;
import com.bohusevich.chefsknife.repository.EquipmentRepository;
import com.bohusevich.chefsknife.repository.ExperimentRepository;
import com.bohusevich.chefsknife.repository.ProjectRepository;
import com.bohusevich.chefsknife.repository.RecipeRepository;
import com.bohusevich.chefsknife.repository.TestMethodRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExperimentService {

    private final ExperimentRepository experimentRepository;
    private final RecipeRepository recipeRepository;
    private final TestMethodRepository testMethodRepository;
    private final EquipmentRepository equipmentRepository;
    private final ProjectRepository projectRepository;
    private final InventoryService inventoryService;
    private final ExperimentMapper experimentMapper;

    @Transactional(readOnly = true)
    public Page<ExperimentSummaryDto> listExperiments(ExperimentStatus status, Pageable pageable) {
        Page<Experiment> page = status == null
                ? experimentRepository.findAllByOrderByCreatedAtDesc(pageable)
                : experimentRepository.findByStatusOrderByCreatedAtDesc(status, pageable);
        return page.map(experimentMapper::toSummaryDto);
    }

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

        if (dto.getTestMethodId() != null) {
            TestMethod testMethod = testMethodRepository.findById(dto.getTestMethodId())
                    .orElseThrow(() -> new EntityNotFoundException("Test method not found"));
            experiment.setTestMethod(testMethod);
        }
        if (dto.getEquipmentId() != null) {
            Equipment equipment = equipmentRepository.findById(dto.getEquipmentId())
                    .orElseThrow(() -> new EntityNotFoundException("Equipment not found"));
            experiment.setEquipment(equipment);
        }
        if (dto.getProjectId() != null) {
            Project project = projectRepository.findById(dto.getProjectId())
                    .orElseThrow(() -> new EntityNotFoundException("Project not found"));
            experiment.setProject(project);
        }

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

    @Transactional
    public ExperimentResponseDto appendAttachments(UUID experimentId, List<String> attachmentUrls) {
        Experiment experiment = experimentRepository.findById(experimentId)
                .orElseThrow(() -> new EntityNotFoundException("Experiment not found with id: " + experimentId));

        List<String> current = experiment.getAttachments() != null
                ? new ArrayList<>(experiment.getAttachments())
                : new ArrayList<>();
        Set<String> merged = new LinkedHashSet<>(current);
        if (attachmentUrls != null) {
            for (String url : attachmentUrls) {
                if (url != null && !url.isBlank()) {
                    merged.add(url.trim());
                }
            }
        }
        experiment.setAttachments(new ArrayList<>(merged));
        return experimentMapper.toDto(experimentRepository.save(experiment));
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