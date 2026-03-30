package com.bohusevich.chefsknife.controller;

import com.bohusevich.chefsknife.dto.equipment.EquipmentDto;
import com.bohusevich.chefsknife.service.EquipmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Equipment", description = "API for managing laboratory equipment and calibration")
@RestController
@RequestMapping("/api/v1/equipments")
@RequiredArgsConstructor
public class EquipmentController {

    private final EquipmentService equipmentService;

    @Operation(summary = "Get all equipment", description = "Retrieves a list of all registered equipment")
    @GetMapping
    public ResponseEntity<List<EquipmentDto.Response>> getAll() {
        return ResponseEntity.ok(equipmentService.getAllEquipment());
    }

    @Operation(summary = "Create equipment", description = "Registers a new piece of equipment")
    @PostMapping
    public ResponseEntity<EquipmentDto.Response> create(@RequestBody EquipmentDto.Create dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(equipmentService.createEquipment(dto));
    }

    @Operation(summary = "Get calibration alerts", description = "Retrieves a list of equipment that requires calibration within the specified number of days")
    @GetMapping("/calibration-alerts")
    public ResponseEntity<List<EquipmentDto.Response>> getCalibrationAlerts(
            @Parameter(description = "Number of days ahead to check for upcoming calibrations")
            @RequestParam(defaultValue = "14") int warningDays) {
        // По умолчанию ищем то, что просрочится в ближайшие 14 дней
        return ResponseEntity.ok(equipmentService.getEquipmentPendingCalibration(warningDays));
    }
}