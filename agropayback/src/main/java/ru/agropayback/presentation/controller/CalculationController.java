package ru.agropayback.presentation.controller;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import ru.agropayback.application.service.CalculationService;
import ru.agropayback.domain.model.AnnualCalculationInput;
import ru.agropayback.domain.model.AnnualCalculationResult;
import ru.agropayback.presentation.dto.request.CalculationRequest;
import ru.agropayback.presentation.dto.response.CalculationResponse;
import ru.agropayback.presentation.mapper.CalculationRequestMapper;

@RestController
@RequestMapping("/api/calculations")
public class CalculationController {

    private final CalculationService calculationService;
    private final CalculationRequestMapper requestMapper;

    public CalculationController(
            CalculationService calculationService,
            CalculationRequestMapper requestMapper
    ) {
        this.calculationService = calculationService;
        this.requestMapper = requestMapper;
    }

    @PostMapping
    public CalculationResponse calculate(
            @Valid @RequestBody CalculationRequest request
    ) {
        AnnualCalculationInput input =
                requestMapper.toDomain(request);

        AnnualCalculationResult result =
                calculationService.calculate(input);

        return CalculationResponse.from(result);
    }
}