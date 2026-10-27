package ru.agropayback.presentation.dto.response;

import ru.agropayback.domain.model.Equipment;

import java.util.Map;

public record EquipmentResponse(
        Long id,
        String code,
        String modelName,
        String equipmentKind,
        String manufacturer,
        String categoryCode,
        String categoryName,
        Map<String, Object> technicalSpecs
) {

    public static EquipmentResponse from(Equipment equipment) {
        return new EquipmentResponse(
                equipment.id(),
                equipment.code(),
                equipment.modelName(),
                equipment.equipmentKind(),
                equipment.manufacturer(),
                equipment.categoryCode(),
                equipment.categoryName(),
                equipment.technicalSpecs()
        );
    }
}