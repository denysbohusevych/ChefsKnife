package com.bohusevich.chefsknife.repository.tsdb;

import com.bohusevich.chefsknife.domain.entity.tsdb.ExperimentTelemetry;
import com.bohusevich.chefsknife.domain.entity.tsdb.TelemetryId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface ExperimentTelemetryRepository extends JpaRepository<ExperimentTelemetry, TelemetryId> {

    // Получить весь временной ряд (Time-Series) конкретной метрики для эксперимента (например, график температуры во времени)
    @Query("SELECT t FROM ExperimentTelemetry t WHERE t.id.experimentId = :experimentId AND t.id.metricName = :metricName ORDER BY t.id.time ASC")
    List<ExperimentTelemetry> getMetricTimeline(
            @Param("experimentId") UUID experimentId,
            @Param("metricName") String metricName);

    // Получить телеметрию за определенный отрезок времени (для зумирования графиков)
    @Query("SELECT t FROM ExperimentTelemetry t WHERE t.id.experimentId = :experimentId AND t.id.metricName = :metricName AND t.id.time BETWEEN :startTime AND :endTime ORDER BY t.id.time ASC")
    List<ExperimentTelemetry> getMetricTimelineInRange(
            @Param("experimentId") UUID experimentId,
            @Param("metricName") String metricName,
            @Param("startTime") Instant startTime,
            @Param("endTime") Instant endTime);

    @Query("SELECT DISTINCT t.id.metricName FROM ExperimentTelemetry t WHERE t.id.experimentId = :experimentId")
    List<String> findDistinctMetricNames(@Param("experimentId") UUID experimentId);
}