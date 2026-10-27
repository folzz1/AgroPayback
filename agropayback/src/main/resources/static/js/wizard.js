import {$} from './core.js';
import {money, icon, state, currentStep, setCurrentStep} from './core.js';
import {validateWorkloads, validateSelectedEquipment} from './validation.js';
import {renderAssets, renderAttachments, renderAssetFinances, renderOperations, renderComparison} from './forms.js';
import {runCalculation} from './results.js';
import {renderReview} from './review.js';

export function updateSummary() {
    $('#summary-assets').textContent = state.assets.length;
    $('#summary-operations').textContent = state.operations.length;
    let sum = Number(state.comparison.additionalInitialExpenses) || 0;
    state.assets.filter(a => a.purchased).forEach(a => sum += Number(a.purchasePrice) || 0);
    $('#summary-investment').textContent = money(sum);
}

export const stepSections = ['equipment-section', 'attachments-section', 'operations-section', 'economics-section', 'review-section', 'results-section'];
const hints = [
    'Выберите трактор или комбайн',
    'Оборудование можно пропустить',
    'Добавьте одну или несколько работ',
    'Укажите доходы и расходы хозяйства',
    'Проверьте введённые параметры',
    'Результат расчёта'
];

export function showStep(step, scroll = true) {
    setCurrentStep(Math.max(0, Math.min(stepSections.length - 1, step)));
    stepSections.forEach((id, i) => document.getElementById(id).classList.toggle('is-active', i === currentStep));
    document.querySelectorAll('.step-item[data-step]').forEach(b => b.classList.toggle('active', Number(b.dataset.step) === currentStep));
    $('#wizard-progress').innerHTML = stepSections.map((id, i) => `<button type="button" data-action="go-step" data-step="${i}" class="${i === currentStep ? 'active' : i < currentStep ? 'done' : ''}" aria-label="Этап ${i + 1} из ${stepSections.length}"></button>`).join('');
    $('#wizard-step-label').textContent = `Шаг ${currentStep + 1} из ${stepSections.length}`;
    $('#wizard-back').disabled = currentStep === 0;
    $('#wizard-next').textContent = currentStep === 4 ? 'Рассчитать →' : currentStep === 5 ? 'Вернуться к обзору' : 'Продолжить →';
    const primary = $('#calculate-button');
    primary.dataset.action = currentStep === 4 ? 'calculate' : currentStep === 5 ? 'review-back' : 'next-step';
    primary.innerHTML = currentStep === 4 ? 'Рассчитать ' + icon('arrow') : currentStep === 5 ? 'Общий обзор' : 'Следующий шаг ' + icon('arrow');
    $('#status-hint').textContent = hints[currentStep];
    if (currentStep === 4) renderReview();
    if (scroll) $('#calculator').scrollIntoView({behavior: 'smooth', block: 'start'});
}

export function nextStep() {
    clearFlash();
    if (currentStep === 2) {
        if (!state.operations.length) {
            flash('Добавьте хотя бы одну работу, чтобы продолжить.', 'error');
            return;
        }
        try {
            validateSelectedEquipment();
            validateWorkloads();
        } catch (e) {
            flash(e.message, 'error');
            return;
        }
    }
    if (currentStep === 4) {
        runCalculation();
        return;
    }
    if (currentStep === 5) {
        showStep(4);
        return;
    }
    showStep(currentStep + 1);
}

export function renderAll() {
    renderAssets();
    renderAttachments();
    renderOperations();
    renderAssetFinances();
    renderComparison();
    updateSummary();
    showStep(currentStep, false);
}

export function flash(message, type = 'info') {
    const node = $('#global-message');
    node.hidden = false;
    node.className = `message ${type}`;
    node.textContent = message;
}

export function clearFlash() {
    const node = $('#global-message');
    node.hidden = true;
}

export function findItem(scope, key) {
    if (scope === 'comparison') return state.comparison;
    const arr = scope === 'asset' ? state.assets : state.operations;
    return arr.find(v => (scope === 'asset' ? v.assetId : v.operationId) === key);
}
