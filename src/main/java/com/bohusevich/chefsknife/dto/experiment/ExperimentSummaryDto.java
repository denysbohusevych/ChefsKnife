package com.bohusevich.chefsknife.dto.experiment;

import com.bohusevich.chefsknife.domain.enums.ExperimentStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class ExperimentSummaryDto {
    private UUID id;
    private String humanReadableId;
    private ExperimentStatus status;
    private String recipeName;
    private LocalDateTime executionDate;
    private LocalDateTime createdAt;
}
