package ru.agropayback.infrastructure.persistence.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "equipment_model")
public class EquipmentModelEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, unique = true,
            columnDefinition = "text")
    private String code;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manufacturer_id")
    private ManufacturerEntity manufacturer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private EquipmentCategoryEntity category;

    @Column(name = "model_name", nullable = false,
            columnDefinition = "text")
    private String modelName;

    @Column(name = "equipment_kind", nullable = false,
            columnDefinition = "text")
    private String equipmentKind;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "technical_specs", nullable = false,
            columnDefinition = "jsonb")
    private Map<String, Object> technicalSpecs = new HashMap<>();

    @Column(name = "technical_source_url",
            columnDefinition = "text")
    private String technicalSourceUrl;

    protected EquipmentModelEntity() {
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public ManufacturerEntity getManufacturer() {
        return manufacturer;
    }

    public EquipmentCategoryEntity getCategory() {
        return category;
    }

    public String getModelName() {
        return modelName;
    }

    public String getEquipmentKind() {
        return equipmentKind;
    }

    public Map<String, Object> getTechnicalSpecs() {
        return technicalSpecs;
    }

    public String getTechnicalSourceUrl() {
        return technicalSourceUrl;
    }
}
