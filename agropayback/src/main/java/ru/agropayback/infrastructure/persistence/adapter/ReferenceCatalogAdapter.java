package ru.agropayback.infrastructure.persistence.adapter;

import org.springframework.stereotype.Repository;

import ru.agropayback.application.port.ReferenceCatalogPort;
import ru.agropayback.domain.model.OperationType;
import ru.agropayback.domain.model.Crop;

import ru.agropayback.infrastructure.persistence.repository.OperationTypeJpaRepository;
import ru.agropayback.infrastructure.persistence.repository.CropJpaRepository;

import java.util.List;

@Repository
public class ReferenceCatalogAdapter implements ReferenceCatalogPort {

    private final OperationTypeJpaRepository operationRepository;
    private final CropJpaRepository cropRepository;

    public ReferenceCatalogAdapter(
            OperationTypeJpaRepository operationRepository,
            CropJpaRepository cropRepository
    ) {
        this.operationRepository = operationRepository;
        this.cropRepository = cropRepository;
    }

    @Override
    public List<OperationType> findAllOperations() {
        return operationRepository.findAllByOrderByNameAsc()
                .stream()
                .map(entity -> new OperationType(
                        entity.getId(),
                        entity.getCode(),
                        entity.getName(),
                        entity.getCalculationMethod()
                ))
                .toList();
    }

    @Override
    public List<Crop> findAllCrops() {
        return cropRepository.findAllByOrderByNameAsc()
                .stream()
                .map(entity -> new Crop(
                        entity.getId(),
                        entity.getCode(),
                        entity.getName()
                ))
                .toList();
    }
}