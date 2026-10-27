
package ru.agropayback.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import ru.agropayback.domain.model.Equipment;
import ru.agropayback.domain.model.EquipmentDetails;
import ru.agropayback.infrastructure.persistence.entity.*;

import java.util.Arrays;
import java.util.List;

@Component
public class EquipmentMapper {

    public Equipment toDomain(EquipmentModelEntity entity) {
        String manufacturerName =
                entity.getManufacturer() != null
                        ? entity.getManufacturer().getName()
                        : null;

        return new Equipment(
                entity.getId(),
                entity.getCode(),
                entity.getModelName(),
                entity.getEquipmentKind(),
                manufacturerName,
                entity.getCategory().getCode(),
                entity.getCategory().getName(),
                entity.getTechnicalSpecs()
        );
    }

    public EquipmentDetails.TractorSpec toTractorSpec(
            TractorSpecEntity entity
    ) {
        Integer[] rpm = entity.getPtoRpm();

        List<Integer> ptoRpm = rpm == null
                ? null
                : List.copyOf(Arrays.asList(rpm));

        return new EquipmentDetails.TractorSpec(
                entity.getEnginePowerHp(),
                entity.getMaxPtoPowerKw(),
                ptoRpm,
                entity.getTractionClass()
        );
    }

    public EquipmentDetails.CombineSpec toCombineSpec(
            CombineSpecEntity entity
    ) {
        return new EquipmentDetails.CombineSpec(
                entity.getHarvestingType(),
                entity.getEnginePowerHp(),
                entity.getGrainTankCapacityL(),
                entity.getThroughputTph()
        );
    }

    public EquipmentDetails.AttachmentSpec toAttachmentSpec(
            AttachmentSpecEntity entity
    ) {
        return new EquipmentDetails.AttachmentSpec(
                entity.getMountType(),
                entity.getDriveType(),
                entity.getMinEnginePowerHp(),
                entity.getMinPtoPowerHp(),
                entity.getRequiredPtoRpm(),
                entity.getWorkingWidthM()
        );
    }
}
