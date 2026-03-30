package com.bohusevich.chefsknife.repository;

import com.bohusevich.chefsknife.domain.entity.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface EquipmentRepository extends JpaRepository<Equipment, UUID> {

    List<Equipment> findByNextCalibrationDateBefore(LocalDateTime date);

    List<Equipment> findByNameContainingIgnoreCase(String name);
}
