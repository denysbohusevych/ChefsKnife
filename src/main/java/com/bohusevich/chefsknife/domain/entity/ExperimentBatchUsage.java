package com.bohusevich.chefsknife.domain.entity;

import com.bohusevich.chefsknife.domain.base.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "experiment_batch_usage")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ExperimentBatchUsage extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "experiment_id", nullable = false)
    private Experiment experiment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "batch_id", nullable = false)
    private Batch batch;

    @Column(name = "amount_used", precision = 19, scale = 4, nullable = false)
    private BigDecimal amountUsed;
}