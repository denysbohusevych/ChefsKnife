package com.bohusevich.chefsknife.dto.recipe;

import com.bohusevich.chefsknife.domain.enums.RecipeStatus;
import lombok.Data;

import java.util.UUID;

@Data
public class RecipeSummaryDto {
    private UUID id;
    private String name;
    private RecipeStatus status;
}
