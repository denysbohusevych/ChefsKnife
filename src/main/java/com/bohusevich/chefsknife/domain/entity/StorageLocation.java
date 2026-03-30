package com.bohusevich.chefsknife.domain.entity;

import com.bohusevich.chefsknife.domain.base.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "storage_location")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StorageLocation extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_location_id")
    private StorageLocation parentLocation;

    @Column(nullable = false)
    private String name;
}