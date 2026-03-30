package com.bohusevich.chefsknife.domain.entity.tsdb;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Embeddable
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TelemetryId implements Serializable {

    @Column(name = "time", nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant time;

    @Column(name = "experiment_id", nullable = false)
    private UUID experimentId;

    @Column(name = "metric_name", nullable = false)
    private String metricName;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TelemetryId that = (TelemetryId) o;
        return time.equals(that.time) &&
                experimentId.equals(that.experimentId) &&
                metricName.equals(that.metricName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(time, experimentId, metricName);
    }
}
