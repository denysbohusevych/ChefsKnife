package com.bohusevich.chefsknife.domain.entity;

import com.bohusevich.chefsknife.domain.base.BaseEntity;
import com.bohusevich.chefsknife.domain.enums.ActionType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;
import org.hibernate.type.SqlTypes;

import java.util.Map;

@Entity
@Table(name = "recipe_step")
@Audited
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RecipeStep extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipe_id", nullable = false)
    private Recipe recipe;

    @Column(name = "step_order", nullable = false)
    private Integer stepOrder;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false)
    private ActionType actionType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ingredient_id")
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    private Ingredient ingredient;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "action_parameters", columnDefinition = "jsonb")
    private Map<String, Object> actionParameters;

    @Column(columnDefinition = "TEXT")
    private String description;
}
