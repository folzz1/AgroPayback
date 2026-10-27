package ru.agropayback.presentation.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import ru.agropayback.application.service.CatalogService;
import ru.agropayback.domain.model.EquipmentDetails;
import ru.agropayback.presentation.dto.response.EquipmentDetailsResponse;
import ru.agropayback.presentation.dto.response.EquipmentResponse;

import java.util.List;

@RestController
@RequestMapping("/api/equipment")
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    public List<EquipmentResponse> getAllEquipment() {
        return catalogService.getAllEquipment()
                .stream()
                .map(EquipmentResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public EquipmentDetailsResponse getEquipmentById(
            @PathVariable Long id
    ) {
        EquipmentDetails details = catalogService
                .getEquipmentById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Equipment not found"
                ));

        return EquipmentDetailsResponse.from(details);
    }
}