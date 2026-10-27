package ru.agropayback.presentation.dto.response;

import ru.agropayback.domain.model.OperationType;

public record OperationResponse(
        Long id,
        String code,
        String name,
        String calculationMethod
) {

    public static OperationResponse from(OperationType operation) {
        return new OperationResponse(
                operation.id(),
                operation.code(),
                operation.name(),
                operation.calculationMethod()
        );
    }
}