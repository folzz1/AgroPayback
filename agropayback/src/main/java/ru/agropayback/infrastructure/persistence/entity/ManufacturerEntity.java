package ru.agropayback.infrastructure.persistence.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "manufacturer")
public class ManufacturerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, unique = true,
            columnDefinition = "text")
    private String name;

    protected ManufacturerEntity() {
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
