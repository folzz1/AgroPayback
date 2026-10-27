package ru.agropayback.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "combine_spec")
public class CombineSpecEntity {

    @Id
    private Long equipmentId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipment_id")
    private EquipmentModelEntity equipment;

    @Column(name = "harvesting_type", columnDefinition = "text")
    private String harvestingType;

    @Column(name = "engine_power_hp", precision = 12, scale = 3)
    private BigDecimal enginePowerHp;

    @Column(name = "grain_tank_capacity_l", precision = 14, scale = 3)
    private BigDecimal grainTankCapacityL;

    @Column(name = "throughput_tph", precision = 14, scale = 3)
    private BigDecimal throughputTph;

    protected CombineSpecEntity() {
    }

    public Long getEquipmentId() {
        return equipmentId;
    }

    public EquipmentModelEntity getEquipment() {
        return equipment;
    }

    public String getHarvestingType() {
        return harvestingType;
    }

    public BigDecimal getEnginePowerHp() {
        return enginePowerHp;
    }

    public BigDecimal getGrainTankCapacityL() {
        return grainTankCapacityL;
    }

    public BigDecimal getThroughputTph() {
        return throughputTph;
    }
}
