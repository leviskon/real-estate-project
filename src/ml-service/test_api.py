"""
Скрипт для тестирования ML API
"""
import requests
import json

BASE_URL = "http://localhost:5000"

def test_health():
    """Тест health endpoint"""
    print("🔍 Проверка здоровья сервиса...")
    response = requests.get(f"{BASE_URL}/health")
    print(f"Status: {response.status_code}")
    print(json.dumps(response.json(), indent=2, ensure_ascii=False))
    print()

def test_districts():
    """Тест получения списка районов"""
    print("🏘️ Получение списка районов...")
    response = requests.get(f"{BASE_URL}/districts")
    print(f"Status: {response.status_code}")
    districts = response.json()
    print(f"Найдено районов: {len(districts)}")
    print("\nПервые 5 районов:")
    for district in districts[:5]:
        print(f"  - {district['district']}: {district['property_types']}")
    print()
    return districts

def test_prediction(district, property_type, price=None):
    """Тест прогнозирования"""
    print(f"📊 Прогноз для: {district} - {property_type}")
    
    payload = {
        "district": district,
        "property_type": property_type
    }
    
    if price:
        payload["current_price_per_sqm"] = price
    
    response = requests.post(
        f"{BASE_URL}/predict",
        json=payload
    )
    
    print(f"Status: {response.status_code}")
    
    if response.status_code == 200:
        result = response.json()
        print(f"\n✅ Результат прогноза:")
        print(f"  Текущая цена: {result['current_price_per_sqm']:,.0f} сом/м²")
        print(f"  Через 5 лет: {result['predicted_price_5_years']:,.0f} сом/м² ({result['growth_5_years_percent']:+.1f}%)")
        print(f"  Через 10 лет: {result['predicted_price_10_years']:,.0f} сом/м² ({result['growth_10_years_percent']:+.1f}%)")
        print(f"  Годовой рост: {result['annual_growth_rate']:.2f}%")
        print(f"  Тренд: {result['trend']}")
        print(f"\n  💡 Рекомендация: {result['recommendation']}")
    else:
        print(f"❌ Ошибка: {response.json()}")
    
    print()

def main():
    print("=" * 60)
    print("🚀 ТЕСТИРОВАНИЕ ML API")
    print("=" * 60)
    print()
    
    try:
        # 1. Проверка здоровья
        test_health()
        
        # 2. Получение списка районов
        districts = test_districts()
        
        # 3. Тестовые прогнозы
        if districts:
            # Берем первый район для теста
            first_district = districts[0]
            test_prediction(
                district=first_district['district'],
                property_type=first_district['property_types'][0]
            )
            
            # Тест с конкретной ценой
            test_prediction(
                district=first_district['district'],
                property_type=first_district['property_types'][0],
                price=20000
            )
        
        print("=" * 60)
        print("✅ Все тесты завершены!")
        print("=" * 60)
        
    except requests.exceptions.ConnectionError:
        print("❌ Ошибка: Не удается подключиться к серверу")
        print("Убедитесь, что ML сервис запущен: python app.py")
    except Exception as e:
        print(f"❌ Ошибка: {e}")

if __name__ == "__main__":
    main()
