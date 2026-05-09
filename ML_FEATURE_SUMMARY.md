# ML Price Prediction Feature - Implementation Summary

## Обзор

Добавлена новая функция прогнозирования цен на недвижимость с использованием машинного обучения. Функция доступна через новую кнопку "Прогноз цен" в header приложения.

## Архитектура решения

### Микросервисная архитектура

```
┌──────────────────┐
│   Vue.js 3       │  Frontend (Port 8080)
│   Frontend       │  - Форма выбора района и типа
└────────┬─────────┘  - Отображение прогнозов
         │ HTTP
         ▼
┌──────────────────┐
│  Spring Boot     │  Backend (Port 8082)
│  REST API        │  - Контроллер /api/ml/*
└────────┬─────────┘  - Сервис интеграции с ML
         │ HTTP
         ▼
┌──────────────────┐
│  Python FastAPI  │  ML Service (Port 5000)
│  Prophet ML      │  - Модели прогнозирования
└──────────────────┘  - Обработка временных рядов
```

## Созданные файлы

### Backend (Spring Boot)

1. **MLPredictionController.java**
   - Путь: `src/main/java/com/real_estate/main/controllers/MLPredictionController.java`
   - Endpoints:
     - `POST /api/ml/predict` - получение прогноза
     - `GET /api/ml/districts` - список районов
     - `GET /api/ml/health` - проверка доступности ML сервиса

2. **MLPredictionService.java** (интерфейс)
   - Путь: `src/main/java/com/real_estate/main/services/ml/MLPredictionService.java`
   - Методы для работы с ML сервисом

3. **MLPredictionServiceImpl.java** (реализация)
   - Путь: `src/main/java/com/real_estate/main/services/ml/impl/MLPredictionServiceImpl.java`
   - Интеграция с Python ML сервисом через RestTemplate
   - Обработка ошибок и маппинг данных

4. **DTOs (Data Transfer Objects)**
   - `MLPredictionRequestDTO.java` - запрос на прогноз
   - `MLPredictionResponseDTO.java` - ответ с прогнозом
   - `MLDistrictInfoDTO.java` - информация о районе

5. **Конфигурация**
   - Обновлен `Main.java` - добавлен RestTemplate bean
   - Обновлен `application-aseldev.properties` - добавлен `ml.service.url=http://localhost:5000`

### ML Service (Python)

1. **app.py**
   - Путь: `src/ml-service/app.py`
   - FastAPI приложение
   - Использует Prophet для прогнозирования временных рядов
   - Endpoints:
     - `POST /predict` - прогнозирование цен
     - `GET /districts` - список районов с данными
     - `GET /health` - проверка здоровья сервиса
     - `GET /` - информация о сервисе

2. **requirements.txt**
   - Путь: `src/ml-service/requirements.txt`
   - Зависимости Python:
     - fastapi
     - uvicorn
     - prophet
     - pandas
     - numpy
     - scikit-learn
     - joblib

3. **Dockerfile**
   - Путь: `src/ml-service/Dockerfile`
   - Для контейнеризации ML сервиса

4. **test_api.py**
   - Путь: `src/ml-service/test_api.py`
   - Скрипт для тестирования API

5. **README.md & SETUP.md**
   - Документация по установке и использованию

### Frontend (Vue.js 3)

1. **PricePredictionView.vue**
   - Путь: `src/frontend/src/views/PricePredictionView.vue`
   - Компонент страницы прогнозирования
   - Функции:
     - Выбор района и типа недвижимости
     - Ввод текущей цены (опционально)
     - Отображение прогнозов на 5 и 10 лет
     - Визуализация роста цен
     - Доверительные интервалы
     - Рекомендации на основе прогноза

2. **MLPredictionService.js**
   - Путь: `src/frontend/src/services/MLPredictionService.js`
   - Сервис для работы с ML API
   - Методы:
     - `predictPrice()` - получение прогноза
     - `getAvailableDistricts()` - список районов
     - `checkHealth()` - проверка доступности

3. **Обновлен router/index.js**
   - Добавлен маршрут `/price-prediction`

4. **Обновлен App.vue**
   - Добавлена кнопка "Прогноз цен" в header

## Функциональность

### Что делает ML модель

1. **Обучение моделей**
   - При запуске сервиса обучаются модели Prophet для каждого района и типа недвижимости
   - Используются исторические данные из `gosreg_data_full.csv`
   - Минимум 24 точки данных (2 года) для обучения модели

2. **Прогнозирование**
   - Прогноз на 5 лет вперед
   - Прогноз на 10 лет вперед
   - Расчет процента роста/падения цен
   - Среднегодовой темп роста
   - Доверительные интервалы (95%)

3. **Анализ тренда**
   - Растущий тренд (рост > 5% в год)
   - Стабильный тренд (от -2% до 5% в год)
   - Падающий тренд (падение > 2% в год)

4. **Рекомендации**
   - Автоматическая генерация рекомендаций на основе прогноза
   - Учет темпов роста и трендов

### Пример использования

1. Пользователь открывает страницу "Прогноз цен"
2. Выбирает район (например, "Свердловский")
3. Выбирает тип недвижимости (например, "Квартира")
4. Опционально вводит текущую цену за кв.м
5. Нажимает "Получить прогноз"
6. Видит:
   - Текущую цену
   - Прогноз на 5 лет с процентом роста
   - Прогноз на 10 лет с процентом роста
   - Доверительные интервалы
   - Среднегодовой темп роста
   - Рекомендацию по инвестициям

## Запуск системы

### 1. Запуск ML сервиса (Python)

```bash
cd src/ml-service
pip install -r requirements.txt
python app.py
```

Сервис запустится на `http://localhost:5000`

### 2. Запуск Spring Boot backend

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=aseldev
```

Backend запустится на `http://localhost:8082`

### 3. Запуск Vue.js frontend

```bash
cd src/frontend
npm install
npm run serve
```

Frontend запустится на `http://localhost:8080`

## API Endpoints

### Spring Boot API

- `POST /api/ml/predict` - получить прогноз цен
- `GET /api/ml/districts` - получить список районов
- `GET /api/ml/health` - проверить доступность ML сервиса

### Python ML API

- `POST /predict` - прогнозирование цен
- `GET /districts` - список районов с данными
- `GET /health` - проверка здоровья
- `GET /` - информация о сервисе
- `GET /docs` - Swagger UI документация

## Технологии

### Backend
- Spring Boot 2.7.9
- RestTemplate для HTTP клиента
- Lombok для уменьшения boilerplate кода
- Validation API для валидации

### ML Service
- Python 3.8+
- FastAPI - современный веб-фреймворк
- Prophet - библиотека от Facebook для прогнозирования временных рядов
- Pandas - обработка данных
- NumPy - численные вычисления

### Frontend
- Vue.js 3
- Vue Router
- Axios для HTTP запросов
- Современный responsive дизайн

## Особенности реализации

1. **Микросервисная архитектура**
   - ML сервис независим от основного приложения
   - Легко масштабируется
   - Можно обновлять модели без перезапуска основного приложения

2. **Обработка ошибок**
   - Проверка доступности ML сервиса
   - Информативные сообщения об ошибках
   - Graceful degradation при недоступности сервиса

3. **Производительность**
   - Модели обучаются один раз при запуске
   - Быстрые прогнозы (< 1 секунды)
   - Кэширование данных в памяти

4. **UX/UI**
   - Современный градиентный дизайн
   - Адаптивная верстка (responsive)
   - Интерактивные карточки с анимациями
   - Цветовая индикация трендов
   - Понятные визуальные элементы

## Возможные улучшения

1. **Кэширование прогнозов** - сохранение результатов в Redis
2. **Периодическое переобучение** - автоматическое обновление моделей
3. **Графики и визуализация** - добавить Chart.js для графиков
4. **Сравнение районов** - возможность сравнить несколько районов
5. **Экспорт результатов** - сохранение прогнозов в PDF/Excel
6. **История прогнозов** - сохранение и отслеживание прогнозов
7. **Дополнительные факторы** - учет инфраструктуры, транспорта и т.д.

## Тестирование

### Тестирование ML API

```bash
cd src/ml-service
python test_api.py
```

### Ручное тестирование

1. Откройте `http://localhost:5000/docs` - Swagger UI
2. Протестируйте endpoints через интерфейс
3. Проверьте frontend на `http://localhost:8080/price-prediction`

## Troubleshooting

См. файл `src/ml-service/SETUP.md` для решения типичных проблем.

## Заключение

Функция прогнозирования цен полностью интегрирована в приложение и готова к использованию. ML модели используют современный алгоритм Prophet, который хорошо работает с временными рядами и учитывает сезонность.
