import {renderPaybackExplanation} from './guide.js';
import {$} from './core.js';
import {
    countFormat,
    esc,
    num,
    money,
    decimal,
    icon,
    state,
    currentStep,
    result,
    sending,
    setResult,
    setSending
} from './core.js';
import {niceOperation} from './catalog.js';
import {humanWarning} from './warnings.js';
import {explainApiError, validateWorkloads, validateSelectedEquipment} from './validation.js';
import {showStep, flash, clearFlash} from './wizard.js';
import {initCashflowChart} from './chart.js';

export function preparePayload() {
    if (!state.operations.length) throw new Error('Добавьте хотя бы одну работу на третьем шаге.');
    if (!state.assets[0]) throw new Error('Выберите основную машину на первом шаге.');
    const ids = new Set();
    const assets = state.assets.map(a => {
        if (!a.assetId || !String(a.assetId).trim()) throw new Error('У каждой машины должен быть идентификатор.');
        if (ids.has(a.assetId)) throw new Error('Идентификаторы машин должны быть уникальными.');
        ids.add(a.assetId);
        if (a.purchasePrice === null || a.purchasePrice === '' || Number(a.purchasePrice) < 0) throw new Error(`Укажите стоимость техники на шаге «Машина» или «Экономика».`);
        if (a.purchased && Number(a.purchasePrice) <= 0) throw new Error(`Для приобретаемой техники укажите цену больше нуля на шаге «Экономика».`);
        if (!a.usefulLifeYears || Number(a.usefulLifeYears) <= 0) throw new Error(`Укажите срок службы техники на шаге «Машина» или «Экономика».`);
        if (!a.annualWorkingHours || Number(a.annualWorkingHours) <= 0) throw new Error(`Укажите годовое количество рабочих часов техники на шаге «Экономика».`);
        return {
            assetId: a.assetId,
            purchasePrice: num(a.purchasePrice),
            residualValue: num(a.residualValue),
            usefulLifeYears: num(a.usefulLifeYears),
            annualFixedCashExpenses: num(a.annualFixedCashExpenses),
            annualWorkingHours: num(a.annualWorkingHours),
            catalogEquipmentId: a.catalogEquipmentId ? Number(a.catalogEquipmentId) : null
        };
    });
    validateSelectedEquipment();
    validateWorkloads();
    const opIds = new Set();
    const operations = state.operations.map(o => {
        if (!o.operationId || !String(o.operationId).trim()) throw new Error('У каждой операции должен быть идентификатор.');
        if (opIds.has(o.operationId)) throw new Error('Идентификаторы операций должны быть уникальными.');
        opIds.add(o.operationId);
        if (!o.assetIds.length) throw new Error(`Для работы «${niceOperation(o.operationCode)}» выберите хотя бы одну машину.`);
        if (o.assetIds.some(id => !ids.has(id))) throw new Error(`У работы «${niceOperation(o.operationCode)}» выбрана удалённая машина. Выберите её заново.`);
        const method = o.workload.method;
        const fieldName = ({
            AREA: 'area',
            MASS: 'mass',
            TRIPS: 'trips',
            HOURS: 'hours',
            GRAIN_HARVEST: 'grain',
            FORAGE_HARVEST: 'forage',
            ROW_HARVEST: 'row'
        })[method];
        if (!fieldName) throw new Error(`Неподдерживаемая формула: ${method}`);
        const data = {...(o.workload[fieldName] || {})};
        Object.keys(data).forEach(k => {
            if (data[k] !== null && data[k] !== undefined && data[k] !== '') data[k] = Number(data[k]); else data[k] = null;
        });
        return {
            operationId: o.operationId,
            operationCode: o.operationCode,
            assetIds: [...o.assetIds],
            cropCode: o.cropCode || null,
            workload: {method, [fieldName]: data},
            fuelLitersPerHour: num(o.fuelLitersPerHour),
            fuelPricePerLiter: num(o.fuelPricePerLiter),
            operatorCostPerHour: num(o.operatorCostPerHour),
            oilCostPerHour: num(o.oilCostPerHour),
            otherCashCostsPerHour: num(o.otherCashCostsPerHour),
            processedHectares: num(o.processedHectares),
            calendar: o.calendarEnabled ? {
                periodCode: o.calendar.periodCode,
                workingDays: num(o.calendar.workingDays),
                hoursPerDay: num(o.calendar.hoursPerDay)
            } : null
        };
    });
    const purchasedAssetIds = state.assets.filter(a => a.purchased).map(a => a.assetId);
    if (!purchasedAssetIds.length) throw new Error('Отметьте хотя бы одну приобретаемую машину для сравнения окупаемости.');
    const c = state.comparison;
    return {
        assets,
        operations,
        comparison: {
            purchasedAssetIds,
            additionalInitialExpenses: num(c.additionalInitialExpenses),
            baselineAnnualRevenue: num(c.baselineAnnualRevenue),
            baselineAnnualCashExpenses: num(c.baselineAnnualCashExpenses),
            afterAnnualRevenue: num(c.afterAnnualRevenue),
            afterOtherAnnualCashExpenses: num(c.afterOtherAnnualCashExpenses),
            chartHorizonYears: num(c.chartHorizonYears)
        }
    };
}

export function renderEmptyResults() {
    $('#results-content').className = 'empty-results';
    $('#results-content').innerHTML = `<div class="empty-results-symbol">${icon('chart')}</div><strong>Здесь будет ваша экономика</strong><p>Заполните данные и нажмите «Рассчитать окупаемость», чтобы увидеть расходы, срок возврата инвестиций и график.</p><button class="btn btn-primary" type="button" data-action="calculate">Рассчитать окупаемость ${icon('arrow')}</button>`;
}

export async function runCalculation() {
    if (sending) return;
    clearFlash();
    let payload;
    try {
        payload = preparePayload();
    } catch (error) {
        flash(error.message, 'error');
        $('#calculator').scrollIntoView({behavior: 'smooth'});
        return;
    }
    const btn = $('#calculate-button');
    setSending(true);
    btn.disabled = true;
    btn.innerHTML = 'Вычисляем…';
    $('#status-hint').textContent = 'Отправляем данные в расчётный API';
    try {
        const response = await fetch('/api/calculations', {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(payload)
        });
        let data;
        try {
            data = await response.json();
        } catch {
            throw new Error(`Сервер ответил кодом HTTP ${response.status}, но не вернул JSON.`);
        }
        if (!response.ok) throw new Error(explainApiError(data.message || data.error || `HTTP ${response.status}`));
        setResult(data);
        renderResults(data);
        showStep(5);
        $('#status-hint').textContent = 'Расчёт выполнен';
    } catch (error) {
        flash(error.message?.startsWith('Не удалось рассчитать') ? error.message : `Не удалось рассчитать: ${error.message}`, 'error');
        $('#status-hint').textContent = 'Проверьте введённые параметры';
        $('#calculator').scrollIntoView({behavior: 'smooth'});
    } finally {
        setSending(false);
        btn.disabled = false;
        showStep(currentStep, false);
    }
}

export function prettyUnit(unit) {
    return ({ha: 'га', t: 'т', trip: 'рейс'})[unit] || unit || 'ед.';
}

export function shortMoney(v) {
    const a = Math.abs(v);
    return (a >= 1e6 ? `${countFormat.format(v / 1e6)} млн` : a >= 1e3 ? `${countFormat.format(v / 1e3)} тыс` : countFormat.format(v));
}

export function renderResults(d) {
    const p = d.payback || {};
    const status = p.status || '—';
    const ok = status === 'PAID_BACK';
    const payoff = ok ? `${decimal(p.paybackYears)} года` : (status === 'NO_PAYBACK' ? 'Не окупается' : 'За пределами горизонта');
    const note = ok ? `${decimal(p.paybackMonths)} мес. · при постоянном годовом денежном потоке` : (status === 'NO_PAYBACK' ? 'Дополнительный денежный поток неположительный' : 'За заданный срок вложения не возвращаются');
    const rows = (d.operations || []).map(o => {
        const hourly = o.cost.costPerHour;
        const hourlyValue = hourly !== null && hourly !== undefined && Number.isFinite(Number(hourly))
            ? `${money(Number(hourly))} / ч`
            : '—';
        return `<tr><td>${esc(niceOperation(o.operationCode))}</td><td>${decimal(o.cost.annualHours)} ч</td><td>${money(o.cost.fullCost)}</td><td><strong>${hourlyValue}</strong></td><td>${money(o.cost.costPerUnit)} / ${esc(prettyUnit(o.cost.unit))}</td></tr>`;
    }).join('');
    const warns = [...(d.warnings || [])];
    const warnings = warns.length ? `<div class="warnings-area"><h4>${icon('alert')} На что обратить внимание</h4><ul>${warns.map(x => `<li>${esc(humanWarning(x))}</li>`).join('')}</ul></div>` : '';
    $('#results-content').className = 'result-surface';
    $('#results-content').innerHTML = `
      <div class="result-banner"><div><small>Простая окупаемость новых вложений</small><strong>${esc(payoff)}</strong><p>${esc(note)}</p></div><span class="result-label ${ok ? '' : 'negative'}">${ok ? 'Вложения возвращаются' : status === 'NO_PAYBACK' ? 'Отрицательный эффект' : 'Горизонт превышен'}</span></div>
      <div class="result-kpis"><div class="result-kpi"><small>Себестоимость работ</small><strong>${money(d.fullCost)}</strong><span>Переменные + доля годовых затрат</span></div><div class="result-kpi"><small>Все денежные расходы за год</small><strong>${money(d.fullAnnualCashCosts)}</strong><span>С учётом нераспределённых расходов</span></div><div class="result-kpi"><small>Дополнительный поток, ₽/год</small><strong>${money(p.annualNetCashFlow)}</strong><span>Без повторного вычета амортизации</span></div></div>
      ${renderPaybackExplanation(d, state.comparison)}
      <div class="chart-area"><h4>Как меняется денежный поток</h4><div id="cashflow-interactive" class="cashflow-interactive"></div><div class="chart-note"><span><i class="legend-dot"></i> Накопленный денежный поток</span><span>Нулевая линия — возврат вложений</span></div></div>
      <div class="result-table-wrap"><h4>Себестоимость по операциям</h4><div class="table-scroll"><table class="result-table"><thead><tr><th>Работа</th><th>Наработка</th><th>Полная себестоимость</th><th>Себестоимость часа</th><th>За единицу</th></tr></thead><tbody>${rows}</tbody></table></div><div class="notice" style="margin-top:15px">${icon('info')}<p>Всего годовых постоянных расходов: <b>${money(d.totalAnnualFixedCashCosts)}</b>. Годовая амортизация: <b>${money(d.totalAnnualDepreciation)}</b>. Нераспределённые расходы тоже учитываются в полной стоимости владения.</p></div></div>${warnings}`;
    initCashflowChart($('#cashflow-interactive'), p.cashFlowChart);
}
