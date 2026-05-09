# ML Service Setup Guide

## Установка и запуск ML сервиса для прогнозирования цен на недвижимость

### Требования

- Python 3.8 или выше
- pip (менеджер пакетов Python)

### Шаг 1: Установка зависимостей

Откройте терминал в папке `src/ml-service` и выполните:

```bash
# Установка всех необходимых библиотек
pip install -r requirements.txt
```

Это установит:
- FastAPI - веб-фреймворк для API
- Prophet - библиотека для прогнозирования временных рядов от Facebook
- pandas - для работы с данными
- numpy - для численных вычислений
- uvicorn - ASGI сервер для запуска FastAPI

### Шаг 2: Проверка данных

Убедитесь, что файл `gosreg_data_full.csv` находится в папке `src/ml-service`.

Структура CSV файла должна быть:
- **Район** - название района
- **Вид_недвижимости** - тип недвижимости (Квартира, Жилой дом)
- **Цена_сом_кв_м** - цена за квадратный метр в сомах
- **Месяц** - месяц
- **Год** - год
- **Дата** - дата в формате YYYY-MM-DD

### Шаг 3: Запуск ML сервиса

```bash
# Запуск сервиса
python app.py
```

Или используя uvicorn напрямую:

```bash
uvicorn app:app --host 0.0.0.0 --port 5000 --reload
```

Сервис запустится на `http://localhost:5000`

### Шаг 4: Проверка работы

После запуска сервиса:

1. Откройте браузер и перейдите на `http://localhost:5000`
2. Вы должны увидеть JSON с информацией о сервисе
3. Документация API доступна на `http://localhost:5000/docs`

### Шаг 5: Запуск Spring Boot приложения

После запуска ML сервиса, запустите Spring Boot приложение:

```bash
# В корневой папке проекта
mvn spring-boot:run -Dspring-boot.run.profiles=aseldev
```

### Шаг 6: Запуск Frontend

```bash
# В папке src/frontend
npm install
npm run serve
```

### Тестирование

Вы можете протестировать API используя скрипт `test_api.py`:

```bash
python test_api.py
```

### Endpoints API

#### 1. Получить прогноз цен
```
POST /predict
Content-Type: application/json

{
  "district": "Свердловский",
  "property_type": "Квартира",
  "current_price_per_sqm": 50000
}
```

#### 2. Получить список районов
```
GET /districts
```

#### 3. Проверка здоровья сервиса
```
GET /health
```

### Troubleshooting

#### Ошибка: "ModuleNotFoundError: No module named 'prophet'"

Решение:
```bash
pip install prophet
```

Если не помогает, попробуйте:
```bash
pip install pystan==2.19.1.1
pip install prophet
```

#### Ошибка: "FileNotFoundError: gosreg_data_full.csv"

Решение: Убедитесь, что CSV файл находится в той же папке, что и `app.py`

#### Ошибка: "Address already in use"

Решение: Порт 5000 уже занят. Либо остановите процесс на этом порту, либо измените порт в `app.py`:
```python
uvicorn.run(app, host="0.0.0.0", port=5001)  # Используйте другой порт
```

И обновите `application-aseldev.properties`:
```properties
ml.service.url=http://localhost:5001
```

#### ML сервис недоступен из Spring Boot

Решение:
1. Убедитесь, что ML сервис запущен (`http://localhost:5000/health` должен отвечать)
2. Проверьте настройку в `application-aseldev.properties`:
   ```properties
   ml.service.url=http://localhost:5000
   ```
3. Проверьте, что нет блокировки firewall

### Использование Docker (опционально)

Если хотите запустить ML сервис в Docker:

```bash
# Сборка образа
docker build -t ml-service .

# Запуск контейнера
docker run -p 5000:5000 ml-service
```

### Архитектура

```
┌─────────────┐      HTTP      ┌──────────────┐      HTTP      ┌─────────────┐
│   Vue.js    │ ──────────────> │ Spring Boot  │ ──────────────> │  Python ML  │
│  Frontend   │                 │   Backend    │                 │   Service   │
└─────────────┘                 └──────────────┘                 └─────────────┘
   Port 8080                        Port 8082                        Port 5000
```

### Примечания

- ML сервис обучает модели при запуске, это может занять 1-2 минуты
- Модели используют алгоритм Prophet от Facebook для прогнозирования временных рядов
- Прогнозы включают доверительные интервалы (95%)
- Для каждого района и типа недвижимости обучается отдельная модель

### Дополнительная информация

- Документация FastAPI: https://fastapi.tiangolo.com/
- Документация Prophet: https://facebook.github.io/prophet/
- Swagger UI доступен на: http://localhost:5000/docs
