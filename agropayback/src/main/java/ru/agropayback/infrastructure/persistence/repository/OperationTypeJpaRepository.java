package ru.agropayback.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.agropayback.infrastructure.persistence.entity.OperationTypeEntity;

import java.util.List;

public interface OperationTypeJpaRepository
        extends JpaRepository<OperationTypeEntity, Long> {

    List<OperationTypeEntity> findAllByOrderByNameAsc();
}