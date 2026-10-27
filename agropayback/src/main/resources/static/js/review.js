import {$, state, money, decimal, esc, icon} from './core.js';
import {chosenModel, niceOperation, niceCrop} from './catalog.js';

const displayAsset = (a, i) => chosenModel(a)?.name || chosenModel(a)?.modelName || (i === 0 ? 'Основная машина' : `Орудие № ${i}`);
const edit = (step, text = 'Изменить') => `<button type="button" class="review-edit" data-action="go-step" data-step="${step}">${esc(text)} ${icon('arrow')}</button>`;
const val = (v, unit = '') => (v === null || v === undefined || v === '') ? 'Не указано' : `${decimal(v)}${unit}`;

export function renderReview() {
    const root = $('#review-content');
    if (!root) return;
    const aRows = state.assets.map((a, i) => `<div class="review-entry"><div><b>${esc(displayAsset(a, i))}</b><small>${i === 0 ? 'Основная машина' : 'Дополнительное оборудование'} · ${a.purchased ? 'Покупаем' : 'Уже имеется'}</small></div><span>${money(a.purchasePrice)}<small>ТО: ${money(a.annualFixedCashExpenses)} в год · ${val(a.annualWorkingHours, ' ч/год')}</small></span></div>`).join('');
    const opRows = state.operations.map((o, i) => {
        const method = o.workload.method;
        const workload = o.workload;
        const q = method === 'AREA' ? `${val(workload.area?.hectares, ' га')}` : method === 'MASS' ? val(workload.mass?.tonnes, ' т') : method === 'TRIPS' ? val(workload.trips?.count, ' рейсов') : method === 'HOURS' ? val(workload.hours?.plannedHours, ' ч') : val(workload[method === 'GRAIN_HARVEST' ? 'grain' : method === 'FORAGE_HARVEST' ? 'forage' : 'row']?.hectares, ' га');
        const co = workload.area?.shiftCoefficient ?? workload.grain?.shiftCoefficient ?? workload.forage?.shiftCoefficient ?? workload.row?.shiftCoefficient;
        return `<div class="review-entry"><div><b>${esc(niceOperation(o.operationCode))}</b><small>${o.cropCode ? `Культура: ${esc(niceCrop(o.cropCode))} · ` : ''}Участвует: ${o.assetIds.map(id => {
            const j = state.assets.findIndex(a => a.assetId === id);
            return esc(j >= 0 ? displayAsset(state.assets[j], j) : 'Неизвестная машина')
        }).join(', ')}</small></div><span>${esc(q)}${co == null ? '' : `<small>Коэффициент k: ${esc(val(co))}</small>`}</span></div>`;
    }).join('') || '<p>Работы ещё не добавлены.</p>';
    const c = state.comparison;
    const investment = (Number(c.additionalInitialExpenses) || 0) + state.assets.reduce((s, a) => s + (a.purchased ? (Number(a.purchasePrice) || 0) : 0), 0);
    root.innerHTML = `<section class="review-card"><div class="review-card-header"><div><span class="eyebrow">ТЕХНИКА И ОБОРУДОВАНИЕ</span><h4>Что участвует в работе</h4></div>${edit(0)}</div>${aRows}</section>
  <section class="review-card"><div class="review-card-header"><div><span class="eyebrow">РАБОТЫ</span><h4>Что и сколько обрабатываем</h4></div>${edit(2)}</div>${opRows}</section>
  <section class="review-card"><div class="review-card-header"><div><span class="eyebrow">ЭКОНОМИКА</span><h4>Денежные условия</h4></div>${edit(3)}</div>
    <div class="review-metrics"><div><small>Новые вложения</small><strong>${money(investment)}</strong></div><div><small>Доходы без покупки</small><strong>${money(c.baselineAnnualRevenue)}</strong></div><div><small>Расходы без покупки</small><strong>${money(c.baselineAnnualCashExpenses)}</strong></div><div><small>Планируемая выручка после покупки</small><strong>${money(c.afterAnnualRevenue)}</strong></div><div><small>Прочие планируемые расходы</small><strong>${money(c.afterOtherAnnualCashExpenses)}</strong></div><div><small>Горизонт</small><strong>${val(c.chartHorizonYears, ' лет')}</strong></div></div>
    <p class="review-subtext">Планируемая выручка после покупки — прогноз пользователя, не гарантированная прибыль. Из неё калькулятор дополнительно вычтет денежные расходы выбранной техники: топливо, зарплату, обслуживание и ремонт. Амортизация в денежный поток повторно не включается.</p>
  </section>`;
}
