package com.bohusevich.chefsknife.repository;
import com.bohusevich.chefsknife.domain.entity.Experiment;
import com.bohusevich.chefsknife.domain.enums.ExperimentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ExperimentRepository extends JpaRepository<Experiment, UUID> {

    @EntityGraph(attributePaths = {"recipe"})
    Page<Experiment> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @EntityGraph(attributePaths = {"recipe"})
    Page<Experiment> findByStatusOrderByCreatedAtDesc(ExperimentStatus status, Pageable pageable);

    Experiment findByIdNotNull(UUID id);

    // === 1. ПОЛУЧЕНИЕ ПОЛНОЙ ИНФОРМАЦИИ (Избегаем N+1) ===
    // Идеально подходит для страницы просмотра эксперимента (View Experiment)
    @EntityGraph(attributePaths = {"recipe", "testMethod", "equipment", "project", "location", "batchUsages"})
    Optional<Experiment> findDetailedByHumanReadableId(String humanReadableId);

    // Поиск экспериментов по проекту и статусу
    List<Experiment> findByProjectIdAndStatus(UUID projectId, ExperimentStatus status);


    // === 2. АНАЛИТИКА И ПОИСК В JSONB (Best Experiment) ===

    // Найти успешные эксперименты по конкретному рецепту и отсортировать их по метрике внутри JSONB (например, max_force_kn)
    // ->> извлекает значение как текст, CAST приводит к числу для правильной математической сортировки (DESC - по убыванию)
    @Query(value = """
        SELECT * FROM experiment e 
        WHERE e.recipe_id = :recipeId AND e.status = 'SUCCESS' 
        ORDER BY CAST(e.static_results ->> :metricKey AS NUMERIC) DESC 
        LIMIT :limit
        """, nativeQuery = true)
    List<Experiment> findTopExperimentsByMetricDesc(
            @Param("recipeId") UUID recipeId,
            @Param("metricKey") String metricKey,
            @Param("limit") int limit);

    // Найти все эксперименты, у которых в метаданных температура помещения была выше указанной
    @Query(value = """
        SELECT * FROM experiment 
        WHERE CAST(metadata ->> 'room_temp' AS NUMERIC) > :minTemp
        """, nativeQuery = true)
    List<Experiment> findByRoomTemperatureGreaterThan(@Param("minTemp") double minTemp);
}