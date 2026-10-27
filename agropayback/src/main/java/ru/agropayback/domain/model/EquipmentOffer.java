package ru.agropayback.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record EquipmentOffer(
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
) {
}