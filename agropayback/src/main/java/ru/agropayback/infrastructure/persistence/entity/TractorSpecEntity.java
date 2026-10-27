package ru.agropayback.infrastructure.persistence.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;

@Entity
@Table(name = "tractor_spec")
public class TractorSpecEntity {

    @Id
    private Long equipmentId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipment_id")
    private EquipmentModelEntity equipment;

    @Column(name = "engine_power_hp", precision = 12, scale = 3)
    private BigDecimal enginePowerHp;

    @Column(name = "max_pto_power_kw", precision = 12, scale = 3)
    private BigDecimal maxPtoPowerKw;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "pto_rpm", columnDefinition = "integer[]")
    private Integer[] ptoRpm;

    @Column(name = "traction_class", columnDefinition = "text")
    private String tractionClass;

    protected TractorSpecEntity() {
    }

    public Long getEquipmentId() {
        return equipmentId;
    }

    public EquipmentModelEntity getEquipment() {
        return equipment;
    }

    public BigDecimal getEnginePowerHp() {
        return enginePowerHp;
    }

    public BigDecimal getMaxPtoPowerKw() {
        return maxPtoPowerKw;
    }

    public Integer[] getPtoRpm() {
        return ptoRpm;
    }

    public String getTractionClass() {
        return tractionClass;
    }
}
