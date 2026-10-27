export const fallbackMethods = {
    PLOW: 'AREA', CULTIVATE: 'AREA', HARROW: 'AREA', SEED: 'AREA', PLANT: 'AREA',
    SPRAY: 'AREA', FERTILIZE: 'AREA', MOW: 'AREA', GRAIN_HARVEST: 'GRAIN_HARVEST',
    FORAGE_HARVEST: 'FORAGE_HARVEST', POTATO_HARVEST: 'ROW_HARVEST',
    BEET_HARVEST: 'ROW_HARVEST', VEGETABLE_HARVEST: 'ROW_HARVEST',
    TRANSPORT: 'TRIPS', BALE: 'MASS', LOAD: 'MASS', FEED_DISTRIBUTE: 'MASS', PTO_WORK: 'HOURS'
};
export const fallbackOperations = [
    ['PLOW', 'Вспашка'], ['CULTIVATE', 'Культивация'], ['HARROW', 'Боронование'],
    ['SEED', 'Посев'], ['PLANT', 'Посадка'], ['SPRAY', 'Опрыскивание'],
    ['FERTILIZE', 'Внесение удобрений'], ['MOW', 'Кошение'],
    ['GRAIN_HARVEST', 'Уборка зерновых'], ['FORAGE_HARVEST', 'Заготовка кормов'],
    ['POTATO_HARVEST', 'Уборка картофеля'], ['BEET_HARVEST', 'Уборка свёклы'],
    ['VEGETABLE_HARVEST', 'Уборка овощей'], ['TRANSPORT', 'Перевозка'],
    ['BALE', 'Прессование'], ['LOAD', 'Погрузка'], ['FEED_DISTRIBUTE', 'Раздача кормов'],
    ['PTO_WORK', 'Работа от ВОМ']
].map(([code, name]) => ({code, name, calculationMethod: fallbackMethods[code]}));
export const fallbackCrops = [
    ['WHEAT', 'Пшеница'], ['BARLEY', 'Ячмень'], ['POTATO', 'Картофель'],
    ['GRASS', 'Травы'], ['CORN_SILAGE', 'Кукуруза на силос'], ['BEET', 'Свёкла']
].map(([code, name]) => ({code, name}));
export const moneyFormat = new Intl.NumberFormat('ru-RU', {maximumFractionDigits: 2, minimumFractionDigits: 0});
export const countFormat = new Intl.NumberFormat('ru-RU', {maximumFractionDigits: 2});
export const $ = s => document.querySelector(s);
export const esc = val => String(val ?? '').replace(/[&<>"']/g, ch => ({
    '&': '&amp;',
    '<': '&lt;',
    '>': '&gt;',
    '"': '&quot;',
    "'": '&#39;'
}[ch]));
export const num = val => val === '' || val === undefined || val === null ? null : Number(val);
export const money = val => val === null || val === undefined || !Number.isFinite(Number(val)) ? '—' : `${moneyFormat.format(Number(val))} ₽`;
export const decimal = val => val === null || val === undefined ? '—' : countFormat.format(Number(val));
export const icon = (name) => `<svg aria-hidden="true"><use href="#i-${name}"></use></svg>`;
export const baseline = () => ({
    mainKind: 'TRACTOR',
    assets: [
        {
            assetId: 'tractor-1',
            purchasePrice: 3000000,
            residualValue: 300000,
            usefulLifeYears: 10,
            annualFixedCashExpenses: 150000,
            annualWorkingHours: 600,
            catalogEquipmentId: '',
            purchased: true
        },
        {
            assetId: 'plow-1',
            purchasePrice: 90000,
            residualValue: 10000,
            usefulLifeYears: 8,
            annualFixedCashExpenses: 10000,
            annualWorkingHours: 250,
            catalogEquipmentId: '',
            purchased: true
        },
        {
            assetId: 'seeder-1',
            purchasePrice: 600000,
            residualValue: 60000,
            usefulLifeYears: 10,
            annualFixedCashExpenses: 20000,
            annualWorkingHours: 100,
            catalogEquipmentId: '',
            purchased: true
        }
    ],
    operations: [
        {
            operationId: 'plowing-2026',
            operationCode: 'PLOW',
            assetIds: ['tractor-1', 'plow-1'],
            cropCode: 'WHEAT',
            calendarEnabled: true,
            calendar: {periodCode: 'SPRING-2026', workingDays: 30, hoursPerDay: 8},
            workload: {
                method: 'AREA',
                area: {
                    hectares: 100,
                    workingWidthMeters: 1.05,
                    speedKmHour: 7,
                    shiftCoefficient: 0.75,
                    measuredHaHour: null
                }
            },
            areaMode: 'geometry',
            fuelLitersPerHour: 12,
            fuelPricePerLiter: 70,
            operatorCostPerHour: 500,
            oilCostPerHour: 100,
            otherCashCostsPerHour: 50,
            processedHectares: null
        },
        {
            operationId: 'sowing-2026',
            operationCode: 'SEED',
            assetIds: ['tractor-1', 'seeder-1'],
            cropCode: 'WHEAT',
            calendarEnabled: true,
            calendar: {periodCode: 'SPRING-2026', workingDays: 30, hoursPerDay: 8},
            workload: {
                method: 'AREA',
                area: {
                    hectares: 100,
                    workingWidthMeters: 3.6,
                    speedKmHour: 8,
                    shiftCoefficient: 0.75,
                    measuredHaHour: null
                }
            },
            areaMode: 'geometry',
            fuelLitersPerHour: 10,
            fuelPricePerLiter: 70,
            operatorCostPerHour: 500,
            oilCostPerHour: 100,
            otherCashCostsPerHour: 50,
            processedHectares: null
        }
    ],
    comparison: {
        additionalInitialExpenses: 0,
        baselineAnnualRevenue: 1200000,
        baselineAnnualCashExpenses: 700000,
        afterAnnualRevenue: 2400000,
        afterOtherAnnualCashExpenses: 100000,
        chartHorizonYears: 8
    }
});

export const INITIAL_SHIFT_COEFFICIENT = 0.75;

export function blankState() {
    return {
        mainKind: 'TRACTOR',
        assets: [{
            assetId: 'machine-1',
            purchasePrice: null,
            residualValue: 0,
            usefulLifeYears: null,
            annualFixedCashExpenses: 0,
            annualWorkingHours: null,
            catalogEquipmentId: '',
            purchased: true
        }],
        operations: [],
        comparison: {
            additionalInitialExpenses: 0,
            baselineAnnualRevenue: 0,
            baselineAnnualCashExpenses: 0,
            afterAnnualRevenue: 0,
            afterOtherAnnualCashExpenses: 0,
            chartHorizonYears: 8
        }
    };
}

export let state = blankState();
export let currentStep = 0;
export let catalog = [], operationTypes = fallbackOperations, crops = fallbackCrops;
export let result = null, sending = false;
export let assetSeq = 2, operationSeq = 1;
export const detailsById = new Map();
export const loadingDetails = new Set();


export function setState(value) {
    state = value;
}

export function setCurrentStep(value) {
    currentStep = value;
}

export function setCatalog(value) {
    catalog = value;
}

export function setOperationTypes(value) {
    operationTypes = value;
}

export function setCrops(value) {
    crops = value;
}

export function setResult(value) {
    result = value;
}

export function setSending(value) {
    sending = value;
}

export function setAssetSequence(value) {
    assetSeq = value;
}

export function setOperationSequence(value) {
    operationSeq = value;
}

export function nextAssetId() {
    return 'attachment-' + assetSeq++;
}

export function nextOperationId() {
    return 'operation-' + operationSeq++;
}
