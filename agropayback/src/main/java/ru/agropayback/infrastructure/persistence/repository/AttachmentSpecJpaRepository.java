package ru.agropayback.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.agropayback.infrastructure.persistence.entity.AttachmentSpecEntity;

public interface AttachmentSpecJpaRepository
        extends JpaRepository<AttachmentSpecEntity, Long> {
}