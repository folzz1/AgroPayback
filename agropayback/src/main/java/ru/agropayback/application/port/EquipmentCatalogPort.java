
package ru.agropayback.application.port;

import ru.agropayback.domain.model.Equipment;
import ru.agropayback.domain.model.EquipmentDetails;

import java.util.List;
import java.util.Optional;

public interface EquipmentCatalogPort {

    List<Equipment> findAll();

    Optional<EquipmentDetails> findById(Long id);
}
