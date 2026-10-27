package ru.agropayback.application.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ru.agropayback.application.port.ReferenceCatalogPort;
import ru.agropayback.domain.model.OperationType;
import ru.agropayback.domain.model.Crop;

import java.util.List;

@Service
public class ReferenceCatalogService {

    private final ReferenceCatalogPort catalogPort;

    public ReferenceCatalogService(ReferenceCatalogPort catalogPort) {
        this.catalogPort = catalogPort;
    }

    @Transactional(readOnly = true)
    public List<OperationType> getAllOperations() {
        return catalogPort.findAllOperations();
    }

    @Transactional(readOnly = true)
    public List<Crop> getAllCrops() {
        return catalogPort.findAllCrops();
    }
}