# ML API Examples - Примеры использования

## Примеры запросов к ML API

### 1. Получение списка районов

**Request:**
```bash
curl -X GET "http://localhost:5000/districts"
```

**Response:**
```json
[
  {
    "district": "Свердловский",
    "property_types": ["Квартира", "Жилой дом"],
    "avg_price": 52000.50,
    "min_price": 35000.00,
    "max_price": 75000.00,
    "data_points": 156
  },
  {
    "district": "Ленинский",
    "property_types": ["Квартира"],
    "avg_price": 48000.25,
    "min_price": 32000.00,
    "max_price": 68000.00,
    "data_points": 124
  }
]
```

### 2. Прогнозирование цен (с текущей ценой)

**Request:**
```bash
curl -X POST "http://localhost:5000/predict" \
  -H "Content-Type: application/json" \
  -d '{
    "district": "Свердловский",
    "property_type": "Квартира",
    "current_price_per_sqm": 55000
  }'
```

**Response:**
```json
{
  "district": "Свердловский",
  "property_type": "Квартира",
  "current_price_per_sqm": 55000.00,
  "predicted_price_5_years": 68500.00,
  "predicted_price_10_years": 82750.00,
  "growth_5_years_percent": 24.55,
  "growth_10_years_percent": 50.45,
  "annual_growth_rate": 5.05,
  "confidence_interval_5y": {
    "lower": 62000.00,
    "upper": 75000.00
  },
  "confidence_interval_10y": {
    "lower": 72000.00,
    "upper": 93500.00
  },
  "trend": "растущий",
  "recommendation": "Отличная инвестиционная возможность! Прогнозируется рост на 50.5% за 10 лет. Растущий тренд указывает на стабильное развитие района."
}
```

### 3. Прогнозирование цен (без текущей цены)

**Request:**
```bash
curl -X POST "http://localhost:5000/predict" \
  -H "Content-Type: application/json" \
  -d '{
    "district": "Ленинский",
    "property_type": "Квартира"
  }'
```

**Response:**
```json
{
  "district": "Ленинский",
  "property_type": "Квартира",
  "current_price_per_sqm": 48250.00,
  "predicted_price_5_years": 54800.00,
  "predicted_price_10_years": 61350.00,
  "growth_5_years_percent": 13.58,
  "growth_10_years_percent": 27.15,
  "annual_growth_rate": 2.72,
  "confidence_interval_5y": {
    "lower": 49500.00,
    "upper": 60100.00
  },
  "confidence_interval_10y": {
    "lower": 53000.00,
    "upper": 69700.00
  },
  "trend": "стабильный",
  "recommendation": "Хорошие перспективы роста (27.2% за 10 лет). Район показывает стабильный тренд развития."
}
```

### 4. Проверка здоровья сервиса

**Request:**
```bash
curl -X GET "http://localhost:5000/health"
```

**Response:**
```json
{
  "status": "healthy",
  "models_loaded": 12,
  "timestamp": "2026-05-05T10:30:45.123456"
}
```

### 5. Информация о сервисе

**Request:**
```bash
curl -X GET "http://localhost:5000/"
```

**Response:**
```json
{
  "service": "Real Estate Price Prediction API",
  "version": "1.0.0",
  "status": "running",
  "models_loaded": 12,
  "endpoints": {
    "predict": "/predict",
    "districts": "/districts",
    "health": "/health"
  }
}
```

## Примеры запросов к Spring Boot API

### 1. Получение прогноза через Spring Boot

**Request:**
```bash
curl -X POST "http://localhost:8082/api/ml/predict" \
  -H "Content-Type: application/json" \
  -d '{
    "district": "Свердловский",
    "propertyType": "Квартира",
    "currentPricePerSqm": 55000
  }'
```

**Response:** (такой же формат, как у Python API)

### 2. Получение районов через Spring Boot

**Request:**
```bash
curl -X GET "http://localhost:8082/api/ml/districts"
```

### 3. Проверка доступности ML сервиса

**Request:**
```bash
curl -X GET "http://localhost:8082/api/ml/health"
```

**Response:**
```json
{
  "ml_service_available": true,
  "status": "healthy"
}
```

## Примеры использования в JavaScript (Frontend)

### 1. Получение списка районов

```javascript
import MLPredictionService from '@/services/MLPredictionService';

async function loadDistricts() {
  try {
    const districts = await MLPredictionService.getAvailableDistricts();
    console.log('Районы:', districts);
  } catch (error) {
    console.error('Ошибка:', error.message);
  }
}
```

### 2. Получение прогноза

```javascript
import MLPredictionService from '@/services/MLPredictionService';

async function getPrediction() {
  try {
    const request = {
      district: 'Свердловский',
      propertyType: 'Квартира',
      currentPricePerSqm: 55000
    };
    
    const prediction = await MLPredictionService.predictPrice(request);
    console.log('Прогноз:', prediction);
    console.log('Рост за 10 лет:', prediction.growth10YearsPercent + '%');
  } catch (error) {
    console.error('Ошибка:', error.message);
  }
}
```

### 3. Проверка доступности сервиса

```javascript
import MLPredictionService from '@/services/MLPredictionService';

async function checkService() {
  try {
    const health = await MLPredictionService.checkHealth();
    if (health.ml_service_available) {
      console.log('ML сервис доступен');
    } else {
      console.log('ML сервис недоступен');
    }
  } catch (error) {
    console.error('Ошибка проверки:', error.message);
  }
}
```

## Примеры использования в Python

### 1. Тестовый скрипт

```python
import requests
import json

BASE_URL = "http://localhost:5000"

# Получение районов
response = requests.get(f"{BASE_URL}/districts")
districts = response.json()
print("Доступные районы:", len(districts))

# Прогнозирование
prediction_request = {
    "district": "Свердловский",
    "property_type": "Квартира",
    "current_price_per_sqm": 55000
}

response = requests.post(
    f"{BASE_URL}/predict",
    json=prediction_request
)

prediction = response.json()
print(f"Текущая цена: {prediction['current_price_per_sqm']} сом/кв.м")
print(f"Прогноз на 5 лет: {prediction['predicted_price_5_years']} сом/кв.м")
print(f"Прогноз на 10 лет: {prediction['predicted_price_10_years']} сом/кв.м")
print(f"Рост за 10 лет: {prediction['growth_10_years_percent']}%")
print(f"Рекомендация: {prediction['recommendation']}")
```

## Обработка ошибок

### Ошибка: Район не найден

**Request:**
```bash
curl -X POST "http://localhost:5000/predict" \
  -H "Content-Type: application/json" \
  -d '{
    "district": "НесуществующийРайон",
    "property_type": "Квартира"
  }'
```

**Response (404):**
```json
{
  "detail": "Модель для района 'НесуществующийРайон' и типа 'Квартира' не найдена. Доступные районы: /districts"
}
```

### Ошибка: Неверный формат данных

**Request:**
```bash
curl -X POST "http://localhost:5000/predict" \
  -H "Content-Type: application/json" \
  -d '{
    "district": "Свердловский"
  }'
```

**Response (422):**
```json
{
  "detail": [
    {
      "loc": ["body", "property_type"],
      "msg": "field required",
      "type": "value_error.missing"
    }
  ]
}
```

## Swagger UI

Для интерактивного тестирования API откройте:
```
http://localhost:5000/docs
```

Swagger UI предоставляет:
- Полную документацию всех endpoints
- Возможность тестировать запросы прямо в браузере
- Схемы данных (request/response models)
- Примеры запросов и ответов

## Postman Collection

Вы можете импортировать эти примеры в Postman для удобного тестирования:

1. Создайте новую коллекцию "ML Price Prediction API"
2. Добавьте запросы из примеров выше
3. Настройте переменные окружения:
   - `ml_service_url`: `http://localhost:5000`
   - `backend_url`: `http://localhost:8082`

## Производительность

Типичное время ответа:
- `/districts`: ~50ms
- `/predict`: ~200-500ms (зависит от сложности модели)
- `/health`: ~10ms

## Лимиты

- Максимальный размер запроса: 1MB
- Timeout: 30 секунд
- Concurrent requests: без ограничений (зависит от ресурсов сервера)

## Безопасность

В production рекомендуется:
1. Добавить аутентификацию (JWT tokens)
2. Настроить CORS для конкретных доменов
3. Добавить rate limiting
4. Использовать HTTPS
5. Валидировать все входные данные
