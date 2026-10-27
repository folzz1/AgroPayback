import {esc, state, catalog} from './core.js';
import {equipmentKind} from './catalog.js';
import {field} from './forms.js';

export function catalogCandidates(role) {
    const allowed = role === 'main' ? [state.mainKind === 'TRACTOR' ? 'TRACTOR' : 'SELF_PROPELLED'] : ['ATTACHMENT'];
    return catalog.filter(e => {
        if (!allowed.includes(e.equipmentKind)) return false;
        if (role === 'main') return true;
        const info = `${e.code || ''} ${e.name || e.modelName || ''} ${e.categoryCode || ''} ${e.categoryName || ''}`;
        const header = /HEADER|ЖАТК|АДАПТЕР|ПОДБОРЩИК/i.test(info);
        return state.mainKind === 'SELF_PROPELLED' ? header : !header;
    }).sort((a, b) => String(a.name || a.modelName || a.code).localeCompare(String(b.name || b.modelName || b.code), 'ru'));
}

export function itemMatches(model, search) {
    const normalize = s => String(s ?? '').toLocaleLowerCase('ru-RU').replace(/ё/g, 'е');
    return normalize([model.name, model.modelName, model.code, model.categoryName, model.manufacturerName].join(' ')).includes(normalize(search).trim());
}

export function modelLabel(model) {
    return model.name || model.modelName || model.title || 'Модель без названия';
}

export function renderCatalogPicker(asset, role) {
    const chosen = catalog.find(x => String(x.id) === String(asset.catalogEquipmentId));
    const title = chosen ? modelLabel(chosen) : (asset.catalogEquipmentId ? 'Модель загружается…' : 'Не выбрана — можно ввести характеристики вручную');
    return `<div class="field catalog-field"><label for="picker-${esc(asset.assetId)}">Поиск модели в каталоге</label>
      <div class="catalog-picker" data-asset-id="${esc(asset.assetId)}" data-role="${role}">
        <input id="picker-${esc(asset.assetId)}" class="catalog-search-input" type="search" autocomplete="off" data-action="catalog-search" data-key="${esc(asset.assetId)}" aria-haspopup="listbox" aria-expanded="false" placeholder="Название модели…" />
        <div class="catalog-picked" title="Выбранная модель">${esc(title)}</div>
        <div class="catalog-matches" role="listbox" hidden></div>
      </div><small>Показываем первые 5 совпадений. Поиск по названию модели.</small></div>`;
}

export function updateCatalogMatches(input) {
    const root = input.closest('.catalog-picker');
    if (!root) return;
    const list = root.querySelector('.catalog-matches');
    const query = input.value.trim();
    const matches = catalogCandidates(root.dataset.role).filter(m => itemMatches(m, query)).slice(0, 5);
    list.innerHTML = `<button type="button" data-action="choose-catalog" data-key="${esc(root.dataset.assetId)}" data-catalog-id="" role="option">Свои характеристики (без каталога)</button>` +
        (matches.length ? matches.map(m => `<button type="button" data-action="choose-catalog" data-key="${esc(root.dataset.assetId)}" data-catalog-id="${esc(m.id)}" role="option">${esc(modelLabel(m))}</button>`).join('') : '<div class="catalog-no-results">Совпадений нет. Попробуйте другое название.</div>');
    list.hidden = false;
    input.setAttribute('aria-expanded', 'true');
}

export function closeCatalogPickers() {
    document.querySelectorAll('.catalog-matches').forEach(el => el.hidden = true);
    document.querySelectorAll('.catalog-search-input').forEach(el => el.setAttribute('aria-expanded', 'false'));
}

export function catalogSearchKeys(event) {
    const root = event.target.closest('.catalog-picker');
    if (!root) return;
    const list = root.querySelector('.catalog-matches');
    if (event.key === 'Escape') {
        closeCatalogPickers();
        event.target.blur();
        return;
    }
    const buttons = [...list.querySelectorAll('button')];
    if (event.key === 'ArrowDown') {
        event.preventDefault();
        if (list.hidden) updateCatalogMatches(event.target); else buttons[1]?.focus();
    }
    if (event.key === 'Enter') {
        event.preventDefault();
        if (list.hidden) updateCatalogMatches(event.target);
        else (buttons[1] || buttons[0])?.click();
    }
}
