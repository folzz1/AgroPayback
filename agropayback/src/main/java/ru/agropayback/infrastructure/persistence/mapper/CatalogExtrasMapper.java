package ru.agropayback.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import ru.agropayback.domain.model.EquipmentOffer;
import ru.agropayback.domain.model.EquipmentCapability;

import ru.agropayback.infrastructure.persistence.entity.CatalogOfferEntity;
import ru.agropayback.infrastructure.persistence.entity.EquipmentCapabilityEntity;

@Component
public class CatalogExtrasMapper {

    public EquipmentOffer toOffer(CatalogOfferEntity entity) {
        return new EquipmentOffer(
                entity.getId(),
                entity.getSource().getCode(),
                entity.getSource().getName(),
                entity.getExternalItemId(),
                entity.getOfferUrl(),
                entity.getSellerName(),
                entity.getPrice(),
                entity.getCurrency(),
                entity.getPriceType(),
                entity.getDescription(),
                entity.getCheckedAt()
        );
    }

    public EquipmentCapability toCapability(
            EquipmentCapabilityEntity entity
    ) {
        var operation = entity.getOperation();
        var crop = entity.getCrop();

        return new EquipmentCapability(
                entity.getId(),
                operation.getCode(),
                operation.getName(),
                operation.getCalculationMethod(),
                crop == null ? null : crop.getCode(),
                crop == null ? null : crop.getName(),
                entity.getSourceUrl()
        );
    }
}