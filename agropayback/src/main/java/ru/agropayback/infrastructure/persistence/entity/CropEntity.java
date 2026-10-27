package ru.agropayback.infrastructure.persistence.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "crop")
public class CropEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, unique = true,
            columnDefinition = "text")
    private String code;

    @Column(name = "name", nullable = false,
            columnDefinition = "text")
    private String name;

    protected CropEntity() {
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
