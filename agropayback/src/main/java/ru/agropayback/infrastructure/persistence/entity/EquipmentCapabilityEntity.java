package ru.agropayback.infrastructure.persistence.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "equipment_capability")
public class EquipmentCapabilityEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipment_id", nullable = false)
    private EquipmentModelEntity equipment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "operation_id", nullable = false)
    private OperationTypeEntity operation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "crop_id")
    private CropEntity crop;

    @Column(name = "source_url", columnDefinition = "text")
    private String sourceUrl;

    protected EquipmentCapabilityEntity() {
    }

    public Long getId() {
        return id;
    }

    public EquipmentModelEntity getEquipment() {
        return equipment;
    }

    public OperationTypeEntity getOperation() {
        return operation;
    }

    public CropEntity getCrop() {
        return crop;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }
}
