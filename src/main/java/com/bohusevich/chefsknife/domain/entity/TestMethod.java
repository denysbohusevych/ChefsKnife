package com.bohusevich.chefsknife.domain.entity;

import com.bohusevich.chefsknife.domain.base.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "test_method")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TestMethod extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Builder.Default
    @OneToMany(mappedBy = "testMethod", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TestMethodStep> steps = new ArrayList<>();
}
