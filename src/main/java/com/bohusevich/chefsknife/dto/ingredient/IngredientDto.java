package com.bohusevich.chefsknife.dto.ingredient;

import lombok.Data;
import java.util.List;
import java.util.UUID;

/**
 * Класс-обертка для DTO Ингредиентов, чтобы не плодить много файлов.
 */
public class IngredientDto {

    @Data
    public static class Create {
        private String name;
        private List<String> aliases;
        private String description;
        private String unit;
    }

    @Data
    public static class Response {
        private UUID id;
        private String name;
        private List<String> aliases;
        private String description;
        private String unit;
    }
}