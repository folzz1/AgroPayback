import {workloadMethodHint} from './guide.js';
import {$} from './core.js';
import {esc, icon, state, INITIAL_SHIFT_COEFFICIENT} from './core.js';
import {chosenModel, catalogFacts, niceOperation, optionsForOperation, optionsForCrop} from './catalog.js';
import {updateSummary} from './wizard.js';
import {renderCatalogPicker} from './search.js';

export function field(scope, key, path, label, value, options = {}) {
    const id = `input-${scope}-${key || 'single'}-${path.replaceAll('.', '-')}`;
    const attrs = `data-scope="${esc(scope)}" ${key ? `data-key="${esc(key)}"` : ''} data-path="${esc(path)}"`;
    const hint = options.hint ? `<small>${esc(options.hint)}</small>` : '';
    const wide = options.wide ? ' wide' : '';
    if (options.options) {
        const opts = options.options.map(x => `<option value="${esc(x.value)}" ${String(x.value) === String(value ?? '') ? 'selected' : ''}>${esc(x.label)}</option>`).join('');
        return `<div class="field${wide}"><label for="${id}">${esc(label)}</label><select id="${id}" ${attrs}>${opts}</select>${hint}</div>`;
    }
    const required = options.required === false ? '' : 'required';
    const min = options.min === undefined ? 'min="0"' : `min="${esc(options.min)}"`;
    const type = options.type || 'number';
    const numberAttr = type === 'number' ? `step="any" ${min}` : '';
    const readonly = options.readonly ? 'readonly' : '';
    return `<div class="field${wide}"><label for="${id}">${esc(label)}</label><input id="${id}" type="${type}" ${attrs} value="${esc(value ?? '')}" ${required} ${readonly} ${numberAttr} placeholder="${esc(options.placeholder || '')}">${hint}</div>`;
}

export function getNested(obj, path) {
    return path.split('.').reduce((cur, part) => cur?.[part], obj);
}

export function setNested(obj, path, value) {
    const pieces = path.split('.');
    let cur = obj;
    for (const p of pieces.slice(0, -1)) {
        if (!cur[p]) cur[p] = {};
        cur = cur[p];
    }
    cur[pieces.at(-1)] = value;
}

export function defaultWorkload(method) {
    switch (method) {
        case 'MASS':
            return {method, mass: {tonnes: null, shiftTonnesPerHour: null}};
        case 'TRIPS':
            return {method, trips: {count: null, distanceKmPerTrip: null, speedKmHour: null, extraHoursPerTrip: 0}};
        case 'HOURS':
            return {method, hours: {plannedHours: null}};
        case 'GRAIN_HARVEST':
            return {
                method,
                grain: {
                    hectares: null,
                    workingWidthMeters: null,
                    speedKmHour: null,
                    shiftCoefficient: INITIAL_SHIFT_COEFFICIENT,
                    grainYieldTonnesPerHectare: null,
                    nonGrainToGrainRatio: null,
                    permittedTotalFlowKgPerSecond: null
                }
            };
        case 'FORAGE_HARVEST':
            return {
                method,
                forage: {
                    hectares: null,
                    workingWidthMeters: null,
                    speedKmHour: null,
                    shiftCoefficient: INITIAL_SHIFT_COEFFICIENT,
                    greenMassYieldTonnesPerHectare: null,
                    permittedMassTonnesPerHour: null
                }
            };
        case 'ROW_HARVEST':
            return {
                method,
                row: {
                    hectares: null,
                    rowCount: null,
                    rowSpacingMeters: null,
                    speedKmHour: null,
                    shiftCoefficient: INITIAL_SHIFT_COEFFICIENT,
                    cropYieldTonnesPerHectare: null,
                    permittedMassTonnesPerHour: null
                }
            };
        default:
            return {
                method: 'AREA',
                area: {
                    hectares: null,
                    workingWidthMeters: null,
                    speedKmHour: null,
                    shiftCoefficient: INITIAL_SHIFT_COEFFICIENT,
                    measuredHaHour: null
                }
            };
    }
}

export function renderAssets() {
    const main = state.assets[0];
    $('#assets-count').textContent = '1';
    $('#main-kind-picker').innerHTML = [
        ['TRACTOR', 'Трактор', 'Универсальная машина. Для вспашки, посева и других работ можно добавить орудия.'],
        ['SELF_PROPELLED', 'Самоходный комбайн', 'Специализированная уборочная машина. Жатка или адаптер — при необходимости.']
    ].map(([kind, title, desc]) => `<button type="button" class="kind-choice ${state.mainKind === kind ? 'selected' : ''}" data-action="main-kind" data-kind="${kind}" aria-pressed="${state.mainKind === kind}"><strong>${title}</strong><small>${desc}</small></button>`).join('');
    $('#assets-list').innerHTML = assetTechCard(main, 'main');
    updateSummary();
}

export function assetTechCard(a, role) {
    if (!a) return '';
    const isMain = role === 'main';
    const model = chosenModel(a);
    const typeText = isMain ? (state.mainKind === 'TRACTOR' ? 'Трактор' : 'Самоходный комбайн') : 'Навесное / прицепное оборудование';
    const title = model?.name || model?.modelName || (isMain ? 'Основная машина' : 'Дополнительное орудие');
    return `<article class="item-card"><header class="item-top"><div class="item-title"><span class="item-index">${isMain ? '01' : '+'}</span><div><h4>${esc(title)}</h4><small>${typeText}</small></div></div><div class="item-actions"><span class="pill">${isMain ? 'Машина' : 'Оборудование'}</span>${isMain ? '' : `<button type="button" class="icon-btn" data-action="remove-asset" data-key="${esc(a.assetId)}" aria-label="Удалить орудие">${icon('bin')}</button>`}</div></header>
      <div class="item-body">
        ${renderCatalogPicker(a, role)}
        ${catalogFacts(a)}
        <details class="asset-settings" open>
          <summary>Стоимость, срок службы и годовые расходы <span>Можно изменить сейчас или на шаге «Экономика»</span></summary>
          ${assetFinanceContent(a)}
        </details>
      </div>
    </article>`;
}

export function renderAttachments() {
    const attachments = state.assets.slice(1);
    $('#attachments-count').textContent = attachments.length;
    $('#attachments-help').textContent = state.mainKind === 'TRACTOR'
        ? 'Плуг, сеялку, опрыскиватель или прицепной комбайн добавьте сюда. Если работа не требует орудия или параметры вводятся вручную, этот этап можно пропустить.'
        : 'Самоходному комбайну отдельная жатка нужна не всегда — это зависит от комплектации и культуры. Если требуется сменный адаптер или жатка, добавьте его здесь. Иначе просто продолжайте.';
    $('#attachments-list').innerHTML = attachments.length
        ? attachments.map(a => assetTechCard(a, 'attachment')).join('')
        : '<div class="empty-step">Оборудование не добавлено. Это нормально: у самоходного комбайна часть оборудования может быть встроена, а некоторые работы выполняются без отдельного орудия.</div>';
    updateSummary();
}

export function assetFinanceContent(a) {
    return `<div class="asset-finance-form">
      <p class="finance-hint">Цена предложения подставляется из каталога, только если она известна. Это не гарантия актуальной цены. Срок службы, остаточная стоимость, доступные часы и ТО задаются вами.</p>
      <div class="toggle-row asset-owned"><label class="checkbox-row"><input type="checkbox" data-action="purchase-toggle" data-key="${esc(a.assetId)}" ${a.purchased ? 'checked' : ''}> Покупаем эту технику (иначе — уже имеется)</label></div>
      <div class="fields two-cols">
        ${field('asset', a.assetId, 'purchasePrice', 'Цена техники, ₽', a.purchasePrice, {
        min: 0,
        hint: 'Для имеющейся — оценочная стоимость для амортизации'
    })}
        ${field('asset', a.assetId, 'residualValue', 'Остаточная стоимость, ₽', a.residualValue)}
        ${field('asset', a.assetId, 'usefulLifeYears', 'Срок службы, лет', a.usefulLifeYears, {min: 1})}
        ${field('asset', a.assetId, 'annualWorkingHours', 'Доступные часы в год', a.annualWorkingHours, {min: .01})}
        ${field('asset', a.assetId, 'annualFixedCashExpenses', 'Годовые ТО, ремонт и хранение, ₽', a.annualFixedCashExpenses, {wide: true})}
      </div>
    </div>`;
}

export function renderAssetFinances() {
    $('#asset-finances').innerHTML = state.assets.map((a, i) => {
        const name = chosenModel(a)?.name || chosenModel(a)?.modelName || (i ? 'Орудие' : 'Основная машина');
        return `<article class="item-card"><header class="item-top"><div class="item-title"><span class="item-index">${String(i + 1).padStart(2, '0')}</span><div><h4>${esc(name)}</h4><small>${i === 0 ? 'Основная машина' : `Дополнительное оборудование № ${i}`}</small></div></div><span class="pill">${a.purchased ? 'Покупаем' : 'Уже есть'}</span></header><div class="item-body">${assetFinanceContent(a)}</div></article>`;
    }).join('');
}

export function renderOperationFinances() {
    $('#operation-finances').innerHTML = state.operations.map((o, i) => `<article class="item-card"><header class="item-top"><div class="item-title"><span class="item-index">${String(i + 1).padStart(2, '0')}</span><div><h4>${esc(niceOperation(o.operationCode))}</h4><small>Расходы по выбранной работе</small></div></div></header><div class="item-body"><div class="fields three-cols">
      ${field('operation', o.operationId, 'fuelLitersPerHour', 'Топливо, л/экспл. ч', o.fuelLitersPerHour)}
      ${field('operation', o.operationId, 'fuelPricePerLiter', 'Топливо, ₽/л', o.fuelPricePerLiter)}
      ${field('operation', o.operationId, 'operatorCostPerHour', 'Оператор, ₽/ч', o.operatorCostPerHour)}
      ${field('operation', o.operationId, 'oilCostPerHour', 'Масла, ₽/ч', o.oilCostPerHour)}
      ${field('operation', o.operationId, 'otherCashCostsPerHour', 'Прочие, ₽/ч', o.otherCashCostsPerHour)}
      ${!['AREA', 'GRAIN_HARVEST', 'FORAGE_HARVEST', 'ROW_HARVEST'].includes(o.workload.method) ? field('operation', o.operationId, 'processedHectares', 'Дополнительная площадь, га', o.processedHectares, {required: false}) : ''}
      </div></div></article>`).join('');
}


export const workloadDisplay = {
    AREA: 'По площади',
    MASS: 'По массе',
    TRIPS: 'По рейсам',
    HOURS: 'По часам',
    GRAIN_HARVEST: 'Зерноуборка',
    FORAGE_HARVEST: 'Кормоуборка',
    ROW_HARVEST: 'Рядковая уборка'
};
const SHIFT_HINT = 'Оценка 0,75 = примерно 45 минут полезной работы за 60 минут смены. Это не норматив. Измените по условиям вашей техники; при фактической выработке k не нужен.';

function shiftHelp() {
    return `<details class="shift-help"><summary>Что означает коэффициент k и почему стоит 0,75?</summary><p><strong>k — доля смены, в которую машина реально обрабатывает поле.</strong> Повороты, подготовка, заправка и обычные паузы уменьшают производительность. При k = 0,75 из одного часа около 45 минут приходится на основную работу. Например, при ширине 3 м и скорости 8 км/ч: 2,4 га/ч без пауз → 1,8 га/ч с k = 0,75.</p><p><strong>0,75 — лишь начальная оценка, не универсальная норма.</strong> Можно изменить по опыту хозяйства. Если знаете фактические га/ч за смену, переключитесь на «Известная выработка» — умножать её на k повторно нельзя.</p></details>`;
}

export function renderWorkload(o) {
    const k = o.operationId;
    const w = o.workload;
    const fs = (path, label, opts = {}) => field('operation', k, 'workload.' + path, label, getNested(w, path), opts);
    let content = '';
    switch (w.method) {
        case 'AREA': {
            const measured = o.areaMode === 'measured';
            content = `<div class="unit-pick"><button type="button" class="${!measured ? 'selected' : ''}" data-action="area-mode" data-key="${esc(k)}" data-mode="geometry">Ширина и скорость</button><button type="button" class="${measured ? 'selected' : ''}" data-action="area-mode" data-key="${esc(k)}" data-mode="measured">Известная выработка</button></div>
          <div class="fields three-cols">${fs('area.hectares', 'Площадь, га')}${measured ? fs('area.measuredHaHour', 'Выработка, га/ч', {min: .01}) : `${fs('area.workingWidthMeters', 'Рабочая ширина, м', {min: .01})}${fs('area.speedKmHour', 'Скорость, км/ч', {min: .01})}${fs('area.shiftCoefficient', 'Доля полезного времени k (0–1)', {
                min: .01,
                hint: SHIFT_HINT
            })}`}</div>`;
            break;
        }
        case 'MASS':
            content = `<div class="fields two-cols">${fs('mass.tonnes', 'Объём, т')}${fs('mass.shiftTonnesPerHour', 'Выработка, т/ч', {min: .01})}</div>`;
            break;
        case 'TRIPS':
            content = `<div class="fields two-cols">${fs('trips.count', 'Число рейсов')}${fs('trips.distanceKmPerTrip', 'Полный путь за рейс, км')}${fs('trips.speedKmHour', 'Средняя скорость, км/ч', {min: .01})}${fs('trips.extraHoursPerTrip', 'Погрузка и разгрузка, ч/рейс')}</div>`;
            break;
        case 'HOURS':
            content = `<div class="fields two-cols">${fs('hours.plannedHours', 'Планируемое время, ч')}</div>`;
            break;
        case 'GRAIN_HARVEST':
            content = `<div class="fields three-cols">${fs('grain.hectares', 'Площадь, га')}${fs('grain.workingWidthMeters', 'Ширина жатки, м', {min: .01})}${fs('grain.speedKmHour', 'Скорость, км/ч', {min: .01})}${fs('grain.shiftCoefficient', 'Доля полезного времени k', {
                required: false,
                min: .01,
                hint: SHIFT_HINT
            })}${fs('grain.grainYieldTonnesPerHectare', 'Урожайность, т/га', {required: false})}${fs('grain.nonGrainToGrainRatio', 'Незерновая масса / зерно', {required: false})}${fs('grain.permittedTotalFlowKgPerSecond', 'Допустимая подача, кг/с', {
                required: false,
                wide: true,
                hint: 'Только подтверждённая допустимая общая подача массы'
            })}</div>`;
            break;
        case 'FORAGE_HARVEST':
            content = `<div class="fields three-cols">${fs('forage.hectares', 'Площадь, га')}${fs('forage.workingWidthMeters', 'Рабочая ширина, м', {min: .01})}${fs('forage.speedKmHour', 'Скорость, км/ч', {min: .01})}${fs('forage.shiftCoefficient', 'Доля полезного времени k', {
                required: false,
                min: .01,
                hint: SHIFT_HINT
            })}${fs('forage.greenMassYieldTonnesPerHectare', 'Зелёная масса, т/га', {required: false})}${fs('forage.permittedMassTonnesPerHour', 'Допустимая масса, т/ч', {required: false})}</div>`;
            break;
        case 'ROW_HARVEST':
            content = `<div class="fields three-cols">${fs('row.hectares', 'Площадь, га')}${fs('row.rowCount', 'Число рядов', {min: 1})}${fs('row.rowSpacingMeters', 'Междурядье, м', {min: .01})}${fs('row.speedKmHour', 'Скорость, км/ч', {min: .01})}${fs('row.shiftCoefficient', 'Доля полезного времени k', {
                required: false,
                min: .01,
                hint: SHIFT_HINT
            })}${fs('row.cropYieldTonnesPerHectare', 'Подаваемая масса, т/га', {required: false})}${fs('row.permittedMassTonnesPerHour', 'Допустимая масса, т/ч', {required: false})}</div>`;
            break;
        default:
            content = `<p class="muted-line">Метод ${esc(w.method)} пока не поддерживается интерфейсом.</p>`;
    }
    if (['GRAIN_HARVEST', 'FORAGE_HARVEST', 'ROW_HARVEST'].includes(w.method)
        || (w.method === 'AREA' && o.areaMode !== 'measured')) content += shiftHelp();
    return content;
}

export function renderOperations() {
    $('#operations-count').textContent = state.operations.length;
    const primary = state.assets[0];
    $('#operations-list').innerHTML = state.operations.length ? state.operations.map((o, i) => {
        const key = o.operationId;
        const attached = state.assets.slice(1);
        return `<article class="item-card"><header class="item-top"><div class="item-title"><span class="item-index">${String(i + 1).padStart(2, '0')}</span><div><h4>${esc(niceOperation(o.operationCode))}</h4><small>${esc(workloadDisplay[o.workload.method] || o.workload.method)}</small></div></div><button type="button" class="icon-btn" data-action="remove-operation" data-key="${esc(key)}" aria-label="Удалить работу">${icon('bin')}</button></header>
      <div class="item-body"><div class="fields two-cols">
        ${field('operation', key, 'operationCode', 'Что будем делать', o.operationCode, {options: optionsForOperation(o.operationCode)})}
        ${field('operation', key, 'cropCode', 'Культура (если нужна)', o.cropCode, {options: optionsForCrop()})}
      </div>
      <div class="subheading">Какая техника участвует</div>
      <div class="assigned-list"><span class="pill">✓ ${esc(chosenModel(primary)?.name || chosenModel(primary)?.modelName || (state.mainKind === 'TRACTOR' ? 'Трактор' : 'Комбайн'))}</span>
      ${attached.length ? attached.map(a => `<label class="checkbox-row"><input type="checkbox" data-action="assigned-asset" data-key="${esc(key)}" data-asset="${esc(a.assetId)}" ${o.assetIds.includes(a.assetId) ? 'checked' : ''}> ${esc(chosenModel(a)?.name || chosenModel(a)?.modelName || a.assetId)}</label>`).join('') : '<span class="muted-line">Без дополнительного оборудования</span>'}</div>
      <div class="subheading">Объём и производительность</div>
      ${renderWorkload(o)}
      <div class="notice calculation-hint">${icon('info')}<p><b>Откуда берётся время:</b> ${esc(workloadMethodHint(o.workload.method))}</p></div>
      <div class="toggle-row"><label class="checkbox-row"><input type="checkbox" data-action="calendar-toggle" data-key="${esc(key)}" ${o.calendarEnabled ? 'checked' : ''}> Учитывать сезонный лимит</label><span class="muted-line">Рабочие дни × часы</span></div>
      ${o.calendarEnabled ? `<div class="fields three-cols" style="margin-top:14px">${field('operation', key, 'calendar.periodCode', 'Название сезона', o.calendar.periodCode, {type: 'text'})}${field('operation', key, 'calendar.workingDays', 'Рабочих дней', o.calendar.workingDays, {min: 1})}${field('operation', key, 'calendar.hoursPerDay', 'Часов в день', o.calendar.hoursPerDay, {min: .01})}</div>` : ''}
      </div></article>`;
    }).join('') : '<div class="empty-step">Работ ещё нет. Выберите «Добавить операцию», укажите действие и объём. Можно добавить несколько операций для одной машины.</div>';
    renderOperationFinances();
    updateSummary();
}

export function renderComparison() {
    const fields = (pairs) => pairs.map(([path, label, options]) => field('comparison', null, path, label, state.comparison[path], options || {})).join('');
    $('#comparison-before').innerHTML = fields([
        ['baselineAnnualRevenue', 'Текущая годовая выручка, ₽'],
        ['baselineAnnualCashExpenses', 'Денежные расходы, ₽']
    ]);
    $('#comparison-after').innerHTML = fields([
        ['afterAnnualRevenue', 'Планируемая годовая выручка, ₽', {hint: 'Ваш прогноз выручки после покупки. Не гарантируется и должен относиться к тому же объёму работ и периоду, что сценарий без покупки.'}],
        ['afterOtherAnnualCashExpenses', 'Прочие планируемые расходы, ₽', {hint: 'Только расходы, не включённые в себестоимость выбранной техники и работ.'}]
    ]);
    $('#comparison-extra').innerHTML = fields([
        ['additionalInitialExpenses', 'Доставка и запуск, ₽'],
        ['chartHorizonYears', 'Горизонт расчёта, лет', {min: 1}]
    ]);
}
