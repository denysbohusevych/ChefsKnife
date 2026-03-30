package com.bohusevich.chefsknife.dto.batch;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class BatchDto {

    @Data
    public static class Create {
        private UUID ingredientId;
        private String manufacturerLot;
        private UUID locationId;
        private BigDecimal availableQuantity;
        private LocalDateTime expirationDate;
    }

    @Data
    public static class Response {
        private UUID id;
        private UUID ingredientId;
        private String ingredientName; // Вытаскиваем имя для фронта
        private String unit;           // Единицы измерения (g, ml)
        private String manufacturerLot;
        private UUID locationId;
        private String locationName;   // Имя полки/шкафа
        private BigDecimal availableQuantity;
        private LocalDateTime expirationDate;
    }
}