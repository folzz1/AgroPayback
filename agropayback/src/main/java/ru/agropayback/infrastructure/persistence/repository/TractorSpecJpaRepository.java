package ru.agropayback.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.agropayback.infrastructure.persistence.entity.TractorSpecEntity;

public interface TractorSpecJpaRepository
        extends JpaRepository<TractorSpecEntity, Long> {
}