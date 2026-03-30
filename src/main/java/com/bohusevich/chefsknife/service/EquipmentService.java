package com.bohusevich.chefsknife.service;

import com.bohusevich.chefsknife.domain.entity.Equipment;
import com.bohusevich.chefsknife.dto.equipment.EquipmentDto;
import com.bohusevich.chefsknife.mapper.EquipmentMapper;
import com.bohusevich.chefsknife.repository.EquipmentRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final EquipmentMapper equipmentMapper;

    @Transactional(readOnly = true)
    public List<EquipmentDto.Response> getAllEquipment() {
        return equipmentMapper.toDtoList(equipmentRepository.findAll());
    }

    @Transactional
    public EquipmentDto.Response createEquipment(EquipmentDto.Create dto) {
        Equipment saved = equipmentRepository.save(equipmentMapper.toEntity(dto));
        return equipmentMapper.toDto(saved);
    }

    /**
     * Возвращает список оборудования, которому требуется калибровка
     * (дата калибровки меньше текущей даты + N дней).
     */
    @Transactional(readOnly = true)
    public List<EquipmentDto.Response> getEquipmentPendingCalibration(int warningDays) {
        LocalDateTime threshold = LocalDateTime.now().plusDays(warningDays);
        List<Equipment> pending = equipmentRepository.findByNextCalibrationDateBefore(threshold);
        return equipmentMapper.toDtoList(pending);
    }
}