# Quick Start Guide - ML Price Prediction Feature

## 🚀 Быстрый запуск

### Шаг 1: Создание виртуального окружения (рекомендуется)

Откройте терминал в папке проекта и выполните:

```bash
cd src/ml-service

# Создание виртуального окружения
python -m venv venv

# Активация виртуального окружения
# Для Windows (PowerShell):
venv\Scripts\Activate.ps1

# Для Windows (CMD):
venv\Scripts\activate.bat

# Для Linux/Mac:
source venv/bin/activate
```

После активации вы увидите `(venv)` в начале строки терминала.

### Шаг 2: Установка Python зависимостей

В активированном виртуальном окружении:

```bash
pip install -r requirements.txt
```

**Примечание:** Установка может занять несколько минут, особенно Prophet.

### Шаг 3: Запуск ML сервиса

Убедитесь, что виртуальное окружение активировано (видите `(venv)` в терминале), затем:

```bash
python app.py
```

Вы должны увидеть:
```
INFO:     Started server process
INFO:     Waiting for application startup.
INFO:     Application startup complete.
INFO:     Uvicorn running on http://0.0.0.0:5000
```

**Важно:** Не закрывайте это окно терминала! ML сервис должен работать постоянно.

### Шаг 4: Проверка ML сервиса

Откройте браузер и перейдите на:
- `http://localhost:5000` - должен показать информацию о сервисе
- `http://localhost:5000/docs` - Swagger UI документация

### Шаг 5: Запуск Spring Boot

Откройте **новый** терминал в корневой папке проекта:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=aseldev
```

Или запустите через IDE (Eclipse/IntelliJ):
- Откройте `Main.java`
- Нажмите Run
- Убедитесь, что активен профиль `aseldev`

### Шаг 6: Запуск Frontend

Откройте **еще один новый** терминал:

```bash
cd src/frontend
npm install  # Только первый раз
npm run serve
```

### Шаг 7: Открытие приложения

Откройте браузер и перейдите на:
```
http://localhost:8080
```

В header вы увидите новую кнопку **"Прогноз цен"** - нажмите на неё!

## 📊 Как использовать

1. **Выберите район** из выпадающего списка
2. **Выберите тип недвижимости** (Квартира или Жилой дом)
3. **Опционально:** введите текущую цену за кв.м
4. Нажмите **"Получить прогноз"**
5. Увидите:
   - Текущую цену
   - Прогноз на 5 лет
   - Прогноз на 10 лет
   - Процент роста
   - Рекомендации

## ✅ Проверка работы

### Тест 1: ML сервис работает

```bash
curl http://localhost:5000/health
```

Должен вернуть:
```json
{
  "status": "healthy",
  "models_loaded": 10,
  "timestamp": "2026-05-05T..."
}
```

### Тест 2: Spring Boot подключен к ML

```bash
curl http://localhost:8082/api/ml/health
```

Должен вернуть:
```json
{
  "ml_service_available": true,
  "status": "healthy"
}
```

### Тест 3: Получение районов

```bash
curl http://localhost:8082/api/ml/districts
```

Должен вернуть список районов с данными.

## 🐛 Решение проблем

### Проблема: "ML сервис недоступен"

**Решение:**
1. Убедитесь, что Python сервис запущен (Шаг 2)
2. Проверьте `http://localhost:5000/health` в браузере
3. Проверьте, что порт 5000 не занят другим приложением

### Проблема: "ModuleNotFoundError: No module named 'prophet'"

**Решение:**
1. Убедитесь, что виртуальное окружение активировано (видите `(venv)`)
2. Установите зависимости:
```bash
pip install prophet
```

Если не помогает:
```bash
pip install pystan==2.19.1.1
pip install prophet
```

### Проблема: Виртуальное окружение не активируется (Windows PowerShell)

**Решение:**
Если получаете ошибку "execution of scripts is disabled", выполните:
```powershell
Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser
```

Затем попробуйте снова:
```powershell
venv\Scripts\Activate.ps1
```

### Проблема: "Address already in use" (порт 5000 занят)

**Решение 1:** Найти и остановить процесс на порту 5000

Windows:
```bash
netstat -ano | findstr :5000
taskkill /PID <PID> /F
```

**Решение 2:** Изменить порт ML сервиса

В `src/ml-service/app.py` (последняя строка):
```python
uvicorn.run(app, host="0.0.0.0", port=5001)  # Изменили на 5001
```

И в `src/main/resources/application-aseldev.properties`:
```properties
ml.service.url=http://localhost:5001
```

### Проблема: Кнопка "Прогноз цен" не появилась

**Решение:**
1. Убедитесь, что frontend перезапущен после изменений
2. Очистите кэш браузера (Ctrl+Shift+R)
3. Проверьте консоль браузера на ошибки (F12)

## 📁 Структура файлов

```
real-estate-project/
├── src/
│   ├── ml-service/              # Python ML сервис
│   │   ├── app.py              # Главный файл FastAPI
│   │   ├── requirements.txt    # Python зависимости
│   │   ├── gosreg_data_full.csv # Данные для обучения
│   │   └── SETUP.md            # Подробная инструкция
│   │
│   ├── main/java/.../
│   │   ├── controllers/
│   │   │   └── MLPredictionController.java  # REST контроллер
│   │   └── services/ml/
│   │       ├── MLPredictionService.java     # Интерфейс
│   │       └── impl/
│   │           └── MLPredictionServiceImpl.java  # Реализация
│   │
│   └── frontend/
│       ├── src/
│       │   ├── views/
│       │   │   └── PricePredictionView.vue  # Страница прогноза
│       │   ├── services/
│       │   │   └── MLPredictionService.js   # API клиент
│       │   ├── router/index.js              # Маршруты (обновлен)
│       │   └── App.vue                      # Header (обновлен)
│       └── package.json
│
├── ML_FEATURE_SUMMARY.md        # Полное описание функции
└── QUICK_START_ML.md           # Этот файл
```

## 🎯 Следующие шаги

После успешного запуска вы можете:

1. **Протестировать разные районы** - посмотрите прогнозы для разных районов
2. **Сравнить типы недвижимости** - квартиры vs жилые дома
3. **Изучить API документацию** - `http://localhost:5000/docs`
4. **Настроить модели** - изменить параметры Prophet в `app.py`
5. **Добавить новые данные** - обновить `gosreg_data_full.csv`

## 📚 Дополнительная информация

- **Полное описание:** `ML_FEATURE_SUMMARY.md`
- **Детальная установка:** `src/ml-service/SETUP.md`
- **README ML сервиса:** `src/ml-service/README.md`

## 💡 Советы

1. **Обучение моделей** занимает 1-2 минуты при первом запуске ML сервиса
2. **Прогнозы** генерируются быстро (< 1 секунды)
3. **Swagger UI** (`/docs`) - отличный способ протестировать API
4. **Логи** ML сервиса показывают процесс обучения моделей

## ✨ Готово!

Теперь у вас работает полноценная система прогнозирования цен на недвижимость с использованием машинного обучения!

Если возникнут вопросы, проверьте:
1. Все ли три сервиса запущены (ML, Backend, Frontend)
2. Нет ли ошибок в консоли/терминале
3. Доступны ли все порты (5000, 8082, 8080)
