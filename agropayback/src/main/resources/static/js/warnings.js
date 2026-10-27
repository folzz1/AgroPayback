import {state, catalog} from './core.js';
import {niceOperation} from './catalog.js';

export function assetDisplayName(asset, index) {
    if (!asset) return 'техника';
    const model = catalog.find(e => String(e.id) === String(asset.catalogEquipmentId));
    return model?.name || model?.modelName || (index === 0 ? 'основная машина' : `орудие № ${index}`);
}

export function operationDisplayName(op, index) {
    const same = state.operations.filter(o => o.operationCode === op.operationCode);
    const suffix = same.length > 1 ? ` (работа ${index + 1})` : '';
    return `${niceOperation(op.operationCode)}${suffix}`;
}

function replaceIdentifiers(raw) {
    let result = String(raw);
    for (const [i, op] of state.operations.entries()) {
        result = result.replaceAll(op.operationId, `«${operationDisplayName(op, i)}»`);
    }
    for (const [i, asset] of state.assets.entries()) {
        result = result.replaceAll(asset.assetId, `«${assetDisplayName(asset, i)}»`);
    }
    return result
        .replace(/\boperation-\d+\b/g, 'выбранная работа')
        .replace(/\battachment-\d+\b/g, 'дополнительное оборудование')
        .replace(/\b(machine|tractor|combine|plow|seeder)-\d+\b/g, 'техника');
}

export function humanWarning(warning) {
    const raw = String(warning || '');
    if (/покупка не окупается при заданном денежном потоке/i.test(raw))
        return 'По указанным доходам и расходам покупка не приносит достаточной дополнительной выгоды для окупаемости.';
    if (/часть годовых расходов владения не распределена/i.test(raw))
        return 'Часть годовых расходов не отнесена к отдельным работам, потому что техника работает не весь доступный год. Эти расходы учтены в общем годовом итоге.';
    if (/сезонный календарь не задан/i.test(raw)) {
        const op = state.operations.find(o => raw.includes(o.operationId));
        const name = op ? `Для работы «${niceOperation(op.operationCode)}»` : 'Для выбранной работы';
        return `${name} не задан сезонный график. Время работы рассчитано, но успеет ли техника выполнить её в сезон — пока не проверено.`;
    }
    if (/цена в каталоге не подтверждена по дате/i.test(raw)) {
        const match = state.assets.find(a => raw.includes(a.assetId));
        const i = state.assets.indexOf(match);
        const label = match ? `«${assetDisplayName(match, i)}»` : (/attachment-\d+/.test(raw) ? 'дополнительного оборудования' : 'выбранной техники');
        return `Цена для ${label} не проверена по дате. В расчёте используется введённая вами сумма — уточните её перед покупкой.`;
    }
    if (/сцепка и гидравлика не подтверждены/i.test(raw)) {
        const op = state.operations.find(o => raw.includes(o.operationId));
        return `Для ${op ? `работы «${niceOperation(op.operationCode)}»` : 'выбранной работы'} нет полных данных о совместимости сцепки и гидравлики. Перед покупкой проверьте технические требования.`;
    }
    if (/введена без каталожной модели|совместимость не подтверждена/i.test(raw)) {
        const a = state.assets.find(x => raw.includes(x.assetId));
        return `Для «${assetDisplayName(a, state.assets.indexOf(a))}» не выбрана подтверждённая модель из каталога. Проверьте совместимость самостоятельно.`;
    }
    return replaceIdentifiers(raw);
}
