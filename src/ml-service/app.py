from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
from typing import Optional, Dict, List
import pandas as pd
import numpy as np
from datetime import datetime, timedelta
from sklearn.linear_model import LinearRegression
from sklearn.preprocessing import PolynomialFeatures
import logging

# Настройка логирования
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

app = FastAPI(
    title="Real Estate Price Prediction API",
    description="ML сервис для прогнозирования цен на недвижимость",
    version="1.0.0"
)

# CORS для интеграции с Spring Boot
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Глобальные переменные для моделей
models = {}
data_stats = {}

class PredictionRequest(BaseModel):
    district: str
    property_type: str  # "Квартира" или "Жилой дом"
    current_price_per_sqm: Optional[float] = None
    factors: Optional[Dict[str, bool]] = None  # Дополнительные факторы

class PredictionResponse(BaseModel):
    district: str
    property_type: str
    current_price_per_sqm: float
    predicted_price_5_years: float
    predicted_price_10_years: float
    growth_5_years_percent: float
    growth_10_years_percent: float
    annual_growth_rate: float
    confidence_interval_5y: Dict[str, float]
    confidence_interval_10y: Dict[str, float]
    trend: str  # "растущий", "стабильный", "падающий"
    recommendation: str
    factors_impact: Optional[float] = 0.0  # Общее влияние факторов в %
    applied_factors: Optional[List[Dict]] = []  # Список примененных факторов

class DistrictInfo(BaseModel):
    district: str
    property_types: List[str]
    avg_price: float
    min_price: float
    max_price: float
    data_points: int

def load_and_prepare_data():
    """Загрузка и подготовка данных из CSV"""
    try:
        df = pd.read_csv('bishkek_data.csv', encoding='utf-8')
        
        # Преобразование даты
        df['Дата'] = pd.to_datetime(df['Дата'])
        
        # Удаление пропусков
        df = df.dropna(subset=['Цена_сом_кв_м', 'Дата'])
        
        # Фильтрация аномальных значений (цена > 0)
        df = df[df['Цена_сом_кв_м'] > 0]
        
        logger.info(f"Загружено {len(df)} записей из CSV")
        logger.info(f"Период данных: {df['Дата'].min()} - {df['Дата'].max()}")
        logger.info(f"Уникальных районов: {df['Район'].nunique()}")
        
        return df
    except Exception as e:
        logger.error(f"Ошибка загрузки данных: {e}")
        raise

def train_models():
    """Обучение моделей Linear Regression для каждого района и типа недвижимости"""
    global models, data_stats
    
    df = load_and_prepare_data()
    
    # Группировка по району и типу недвижимости
    grouped = df.groupby(['Район', 'Вид_недвижимости'])
    
    for (district, prop_type), group_df in grouped:
        if len(group_df) < 12:  # Минимум 1 год данных
            logger.warning(f"Недостаточно данных для {district} - {prop_type}: {len(group_df)} записей")
            continue
        
        try:
            # Подготовка данных
            group_df = group_df.sort_values('Дата')
            
            # Преобразование дат в числовой формат (дни с начала данных)
            start_date = group_df['Дата'].min()
            group_df['days_since_start'] = (group_df['Дата'] - start_date).dt.days
            
            X = group_df[['days_since_start']].values
            y = group_df['Цена_сом_кв_м'].values
            
            # Создание полиномиальных признаков (для учета нелинейности)
            poly = PolynomialFeatures(degree=2)
            X_poly = poly.fit_transform(X)
            
            # Обучение модели
            model = LinearRegression()
            model.fit(X_poly, y)
            
            # Сохранение модели и полиномиального трансформера
            key = f"{district}_{prop_type}"
            models[key] = {
                'model': model,
                'poly': poly,
                'start_date': start_date,
                'X': X,
                'y': y
            }
            
            # Сохранение статистики
            data_stats[key] = {
                'avg_price': group_df['Цена_сом_кв_м'].mean(),
                'min_price': group_df['Цена_сом_кв_м'].min(),
                'max_price': group_df['Цена_сом_кв_м'].max(),
                'std_price': group_df['Цена_сом_кв_м'].std(),
                'data_points': len(group_df),
                'last_date': group_df['Дата'].max(),
                'last_price': group_df[group_df['Дата'] == group_df['Дата'].max()]['Цена_сом_кв_м'].values[0]
            }
            
            logger.info(f"Модель обучена: {district} - {prop_type} ({len(group_df)} записей)")
        except Exception as e:
            logger.error(f"Ошибка обучения модели для {district} - {prop_type}: {e}")
    
    logger.info(f"Всего обучено моделей: {len(models)}")

def get_trend_description(growth_rate: float) -> str:
    """Определение тренда на основе темпа роста"""
    if growth_rate > 5:
        return "растущий"
    elif growth_rate < -2:
        return "падающий"
    else:
        return "стабильный"

def generate_recommendation(growth_5y: float, growth_10y: float, trend: str) -> str:
    """Генерация рекомендации на основе прогноза"""
    if growth_10y > 40:
        return f"Отличная инвестиционная возможность! Прогнозируется рост на {growth_10y:.1f}% за 10 лет. {trend.capitalize()} тренд указывает на стабильное развитие района."
    elif growth_10y > 20:
        return f"Хорошие перспективы роста ({growth_10y:.1f}% за 10 лет). Район показывает {trend} тренд развития."
    elif growth_10y > 0:
        return f"Умеренный рост ({growth_10y:.1f}% за 10 лет). Стабильный рынок с предсказуемой динамикой."
    else:
        return f"Внимание: прогнозируется снижение цен на {abs(growth_10y):.1f}% за 10 лет. Рекомендуется дополнительный анализ рынка."

# Коэффициенты влияния факторов на цену недвижимости
FACTOR_IMPACTS = {
    'school': 1.05,        # +5% если школа рядом (500м)
    'busStop': 1.04,       # +4% если остановка рядом (300м)
    'park': 1.03,          # +3% если парк рядом
    'newRoad': 1.04,       # +4% если новая дорога
    'mall': 1.06,          # +6% если ТЦ рядом
    'newBuilding': 0.98    # -2% если новостройка рядом (конкуренция)
}

def apply_factors(base_price: float, factors: Optional[Dict[str, bool]]) -> tuple:
    """
    Применяет корректирующие коэффициенты к базовой цене
    
    Args:
        base_price: Базовая цена из ML модели
        factors: Словарь с факторами {factor_name: enabled}
    
    Returns:
        (adjusted_price, total_impact_percent, applied_factors)
    """
    if not factors:
        return base_price, 0.0, []
    
    adjusted_price = base_price
    applied_factors = []
    
    for factor_name, factor_enabled in factors.items():
        if factor_enabled and factor_name in FACTOR_IMPACTS:
            multiplier = FACTOR_IMPACTS[factor_name]
            adjusted_price = adjusted_price * multiplier
            
            # Сохраняем информацию о примененном факторе
            impact_percent = (multiplier - 1) * 100
            applied_factors.append({
                'name': factor_name,
                'impact': round(impact_percent, 1)
            })
    
    total_impact = ((adjusted_price - base_price) / base_price) * 100
    
    return adjusted_price, round(total_impact, 1), applied_factors

@app.on_event("startup")
async def startup_event():
    """Инициализация при запуске сервиса"""
    logger.info("Запуск ML сервиса...")
    train_models()
    logger.info("ML сервис готов к работе!")

@app.get("/")
async def root():
    """Корневой endpoint"""
    return {
        "service": "Real Estate Price Prediction API",
        "version": "1.0.0",
        "status": "running",
        "models_loaded": len(models),
        "endpoints": {
            "predict": "/predict",
            "districts": "/districts",
            "health": "/health"
        }
    }

@app.get("/health")
async def health_check():
    """Проверка здоровья сервиса"""
    return {
        "status": "healthy",
        "models_loaded": len(models),
        "timestamp": datetime.now().isoformat()
    }

@app.get("/districts", response_model=List[DistrictInfo])
async def get_districts():
    """Получение списка доступных районов и типов недвижимости"""
    districts_info = []
    
    # Группировка по районам
    district_data = {}
    for key, stats in data_stats.items():
        district, prop_type = key.rsplit('_', 1)
        
        if district not in district_data:
            district_data[district] = {
                'property_types': [],
                'prices': []
            }
        
        district_data[district]['property_types'].append(prop_type)
        district_data[district]['prices'].append(stats['avg_price'])
    
    # Формирование ответа
    for district, data in district_data.items():
        districts_info.append(DistrictInfo(
            district=district,
            property_types=data['property_types'],
            avg_price=np.mean(data['prices']),
            min_price=min(data['prices']),
            max_price=max(data['prices']),
            data_points=sum([data_stats[f"{district}_{pt}"]['data_points'] for pt in data['property_types']])
        ))
    
    return sorted(districts_info, key=lambda x: x.district)

@app.post("/predict", response_model=PredictionResponse)
async def predict_price(request: PredictionRequest):
    """Прогнозирование цен на недвижимость"""
    
    # Формирование ключа модели
    model_key = f"{request.district}_{request.property_type}"
    
    # Проверка наличия модели
    if model_key not in models:
        raise HTTPException(
            status_code=404,
            detail=f"Модель для района '{request.district}' и типа '{request.property_type}' не найдена. Доступные районы: /districts"
        )
    
    try:
        model_data = models[model_key]
        stats = data_stats[model_key]
        
        model = model_data['model']
        poly = model_data['poly']
        start_date = model_data['start_date']
        
        # Определение текущей цены
        current_price = request.current_price_per_sqm if request.current_price_per_sqm else stats['last_price']
        
        # Прогноз на 5 и 10 лет
        last_date = stats['last_date']
        
        # Дни с начала данных для прогнозов
        days_5y = (last_date - start_date).days + (365 * 5)
        days_10y = (last_date - start_date).days + (365 * 10)
        
        # Прогнозирование
        X_5y = poly.transform([[days_5y]])
        X_10y = poly.transform([[days_10y]])
        
        price_5y_predicted = model.predict(X_5y)[0]
        price_10y_predicted = model.predict(X_10y)[0]
        
        # Корректировка на основе текущей цены
        adjustment_factor = current_price / stats['last_price']
        price_5y = price_5y_predicted * adjustment_factor
        price_10y = price_10y_predicted * adjustment_factor
        
        # Применяем факторы (если указаны)
        price_5y_adjusted, factors_impact, applied_factors = apply_factors(price_5y, request.factors)
        price_10y_adjusted, _, _ = apply_factors(price_10y, request.factors)
        
        # Расчет роста (с учетом факторов)
        growth_5y = ((price_5y_adjusted - current_price) / current_price) * 100
        growth_10y = ((price_10y_adjusted - current_price) / current_price) * 100
        annual_growth = growth_10y / 10
        
        # Расчет доверительных интервалов (на основе стандартного отклонения)
        std_price = stats['std_price']
        confidence_margin_5y = std_price * 1.5  # ~95% доверительный интервал
        confidence_margin_10y = std_price * 2.0
        
        conf_5y = {
            'lower': max(0, price_5y_adjusted - confidence_margin_5y),
            'upper': price_5y_adjusted + confidence_margin_5y
        }
        
        conf_10y = {
            'lower': max(0, price_10y_adjusted - confidence_margin_10y),
            'upper': price_10y_adjusted + confidence_margin_10y
        }
        
        # Определение тренда
        trend = get_trend_description(annual_growth)
        
        # Генерация рекомендации
        recommendation = generate_recommendation(growth_5y, growth_10y, trend)
        
        return PredictionResponse(
            district=request.district,
            property_type=request.property_type,
            current_price_per_sqm=round(current_price, 2),
            predicted_price_5_years=round(price_5y_adjusted, 2),
            predicted_price_10_years=round(price_10y_adjusted, 2),
            growth_5_years_percent=round(growth_5y, 2),
            growth_10_years_percent=round(growth_10y, 2),
            annual_growth_rate=round(annual_growth, 2),
            confidence_interval_5y={
                'lower': round(conf_5y['lower'], 2),
                'upper': round(conf_5y['upper'], 2)
            },
            confidence_interval_10y={
                'lower': round(conf_10y['lower'], 2),
                'upper': round(conf_10y['upper'], 2)
            },
            trend=trend,
            recommendation=recommendation,
            factors_impact=factors_impact,
            applied_factors=applied_factors
        )
        
    except Exception as e:
        logger.error(f"Ошибка прогнозирования: {e}")
        raise HTTPException(status_code=500, detail=f"Ошибка прогнозирования: {str(e)}")

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=5000)
