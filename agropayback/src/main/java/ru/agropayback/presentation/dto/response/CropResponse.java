package ru.agropayback.presentation.dto.response;

import ru.agropayback.domain.model.Crop;

public record CropResponse(
        Long id,
        String code,
        String name
) {

    public static CropResponse from(Crop crop) {
        return new CropResponse(
                crop.id(),
                crop.code(),
                crop.name()
        );
    }
}