import pandas as pd
import numpy as np
from datetime import datetime, timedelta

# Настройки
districts = ['Ленинский', 'Свердловский', 'Первомайский', 'Октябрьский']
property_types = ['Квартира', 'Жилой дом']

# Базовые цены для каждого района (сом/кв.м)
base_prices = {
    'Ленинский': {'Квартира': 105000, 'Жилой дом': 117000},
    'Свердловский': {'Квартира': 112000, 'Жилой дом': 98000},
    'Первомайский': {'Квартира': 128000, 'Жилой дом': 100000},
    'Октябрьский': {'Квартира': 100000, 'Жилой дом': 112000}
}

# Темпы роста (% в год)
growth_rates = {
    'Ленинский': 0.08,      # 8% в год
    'Свердловский': 0.10,   # 10% в год
    'Первомайский': 0.09,   # 9% в год
    'Октябрьский': 0.085    # 8.5% в год
}

# Генерация данных
data = []
start_date = datetime(2021, 1, 1)
end_date = datetime(2026, 3, 1)

for district in districts:
    for prop_type in property_types:
        base_price = base_prices[district][prop_type]
        annual_growth = growth_rates[district]
        monthly_growth = annual_growth / 12  # Месячный рост
        
        current_date = start_date
        month_counter = 0
        
        while current_date <= end_date:
            # Базовая цена с ростом
            price = base_price * (1 + monthly_growth) ** month_counter
            
            # Добавляем сезонность (летом цены чуть выше)
            month = current_date.month
            if month in [5, 6, 7, 8]:  # Май-Август
                seasonal_factor = 1.02
            elif month in [12, 1, 2]:  # Зима
                seasonal_factor = 0.98
            else:
                seasonal_factor = 1.0
            
            price *= seasonal_factor
            
            # Добавляем небольшой случайный шум (±2%)
            noise = np.random.uniform(-0.02, 0.02)
            price *= (1 + noise)
            
            # Округляем до 100
            price = round(price / 100) * 100
            
            data.append({
                'Район': district,
                'Вид_недвижимости': prop_type,
                'Цена_сом_кв_м': int(price),
                'Месяц': current_date.month,
                'Год': current_date.year,
                'Дата': current_date.strftime('%Y-%m-%d')
            })
            
            # Следующий месяц
            month_counter += 1
            if current_date.month == 12:
                current_date = datetime(current_date.year + 1, 1, 1)
            else:
                current_date = datetime(current_date.year, current_date.month + 1, 1)

# Создаем DataFrame
df = pd.DataFrame(data)

# Сортируем по дате
df = df.sort_values(['Район', 'Вид_недвижимости', 'Дата'])

# Сохраняем в CSV
df.to_csv('bishkek_data.csv', index=False, encoding='utf-8')

print(f"✅ Создано {len(df)} записей")
print(f"📊 Районы: {districts}")
print(f"🏠 Типы: {property_types}")
print(f"📅 Период: {start_date.strftime('%Y-%m-%d')} - {end_date.strftime('%Y-%m-%d')}")
print(f"\n📈 Статистика по районам:")
for district in districts:
    district_data = df[df['Район'] == district]
    print(f"\n{district}:")
    for prop_type in property_types:
        prop_data = district_data[district_data['Вид_недвижимости'] == prop_type]
        if len(prop_data) > 0:
            print(f"  {prop_type}: {len(prop_data)} записей, "
                  f"цена от {prop_data['Цена_сом_кв_м'].min():,} до {prop_data['Цена_сом_кв_м'].max():,} сом/кв.м")

print("\n✨ Файл bishkek_data.csv успешно создан!")
