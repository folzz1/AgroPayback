package ru.agropayback.infrastructure.persistence.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "equipment_category")
public class EquipmentCategoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private EquipmentCategoryEntity parent;

    @Column(name = "code", nullable = false, unique = true,
            columnDefinition = "text")
    private String code;

    @Column(name = "name", nullable = false,
            columnDefinition = "text")
    private String name;

    protected EquipmentCategoryEntity() {
    }

    public Long getId() {
        return id;
    }

    public EquipmentCategoryEntity getParent() {
        return parent;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
