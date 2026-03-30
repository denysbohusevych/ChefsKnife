package com.bohusevich.chefsknife.controller;

import com.bohusevich.chefsknife.dto.equipment.EquipmentDto;
import com.bohusevich.chefsknife.service.EquipmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/equipments")
@RequiredArgsConstructor
public class EquipmentController {

    private final EquipmentService equipmentService;

    @GetMapping
    public ResponseEntity<List<EquipmentDto.Response>> getAll() {
        return ResponseEntity.ok(equipmentService.getAllEquipment());
    }

    @PostMapping
    public ResponseEntity<EquipmentDto.Response> create(@RequestBody EquipmentDto.Create dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(equipmentService.createEquipment(dto));
    }

    @GetMapping("/calibration-alerts")
    public ResponseEntity<List<EquipmentDto.Response>> getCalibrationAlerts(
            @RequestParam(defaultValue = "14") int warningDays) {
        // По умолчанию ищем то, что просрочится в ближайшие 14 дней
        return ResponseEntity.ok(equipmentService.getEquipmentPendingCalibration(warningDays));
    }
}