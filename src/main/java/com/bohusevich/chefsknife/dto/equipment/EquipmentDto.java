package com.bohusevich.chefsknife.dto.equipment;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

public class EquipmentDto {

    @Data
    public static class Create {
        private String name;
        private String description;
        private LocalDateTime nextCalibrationDate;
    }

    @Data
    public static class Response {
        private UUID id;
        private String name;
        private String description;
        private LocalDateTime nextCalibrationDate;
    }
}