package com.bohusevich.chefsknife.domain.entity;

import com.bohusevich.chefsknife.domain.base.BaseEntity;
import com.bohusevich.chefsknife.domain.enums.ActionType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;

@Entity
@Table(name = "test_method_step")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TestMethodStep extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "test_method_id", nullable = false)
    private TestMethod testMethod;

    @Column(name = "step_order", nullable = false)
    private Integer stepOrder;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false)
    private ActionType actionType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "action_parameters", columnDefinition = "jsonb")
    private Map<String, Object> actionParameters;

    @Column(columnDefinition = "TEXT")
    private String description;
}