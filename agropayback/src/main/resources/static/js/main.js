import {$} from './core.js';
import {renderMethodGuide} from './guide.js';
import {
    baseline,
    blankState,
    state,
    currentStep,
    catalog,
    crops,
    setState,
    setCurrentStep,
    setResult,
    setAssetSequence,
    setOperationSequence,
    nextAssetId,
    nextOperationId
} from './core.js';
import {
    equipmentDetails,
    selectCatalogModel,
    applyCatalogWidthToOperations,
    availableOperations,
    methodFor,
    loadCatalog
} from './catalog.js';
import {
    setNested,
    defaultWorkload,
    renderAssets,
    renderAttachments,
    renderAssetFinances,
    renderOperations
} from './forms.js';
import {updateSummary, showStep, nextStep, renderAll, flash, clearFlash, findItem} from './wizard.js';
import {renderEmptyResults, runCalculation} from './results.js';
import {updateCatalogMatches, closeCatalogPickers, catalogSearchKeys} from './search.js';

document.addEventListener('input', e => {
    const el = e.target;
    if (el.dataset.action === 'catalog-search') {
        updateCatalogMatches(el);
        return;
    }
    if (!el.dataset.scope || el.tagName === 'SELECT') return;
    const {scope, key, path} = el.dataset;
    const obj = findItem(scope, key);
    if (!obj) return;
    let val = el.value;
    if (el.type === 'number') val = val === '' ? null : Number(val);
    if (path === 'assetId' && scope === 'asset') {
        const old = obj.assetId;
        if (old !== val) {
            state.operations.forEach(op => {
                op.assetIds = op.assetIds.map(id => id === old ? val : id)
            });
        }
    }
    setNested(obj, path, val);
    updateSummary();
});
document.addEventListener('focusout', e => {
    const el = e.target;
    if (el?.dataset?.scope !== 'asset' || el.dataset.path === 'catalogEquipmentId') return;
    const inEarly = !!el.closest('#assets-list, #attachments-list');
    if (inEarly) renderAssetFinances();
    else {
        renderAssets();
        renderAttachments();
    }
});
document.addEventListener('change', e => {
    const el = e.target;
    const action = el.dataset.action;
    if (action) {
        const key = el.dataset.key;
        if (action === 'purchase-toggle') {
            const a = state.assets.find(v => v.assetId === key);
            if (a) a.purchased = el.checked;
            renderAssetFinances();
            renderAssets();
            renderAttachments();
            updateSummary();
            return;
        }
        if (action === 'assigned-asset') {
            const o = state.operations.find(v => v.operationId === key);
            if (!o) return;
            const a = el.dataset.asset;
            o.assetIds = el.checked ? [...new Set([...o.assetIds, a])] : o.assetIds.filter(id => id !== a);
            if (el.checked) {
                const asset = state.assets.find(x => x.assetId === a);
                const d = asset && equipmentDetails(asset);
                if (d) {
                    applyCatalogWidthToOperations(a, d);
                    renderOperations();
                }
            }
            return;
        }
        if (action === 'calendar-toggle') {
            const o = state.operations.find(v => v.operationId === key);
            if (o) {
                o.calendarEnabled = el.checked;
                renderOperations();
            }
            return;
        }
    }
    if (!el.dataset.scope) return;
    const {scope, key, path} = el.dataset;
    const obj = findItem(scope, key);
    if (!obj) return;
    setNested(obj, path, el.type === 'number' ? (el.value === '' ? null : Number(el.value)) : el.value);
    if (scope === 'asset' && path === 'catalogEquipmentId') {
        void selectCatalogModel(key, obj.catalogEquipmentId);
        return;
    }
    if (scope === 'operation' && path === 'operationCode') {
        const method = methodFor(obj.operationCode);
        obj.workload = defaultWorkload(method);
        obj.areaMode = 'geometry';
        obj.cropCode = '';
        for (const assetId of obj.assetIds) {
            const asset = state.assets.find(x => x.assetId === assetId);
            const d = asset && equipmentDetails(asset);
            if (d) applyCatalogWidthToOperations(assetId, d);
        }
        renderOperations();
    }
    updateSummary();
});
document.addEventListener('click', e => {
    const btn = e.target.closest('button');
    if (!btn) return;
    const action = btn.dataset.action, key = btn.dataset.key;
    if (action === 'main-kind') {
        const kind = btn.dataset.kind;
        if (kind === state.mainKind) return;
        if ((state.assets.length > 1 || state.operations.length > 0) && !confirm('При смене типа основной машины дополнительное оборудование и виды работ будут очищены. Продолжить?')) return;
        state.mainKind = kind;
        const main = state.assets[0];
        main.catalogEquipmentId = '';
        state.assets = [main];
        state.operations = [];
        setResult(null);
        renderAll();
        renderEmptyResults();
        clearFlash();
    } else if (action === 'choose-catalog') {
        void selectCatalogModel(key, btn.dataset.catalogId || '');
    } else if (action === 'remove-asset') {
        if (key === state.assets[0]?.assetId) return;
        state.assets = state.assets.filter(a => a.assetId !== key);
        state.operations.forEach(o => o.assetIds = o.assetIds.filter(a => a !== key));
        renderAttachments();
        renderAssetFinances();
        renderOperations();
        clearFlash();
    } else if (action === 'remove-operation') {
        state.operations = state.operations.filter(o => o.operationId !== key);
        renderOperations();
        clearFlash();
    } else if (action === 'area-mode') {
        const o = state.operations.find(v => v.operationId === key);
        if (!o) return;
        o.areaMode = btn.dataset.mode;
        if (o.areaMode === 'measured') {
            o.workload.area.workingWidthMeters = null;
            o.workload.area.speedKmHour = null;
            o.workload.area.shiftCoefficient = null;
            o.workload.area.measuredHaHour = null;
        } else {
            o.workload.area.measuredHaHour = null;
            o.workload.area.workingWidthMeters = null;
            o.workload.area.speedKmHour = null;
            o.workload.area.shiftCoefficient = 0.75;
            for (const assetId of o.assetIds) {
                const asset = state.assets.find(x => x.assetId === assetId);
                const d = asset && equipmentDetails(asset);
                if (d) applyCatalogWidthToOperations(assetId, d);
            }
        }
        renderOperations();
    } else if (action === 'calculate') runCalculation();
    else if (action === 'next-step') nextStep();
    else if (action === 'review-back') showStep(4);
    else if (action === 'go-step') showStep(Number(btn.dataset.step));
});

document.addEventListener('focusin', e => {
    if (e.target?.dataset?.action === 'catalog-search') updateCatalogMatches(e.target);
});
document.addEventListener('keydown', e => {
    if (e.target?.dataset?.action === 'catalog-search') catalogSearchKeys(e);
});
document.addEventListener('pointerdown', e => {
    if (!e.target.closest('.catalog-picker')) closeCatalogPickers();
});
document.querySelectorAll('.step-item[data-step]').forEach(btn => {
    btn.addEventListener('click', () => showStep(Number(btn.dataset.step)));
});
$('#wizard-back').addEventListener('click', () => showStep(currentStep - 1));
$('#wizard-next').addEventListener('click', nextStep);
$('#skip-attachments').addEventListener('click', () => showStep(2));
$('#add-asset').addEventListener('click', () => {
    const id = nextAssetId();
    state.assets.push({
        assetId: id,
        purchasePrice: null,
        residualValue: 0,
        usefulLifeYears: null,
        annualFixedCashExpenses: 0,
        annualWorkingHours: null,
        catalogEquipmentId: '',
        purchased: true
    });
    renderAttachments();
    renderAssetFinances();
    renderOperations();
    clearFlash();
    $('#attachments-list').lastElementChild?.scrollIntoView({behavior: 'smooth', block: 'center'});
});
$('#add-operation').addEventListener('click', () => {
    const id = nextOperationId();
    const available = availableOperations();
    const attachedSupported = state.assets.slice(1).flatMap(a => {
        const d = equipmentDetails(a);
        return Array.isArray(d?.capabilities) ? d.capabilities.map(c => c.operationCode) : [];
    });
    const code = (state.mainKind === 'SELF_PROPELLED'
        ? (available.find(o => o.code === 'GRAIN_HARVEST') || available[0])
        : (available.find(o => attachedSupported.includes(o.code))
            || (state.assets.length > 1 && available.find(o => o.code === 'PLOW'))
            || available.find(o => o.code === 'PTO_WORK') || available[0]))?.code;
    if (!code) {
        flash('В справочнике нет подходящих работ для выбранной машины. Попробуйте выбрать другую модель.', 'error');
        return;
    }
    const method = methodFor(code);
    const matchingAttachments = state.assets.slice(1).filter(a => {
        const d = equipmentDetails(a);
        return Array.isArray(d?.capabilities) && d.capabilities.some(c => c.operationCode === code);
    });
    const selected = matchingAttachments.length ? matchingAttachments.slice(0, 1) : [...(state.assets.length === 2 && !equipmentDetails(state.assets[1]) ? [state.assets[1]] : [])];
    const cropCandidates = [state.assets[0], ...selected].flatMap(a => {
        const d = equipmentDetails(a);
        return Array.isArray(d?.capabilities) ? d.capabilities.filter(c => c.operationCode === code && c.cropCode).map(c => c.cropCode) : [];
    });
    const suggestedCrop = cropCandidates.find(c => crops.some(v => v.code === c)) || '';
    state.operations.push({
        operationId: id,
        operationCode: code,
        assetIds: [state.assets[0].assetId, ...selected.map(a => a.assetId)],
        cropCode: suggestedCrop,
        calendarEnabled: false,
        calendar: {periodCode: 'Сезон', workingDays: 30, hoursPerDay: 8},
        workload: defaultWorkload(method),
        areaMode: 'geometry',
        fuelLitersPerHour: 0,
        fuelPricePerLiter: 0,
        operatorCostPerHour: 0,
        oilCostPerHour: 0,
        otherCashCostsPerHour: 0,
        processedHectares: null
    });
    for (const a of selected) {
        const d = equipmentDetails(a);
        if (d) applyCatalogWidthToOperations(a.assetId, d);
    }
    renderOperations();
    clearFlash();
    $('#operations-list').lastElementChild?.scrollIntoView({behavior: 'smooth', block: 'center'});
});
$('#load-demo').addEventListener('click', () => {
    setState(baseline());
    setAssetSequence(4);
    setOperationSequence(3);
    setResult(null);
    setCurrentStep(0);
    renderAll();
    clearFlash();
    renderEmptyResults();
    $('#calculator').scrollIntoView({behavior: 'smooth'});
});
$('#reset-calculation').addEventListener('click', () => {
    if (!confirm('Очистить выбранную технику, работы, денежные параметры и результаты?')) return;
    setState(blankState());
    setAssetSequence(2);
    setOperationSequence(1);
    setResult(null);
    setCurrentStep(0);
    renderAll();
    clearFlash();
    renderEmptyResults();
    $('#calculator').scrollIntoView({behavior: 'smooth'});
});

renderAll();
renderMethodGuide();
loadCatalog();
