
package ru.agropayback.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.agropayback.infrastructure.persistence.entity.EquipmentModelEntity;

import java.util.List;
import java.util.Optional;

public interface EquipmentModelJpaRepository
        extends JpaRepository<EquipmentModelEntity, Long> {

    @Query("""
            SELECT e
            FROM EquipmentModelEntity e
            LEFT JOIN FETCH e.manufacturer
            JOIN FETCH e.category
            ORDER BY e.id
            """)
    List<EquipmentModelEntity> findAllWithReferences();

    @Query("""
            SELECT e
            FROM EquipmentModelEntity e
            LEFT JOIN FETCH e.manufacturer
            JOIN FETCH e.category
            WHERE e.id = :id
            """)
    Optional<EquipmentModelEntity> findByIdWithReferences(
            @Param("id") Long id
    );
}
