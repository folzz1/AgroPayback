package ru.agropayback.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "catalog_offer")
public class CatalogOfferEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipment_id", nullable = false)
    private EquipmentModelEntity equipment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_id", nullable = false)
    private CatalogSourceEntity source;

    @Column(name = "external_item_id",
            columnDefinition = "text")
    private String externalItemId;

    @Column(name = "offer_url", nullable = false,
            columnDefinition = "text")
    private String offerUrl;

    @Column(name = "seller_name", columnDefinition = "text")
    private String sellerName;

    @Column(name = "price", precision = 20, scale = 2)
    private BigDecimal price;

    @Column(name = "currency", columnDefinition = "text")
    private String currency;

    @Column(name = "price_type", columnDefinition = "text")
    private String priceType;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "checked_at", columnDefinition = "timestamptz")
    private OffsetDateTime checkedAt;

    protected CatalogOfferEntity() {
    }

    public Long getId() {
        return id;
    }

    public EquipmentModelEntity getEquipment() {
        return equipment;
    }

    public CatalogSourceEntity getSource() {
        return source;
    }

    public String getExternalItemId() {
        return externalItemId;
    }

    public String getOfferUrl() {
        return offerUrl;
    }

    public String getSellerName() {
        return sellerName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getCurrency() {
        return currency;
    }

    public String getPriceType() {
        return priceType;
    }

    public String getDescription() {
        return description;
    }

    public OffsetDateTime getCheckedAt() {
        return checkedAt;
    }
}
