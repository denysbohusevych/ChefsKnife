package com.bohusevich.chefsknife.domain.entity;

import com.bohusevich.chefsknife.domain.base.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "batch")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Batch extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ingredient_id", nullable = false)
    private Ingredient ingredient;

    @Column(name = "manufacturer_lot")
    private String manufacturerLot;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id")
    private StorageLocation location;

    @Column(name = "available_quantity", precision = 19, scale = 4, nullable = false)
    private BigDecimal availableQuantity;

    @Column(name = "expiration_date")
    private LocalDateTime expirationDate;
}


