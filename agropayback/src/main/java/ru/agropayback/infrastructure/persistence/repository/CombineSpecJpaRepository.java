package ru.agropayback.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.agropayback.infrastructure.persistence.entity.CombineSpecEntity;

public interface CombineSpecJpaRepository
        extends JpaRepository<CombineSpecEntity, Long> {
}