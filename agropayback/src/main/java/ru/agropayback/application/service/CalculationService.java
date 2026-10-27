package ru.agropayback.application.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.agropayback.application.port.EquipmentCatalogPort;
import ru.agropayback.application.port.ReferenceCatalogPort;
import ru.agropayback.domain.calculation.AnnualCostCalculator;
import ru.agropayback.domain.model.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CalculationService {
    private final AnnualCostCalculator calculator = new AnnualCostCalculator();
    private final ReferenceCatalogPort references;
    private final EquipmentCatalogPort equipmentCatalog;

    public CalculationService(ReferenceCatalogPort references,
            EquipmentCatalogPort equipmentCatalog) {
        this.references = references;
        this.equipmentCatalog = equipmentCatalog;
    }

    @Transactional(readOnly = true)
    public AnnualCalculationResult calculate(AnnualCalculationInput input) {
        Objects.requireNonNull(input, "input");
        List<String> extraWarnings = validateAgainstCatalog(input);
        AnnualCalculationResult result = calculator.calculate(input);
        if (extraWarnings.isEmpty()) return result;
        List<String> warnings = new ArrayList<>(result.warnings());
        warnings.addAll(extraWarnings);
        return new AnnualCalculationResult(result.operations(), result.annualHoursByAsset(),
                result.totalOperationHours(), result.variableCashCosts(),
                result.allocatedFixedCashCosts(), result.allocatedDepreciation(),
                result.totalCashCosts(), result.fullCost(),
                result.totalAnnualFixedCashCosts(), result.totalAnnualDepreciation(),
                result.unallocatedFixedCashCosts(), result.unallocatedDepreciation(),
                result.fullAnnualCashCosts(), result.fullAnnualCost(),
                result.paybackResult(), warnings);
    }

    private List<String> validateAgainstCatalog(AnnualCalculationInput input) {
        Map<String, String> methods = references.findAllOperations().stream()
                .collect(Collectors.toMap(OperationType::code, OperationType::calculationMethod));
        Set<String> knownCrops = references.findAllCrops().stream()
                .map(Crop::code).collect(Collectors.toSet());
        Map<String, EquipmentDetails> selected = new HashMap<>();
        Map<String, AssetCostInput> assets = new HashMap<>();
        List<String> warnings = new ArrayList<>();
        for (AssetCostInput a : input.assets()) {
            assets.put(a.assetId(), a);
            if (a.catalogEquipmentId() != null) {
                EquipmentDetails details = equipmentCatalog.findById(a.catalogEquipmentId())
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Unknown catalog equipment ID: " + a.catalogEquipmentId()));
                selected.put(a.assetId(), details);
                if ("TRACTOR".equals(details.equipment().equipmentKind())
                        && details.tractorSpec() == null)
                    warnings.add("Нет технических характеристик трактора: " + a.assetId());
                if ("SELF_PROPELLED".equals(details.equipment().equipmentKind())
                        && details.combineSpec() == null)
                    warnings.add("Нет технических характеристик комбайна: " + a.assetId());
                if ("ATTACHMENT".equals(details.equipment().equipmentKind())
                        && details.attachmentSpec() == null)
                    warnings.add("Нет технических характеристик оборудования: " + a.assetId());
                if (details.offers().stream().anyMatch(o -> o.checkedAt() == null))
                    warnings.add("Цена в каталоге не подтверждена по дате: " + a.assetId()
                            + "; вручную указанная цена в расчёте имеет приоритет");
            } else {
                warnings.add("Техника " + a.assetId()
                        + " введена без каталожной модели: совместимость не подтверждена");
            }
        }
        for (AnnualOperationInput operation : input.operations()) {
            String expected = methods.get(operation.operationCode());
            if (expected == null)
                throw new IllegalArgumentException("Unknown operation code: " + operation.operationCode());
            String actual = calculationMethod(operation.annualWorkload());
            if (!expected.equals(actual))
                throw new IllegalArgumentException("Operation " + operation.operationCode()
                        + " requires method " + expected + ", but received " + actual);
            if (operation.cropCode() != null && !knownCrops.contains(operation.cropCode()))
                throw new IllegalArgumentException("Unknown crop code: " + operation.cropCode());
            List<EquipmentDetails> relevant = operation.assetIds().stream()
                    .map(selected::get).filter(Objects::nonNull).toList();
            List<EquipmentDetails> tractors = relevant.stream().filter(e ->
                    "TRACTOR".equals(e.equipment().equipmentKind())).toList();
            List<EquipmentDetails> attachments = relevant.stream().filter(e ->
                    "ATTACHMENT".equals(e.equipment().equipmentKind())).toList();
            List<EquipmentDetails> combines = relevant.stream().filter(e ->
                    "SELF_PROPELLED".equals(e.equipment().equipmentKind())).toList();
            if (tractors.size() > 1)
                warnings.add(operation.operationId() + ": несколько тракторов в агрегате — часы считаются для каждого");
            if (combines.size() > 1)
                warnings.add(operation.operationId() + ": несколько самоходных комбайнов — требуется проверка распределения объёма");

            // Only specialist equipment needs catalog operation support; a universal tractor
            // may lack explicit capability entries in a deliberately incomplete catalog.
            List<EquipmentDetails> specialists = new ArrayList<>();
            specialists.addAll(attachments);
            specialists.addAll(combines);
            if (specialists.isEmpty()) specialists.addAll(tractors);
            for (EquipmentDetails equipment : specialists) {
                if (equipment.capabilities().isEmpty()) {
                    warnings.add(operation.operationId() + ": нет проверенных операций для "
                            + equipment.equipment().modelName());
                    continue;
                }
                boolean supported = equipment.capabilities().stream().anyMatch(c ->
                        operation.operationCode().equals(c.operationCode()) &&
                                (operation.cropCode() == null || c.cropCode() == null
                                        || operation.cropCode().equals(c.cropCode())));
                if (!supported)
                    throw new IllegalArgumentException("Operation/crop not supported by catalog model: "
                            + equipment.equipment().modelName() + " / " + operation.operationCode()
                            + " / " + operation.cropCode());
                if (operation.cropCode() == null && equipment.capabilities().stream()
                        .anyMatch(c -> c.operationCode().equals(operation.operationCode())
                                && c.cropCode() != null))
                    warnings.add(operation.operationId()
                            + ": культура не указана — совместимость культуры проверена не полностью");
            }
            EquipmentDetails tractor = tractors.isEmpty() ? null : tractors.get(0);
            for (EquipmentDetails attachment : attachments) {
                EquipmentDetails.AttachmentSpec spec = attachment.attachmentSpec();
                if (spec == null) continue;
                if ("HEADER".equals(spec.mountType())) {
                    if (combines.isEmpty())
                        warnings.add(operation.operationId() + ": для жатки не указан проверяемый самоходный комбайн");
                    continue;
                }
                if (tractor == null) {
                    warnings.add(operation.operationId() + ": для орудия "
                            + attachment.equipment().modelName()
                            + " нет трактора со справочными характеристиками");
                    continue;
                }
                EquipmentDetails.TractorSpec tractorSpec = tractor.tractorSpec();
                if (tractorSpec == null) continue;
                checkMinimum(tractorSpec.enginePowerHp(), spec.minEnginePowerHp(),
                        "Insufficient engine power for " + attachment.equipment().modelName(),
                        warnings, operation.operationId());
                if (spec.minPtoPowerHp() != null) {
                    BigDecimal availableKw = tractorSpec.maxPtoPowerKw();
                    if (availableKw != null) {
                        BigDecimal availableHp = availableKw.multiply(new BigDecimal("1.3596216173"));
                        if (availableHp.compareTo(spec.minPtoPowerHp()) < 0)
                            throw new IllegalArgumentException("Insufficient PTO power for "
                                    + attachment.equipment().modelName());
                    } else {
                        warnings.add(operation.operationId() + ": мощность ВОМ неизвестна для "
                                + tractor.equipment().modelName());
                    }
                }
                if (spec.requiredPtoRpm() != null) {
                    if (tractorSpec.ptoRpm() == null || tractorSpec.ptoRpm().isEmpty()) {
                        warnings.add(operation.operationId() + ": частота ВОМ неизвестна для "
                                + tractor.equipment().modelName());
                    } else if (!tractorSpec.ptoRpm().contains(spec.requiredPtoRpm())) {
                        throw new IllegalArgumentException("Incompatible PTO RPM for "
                                + attachment.equipment().modelName());
                    }
                }
                // Traction class comparison is only safe with clear numerical single-class values.
                Object requiredClass = attachment.equipment().technicalSpecs() == null
                        ? null : attachment.equipment().technicalSpecs().get("required_tractor_class");
                if (requiredClass != null && tractorSpec.tractionClass() != null) {
                    try {
                        BigDecimal minimum = new BigDecimal(requiredClass.toString());
                        BigDecimal actualClass = new BigDecimal(tractorSpec.tractionClass());
                        if (actualClass.compareTo(minimum) < 0)
                            throw new IllegalArgumentException("Insufficient traction class for "
                                    + attachment.equipment().modelName());
                    } catch (NumberFormatException ignored) {
                        warnings.add(operation.operationId() + ": тяговый класс требует ручной проверки");
                    }
                }
                warnings.add(operation.operationId()
                        + ": сцепка и гидравлика не подтверждены полными параметрами каталога");
            }
        }
        return warnings;
    }

    private static void checkMinimum(BigDecimal actual, BigDecimal required,
            String message, List<String> warnings, String operationId) {
        if (required == null) return;
        if (actual == null) warnings.add(operationId + ": мощность двигателя неизвестна");
        else if (actual.compareTo(required) < 0) throw new IllegalArgumentException(message);
    }

    private static String calculationMethod(Workload workload) {
        return switch (workload) {
            case Workload.Area ignored -> "AREA";
            case Workload.Mass ignored -> "MASS";
            case Workload.Trips ignored -> "TRIPS";
            case Workload.Hours ignored -> "HOURS";
            case HarvestWorkload.Grain ignored -> "GRAIN_HARVEST";
            case HarvestWorkload.Forage ignored -> "FORAGE_HARVEST";
            case HarvestWorkload.Row ignored -> "ROW_HARVEST";
        };
    }
}
