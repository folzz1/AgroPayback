import {
    fallbackMethods,
    fallbackOperations,
    esc,
    money,
    decimal,
    icon,
    state,
    catalog,
    operationTypes,
    crops,
    detailsById,
    loadingDetails,
    setCatalog,
    setOperationTypes,
    setCrops
} from './core.js';
import {renderAssets, renderAttachments, renderAssetFinances, renderOperations} from './forms.js';
import {updateSummary, flash, clearFlash} from './wizard.js';

export function chosenModel(asset) {
    return catalog.find(e => String(e.id) === String(asset.catalogEquipmentId));
}

export function equipmentDetails(asset) {
    return detailsById.get(String(asset.catalogEquipmentId));
}

export function detailEquipment(detail) {
    return detail?.equipment || detail?.model || detail;
}

export function equipmentName(detail) {
    const e = detailEquipment(detail);
    return e?.modelName || e?.name || 'Выбранная модель';
}

export function equipmentKind(detail) {
    return detailEquipment(detail)?.equipmentKind || '';
}

export function fieldValue(obj, ...names) {
    for (const name of names) {
        const value = obj?.[name];
        if (value !== null && value !== undefined && value !== '') return value;
    }
    return null;
}

export function priceFromOffer(detail) {
    const offers = Array.isArray(detail?.offers) ? detail.offers : [];
    const priced = offers.filter(o => {
        const currency = String(fieldValue(o, 'currency') || 'RUB').toUpperCase();
        const raw = fieldValue(o, 'price');
        return currency === 'RUB' && raw !== null && Number(raw) > 0 && Number.isFinite(Number(raw));
    });
    priced.sort((a, b) => Number(a.price) - Number(b.price));
    return priced[0] || null;
}

export function specFor(detail) {
    return detail?.attachmentSpec || detail?.tractorSpec || detail?.combineSpec || null;
}

export function catalogFacts(asset) {
    if (!asset.catalogEquipmentId) return '';
    if (loadingDetails.has(String(asset.catalogEquipmentId))) {
        return `<div class="notice" style="margin-top:15px">${icon('info')}<p>Загружаем характеристики модели из справочника…</p></div>`;
    }
    const d = equipmentDetails(asset);
    if (!d) return `<div class="notice" style="margin-top:15px">${icon('info')}<p>Модель выбрана, но подробные характеристики пока недоступны. Проверьте введённые параметры вручную.</p></div>`;
    const spec = specFor(d);
    const facts = [];
    const engine = fieldValue(spec, 'enginePowerHp');
    const minEngine = fieldValue(spec, 'minEnginePowerHp');
    const width = fieldValue(spec, 'workingWidthMeters', 'workingWidthM');
    const pto = fieldValue(spec, 'minPtoPowerHp');
    if (engine !== null) facts.push(`Мощность двигателя: ${decimal(engine)} л. с.`);
    if (minEngine !== null) facts.push(`Требуемая мощность двигателя: от ${decimal(minEngine)} л. с.`);
    if (width !== null) facts.push(`Рабочая ширина: ${decimal(width)} м`);
    if (pto !== null) facts.push(`Требуемая мощность ВОМ: от ${decimal(pto)} л. с.`);
    const offer = priceFromOffer(d);
    if (offer) facts.push(`Предложение продавца: ${money(offer.price)}`);
    return `<div class="notice" style="margin-top:15px">${icon('info')}<p><b>${esc(equipmentName(d))}</b><br>${facts.length ? facts.map(esc).join(' · ') + '<br>' : ''}Цена предложения может быть устаревшей. Срок службы, ТО, остаточная стоимость и годовые часы — ваши оценки, они не заполняются по умолчанию из каталога.</p></div>`;
}

export async function selectCatalogModel(assetId, catalogId) {
    const asset = state.assets.find(a => a.assetId === assetId);
    if (!asset) return;
    asset.catalogEquipmentId = catalogId;
    clearFlash();
    if (!catalogId) {
        renderAssets();
        renderAttachments();
        renderOperations();
        renderAssetFinances();
        return;
    }
    const cacheKey = String(catalogId);
    loadingDetails.add(cacheKey);
    renderAssets();
    try {
        let detail = detailsById.get(cacheKey);
        if (!detail) {
            const response = await fetch(`/api/equipment/${encodeURIComponent(cacheKey)}`);
            if (!response.ok) throw new Error(`HTTP ${response.status}`);
            detail = await response.json();
            detailsById.set(cacheKey, detail);
        }
        const current = state.assets.find(a => a.assetId === assetId);
        if (!current || String(current.catalogEquipmentId) !== cacheKey) return;
        const offer = priceFromOffer(detail);
        let appliedOffer = false;
        if (offer) {
            if (current.purchasePrice === null || current.purchasePrice === '' || current._autoPrice === current.purchasePrice) {
                current.purchasePrice = Number(offer.price);
                current._autoPrice = current.purchasePrice;
                appliedOffer = true;
            }
            if (Number(current.residualValue) > current.purchasePrice) {
                current.residualValue = 0;
            }
        }
        applyCatalogWidthToOperations(assetId, detail);
        renderOperations();
        renderAssetFinances();
        if (offer) {
            flash(appliedOffer
                ? `Для «${equipmentName(detail)}» подставлена цена предложения ${money(offer.price)}. Проверьте её актуальность.`
                : `Для «${equipmentName(detail)}» есть предложение ${money(offer.price)}, но сохранена уже введённая вами цена. При необходимости скорректируйте её вручную.`, 'info');
        } else {
            flash(`Модель «${equipmentName(detail)}» выбрана. Подтверждённой цены в рублях нет — стоимость покупки оставлена прежней.`, 'info');
        }
    } catch (err) {
        flash('Не удалось получить характеристики выбранной модели. Проверьте работу каталога или выберите ручной ввод.', 'error');
    } finally {
        loadingDetails.delete(cacheKey);
        renderAssets();
        renderAttachments();
        renderAssetFinances();
        updateSummary();
    }
}

export function applyCatalogWidthToOperations(assetId, detail) {
    const spec = detail?.attachmentSpec || detail?.combineSpec;
    const width = fieldValue(spec, 'workingWidthMeters', 'workingWidthM');
    if (width === null || !(Number(width) > 0)) return;
    for (const operation of state.operations) {
        if (!operation.assetIds.includes(assetId)) continue;
        const w = operation.workload;
        if (w.method === 'AREA' && operation.areaMode !== 'measured') {
            w.area.workingWidthMeters = Number(width);
        }
        if (w.method === 'GRAIN_HARVEST') w.grain.workingWidthMeters = Number(width);
        if (w.method === 'FORAGE_HARVEST') w.forage.workingWidthMeters = Number(width);
    }
}

export function niceOperation(code) {
    return operationTypes.find(o => o.code === code)?.name
        || fallbackOperations.find(o => o.code === code)?.name || code;
}

export function niceCrop(code) {
    return crops.find(c => c.code === code)?.name || code || 'без уточнения культуры';
}

export function optionsForCatalog(role) {
    const permitted = role === 'main'
        ? (state.mainKind === 'TRACTOR' ? ['TRACTOR'] : ['SELF_PROPELLED'])
        : ['ATTACHMENT'];
    const list = catalog.filter(e => {
        if (!permitted.includes(e.equipmentKind)) return false;
        if (role === 'main') return true;
        const info = `${e.code || ''} ${e.name || e.modelName || ''} ${e.categoryCode || ''} ${e.categoryName || ''}`;
        const header = /HEADER|ЖАТК|АДАПТЕР|ПОДБОРЩИК/i.test(info);
        return state.mainKind === 'SELF_PROPELLED' ? header : !header;
    });
    return [
        {value: '', label: 'Свои характеристики — без каталожной модели'},
        ...list.map(e => ({
            value: String(e.id),
            label: e.name || e.modelName || e.title || 'Модель без названия'
        }))
    ];
}

export function availableOperations() {
    const primary = state.assets[0] && equipmentDetails(state.assets[0]);
    const known = Array.isArray(primary?.capabilities) ? primary.capabilities.map(c => c.operationCode) : [];
    const attachedCodes = state.assets.slice(1).flatMap(a => {
        const d = equipmentDetails(a);
        return Array.isArray(d?.capabilities) ? d.capabilities.map(c => c.operationCode) : [];
    });
    return operationTypes.filter(o => {
        const harvest = ['GRAIN_HARVEST', 'FORAGE_HARVEST', 'ROW_HARVEST'].includes(methodFor(o.code));
        if (state.mainKind === 'SELF_PROPELLED') return harvest && (!primary || !known.length || known.includes(o.code));
        return !harvest || attachedCodes.includes(o.code);
    });
}

export function optionsForOperation(current) {
    let list = availableOperations();
    if (current && !list.some(o => o.code === current)) {
        const old = operationTypes.find(o => o.code === current) || fallbackOperations.find(o => o.code === current);
        if (old) list = [...list, old];
    }
    return list.map(o => ({value: o.code, label: (o.name || o.title || o.code)}));
}

export function optionsForCrop() {
    return [{value: '', label: 'Не указана'}, ...crops.map(c => ({
        value: c.code,
        label: (c.name || c.title || c.code)
    }))];
}

export function methodFor(code) {
    return operationTypes.find(e => e.code === code)?.calculationMethod || fallbackMethods[code] || 'AREA';
}

export async function loadCatalog() {
    const grab = async (url) => {
        const r = await fetch(url);
        if (!r.ok) throw new Error(`HTTP ${r.status}`);
        const d = await r.json();
        return Array.isArray(d) ? d : Array.isArray(d.items) ? d.items : Array.isArray(d.content) ? d.content : [];
    };
    const results = await Promise.allSettled([grab('/api/equipment'), grab('/api/operations'), grab('/api/crops')]);
    if (results[0].status === 'fulfilled') setCatalog(results[0].value);
    if (results[1].status === 'fulfilled' && results[1].value.length) setOperationTypes(results[1].value);
    if (results[2].status === 'fulfilled' && results[2].value.length) setCrops(results[2].value);
    const unavailable = results.map((r, i) => r.status === 'rejected' ? ['техника', 'операции', 'культуры'][i] : null).filter(Boolean);
    if (unavailable.length) flash(`Справочники временно недоступны (${unavailable.join(', ')}). Ручной ввод остаётся доступным; для расчёта потребуется работающий Spring Boot API.`, 'info');
    renderAssets();
    renderAttachments();
    renderOperations();
    renderAssetFinances();
}
