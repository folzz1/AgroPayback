package ru.agropayback.infrastructure.persistence.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "catalog_source")
public class CatalogSourceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, unique = true,
            columnDefinition = "text")
    private String code;

    @Column(name = "name", nullable = false,
            columnDefinition = "text")
    private String name;

    @Column(name = "base_url", columnDefinition = "text")
    private String baseUrl;

    protected CatalogSourceEntity() {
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

    public String getBaseUrl() {
        return baseUrl;
    }
}
