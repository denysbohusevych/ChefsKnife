package com.bohusevich.chefsknife.mapper;

import com.bohusevich.chefsknife.domain.entity.Equipment;
import com.bohusevich.chefsknife.dto.equipment.EquipmentDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", builder = @org.mapstruct.Builder(disableBuilder = true))
public interface EquipmentMapper {

    EquipmentDto.Response toDto(Equipment equipment);

    List<EquipmentDto.Response> toDtoList(List<Equipment> equipments);

    @Mapping(target = "id", ignore = true)
    Equipment toEntity(EquipmentDto.Create dto);
}