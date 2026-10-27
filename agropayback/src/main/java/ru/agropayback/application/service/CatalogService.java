package ru.agropayback.application.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.agropayback.application.port.EquipmentCatalogPort;
import ru.agropayback.domain.model.Equipment;
import ru.agropayback.domain.model.EquipmentDetails;

import java.util.List;
import java.util.Optional;

@Service
public class CatalogService {

    private final EquipmentCatalogPort catalogPort;

    public CatalogService(EquipmentCatalogPort catalogPort) {
        this.catalogPort = catalogPort;
    }

    @Transactional(readOnly = true)
    public List<Equipment> getAllEquipment() {
        return catalogPort.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<EquipmentDetails> getEquipmentById(Long id) {
        return catalogPort.findById(id);
    }
}