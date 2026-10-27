import {state, catalog} from './core.js';
import {equipmentDetails, equipmentName, equipmentKind, niceOperation, niceCrop} from './catalog.js';
import {field, getNested} from './forms.js';

export function explainApiError(message) {
    const text = String(message || 'Неизвестная ошибка');
    let m;
    if ((m = text.match(/Operation\/crop not supported by catalog model:\s*(.*?)\s*\/\s*([A-Z_]+)\s*\/\s*(.*)/i))) {
        return `Модель «${m[1]}» не подходит для работы «${niceOperation(m[2])}» (${niceCrop(m[3])}). Выберите подходящую технику в первом шаге или другую работу во втором.`;
    }
    if ((m = text.match(/Insufficient engine power for\s+(.+)/i)))
        return `У выбранного трактора недостаточно мощности двигателя для «${m[1]}». Выберите более мощный трактор или другое орудие.`;
    if ((m = text.match(/Insufficient PTO power for\s+(.+)/i)))
        return `Недостаточно мощности вала отбора мощности (ВОМ) для «${m[1]}». Выберите совместимую технику.`;
    if ((m = text.match(/Incompatible PTO RPM for\s+(.+)/i)))
        return `Частота вращения ВОМ не подходит для «${m[1]}». Проверьте оборудование и трактор.`;
    if ((m = text.match(/Insufficient traction class for\s+(.+)/i)))
        return `Тягового класса трактора недостаточно для «${m[1]}». Выберите подходящий трактор.`;
    if ((m = text.match(/Unknown catalog equipment ID:\s*(.+)/i)))
        return `Модель техники № ${m[1]} не найдена в справочнике. Повторно выберите её из списка.`;
    if ((m = text.match(/Unknown asset ID:\s*(.+)/i)))
        return `В операции указана отсутствующая машина «${m[1]}». Проверьте список участвующей техники.`;
    if ((m = text.match(/Unknown operation code:\s*(.+)/i)))
        return `Вид работы «${m[1]}» больше не поддерживается. Выберите другую операцию.`;
    if ((m = text.match(/Unknown crop code:\s*(.+)/i)))
        return `Культура «${m[1]}» отсутствует в справочнике. Выберите культуру из списка.`;
    if ((m = text.match(/Operation\s+([A-Z_]+)\s+requires method\s+([A-Z_]+), but received\s+([A-Z_]+)/i)))
        return `Для работы «${niceOperation(m[1])}» выбран неверный способ расчёта. Поменяйте вид работы, чтобы обновить поля.`;
    if (/annual hours|annual working hours|available hours|season|calendar|exceed/i.test(text))
        return 'Время работ превышает доступные часы машины или сезонный лимит. Увеличьте доступное время или уменьшите объём работ.';
    if (/purchasePrice|residualValue|usefulLifeYears|investment|negative|greater|positive|non-negative/i.test(text))
        return 'Проверьте денежные параметры и срок службы техники: значения не должны быть отрицательными, остаточная стоимость не должна превышать покупную, а срок службы должен быть больше нуля.';
    if ((m = text.match(/Missing required field:\s*(.+)/i)))
        return `Не заполнено обязательное поле «${m[1]}». Проверьте поля формы.`;
    if (/Invalid JSON|incompatible field type/i.test(text))
        return 'Некоторые поля заполнены неверно. Проверьте числа, обязательные значения и выбранные операции.';
    return `Не удалось рассчитать. Проверьте выбранную технику, виды работ и введённые значения. Техническое описание: ${text}`;
}

export function validateWorkloads() {
    const required = {
        AREA: ['area.hectares'],
        MASS: ['mass.tonnes', 'mass.shiftTonnesPerHour'],
        TRIPS: ['trips.count', 'trips.distanceKmPerTrip', 'trips.speedKmHour'],
        HOURS: ['hours.plannedHours'],
        GRAIN_HARVEST: ['grain.hectares', 'grain.workingWidthMeters', 'grain.speedKmHour'],
        FORAGE_HARVEST: ['forage.hectares', 'forage.workingWidthMeters', 'forage.speedKmHour'],
        ROW_HARVEST: ['row.hectares', 'row.rowCount', 'row.rowSpacingMeters', 'row.speedKmHour']
    };
    for (const op of state.operations) {
        let keys = required[op.workload.method] || [];
        if (op.workload.method === 'AREA') keys = op.areaMode === 'measured' ? ['area.hectares', 'area.measuredHaHour'] : ['area.hectares', 'area.workingWidthMeters', 'area.speedKmHour'];
        for (const key of keys) {
            const value = getNested(op.workload, key);
            if (value === null || value === '' || value === undefined || !Number.isFinite(Number(value)) || Number(value) <= 0)
                throw new Error(`Для «${niceOperation(op.operationCode)}» заполните поле «${({
                    'area.hectares': 'Площадь, га', 'area.workingWidthMeters': 'Рабочая ширина, м',
                    'area.speedKmHour': 'Скорость, км/ч', 'area.measuredHaHour': 'Выработка, га/ч',
                    'grain.hectares': 'Площадь, га', 'grain.workingWidthMeters': 'Ширина жатки, м',
                    'grain.speedKmHour': 'Скорость, км/ч', 'forage.hectares': 'Площадь, га',
                    'forage.workingWidthMeters': 'Ширина, м', 'forage.speedKmHour': 'Скорость, км/ч',
                    'row.hectares': 'Площадь, га', 'row.rowCount': 'Число рядов',
                    'row.rowSpacingMeters': 'Междурядье, м', 'row.speedKmHour': 'Скорость, км/ч',
                    'mass.tonnes': 'Объём, т', 'mass.shiftTonnesPerHour': 'Выработка, т/ч',
                    'trips.count': 'Число рейсов', 'trips.distanceKmPerTrip': 'Путь за рейс, км',
                    'trips.speedKmHour': 'Средняя скорость, км/ч', 'hours.plannedHours': 'Планируемые часы'
                })[key] || key}».`);
        }
        const coeff = getNested(op.workload, ({
            AREA: 'area.shiftCoefficient',
            GRAIN_HARVEST: 'grain.shiftCoefficient',
            FORAGE_HARVEST: 'forage.shiftCoefficient',
            ROW_HARVEST: 'row.shiftCoefficient'
        })[op.workload.method] || 'none');
        if (coeff !== null && coeff !== undefined && (Number(coeff) <= 0 || Number(coeff) > 1)) throw new Error('Коэффициент смены k должен быть больше 0 и не больше 1.');
    }
}

export function validateSelectedEquipment() {
    const main = state.assets[0];
    for (const op of state.operations) {
        if (!op.assetIds.includes(main.assetId)) throw new Error('В каждой работе должна участвовать выбранная основная машина.');
        const method = op.workload.method;
        const harvest = ['GRAIN_HARVEST', 'FORAGE_HARVEST', 'ROW_HARVEST'].includes(method);
        if (state.mainKind === 'SELF_PROPELLED' && !harvest)
            throw new Error(`Самоходный комбайн не выполняет «${niceOperation(op.operationCode)}». Выберите подходящую уборочную работу.`);
        const attachments = op.assetIds.filter(id => id !== main.assetId);
        if (state.mainKind === 'TRACTOR' && harvest && !attachments.length)
            throw new Error('Для уборки трактором требуется соответствующий прицепной или навесной комбайн. Добавьте его во втором шаге.');
        if (state.mainKind === 'TRACTOR' && ['PLOW', 'SEED', 'CULTIVATE', 'HARROW', 'PLANT', 'SPRAY', 'FERTILIZE', 'MOW', 'BALE'].includes(op.operationCode) && !attachments.length)
            throw new Error(`Для работы «${niceOperation(op.operationCode)}» выберите необходимое орудие во втором шаге и отметьте его в третьем.`);
    }
    for (const op of state.operations) {
        for (const assetId of op.assetIds) {
            const a = state.assets.find(x => x.assetId === assetId);
            const d = a && equipmentDetails(a);
            if (!d) continue; // Без подтверждённых характеристик ничего не придумываем.
            const kind = equipmentKind(d);
            if (kind === 'SELF_PROPELLED' && !['GRAIN_HARVEST', 'FORAGE_HARVEST', 'ROW_HARVEST'].includes(op.workload.method)) {
                throw new Error(`«${equipmentName(d)}» — самоходный комбайн, а не трактор для работы «${niceOperation(op.operationCode)}». В разделе «Техника» выберите трактор или подходящий агрегат.`);
            }
            if (kind === 'ATTACHMENT') {
                const caps = Array.isArray(d.capabilities) ? d.capabilities : [];
                if (caps.length && !caps.some(c => c.operationCode === op.operationCode && (!op.cropCode || !c.cropCode || c.cropCode === op.cropCode))) {
                    throw new Error(`Орудие «${equipmentName(d)}» не предназначено для «${niceOperation(op.operationCode)}»${op.cropCode ? ` (${niceCrop(op.cropCode)})` : ''}. Выберите другое орудие или измените вид работы.`);
                }
            }
        }
    }
}
