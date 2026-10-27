package ru.agropayback.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ru.agropayback.infrastructure.persistence.entity.EquipmentCapabilityEntity;

import java.util.List;

public interface EquipmentCapabilityJpaRepository
        extends JpaRepository<EquipmentCapabilityEntity, Long> {

    @Query("""
            SELECT c
            FROM EquipmentCapabilityEntity c
            JOIN FETCH c.operation
            LEFT JOIN FETCH c.crop
            WHERE c.equipment.id = :equipmentId
            ORDER BY c.id
            """)
    List<EquipmentCapabilityEntity> findAllByEquipmentId(
            @Param("equipmentId") Long equipmentId
    );
}