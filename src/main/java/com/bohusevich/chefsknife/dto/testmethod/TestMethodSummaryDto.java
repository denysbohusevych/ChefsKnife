package com.bohusevich.chefsknife.dto.testmethod;

import lombok.Data;

import java.util.UUID;

@Data
public class TestMethodSummaryDto {
    private UUID id;
    private String name;
}
