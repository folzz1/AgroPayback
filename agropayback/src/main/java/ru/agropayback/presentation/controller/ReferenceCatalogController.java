package ru.agropayback.presentation.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ru.agropayback.application.service.ReferenceCatalogService;
import ru.agropayback.presentation.dto.response.OperationResponse;
import ru.agropayback.presentation.dto.response.CropResponse;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ReferenceCatalogController {

    private final ReferenceCatalogService catalogService;

    public ReferenceCatalogController(
            ReferenceCatalogService catalogService
    ) {
        this.catalogService = catalogService;
    }

    @GetMapping("/operations")
    public List<OperationResponse> getOperations() {
        return catalogService.getAllOperations()
                .stream()
                .map(OperationResponse::from)
                .toList();
    }

    @GetMapping("/crops")
    public List<CropResponse> getCrops() {
        return catalogService.getAllCrops()
                .stream()
                .map(CropResponse::from)
                .toList();
    }
}