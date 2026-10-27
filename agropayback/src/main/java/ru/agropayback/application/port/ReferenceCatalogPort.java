package ru.agropayback.application.port;

import ru.agropayback.domain.model.OperationType;
import ru.agropayback.domain.model.Crop;

import java.util.List;

public interface ReferenceCatalogPort {

    List<OperationType> findAllOperations();

    List<Crop> findAllCrops();
}