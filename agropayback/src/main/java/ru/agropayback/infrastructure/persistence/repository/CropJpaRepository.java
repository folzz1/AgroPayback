package ru.agropayback.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.agropayback.infrastructure.persistence.entity.CropEntity;

import java.util.List;

public interface CropJpaRepository
        extends JpaRepository<CropEntity, Long> {

    List<CropEntity> findAllByOrderByNameAsc();
}