package com.bohusevich.chefsknife.domain.entity.tsdb;

import com.bohusevich.chefsknife.domain.entity.Experiment;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "experiment_telemetry")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ExperimentTelemetry {

    @EmbeddedId
    private TelemetryId id;

    // Read-only связь для удобства (insertable/updatable = false, т.к. ID уже в EmbeddedId)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "experiment_id", insertable = false, updatable = false)
    private Experiment experiment;

    @Column(nullable = false)
    private Double value;

    @Column(name = "event_annotation", columnDefinition = "TEXT")
    private String eventAnnotation;
}

