package ru.agropayback.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ru.agropayback.infrastructure.persistence.entity.CatalogOfferEntity;

import java.util.List;

public interface CatalogOfferJpaRepository
        extends JpaRepository<CatalogOfferEntity, Long> {

    @Query("""
            SELECT o
            FROM CatalogOfferEntity o
            JOIN FETCH o.source
            WHERE o.equipment.id = :equipmentId
            ORDER BY o.id
            """)
    List<CatalogOfferEntity> findAllByEquipmentId(
            @Param("equipmentId") Long equipmentId
    );
}