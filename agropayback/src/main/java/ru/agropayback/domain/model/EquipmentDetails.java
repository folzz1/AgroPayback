package ru.agropayback.domain.model;

import java.math.BigDecimal;
import java.util.List;

public record EquipmentDetails(
        Equipment equipment,
        TractorSpec tractorSpec,
        CombineSpec combineSpec,
        AttachmentSpec attachmentSpec,
        List<EquipmentOffer> offers,
        List<EquipmentCapability> capabilities
) {

    public EquipmentDetails {
        offers = List.copyOf(offers);
        capabilities = List.copyOf(capabilities);
    }

    public record TractorSpec(
            BigDecimal enginePowerHp,
            BigDecimal maxPtoPowerKw,
            List<Integer> ptoRpm,
            String tractionClass
    ) {}

    public record CombineSpec(
            String harvestingType,
            BigDecimal enginePowerHp,
            BigDecimal grainTankCapacityL,
            BigDecimal throughputTph
    ) {}

    public record AttachmentSpec(
            String mountType,
            String driveType,
            BigDecimal minEnginePowerHp,
            BigDecimal minPtoPowerHp,
            Integer requiredPtoRpm,
            BigDecimal workingWidthM
    ) {}
}