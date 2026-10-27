package ru.agropayback.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "attachment_spec")
public class AttachmentSpecEntity {

    @Id
    private Long equipmentId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipment_id")
    private EquipmentModelEntity equipment;

    @Column(name = "mount_type", columnDefinition = "text")
    private String mountType;

    @Column(name = "drive_type", columnDefinition = "text")
    private String driveType;

    @Column(name = "min_engine_power_hp", precision = 12, scale = 3)
    private BigDecimal minEnginePowerHp;

    @Column(name = "min_pto_power_hp", precision = 12, scale = 3)
    private BigDecimal minPtoPowerHp;

    @Column(name = "required_pto_rpm")
    private Integer requiredPtoRpm;

    @Column(name = "working_width_m", precision = 12, scale = 3)
    private BigDecimal workingWidthM;

    protected AttachmentSpecEntity() {
    }

    public Long getEquipmentId() {
        return equipmentId;
    }

    public EquipmentModelEntity getEquipment() {
        return equipment;
    }

    public String getMountType() {
        return mountType;
    }

    public String getDriveType() {
        return driveType;
    }

    public BigDecimal getMinEnginePowerHp() {
        return minEnginePowerHp;
    }

    public BigDecimal getMinPtoPowerHp() {
        return minPtoPowerHp;
    }

    public Integer getRequiredPtoRpm() {
        return requiredPtoRpm;
    }

    public BigDecimal getWorkingWidthM() {
        return workingWidthM;
    }
}
