
package ru.agropayback.presentation.dto.response;

import ru.agropayback.domain.model.EquipmentDetails;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record EquipmentDetailsResponse(
        EquipmentResponse equipment,
        TractorSpecResponse tractorSpec,
        CombineSpecResponse combineSpec,
        AttachmentSpecResponse attachmentSpec,
        List<OfferResponse> offers,
        List<CapabilityResponse> capabilities
) {

    public static EquipmentDetailsResponse from(EquipmentDetails details) {
        var tractor = details.tractorSpec();
        var combine = details.combineSpec();
        var attachment = details.attachmentSpec();

        var offers = details.offers()
                .stream()
                .map(offer -> new OfferResponse(
                        offer.id(),
                        offer.sourceCode(),
                        offer.sourceName(),
                        offer.externalItemId(),
                        offer.offerUrl(),
                        offer.sellerName(),
                        offer.price(),
                        offer.currency(),
                        offer.priceType(),
                        offer.description(),
                        offer.checkedAt()
                ))
                .toList();

        var capabilities = details.capabilities()
                .stream()
                .map(capability -> new CapabilityResponse(
                        capability.id(),
                        capability.operationCode(),
                        capability.operationName(),
                        capability.calculationMethod(),
                        capability.cropCode(),
                        capability.cropName(),
                        capability.sourceUrl()
                ))
                .toList();

        return new EquipmentDetailsResponse(
                EquipmentResponse.from(details.equipment()),

                tractor == null ? null : new TractorSpecResponse(
                        tractor.enginePowerHp(),
                        tractor.maxPtoPowerKw(),
                        tractor.ptoRpm(),
                        tractor.tractionClass()
                ),

                combine == null ? null : new CombineSpecResponse(
                        combine.harvestingType(),
                        combine.enginePowerHp(),
                        combine.grainTankCapacityL(),
                        combine.throughputTph()
                ),

                attachment == null ? null : new AttachmentSpecResponse(
                        attachment.mountType(),
                        attachment.driveType(),
                        attachment.minEnginePowerHp(),
                        attachment.minPtoPowerHp(),
                        attachment.requiredPtoRpm(),
                        attachment.workingWidthM()
                ),

                offers,
                capabilities
        );
    }

    public record TractorSpecResponse(
            BigDecimal enginePowerHp,
            BigDecimal maxPtoPowerKw,
            List<Integer> ptoRpm,
            String tractionClass
    ) {}

    public record CombineSpecResponse(
            String harvestingType,
            BigDecimal enginePowerHp,
            BigDecimal grainTankCapacityL,
            BigDecimal throughputTph
    ) {}

    public record AttachmentSpecResponse(
            String mountType,
            String driveType,
            BigDecimal minEnginePowerHp,
            BigDecimal minPtoPowerHp,
            Integer requiredPtoRpm,
            BigDecimal workingWidthM
    ) {}

    public record OfferResponse(
            Long id,
            String sourceCode,
            String sourceName,
            String externalItemId,
            String offerUrl,
            String sellerName,
            BigDecimal price,
            String currency,
            String priceType,
            String description,
            OffsetDateTime checkedAt
    ) {}

    public record CapabilityResponse(
            Long id,
            String operationCode,
            String operationName,
            String calculationMethod,
            String cropCode,
            String cropName,
            String sourceUrl
    ) {}
}
