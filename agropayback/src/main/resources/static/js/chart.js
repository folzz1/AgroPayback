import {esc, money, countFormat} from './core.js';

const WIDTH = 840;
const HEIGHT = 320;
const PAD = {left: 101, right: 28, top: 27, bottom: 49};
const INNER_W = WIDTH - PAD.left - PAD.right;
const INNER_H = HEIGHT - PAD.top - PAD.bottom;
const MIN_YEAR_WINDOW = 2;
const MIN_MONTH_WINDOW = 3;

const clamp = (value, min, max) => Math.min(Math.max(value, min), max);
const numberOrZero = value => Number.isFinite(Number(value)) ? Number(value) : 0;

export function monthlyPoints(yearly) {
    if (!yearly.length) return [];

    const points = [];
    for (let i = 0; i < yearly.length - 1; i++) {
        const previous = yearly[i];
        const next = yearly[i + 1];
        const from = numberOrZero(previous.value ?? previous.cumulativeCashFlow);
        const to = numberOrZero(next.value ?? next.cumulativeCashFlow);
        const firstMonth = Math.round(Number(previous.step ?? previous.year ?? i) * 12);
        const lastMonth = Math.round(Number(next.step ?? next.year ?? (i + 1)) * 12);
        const months = lastMonth - firstMonth;

        if (months <= 0) continue;
        for (let month = 0; month < months; month++) {
            points.push({
                step: firstMonth + month,
                value: Math.round((from + (to - from) * month / months) * 100) / 100,
                exact: month === 0
            });
        }
    }

    const last = yearly[yearly.length - 1];
    points.push({
        step: Math.round(Number(last.step ?? last.year ?? (yearly.length - 1)) * 12),
        value: numberOrZero(last.value ?? last.cumulativeCashFlow),
        exact: true
    });
    return points;
}

export function initCashflowChart(root, apiPoints) {
    if (!root) return;

    const yearly = Array.isArray(apiPoints)
        ? apiPoints
            .filter(point => Number.isFinite(Number(point.year)) && Number.isFinite(Number(point.cumulativeCashFlow)))
            .map(point => ({step: Number(point.year), value: Number(point.cumulativeCashFlow), exact: true}))
            .sort((a, b) => a.step - b.step)
        : [];

    if (!yearly.length) {
        root.innerHTML = '<p class="muted-line">Данных для построения графика нет.</p>';
        return;
    }

    const monthly = monthlyPoints(yearly);
    let mode = 'year';
    let windowLength = Math.min(yearly.length, 5);
    let start = 0;
    let pointerStart = null;
    let dragging = false;
    let activeIndex = null;

    const series = () => mode === 'year' ? yearly : monthly;
    const maxStart = () => Math.max(0, series().length - windowLength);
    const labelFor = point => mode === 'year' ? `Год ${point.step}` : `Месяц ${point.step}`;
    const periodForAxis = point => mode === 'year' ? `${point.step} г.` : `${point.step} мес.`;

    root.innerHTML = `
    <div class="cashflow-toolbar">
      <div class="cashflow-modes" role="group" aria-label="Детализация графика">
        <button type="button" data-chart-action="year" class="selected" aria-pressed="true">По годам</button>
        <button type="button" data-chart-action="month" aria-pressed="false">По месяцам</button>
      </div>
      <div class="cashflow-controls" role="group" aria-label="Масштаб и перемещение">
        <button type="button" data-chart-action="prev" aria-label="Предыдущие периоды">←</button>
        <button type="button" data-chart-action="next" aria-label="Следующие периоды">→</button>
        <button type="button" data-chart-action="zoom-in" aria-label="Приблизить">+</button>
        <button type="button" data-chart-action="zoom-out" aria-label="Отдалить">−</button>
        <button type="button" data-chart-action="reset" aria-label="Показать весь период">Весь период</button>
      </div>
    </div>
    <div class="cashflow-range" aria-live="polite"></div>
    <div class="chart-shell cashflow-plot">
      <svg class="cashflow-chart" viewBox="0 0 ${WIDTH} ${HEIGHT}"
           tabindex="0" role="group"
           aria-label="График накопленного денежного потока. Наведите указатель на точку, чтобы узнать сумму"></svg>
      <div class="cashflow-tooltip" hidden></div>
    </div>
    <p class="cashflow-guidance">Наведите курсор на точку графика, чтобы увидеть сумму. Перетаскивайте график для перемещения, используйте стрелки и кнопки масштаба.</p>
    <p class="cashflow-estimate" hidden>Месячные суммы — <b>условное равномерное распределение</b> между годовыми точками. Это не прогноз фактических поступлений по месяцам.</p>
  `;

    const plot = root.querySelector('.cashflow-plot');
    const svg = root.querySelector('.cashflow-chart');
    const tooltip = root.querySelector('.cashflow-tooltip');
    const rangeLabel = root.querySelector('.cashflow-range');
    const estimate = root.querySelector('.cashflow-estimate');
    const modeButtons = root.querySelectorAll('[data-chart-action="year"], [data-chart-action="month"]');
    const buttons = {};
    root.querySelectorAll('[data-chart-action]').forEach(button => {
        buttons[button.dataset.chartAction] = button;
    });

    function hideTooltip() {
        if (activeIndex !== null) {
            svg.querySelector(`.cashflow-dot[data-point-index="${activeIndex}"]`)?.classList.remove('is-active');
        }
        activeIndex = null;
        tooltip.hidden = true;
    }

    function showTooltip(index) {
        if (index === activeIndex && !tooltip.hidden) return;

        const point = series()[index];
        const dot = svg.querySelector(`.cashflow-dot[data-point-index="${index}"]`);
        if (!point || !dot) {
            hideTooltip();
            return;
        }

        hideTooltip();
        activeIndex = index;
        dot.classList.add('is-active');

        tooltip.innerHTML = `
      <span class="cashflow-tooltip-period">${esc(labelFor(point))}</span>
      <strong class="cashflow-tooltip-value">${esc(money(point.value))}</strong>
      <span class="cashflow-tooltip-kind">${mode === 'year' || point.exact ? 'Значение на конец периода' : 'Условная оценка'}</span>
    `;
        tooltip.hidden = false;

        const svgRect = svg.getBoundingClientRect();
        const plotRect = plot.getBoundingClientRect();
        const pointX = svgRect.left - plotRect.left + Number(dot.getAttribute('cx')) / WIDTH * svgRect.width;
        const pointY = svgRect.top - plotRect.top + Number(dot.getAttribute('cy')) / HEIGHT * svgRect.height;
        const tipWidth = tooltip.offsetWidth;
        const tipHeight = tooltip.offsetHeight;

        const left = clamp(pointX - tipWidth / 2, 8, Math.max(8, plot.clientWidth - tipWidth - 8));
        const above = pointY >= tipHeight + 22;
        const top = above ? pointY - tipHeight - 14 : pointY + 14;

        tooltip.style.left = `${left}px`;
        tooltip.style.top = `${clamp(top, 8, Math.max(8, plot.clientHeight - tipHeight - 8))}px`;
        tooltip.classList.toggle('is-below', !above);
    }

    function position(index, point, yMin, yMax, end) {
        return {
            x: PAD.left + (index - start) / Math.max(1, end - start) * INNER_W,
            y: PAD.top + (yMax - point.value) / (yMax - yMin) * INNER_H
        };
    }

    function draw() {
        hideTooltip();
        start = clamp(start, 0, maxStart());
        const end = Math.min(series().length - 1, start + windowLength - 1);
        const visible = series().slice(start, end + 1);
        if (!visible.length) return;

        const values = visible.map(point => point.value);
        const min = Math.min(0, ...values);
        const max = Math.max(0, ...values);
        const spread = Math.max(1, max - min);
        const yMin = min - spread * 0.09;
        const yMax = max + spread * 0.09;
        const coord = (localIndex, point) => position(start + localIndex, point, yMin, yMax, end);

        const grid = Array.from({length: 5}, (_, i) => {
            const value = yMin + (4 - i) / 4 * (yMax - yMin);
            const y = PAD.top + i * INNER_H / 4;
            const amount = Math.abs(value) >= 1e6
                ? `${countFormat.format(value / 1e6)} млн`
                : Math.abs(value) >= 1e3
                    ? `${countFormat.format(value / 1e3)} тыс`
                    : countFormat.format(value);
            return `<line x1="${PAD.left}" y1="${y}" x2="${WIDTH - PAD.right}" y2="${y}" stroke="#e1ece4" stroke-dasharray="4 6"/>
              <text class="cashflow-axis" x="${PAD.left - 12}" y="${y + 4}" text-anchor="end">${esc(amount)}</text>`;
        }).join('');

        const zeroY = PAD.top + yMax / (yMax - yMin) * INNER_H;
        const labelEvery = Math.max(1, Math.ceil(visible.length / 8));
        const labels = visible.map((point, i) => {
            if (i % labelEvery !== 0 && i !== visible.length - 1) return '';
            const {x} = coord(i, point);
            return `<text class="cashflow-axis" x="${x}" y="${HEIGHT - 18}" text-anchor="middle">${esc(periodForAxis(point))}</text>`;
        }).join('');

        const path = visible.map((point, i) => {
            const {x, y} = coord(i, point);
            return `${i === 0 ? 'M' : 'L'} ${x.toFixed(2)} ${y.toFixed(2)}`;
        }).join(' ');
        const first = coord(0, visible[0]);
        const last = coord(visible.length - 1, visible[visible.length - 1]);
        const area = `${path} L ${last.x} ${zeroY} L ${first.x} ${zeroY} Z`;

        const dots = visible.map((point, i) => {
            const {x, y} = coord(i, point);
            const index = start + i;
            const r = visible.length > 18 ? 3 : 4.5;
            return `<circle class="cashflow-dot" cx="${x}" cy="${y}" r="${r}" data-point-index="${index}"/>
              <circle class="cashflow-hit" cx="${x}" cy="${y}" r="9" data-point-index="${index}"
                      tabindex="0" role="button" aria-label="${esc(labelFor(point))}: ${esc(money(point.value))}"/>`;
        }).join('');

        svg.innerHTML = `
      <defs><linearGradient id="cashflow-v7-grad" x1="0" x2="0" y1="0" y2="1">
        <stop offset="0%" stop-color="#2fba58" stop-opacity=".16"/>
        <stop offset="100%" stop-color="#2fba58" stop-opacity=".01"/>
      </linearGradient></defs>
      ${grid}
      <line x1="${PAD.left}" y1="${zeroY}" x2="${WIDTH - PAD.right}" y2="${zeroY}" stroke="#8aaf92" stroke-width="1.4"/>
      ${labels}
      <path d="${area}" fill="url(#cashflow-v7-grad)" stroke="none"/>
      <path d="${path}" fill="none" stroke="#258f49" stroke-width="3" stroke-linejoin="round" stroke-linecap="round"/>
      ${dots}`;

        rangeLabel.textContent = `${mode === 'year' ? 'Годы' : 'Месяцы'}: ${series()[start].step}–${series()[end].step} · ${visible.length} ${mode === 'year' ? 'годовых' : 'месячных'} точек`;
        estimate.hidden = mode !== 'month';
        modeButtons.forEach(button => {
            const selected = button.dataset.chartAction === mode;
            button.classList.toggle('selected', selected);
            button.setAttribute('aria-pressed', String(selected));
        });
        buttons.prev.disabled = start <= 0;
        buttons.next.disabled = start >= maxStart();
        buttons['zoom-in'].disabled = windowLength <= (mode === 'year' ? MIN_YEAR_WINDOW : MIN_MONTH_WINDOW);
        buttons['zoom-out'].disabled = windowLength >= series().length;
    }

    function pan(direction) {
        start = clamp(start + direction * Math.max(1, Math.floor(windowLength / 2)), 0, maxStart());
        draw();
    }

    function zoom(direction, anchor = 0.5) {
        const minWindow = mode === 'year' ? MIN_YEAR_WINDOW : MIN_MONTH_WINDOW;
        const target = direction > 0
            ? Math.max(minWindow, Math.floor(windowLength * 0.7))
            : Math.min(series().length, Math.ceil(windowLength * 1.45));
        if (target === windowLength) return;

        const position = clamp(anchor, 0, 1);
        const center = start + position * (windowLength - 1);
        windowLength = target;
        start = clamp(Math.round(center - position * (target - 1)), 0, maxStart());
        draw();
    }

    function switchMode(next) {
        if (mode === next) return;
        const currentMonth = mode === 'year' ? series()[start].step * 12 : series()[start].step;
        mode = next;
        windowLength = Math.min(series().length, mode === 'year' ? 5 : 25);
        const firstStep = series()[0].step;
        start = clamp(mode === 'year' ? Math.round(currentMonth / 12 - firstStep) : Math.round(currentMonth - firstStep), 0, maxStart());
        draw();
    }

    root.addEventListener('click', event => {
        const action = event.target.closest('button[data-chart-action]')?.dataset.chartAction;
        if (!action) return;
        if (action === 'year' || action === 'month') switchMode(action);
        else if (action === 'prev') pan(-1);
        else if (action === 'next') pan(1);
        else if (action === 'zoom-in') zoom(1);
        else if (action === 'zoom-out') zoom(-1);
        else if (action === 'reset') {
            windowLength = series().length;
            start = 0;
            draw();
        }
    });

    svg.addEventListener('pointermove', event => {
        if (pointerStart) {
            if (Math.abs(event.clientX - pointerStart.x) > 7) {
                dragging = true;
                hideTooltip();
            }
            return;
        }
        const hit = event.target.closest('[data-point-index]');
        if (!hit || !svg.contains(hit)) {
            hideTooltip();
            return;
        }
        showTooltip(Number(hit.dataset.pointIndex));
    });

    svg.addEventListener('pointerdown', event => {
        if (event.button !== 0) return;
        pointerStart = {x: event.clientX, start};
        dragging = false;
        svg.setPointerCapture?.(event.pointerId);
    });

    svg.addEventListener('pointerup', event => {
        if (!pointerStart) return;
        if (dragging) {
            const dx = event.clientX - pointerStart.x;
            const stepWidth = svg.getBoundingClientRect().width * INNER_W / WIDTH / Math.max(1, windowLength - 1);
            let shift = Math.round(-dx / stepWidth);
            if (!shift && Math.abs(dx) > 7) shift = dx < 0 ? 1 : -1;
            start = clamp(pointerStart.start + shift, 0, maxStart());
            draw();
        } else {
            const hit = document.elementFromPoint(event.clientX, event.clientY)?.closest?.('[data-point-index]');
            if (hit && svg.contains(hit)) showTooltip(Number(hit.dataset.pointIndex));
            else hideTooltip();
        }
        pointerStart = null;
        dragging = false;
        if (svg.hasPointerCapture?.(event.pointerId)) svg.releasePointerCapture(event.pointerId);
    });

    svg.addEventListener('pointercancel', () => {
        pointerStart = null;
        dragging = false;
        hideTooltip();
    });
    svg.addEventListener('pointerleave', () => {
        if (!pointerStart) hideTooltip();
    });
    svg.addEventListener('focusin', event => {
        const hit = event.target.closest('[data-point-index]');
        if (hit && svg.contains(hit)) showTooltip(Number(hit.dataset.pointIndex));
    });
    svg.addEventListener('focusout', () => hideTooltip());
    svg.addEventListener('keydown', event => {
        if (event.key === 'ArrowLeft' || event.key === 'ArrowRight') {
            event.preventDefault();
            pan(event.key === 'ArrowLeft' ? -1 : 1);
        } else if (event.key === '+' || event.key === '=') {
            event.preventDefault();
            zoom(1);
        } else if (event.key === '-') {
            event.preventDefault();
            zoom(-1);
        }
    });
    svg.addEventListener('wheel', event => {
        if (event.deltaY === 0) return;
        event.preventDefault();
        const rect = svg.getBoundingClientRect();
        zoom(event.deltaY < 0 ? 1 : -1, clamp((event.clientX - rect.left) / rect.width, 0, 1));
    }, {passive: false});

    draw();
}
