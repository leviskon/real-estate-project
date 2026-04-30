-- Real Estate Database Sample Data with CORRECT enum values
-- Encoding: UTF-8

-- ============================================
-- ОЧИСТКА СУЩЕСТВУЮЩИХ ДАННЫХ
-- ============================================
DELETE FROM real_estate_changes_histories;
DELETE FROM real_estate_images;
DELETE FROM real_estate_communications;
DELETE FROM real_estates;
DELETE FROM users WHERE role != 'ADMIN';
DELETE FROM sub_districts;
DELETE FROM districts;
DELETE FROM series;
DELETE FROM apartment_complexes;
DELETE FROM communications;

-- ============================================
-- 1. DISTRICTS (Районы Бишкека)
-- ============================================
INSERT INTO districts (id, name, is_deleted, create_date_time, update_date_time) VALUES
(1, 'Ленинский район', false, NOW(), NOW()),
(2, 'Свердловский район', false, NOW(), NOW()),
(3, 'Первомайский район', false, NOW(), NOW()),
(4, 'Октябрьский район', false, NOW(), NOW());

-- ============================================
-- 2. SUB_DISTRICTS (Микрорайоны)
-- ============================================
INSERT INTO sub_districts (id, name, district_id, is_deleted, create_date_time, update_date_time) VALUES
(1, 'Центр', 1, false, NOW(), NOW()),
(2, 'Восток-5', 1, false, NOW(), NOW()),
(3, 'Джал', 2, false, NOW(), NOW()),
(4, 'Кок-Жар', 2, false, NOW(), NOW()),
(5, 'Асанбай', 3, false, NOW(), NOW()),
(6, 'Тунгуч', 3, false, NOW(), NOW()),
(7, 'Ак-Орго', 4, false, NOW(), NOW()),
(8, 'Аламедин-1', 4, false, NOW(), NOW()),
(9, 'Ак-Босого', 4, false, NOW(), NOW()),
(10, 'Арча-Бешик', 4, false, NOW(), NOW()),
(11, 'Кызыл-Аскер', 4, false, NOW(), NOW());

-- ============================================
-- 3. SERIES (Серии домов)
-- ============================================
INSERT INTO series (id, name, is_deleted, create_date_time, update_date_time) VALUES
(1, '104 серия', false, NOW(), NOW()),
(2, '105 серия', false, NOW(), NOW()),
(3, '106 серия', false, NOW(), NOW()),
(4, 'Хрущевка', false, NOW(), NOW()),
(5, 'Сталинка', false, NOW(), NOW()),
(6, 'Индивидуальный проект', false, NOW(), NOW()),
(7, 'Малосемейка', false, NOW(), NOW()),
(8, 'Элитка', false, NOW(), NOW());

-- ============================================
-- 4. APARTMENT_COMPLEXES (Жилые комплексы)
-- ============================================
INSERT INTO apartment_complexes (id, name, is_deleted, create_date_time, update_date_time) VALUES
(1, 'Асанбай Сити', false, NOW(), NOW()),
(2, 'Аврора', false, NOW(), NOW()),
(3, 'Дордой Плаза', false, NOW(), NOW()),
(4, 'Элит Хаус', false, NOW(), NOW());

-- ============================================
-- 5. COMMUNICATIONS (Коммуникации)
-- ============================================
INSERT INTO communications (id, name, is_deleted, create_date_time, update_date_time) VALUES
(1, 'Электричество', false, NOW(), NOW()),
(2, 'Газ', false, NOW(), NOW()),
(3, 'Вода', false, NOW(), NOW()),
(4, 'Канализация', false, NOW(), NOW()),
(5, 'Интернет', false, NOW(), NOW()),
(6, 'Отопление', false, NOW(), NOW());

-- ============================================
-- 6. USERS (Риелторы/Агенты) - CORRECT: role='AGENT', phone_number not phone
-- ============================================
INSERT INTO users (id, full_name, email, phone_number, password, role, is_deleted, create_date_time, update_date_time) VALUES
(2, 'Токтогулова Айгуль', 'aigul@realestate.kg', '+996777234567', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'AGENT', false, NOW(), NOW()),
(3, 'Исаков Бекжан', 'bekzhan@realestate.kg', '+996555345678', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'AGENT', false, NOW(), NOW()),
(4, 'Жумабаева Нургуль', 'nurgul@realestate.kg', '+996700456789', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'AGENT', false, NOW(), NOW()),
(5, 'Мамытов Эрлан', 'erlan@realestate.kg', '+996555567890', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'AGENT', false, NOW(), NOW());

-- ============================================
-- 7. REAL_ESTATES - CORRECT enum values and column names
-- type: APARTMENT, HOUSE, COMMERCIAL, PLOT
-- furniture: WITH_FURNITURE, WITHOUT_FURNITURE, WITH_FURNITURE_AND_TECHNIQUE, PARTLY_WITH_FURNITURE
-- commercial_real_estate_type: OFFICE, READY_BUSINESS, SHOP, BASEMENT
-- ============================================
INSERT INTO real_estates (id, type, deal_type, state, series_id, floors_amount, floor, rooms_amount, plot_area, area, 
sub_district_id, document_type, price, hand_price, furniture, payment_type, status, offer_type, 
owner_full_name, owner_phone, owner_additional_phone, address, video_link, description, note, realtor_id, is_deleted, create_date_time, update_date_time) VALUES

-- Квартира 1: 3-комнатная вторичка
(1, 'APARTMENT', 'SALE', 'GOOD', 2, 9, 5, 3, NULL, 65.5, 1, 'RED_BOOK', 85000, 83000, 'PARTLY_WITH_FURNITURE', 
'CASH', 'USUAL', 'OWNER', 'Касымова Гульнара', '+996555111222', NULL, 'ул. Киевская 125', NULL,
'Продается отличная 3-комнатная квартира в центре города. Квартира в хорошем состоянии, с ремонтом.', 
'Торг уместен', 2, false, NOW(), NOW()),

-- Квартира 2: 2-комнатная новостройка
(2, 'APARTMENT', 'SALE', 'PASSED_PSO', 8, 12, 8, 2, NULL, 58.0, 5, 'DDU', 95000, NULL, 'WITHOUT_FURNITURE', 
'INSTALLMENTS_POSSIBLE', 'USUAL', 'CONTRACTOR', 'Абдыкадыров Талант', '+996777222333', NULL, 'ЖК Асанбай Сити, корпус 3', NULL,
'Новая 2-комнатная квартира в современном ЖК Асанбай Сити. Панорамные окна, высокие потолки 3м.', 
'Рассрочка от застройщика', 3, false, NOW(), NOW()),

-- Квартира 3: 4-комнатная сталинка
(3, 'APARTMENT', 'SALE', 'EURO_REPAIR', 5, 3, 2, 4, NULL, 95.0, 2, 'RED_BOOK', 145000, 142000, 'WITH_FURNITURE_AND_TECHNIQUE', 
'CASH', 'USUAL', 'OWNER', 'Турдубаев Нурбек', '+996555333444', '+996700333444', 'ул. Токтогула 87', NULL,
'Сталинка в отличном состоянии! 4 комнаты, высокие потолки 3.2м, толстые стены.', 
'Срочная продажа', 2, false, NOW(), NOW()),

-- Квартира 4: Студия новостройка
(4, 'APARTMENT', 'SALE', 'UNDER_CONSTRUCTION_PSO', 6, 16, 12, 1, NULL, 42.0, 8, 'DDU', 62000, NULL, 'WITHOUT_FURNITURE', 
'CASH', 'USUAL', 'REALTOR', 'Жолдошева Айжан', '+996700444555', NULL, 'ЖК Аврора, блок Б', NULL,
'Студия в новом ЖК Аврора. Свободная планировка, панорамное остекление.', 
'Ипотека от банков', 4, false, NOW(), NOW()),

-- Квартира 5: 2-комнатная хрущевка
(5, 'APARTMENT', 'SALE', 'MIDDLE', 4, 5, 3, 2, NULL, 48.0, 4, 'RED_BOOK', 55000, 54000, 'PARTLY_WITH_FURNITURE', 
'CASH', 'USUAL', 'BROKER', 'Мамбетов Азамат', '+996555444555', NULL, 'мкр. Кок-Жар, дом 45', NULL,
'Хрущевка 2 комнаты, косметический ремонт. Теплая, уютная квартира.', 
NULL, 5, false, NOW(), NOW()),

-- Квартира 6: Аренда 2-комнатная
(6, 'APARTMENT', 'RENT', 'GOOD', 2, 9, 7, 2, NULL, 55.0, 1, NULL, 500, NULL, 'WITH_FURNITURE_AND_TECHNIQUE', 
'CASH', 'USUAL', 'OWNER', 'Сулайманова Жанара', '+996777555666', NULL, 'ул. Абдрахманова 156', NULL,
'Сдается 2-комнатная квартира в центре. Полностью меблирована, вся техника.', 
'Оплата помесячно', 2, false, NOW(), NOW()),

-- Квартира 7: Аренда элитная
(7, 'APARTMENT', 'RENT', 'DESIGN', 8, 14, 10, 3, NULL, 78.0, 5, NULL, 800, NULL, 'WITH_FURNITURE_AND_TECHNIQUE', 
'CASH', 'USUAL', 'REALTOR', 'Бекмуратов Эрлан', '+996555666777', '+996700666777', 'ЖК Асанбай Сити, корпус 1', NULL,
'Элитная 3-комнатная квартира в ЖК Асанбай Сити. Дизайнерский ремонт.', 
'Только для семьи', 3, false, NOW(), NOW()),

-- Дом 8: 2-этажный дом
(8, 'HOUSE', 'SALE', 'GOOD', 6, 2, NULL, 5, 4.0, 180.0, 7, 'RED_BOOK', 185000, 180000, 'PARTLY_WITH_FURNITURE', 
'CASH', 'USUAL', 'OWNER', 'Токтосунов Марат', '+996555777888', '+996700777888', 'мкр. Ак-Орго, ул. Садовая 23', NULL,
'Продается 2-этажный дом 180м² на участке 4 сотки. 5 комнат, 2 санузла, гараж.', 
'Возможен обмен', 4, false, NOW(), NOW()),

-- Дом 9: Новый дом
(9, 'HOUSE', 'SALE', 'PASSED_PSO', 6, 2, NULL, 6, 6.0, 220.0, 10, 'DDU', 280000, NULL, 'WITHOUT_FURNITURE', 
'INSTALLMENTS_POSSIBLE', 'USUAL', 'CONTRACTOR', 'Асанов Бакыт', '+996777888999', NULL, 'мкр. Арча-Бешик, ул. Новая 45', NULL,
'Новый дом под ключ! 220м², 6 комнат, 3 санузла. Современная планировка.', 
'Рассрочка на 3 года', 5, false, NOW(), NOW()),

-- Участок 10
(10, 'PLOT', 'SALE', NULL, NULL, NULL, NULL, NULL, 8.0, NULL, 9, 'RED_BOOK', 95000, 92000, NULL, 
'CASH', 'USUAL', 'OWNER', 'Кадыров Темирлан', '+996700111222', NULL, 'мкр. Ак-Босого, ул. Полевая', NULL,
'Продается земельный участок 8 соток под строительство. Все коммуникации рядом.', 
'Документы готовы', 5, false, NOW(), NOW()),

-- Участок 11
(11, 'PLOT', 'SALE', NULL, NULL, NULL, NULL, NULL, 12.0, NULL, 11, 'RED_BOOK', 145000, NULL, NULL, 
'CASH', 'USUAL', 'REALTOR', 'Осмонова Гульмира', '+996555222333', '+996777222333', 'мкр. Кызыл-Аскер, массив Ынтымак', NULL,
'Земельный участок 12 соток в перспективном районе. Тихое место, чистый воздух.', 
'Красивый вид', 2, false, NOW(), NOW());

-- Вставка коммерческой недвижимости с правильными типами
INSERT INTO real_estates (id, type, deal_type, state, commercial_real_estate_type, floors_amount, floor, plot_area, area, 
sub_district_id, document_type, price, hand_price, payment_type, status, offer_type, 
owner_full_name, owner_phone, owner_additional_phone, address, video_link, description, note, realtor_id, is_deleted, create_date_time, update_date_time) VALUES

-- Офис 12
(12, 'COMMERCIAL', 'SALE', 'EURO_REPAIR', 'OFFICE', 3, 1, NULL, 120.0, 1, 'RED_BOOK', 220000, 215000, 
'CASH', 'USUAL', 'OWNER', 'Исмаилов Руслан', '+996555888999', '+996700888999', 'ул. Чуй 265', NULL,
'Офисное помещение 120м² в центре города на ул. Чуй. Отдельный вход, парковка.', 
'Собственник', 2, false, NOW(), NOW()),

-- Магазин 13
(13, 'COMMERCIAL', 'RENT', 'GOOD', 'SHOP', 1, 1, NULL, 80.0, 3, NULL, 1500, NULL, 
'CASH', 'USUAL', 'BROKER', 'Мамытова Айнура', '+996777999000', NULL, 'ТЦ Дордой Плаза, бутик 125', NULL,
'Сдается торговое помещение 80м² в ТЦ Дордой Плаза. Первая линия, высокая проходимость.', 
'Коммунальные включены', 3, false, NOW(), NOW()),

-- Готовый бизнес 14
(14, 'COMMERCIAL', 'SALE', 'DESIGN', 'READY_BUSINESS', 1, 1, NULL, 150.0, 1, 'RED_BOOK', 350000, 340000, 
'CASH', 'URGENT', 'REALTOR', 'Сатаров Азамат', '+996700999888', NULL, 'ул. Московская 123', NULL,
'Продается действующее кафе 150м². Полностью оборудовано, есть клиентская база.', 
'Срочно', 4, false, NOW(), NOW()),

-- Подвальное помещение 15
(15, 'COMMERCIAL', 'RENT', 'MIDDLE', 'BASEMENT', 1, -1, NULL, 100.0, 4, NULL, 800, NULL, 
'CASH', 'USUAL', 'CONTRACTOR', 'Токтомушев Нурбек', '+996555777666', NULL, 'мкр. Кок-Жар, дом 89', NULL,
'Сдается подвальное помещение 100м². Подходит под склад, мастерскую.', 
NULL, 5, false, NOW(), NOW());

-- ============================================
-- 8. REAL_ESTATE_COMMUNICATIONS
-- ============================================
INSERT INTO real_estate_communications (real_estate_id, communication_id, is_deleted, create_date_time, update_date_time) VALUES
-- Квартира 1
(1, 1, false, NOW(), NOW()),
(1, 2, false, NOW(), NOW()),
(1, 3, false, NOW(), NOW()),
(1, 4, false, NOW(), NOW()),
(1, 5, false, NOW(), NOW()),
(1, 6, false, NOW(), NOW()),
-- Квартира 2
(2, 1, false, NOW(), NOW()),
(2, 3, false, NOW(), NOW()),
(2, 4, false, NOW(), NOW()),
(2, 5, false, NOW(), NOW()),
(2, 6, false, NOW(), NOW()),
-- Квартира 3
(3, 1, false, NOW(), NOW()),
(3, 2, false, NOW(), NOW()),
(3, 3, false, NOW(), NOW()),
(3, 4, false, NOW(), NOW()),
(3, 5, false, NOW(), NOW()),
(3, 6, false, NOW(), NOW()),
-- Квартира 4
(4, 1, false, NOW(), NOW()),
(4, 3, false, NOW(), NOW()),
(4, 4, false, NOW(), NOW()),
(4, 5, false, NOW(), NOW()),
-- Квартира 5
(5, 1, false, NOW(), NOW()),
(5, 2, false, NOW(), NOW()),
(5, 3, false, NOW(), NOW()),
(5, 4, false, NOW(), NOW()),
(5, 6, false, NOW(), NOW()),
-- Квартира 6
(6, 1, false, NOW(), NOW()),
(6, 3, false, NOW(), NOW()),
(6, 4, false, NOW(), NOW()),
(6, 5, false, NOW(), NOW()),
(6, 6, false, NOW(), NOW()),
-- Квартира 7
(7, 1, false, NOW(), NOW()),
(7, 2, false, NOW(), NOW()),
(7, 3, false, NOW(), NOW()),
(7, 4, false, NOW(), NOW()),
(7, 5, false, NOW(), NOW()),
(7, 6, false, NOW(), NOW()),
-- Дом 8
(8, 1, false, NOW(), NOW()),
(8, 2, false, NOW(), NOW()),
(8, 3, false, NOW(), NOW()),
(8, 4, false, NOW(), NOW()),
(8, 5, false, NOW(), NOW()),
-- Дом 9
(9, 1, false, NOW(), NOW()),
(9, 2, false, NOW(), NOW()),
(9, 3, false, NOW(), NOW()),
(9, 4, false, NOW(), NOW()),
(9, 5, false, NOW(), NOW()),
-- Участок 10
(10, 1, false, NOW(), NOW()),
-- Участок 11
(11, 1, false, NOW(), NOW()),
-- Офис 12
(12, 1, false, NOW(), NOW()),
(12, 3, false, NOW(), NOW()),
(12, 4, false, NOW(), NOW()),
(12, 5, false, NOW(), NOW()),
(12, 6, false, NOW(), NOW()),
-- Магазин 13
(13, 1, false, NOW(), NOW()),
(13, 3, false, NOW(), NOW()),
(13, 5, false, NOW(), NOW()),
-- Готовый бизнес 14
(14, 1, false, NOW(), NOW()),
(14, 2, false, NOW(), NOW()),
(14, 3, false, NOW(), NOW()),
(14, 4, false, NOW(), NOW()),
(14, 5, false, NOW(), NOW()),
-- Подвальное помещение 15
(15, 1, false, NOW(), NOW()),
(15, 3, false, NOW(), NOW());

-- Обновление sequences
SELECT setval('districts_id_seq', (SELECT MAX(id) FROM districts));
SELECT setval('sub_districts_id_seq', (SELECT MAX(id) FROM sub_districts));
SELECT setval('series_id_seq', (SELECT MAX(id) FROM series));
SELECT setval('apartment_complexes_id_seq', (SELECT MAX(id) FROM apartment_complexes));
SELECT setval('communications_id_seq', (SELECT MAX(id) FROM communications));
SELECT setval('users_id_seq', (SELECT MAX(id) FROM users));
SELECT setval('real_estates_id_seq', (SELECT MAX(id) FROM real_estates));
