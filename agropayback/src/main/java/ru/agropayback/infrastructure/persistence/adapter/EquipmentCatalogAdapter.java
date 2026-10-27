package ru.agropayback.infrastructure.persistence.adapter;

import org.springframework.stereotype.Repository;
import ru.agropayback.application.port.EquipmentCatalogPort;
import ru.agropayback.domain.model.Equipment;
import ru.agropayback.domain.model.EquipmentDetails;
import ru.agropayback.infrastructure.persistence.mapper.EquipmentMapper;
import ru.agropayback.infrastructure.persistence.mapper.CatalogExtrasMapper;
import ru.agropayback.infrastructure.persistence.repository.*;

import java.util.List;
import java.util.Optional;

@Repository
public class EquipmentCatalogAdapter implements EquipmentCatalogPort {
    private final EquipmentModelJpaRepository equipmentRepository;
    private final TractorSpecJpaRepository tractorRepository;
    private final CombineSpecJpaRepository combineRepository;
    private final AttachmentSpecJpaRepository attachmentRepository;
    private final CatalogOfferJpaRepository offerRepository;
    private final EquipmentCapabilityJpaRepository capabilityRepository;
    private final EquipmentMapper equipmentMapper;
    private final CatalogExtrasMapper extrasMapper;

    public EquipmentCatalogAdapter(EquipmentModelJpaRepository equipmentRepository,
            TractorSpecJpaRepository tractorRepository,
            CombineSpecJpaRepository combineRepository,
            AttachmentSpecJpaRepository attachmentRepository,
            CatalogOfferJpaRepository offerRepository,
            EquipmentCapabilityJpaRepository capabilityRepository,
            EquipmentMapper equipmentMapper, CatalogExtrasMapper extrasMapper) {
        this.equipmentRepository = equipmentRepository;
        this.tractorRepository = tractorRepository;
        this.combineRepository = combineRepository;
        this.attachmentRepository = attachmentRepository;
        this.offerRepository = offerRepository;
        this.capabilityRepository = capabilityRepository;
        this.equipmentMapper = equipmentMapper;
        this.extrasMapper = extrasMapper;
    }

    @Override
    public List<Equipment> findAll() {
        return equipmentRepository.findAllWithReferences().stream()
                .map(equipmentMapper::toDomain).toList();
    }

    @Override
    public Optional<EquipmentDetails> findById(Long id) {
        return equipmentRepository.findByIdWithReferences(id).map(entity -> {
            EquipmentDetails.TractorSpec tractor = null;
            EquipmentDetails.CombineSpec combine = null;
            EquipmentDetails.AttachmentSpec attachment = null;
            // Absent optional specifications remain null and will be explicitly warned
            // about during calculations. Unknown equipment kinds are catalog errors.
            switch (entity.getEquipmentKind()) {
                case "TRACTOR" -> tractor = tractorRepository.findById(id)
                        .map(equipmentMapper::toTractorSpec).orElse(null);
                case "SELF_PROPELLED" -> combine = combineRepository.findById(id)
                        .map(equipmentMapper::toCombineSpec).orElse(null);
                case "ATTACHMENT" -> attachment = attachmentRepository.findById(id)
                        .map(equipmentMapper::toAttachmentSpec).orElse(null);
                default -> throw new IllegalStateException("Unsupported equipment kind: "
                        + entity.getEquipmentKind() + " (equipment ID: " + id + ")");
            }
            var offers = offerRepository.findAllByEquipmentId(id).stream()
                    .map(extrasMapper::toOffer).toList();
            var capabilities = capabilityRepository.findAllByEquipmentId(id).stream()
                    .map(extrasMapper::toCapability).toList();
            return new EquipmentDetails(equipmentMapper.toDomain(entity),
                    tractor, combine, attachment, offers, capabilities);
        });
    }
}
