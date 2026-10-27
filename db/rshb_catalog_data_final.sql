BEGIN;

-- ==========================================================
-- Совместимость с пустыми URL-заглушками.
-- В исходной схеме UNIQUE (source_id, offer_url) не разрешает
-- хранить несколько предложений с одинаковым offer_url = '-'.
-- Убираем это ограничение и сохраняем уникальность реальных URL.
-- Исправление выполняется прямо при заполнении, чтобы не нужно
-- было отдельно менять файл схемы или пересоздавать базу.
-- ==========================================================
ALTER TABLE catalog_offer
    DROP CONSTRAINT IF EXISTS catalog_offer_source_id_offer_url_key;

CREATE UNIQUE INDEX IF NOT EXISTS ux_catalog_offer_source_real_url
    ON catalog_offer (source_id, offer_url)
    WHERE offer_url <> '-';



INSERT INTO manufacturer(name)
VALUES ('МТЗ (BELARUS)'),
       ('Ростсельмаш'),
       ('Петербургский тракторный завод'),
       ('AVR'),
       ('Гомсельмаш'),
       ('Миллеровосельмаш') ON CONFLICT (name) DO NOTHING;


INSERT INTO equipment_category(code, name, parent_id)
VALUES ('TRACTOR', 'Тракторы', NULL) ON CONFLICT(code) DO NOTHING;


INSERT INTO equipment_category(code, name, parent_id)
VALUES ('COMBINE', 'Самоходные комбайны', NULL) ON CONFLICT(code) DO NOTHING;


INSERT INTO equipment_category(code, name, parent_id)
VALUES ('GRAIN_COMBINE', 'Зерноуборочные комбайны',
        (SELECT id FROM equipment_category WHERE code = 'COMBINE')) ON CONFLICT(code) DO NOTHING;


INSERT INTO equipment_category(code, name, parent_id)
VALUES ('FORAGE_COMBINE', 'Кормоуборочные комбайны',
        (SELECT id FROM equipment_category WHERE code = 'COMBINE')) ON CONFLICT(code) DO NOTHING;


INSERT INTO equipment_category(code, name, parent_id)
VALUES ('POTATO_COMBINE', 'Картофелеуборочные комбайны',
        (SELECT id FROM equipment_category WHERE code = 'COMBINE')) ON CONFLICT(code) DO NOTHING;


INSERT INTO equipment_category(code, name, parent_id)
VALUES ('BEET_COMBINE', 'Свеклоуборочные комбайны',
        (SELECT id FROM equipment_category WHERE code = 'COMBINE')) ON CONFLICT(code) DO NOTHING;


INSERT INTO equipment_category(code, name, parent_id)
VALUES ('VEGETABLE_COMBINE', 'Овощеуборочные комбайны',
        (SELECT id FROM equipment_category WHERE code = 'COMBINE')) ON CONFLICT(code) DO NOTHING;


INSERT INTO equipment_category(code, name, parent_id)
VALUES ('ATTACHMENT', 'Прицепное и навесное оборудование', NULL) ON CONFLICT(code) DO NOTHING;


INSERT INTO equipment_category(code, name, parent_id)
VALUES ('PLOW', 'Плуги', (SELECT id FROM equipment_category WHERE code = 'ATTACHMENT')) ON CONFLICT(code) DO NOTHING;


INSERT INTO equipment_category(code, name, parent_id)
VALUES ('SEEDER', 'Сеялки и сажалки',
        (SELECT id FROM equipment_category WHERE code = 'ATTACHMENT')) ON CONFLICT(code) DO NOTHING;


INSERT INTO equipment_category(code, name, parent_id)
VALUES ('SPRAYER', 'Опрыскиватели',
        (SELECT id FROM equipment_category WHERE code = 'ATTACHMENT')) ON CONFLICT(code) DO NOTHING;


INSERT INTO equipment_category(code, name, parent_id)
VALUES ('HEADER', 'Жатки и адаптеры',
        (SELECT id FROM equipment_category WHERE code = 'ATTACHMENT')) ON CONFLICT(code) DO NOTHING;


INSERT INTO equipment_category(code, name, parent_id)
VALUES ('TRAILED_HARVESTER', 'Прицепные и полунавесные комбайны',
        (SELECT id FROM equipment_category WHERE code = 'ATTACHMENT')) ON CONFLICT(code) DO NOTHING;


INSERT INTO equipment_category(code, name, parent_id)
VALUES ('FEEDER', 'Кормораздатчики',
        (SELECT id FROM equipment_category WHERE code = 'ATTACHMENT')) ON CONFLICT(code) DO NOTHING;


INSERT INTO equipment_category(code, name, parent_id)
VALUES ('TRAILER', 'Прицепы',
        (SELECT id FROM equipment_category WHERE code = 'ATTACHMENT')) ON CONFLICT(code) DO NOTHING;


INSERT INTO operation_type(code, name, calculation_method)
VALUES ('PLOW', 'Вспашка', 'AREA'),
       ('CULTIVATE', 'Культивация', 'AREA'),
       ('SEED', 'Посев', 'AREA'),
       ('SPRAY', 'Опрыскивание', 'AREA'),
       ('FERTILIZE', 'Внесение удобрений', 'AREA'),
       ('MOW', 'Скашивание', 'AREA'),
       ('BALE', 'Прессование', 'MASS'),
       ('GRAIN_HARVEST', 'Уборка зерновых', 'GRAIN_HARVEST'),
       ('FORAGE_HARVEST', 'Уборка кормов', 'FORAGE_HARVEST'),
       ('POTATO_HARVEST', 'Уборка картофеля', 'ROW_HARVEST'),
       ('BEET_HARVEST', 'Уборка свёклы', 'ROW_HARVEST'),
       ('VEGETABLE_HARVEST', 'Уборка овощей', 'ROW_HARVEST'),
       ('FEED_DISTRIBUTE', 'Раздача кормов', 'MASS'),
       ('TRANSPORT', 'Перевозка', 'TRIPS'),
       ('GENERAL_HOURS', 'Прочие работы по часам', 'HOURS') ON CONFLICT(code) DO NOTHING;


INSERT INTO crop(code, name)
VALUES ('WHEAT', 'Пшеница'),
       ('BARLEY', 'Ячмень'),
       ('CORN_GRAIN', 'Кукуруза на зерно'),
       ('CORN_SILAGE', 'Кукуруза на силос'),
       ('GRASS', 'Травы'),
       ('POTATO', 'Картофель'),
       ('BEET', 'Свёкла'),
       ('CARROT', 'Морковь') ON CONFLICT(code) DO NOTHING;


INSERT INTO catalog_source(code, name, base_url)
VALUES ('SVOE_FERMERSTVO', 'Своё Фермерство', '-') ON CONFLICT(code) DO
UPDATE
SET base_url=EXCLUDED.base_url;


WITH v(code, model_name, manufacturer_name, category_code, equipment_kind, technical_specs, technical_source_url)
         AS (VALUES ('BELARUS_82_1', 'БЕЛАРУС 82.1', 'МТЗ (BELARUS)', 'TRACTOR', 'TRACTOR',
                     '{"power_train":"diesel","wheel_drive":"4x4","engine_model":"Д-243S2","traction_class":"1.4"}',
                     '-'),
                    ('BELARUS_952_3', 'БЕЛАРУС 952.3', 'МТЗ (BELARUS)', 'TRACTOR', 'TRACTOR',
                     '{"power_train":"diesel","wheel_drive":"4x4","engine_model":"Д-245","traction_class":"1.4"}', '-'),
                    ('BELARUS_1025_3', 'БЕЛАРУС 1025.3', 'МТЗ (BELARUS)', 'TRACTOR', 'TRACTOR',
                     '{"power_train":"diesel","wheel_drive":"4x4","engine_model":"Д-245.S2","traction_class":"2"}',
                     '-'),
                    ('BELARUS_1221_3', 'БЕЛАРУС 1221.3', 'МТЗ (BELARUS)', 'TRACTOR', 'TRACTOR',
                     '{"power_train":"diesel","wheel_drive":"4x4","engine_model":"Д-260.2S2","traction_class":"2","power_note":"В характеристиках карточки 136 л.с.; в названии предложения 130 л.с."}',
                     '-'),
                    ('RSM_2400_405', 'RSM 2400 (405 л.с.)', 'Ростсельмаш', 'TRACTOR', 'TRACTOR',
                     '{"engine":"Cummins QSM11","hitch_category":"IV","hydraulic_flow_l_min":170}', '-'),
                    ('KIROVETS_K743M_430', 'Кировец К-743М (430 л.с.)', 'Петербургский тракторный завод', 'TRACTOR',
                     'TRACTOR', '{"hitch_category":"IV","hydraulic_flow_l_min":180}', '-'),
                    ('ACROS_550', 'ACROS 550', 'Ростсельмаш', 'GRAIN_COMBINE', 'SELF_PROPELLED',
                     '{"engine_model":"ЯМЗ 236БЕ2-36","threshing_system":"walker","power_note":"280 л.с. (около 206 кВт); в некоторых карточках мощность обозначена некорректно"}',
                     '-'),
                    ('TORUM_785_CUMMINS', 'TORUM 785 (Cummins X12)', 'Ростсельмаш', 'GRAIN_COMBINE', 'SELF_PROPELLED',
                     '{"engine_model":"Cummins X12","threshing_system":"rotary","power_note":"В карточке маркетплейса 383 л.с.; производитель для версии Cummins сообщает 520 л.с. Проверить комплектацию перед расчётом."}',
                     '-'),
                    ('RSM_F2650_MTU', 'RSM F 2650 (MTU OM 471LA)', 'Ростсельмаш', 'FORAGE_COMBINE', 'SELF_PROPELLED',
                     '{"engine_model":"MTU OM 471LA","fuel_tank_l":1500,"power_note":"Карточка маркетплейса: 448 л.с. / 330 кВт; в справочнике производителя для F2650 указана другая конфигурация. Мощность требует проверки."}',
                     '-'),
                    ('PLN_3_35', 'Плуг ПЛН-3.35 (от 75 л.с.)', NULL, 'PLOW', 'ATTACHMENT',
                     '{"bodies":3,"compatible_tractor_models":["BELARUS_82_1"],"working_depth_cm_min":20,"working_depth_cm_max":27}',
                     '-'),
                    ('PNU_8_40', 'Плуг ПНУ-8×40', NULL, 'PLOW', 'ATTACHMENT', '{"bodies":8}', '-'),
                    ('SZ_3_6_PRIMA', 'Сеялка СЗ-3,6 «Прима»', 'Миллеровосельмаш', 'SEEDER', 'ATTACHMENT',
                     '{"rows":24,"row_spacing_m":0.15,"hopper_capacity_l":406,"tractor_class_min":1.4,"tractor_class_max":2.0,"compatible_tractor_models":["BELARUS_82_1"]}',
                     '-'),
                    -- Совместимость с БЕЛАРУС 82.1 прямо подтверждена в карточке «Своё Фермерство».
                    ('STV_8K', 'Сеялка точного высева СТВ-8К', NULL, 'SEEDER', 'ATTACHMENT',
                     '{"rows":8,"row_spacing_m":0.7,"hopper_capacity_l":320,"compatible_tractor_models":["BELARUS_82_1"],"purpose":"Пропашные культуры"}',
                     '-'),
                    ('OP_2000_18_RUSLAN', 'Опрыскиватель ОП-2000-18 «Руслан»', NULL, 'SPRAYER', 'ATTACHMENT',
                     '{"tank_capacity_l":2000}', '-'),
                    ('HEADER_POWER_STREAM', 'Жатка POWER STREAM (семейство)', 'Ростсельмаш', 'HEADER', 'ATTACHMENT',
                     '{"available_widths_m":[4,5,6,7,9]}', '-'),
                    ('AVR_SPIRIT_5200', 'Прицепной картофелеуборочный AVR Spirit 5200', 'AVR', 'TRAILED_HARVESTER',
                     'ATTACHMENT',
                     '{"rows":2,"row_spacing_m_min":0.75,"row_spacing_m_max":0.9,"hopper_capacity_kg":6000,"required_tractor_class":"2"}',
                     '-'),
                    ('KDP_3000_FT40', 'Прицепной кормоуборочный КДП-3000 FT40', 'Гомсельмаш', 'TRAILED_HARVESTER',
                     'ATTACHMENT',
                     '{"compatible_tractor_classes":"2–4","available_for":"трава, кукуруза на силос, валки"}', '-'),
                    ('FEED_MIXER_MV230', 'Смеситель-кормораздатчик MV 230', NULL, 'FEEDER', 'ATTACHMENT',
                     '{"hopper_capacity_m3":30,"augers":2}', '-'))
INSERT
INTO equipment_model(code,model_name,manufacturer_id,category_id,equipment_kind,technical_specs,technical_source_url)
SELECT v.code, v.model_name, m.id, c.id, v.equipment_kind, v.technical_specs::jsonb, v.technical_source_url
FROM v
         LEFT JOIN manufacturer m ON m.name = v.manufacturer_name
         JOIN equipment_category c ON c.code = v.category_code
WHERE TRUE ON CONFLICT (code) DO
UPDATE
SET
    model_name=EXCLUDED.model_name, manufacturer_id=EXCLUDED.manufacturer_id, category_id=EXCLUDED.category_id, equipment_kind=EXCLUDED.equipment_kind, technical_specs=EXCLUDED.technical_specs, technical_source_url=EXCLUDED.technical_source_url;


WITH v(equipment_code, engine_power_hp, max_pto_power_kw, pto_rpm, traction_class) AS (VALUES ('BELARUS_82_1', 81, 53.9,
                                                                                               '{540,1000}', '1.4'),
                                                                                              ('BELARUS_952_3', 95,
                                                                                               NULL, '{540,1000}',
                                                                                               '1.4'),
                                                                                              ('BELARUS_1025_3', 110,
                                                                                               NULL, '{540,1000}', '2'),
                                                                                              ('BELARUS_1221_3', 136,
                                                                                               NULL, '{540,1000}', '2'),
                                                                                              ('RSM_2400_405', 405,
                                                                                               NULL, '{1000}', NULL),
                                                                                              ('KIROVETS_K743M_430',
                                                                                               430, NULL, NULL, NULL))
INSERT
INTO tractor_spec(equipment_id,engine_power_hp,max_pto_power_kw,pto_rpm,traction_class)
SELECT em.id, v.engine_power_hp, v.max_pto_power_kw, v.pto_rpm::integer[],v.traction_class
FROM v
         JOIN equipment_model em ON em.code = v.equipment_code
WHERE TRUE ON CONFLICT (equipment_id) DO
UPDATE
SET
    engine_power_hp=EXCLUDED.engine_power_hp, max_pto_power_kw=EXCLUDED.max_pto_power_kw, pto_rpm=EXCLUDED.pto_rpm, traction_class=EXCLUDED.traction_class;


WITH v(equipment_code, harvesting_type, engine_power_hp, grain_tank_capacity_l, throughput_tph) AS (VALUES ('ACROS_550',
                                                                                                            'GRAIN',
                                                                                                            280, 9000,
                                                                                                            NULL),
                                                                                                           ('TORUM_785_CUMMINS',
                                                                                                            'GRAIN',
                                                                                                            520, 12000,
                                                                                                            NULL),
                                                                                                           ('RSM_F2650_MTU',
                                                                                                            'FORAGE',
                                                                                                            NULL, NULL,
                                                                                                            NULL))
INSERT
INTO combine_spec(equipment_id,harvesting_type,engine_power_hp,grain_tank_capacity_l,throughput_tph)
SELECT em.id, v.harvesting_type, v.engine_power_hp, v.grain_tank_capacity_l, v.throughput_tph::numeric
FROM v
         JOIN equipment_model em ON em.code = v.equipment_code
WHERE TRUE ON CONFLICT (equipment_id) DO
UPDATE
SET
    harvesting_type=EXCLUDED.harvesting_type, engine_power_hp=EXCLUDED.engine_power_hp, grain_tank_capacity_l=EXCLUDED.grain_tank_capacity_l, throughput_tph=EXCLUDED.throughput_tph;


WITH v(equipment_code, mount_type, drive_type, min_engine_power_hp, min_pto_power_hp, required_pto_rpm, working_width_m)
         AS (VALUES ('PLN_3_35', 'MOUNTED', 'PASSIVE', 75, NULL, NULL, 1.05),
                    ('PNU_8_40', 'MOUNTED', 'PASSIVE', 250, NULL, NULL, 3.2),
                    ('SZ_3_6_PRIMA', 'TRAILED', 'GROUND_WHEEL', NULL, NULL, NULL, 3.6),
                    ('STV_8K', 'MOUNTED', NULL, 75, NULL, NULL, 5.6),
                    ('OP_2000_18_RUSLAN', 'TRAILED', NULL, NULL, NULL, NULL, 18),
                    ('HEADER_POWER_STREAM', 'HEADER', 'COMBINE_DRIVE', NULL, NULL, NULL, NULL),
                    ('AVR_SPIRIT_5200', 'TRAILED', 'TRACTOR_PTO', NULL, 90, 540, NULL),
                    ('KDP_3000_FT40', 'TRAILED', 'TRACTOR_PTO', NULL, NULL, NULL, 3.4),
                    ('FEED_MIXER_MV230', 'TRAILED', 'TRACTOR_PTO', 150, NULL, NULL, NULL))
INSERT
INTO attachment_spec(equipment_id,mount_type,drive_type,min_engine_power_hp,min_pto_power_hp,required_pto_rpm,working_width_m)
SELECT em.id,
       v.mount_type,
       v.drive_type,
       v.min_engine_power_hp,
       v.min_pto_power_hp,
       v.required_pto_rpm,
       v.working_width_m
FROM v
         JOIN equipment_model em ON em.code = v.equipment_code
WHERE TRUE ON CONFLICT (equipment_id) DO
UPDATE
SET
    mount_type=EXCLUDED.mount_type, drive_type=EXCLUDED.drive_type, min_engine_power_hp=EXCLUDED.min_engine_power_hp, min_pto_power_hp=EXCLUDED.min_pto_power_hp, required_pto_rpm=EXCLUDED.required_pto_rpm, working_width_m=EXCLUDED.working_width_m;


WITH v(equipment_code, operation_code, crop_code) AS (VALUES ('PLN_3_35', 'PLOW', NULL),
                                                             ('PNU_8_40', 'PLOW', NULL),
                                                             ('SZ_3_6_PRIMA', 'SEED', 'WHEAT'),
                                                             ('SZ_3_6_PRIMA', 'SEED', 'BARLEY'),
                                                             ('STV_8K', 'SEED', 'CORN_GRAIN'),
                                                             ('OP_2000_18_RUSLAN', 'SPRAY', NULL),
                                                             ('HEADER_POWER_STREAM', 'GRAIN_HARVEST', NULL),
                                                             ('ACROS_550', 'GRAIN_HARVEST', 'WHEAT'),
                                                             ('ACROS_550', 'GRAIN_HARVEST', 'BARLEY'),
                                                             ('TORUM_785_CUMMINS', 'GRAIN_HARVEST', 'WHEAT'),
                                                             ('RSM_F2650_MTU', 'FORAGE_HARVEST', 'CORN_SILAGE'),
                                                             ('RSM_F2650_MTU', 'FORAGE_HARVEST', 'GRASS'),
                                                             ('AVR_SPIRIT_5200', 'POTATO_HARVEST', 'POTATO'),
                                                             ('KDP_3000_FT40', 'FORAGE_HARVEST', 'GRASS'),
                                                             ('FEED_MIXER_MV230', 'FEED_DISTRIBUTE', NULL))
INSERT
INTO equipment_capability(equipment_id,operation_id,crop_id,source_url)
SELECT em.id, op.id, cr.id, em.technical_source_url
FROM v
         JOIN equipment_model em ON em.code = v.equipment_code
         JOIN operation_type op ON op.code = v.operation_code
         LEFT JOIN crop cr ON cr.code = v.crop_code
WHERE TRUE ON CONFLICT DO NOTHING;


WITH v(equipment_code, external_item_id, offer_url, seller_name, price, currency, price_type, description)
         AS (VALUES ('BELARUS_82_1', '23208-MTZ-82-1N', '-', 'ООО «ТЕХНИКА АПК»', 1990000, 'RUB', 'FIXED',
                     'БЕЛАРУС 82.1, 81 л.с., полный привод'),
                    ('BELARUS_952_3', '24073-952-001', '-', 'ЗАО «БЕЛАРУСЬ-МТЗ»', 2638000, 'RUB', 'FIXED',
                     'БЕЛАРУС 952.3, 95 л.с.'),
                    ('BELARUS_1025_3', '2747-1111227', '-', 'ООО «АГРОМАШСНАБ»', 2490000, 'RUB', 'FIXED',
                     'БЕЛАРУС 1025.3, 110 л.с.'),
                    ('BELARUS_1221_3', '23208-MTZ-1221-3N', '-', 'ООО «ТЕХНИКА АПК»', 3890000, 'RUB', 'FIXED',
                     'БЕЛАРУС 1221.3 Тропик: 130 л.с. в названии, 136 л.с. в характеристиках'),
                    ('RSM_2400_405', '1153-RSM-2400-2N', '-', 'АО «НАЗАРОВОАГРОСНАБ»', 21193440, 'RUB', 'FIXED',
                     'Конкретная комплектация: сдвоенные колёса, гидравлика 170 л/мин'),
                    ('KIROVETS_K743M_430', '29228-43527A', '-', 'ООО «КИРОВЕЦ-39»', 15093800, 'RUB', 'FIXED',
                     'Комплектация 26: базовая; цена продавца на дату наполнения'),
                    ('ACROS_550', '7901-301046', '-', 'ООО «КИТ»', 12817560, 'RUB', 'FIXED',
                     'Зерноуборочный комбайн ACROS 550, 280 л.с.'),
                    ('TORUM_785_CUMMINS', '3064_TORUM_785N', '-', 'ООО «КЗ Ростсельмаш»', NULL, NULL, 'ON_REQUEST',
                     'Карточка: Cummins X12, 383 л.с.; производитель: 520 л.с. для версии Cummins, требуется сверка комплектации'),
                    ('RSM_F2650_MTU', 'G3064-B201125067', '-', 'ООО «КЗ Ростсельмаш»', NULL, NULL, 'ON_REQUEST',
                     'MTU OM 471LA; другие комплектации могут отличаться'),
                    ('PLN_3_35', '25249-plug-257', '-', 'ООО «АГРО-ПАРТНЁР»', 91000, 'RUB', 'FIXED',
                     'Плуг для МТЗ от 75 л.с.; подходит для БЕЛАРУС 82.1'),
                    ('PNU_8_40', '7682-100323', '-', 'ООО «АГРОТЕХНИКА»', NULL, NULL, 'UNKNOWN', NULL),
                    ('SZ_3_6_PRIMA', '14071-SZ-3-6N', '-', 'ООО «ТД РБС-ПРОХЛАДНЕНСКИЙ»', 600000, 'RUB', 'FIXED',
                     'Сеялка 3,6 м, подходит по тяговому классу для БЕЛАРУС 82.1'),
                    ('STV_8K', '6597-STV-8K-4.8N', '-', 'ООО «МТЗ ЦЕНТР ВЛАДИМИР»', NULL, NULL, 'ON_REQUEST',
                     'Навесная сеялка точного высева, 5,6 м, от 75 л.с.; прямо указана совместимость с БЕЛАРУС 82.1'),
                    ('OP_2000_18_RUSLAN', '23208-OP-18-2000-RUSLANN', '-', 'ООО «ТЕХНИКА АПК»', NULL, NULL, 'UNKNOWN',
                     NULL),
                    ('HEADER_POWER_STREAM', '3064-301052', '-', 'ООО «КЗ Ростсельмаш»', NULL, NULL, 'ON_REQUEST',
                     'Линейка жаток: ширина подбирается отдельно'),
                    ('AVR_SPIRIT_5200', 'G7467-21101504', '-', 'ООО «КОЛНАГ»', NULL, NULL, 'UNKNOWN', NULL),
                    ('KDP_3000_FT40', '2038-KDP-3000N', '-', 'АО «Б-ИСТОКСКОЕ РТПС»', 3420000, 'RUB', 'FIXED',
                     'Комплектация с жаткой для трав 3,4 м'),
                    ('FEED_MIXER_MV230', '7614-MV-230', '-', 'ООО «ИНТЕХ»', NULL, NULL, 'UNKNOWN', NULL))
INSERT
INTO catalog_offer(equipment_id,source_id,external_item_id,offer_url,seller_name,price,currency,price_type,description)
SELECT em.id,
       cs.id,
       v.external_item_id,
       v.offer_url,
       v.seller_name,
       v.price,
       v.currency,
       v.price_type,
       v.description
FROM v
         JOIN equipment_model em ON em.code = v.equipment_code
         JOIN catalog_source cs ON cs.code = 'SVOE_FERMERSTVO'
ON CONFLICT (source_id, external_item_id)
    WHERE external_item_id IS NOT NULL
DO UPDATE SET
    equipment_id = EXCLUDED.equipment_id,
    offer_url = EXCLUDED.offer_url,
    seller_name = EXCLUDED.seller_name,
    price = EXCLUDED.price,
    currency = EXCLUDED.currency,
    price_type = EXCLUDED.price_type,
    description = EXCLUDED.description;


UPDATE equipment_model
SET technical_source_url = '-'
WHERE code IN (
               'BELARUS_82_1', 'BELARUS_952_3', 'BELARUS_1025_3',
               'BELARUS_1221_3', 'RSM_2400_405', 'KIROVETS_K743M_430',
               'ACROS_550', 'TORUM_785_CUMMINS', 'RSM_F2650_MTU',
               'PLN_3_35', 'PNU_8_40', 'SZ_3_6_PRIMA', 'STV_8K',
               'OP_2000_18_RUSLAN', 'HEADER_POWER_STREAM',
               'AVR_SPIRIT_5200', 'KDP_3000_FT40', 'FEED_MIXER_MV230'
    );

UPDATE equipment_capability
SET source_url = '-'
WHERE equipment_id IN (SELECT id
                       FROM equipment_model
                       WHERE code IN (
                                      'BELARUS_82_1', 'BELARUS_952_3', 'BELARUS_1025_3',
                                      'BELARUS_1221_3', 'RSM_2400_405', 'KIROVETS_K743M_430',
                                      'ACROS_550', 'TORUM_785_CUMMINS', 'RSM_F2650_MTU',
                                      'PLN_3_35', 'PNU_8_40', 'SZ_3_6_PRIMA', 'STV_8K',
                                      'OP_2000_18_RUSLAN', 'HEADER_POWER_STREAM',
                                      'AVR_SPIRIT_5200', 'KDP_3000_FT40', 'FEED_MIXER_MV230'
                           ));

UPDATE catalog_offer
SET offer_url = '-'
WHERE source_id = (SELECT id
                   FROM catalog_source
                   WHERE code = 'SVOE_FERMERSTVO');

COMMIT;
