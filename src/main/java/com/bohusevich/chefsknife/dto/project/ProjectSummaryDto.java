package com.bohusevich.chefsknife.dto.project;

import lombok.Data;

import java.util.UUID;

@Data
public class ProjectSummaryDto {
    private UUID id;
    private String name;
}
