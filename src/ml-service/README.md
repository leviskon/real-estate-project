# Real Estate Price Prediction ML Service

Микросервис машинного обучения для прогнозирования цен на недвижимость.

## 🚀 Быстрый старт

### 1. Установка зависимостей

```bash
pip install -r requirements.txt
```

### 2. Запуск сервиса

```bash
python app.py
```

Или через uvicorn:

```bash
uvicorn app:app --host 0.0.0.0 --port 5000 --reload
```

Сервис будет доступен по адресу: `http://localhost:5000`

## 📚 API Endpoints

### GET `/`
Информация о сервисе

### GET `/health`
Проверка здоровья сервиса

### GET `/districts`
Получение списка доступных районов и типов недвижимости

**Ответ:**
```json
[
  {
    "district": "Аламудунский",
    "property_types": ["Квартира", "Жилой дом"],
    "avg_price": 15000.0,
    "min_price": 12000.0,
    "max_price": 18000.0,
    "data_points": 120
  }
]
```

### POST `/predict`
Прогнозирование цен на недвижимость

**Запрос:**
```json
{
  "district": "Аламудунский",
  "property_type": "Квартира",
  "current_price_per_sqm": 15000.0
}
```

**Ответ:**
```json
{
  "district": "Аламудунский",
  "property_type": "Квартира",
  "current_price_per_sqm": 15000.0,
  "predicted_price_5_years": 18500.0,
  "predicted_price_10_years": 22000.0,
  "growth_5_years_percent": 23.33,
  "growth_10_years_percent": 46.67,
  "annual_growth_rate": 4.67,
  "confidence_interval_5y": {
    "lower": 17000.0,
    "upper": 20000.0
  },
  "confidence_interval_10y": {
    "lower": 19500.0,
    "upper": 24500.0
  },
  "trend": "растущий",
  "recommendation": "Отличная инвестиционная возможность! Прогнозируется рост на 46.7% за 10 лет."
}
```

## 🔧 Технологии

- **FastAPI** - современный веб-фреймворк
- **Prophet** - библиотека Facebook для прогнозирования временных рядов
- **Pandas** - обработка данных
- **Scikit-learn** - машинное обучение
- **Uvicorn** - ASGI сервер

## 📊 Данные

Сервис использует файл `gosreg_data_full.csv` с историческими данными о ценах на недвижимость.

**Структура CSV:**
- Район - название района
- Вид_недвижимости - тип недвижимости (Квартира, Жилой дом)
- Цена_сом_кв_м - цена за квадратный метр в сомах
- Месяц - месяц
- Год - год
- Дата - дата в формате YYYY-MM-DD

## 🧪 Тестирование

### Через curl:

```bash
# Получить список районов
curl http://localhost:5000/districts

# Прогноз цены
curl -X POST http://localhost:5000/predict \
  -H "Content-Type: application/json" \
  -d '{
    "district": "Аламудунский",
    "property_type": "Квартира",
    "current_price_per_sqm": 15000
  }'
```

### Через браузер:

Откройте `http://localhost:5000/docs` для интерактивной документации Swagger UI

## 🐳 Docker (опционально)

```bash
docker build -t ml-service .
docker run -p 5000:5000 ml-service
```

## 📝 Логи

Сервис выводит подробные логи о процессе обучения моделей и прогнозирования.

## ⚠️ Важно

- Модели обучаются при запуске сервиса (может занять 1-2 минуты)
- Для каждого района и типа недвижимости создается отдельная модель
- Минимум 24 точки данных (2 года) для обучения модели
