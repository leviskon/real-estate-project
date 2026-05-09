<template>
  <div class="price-prediction">
    <div class="__container">
      <h1 class="page-title">Прогноз цен на недвижимость</h1>
      <p class="page-subtitle">Прогнозирование цен на 5 и 10 лет вперед с использованием машинного обучения</p>

      <!-- Проверка доступности сервиса -->
      <div v-if="!serviceAvailable" class="alert alert-warning">
        <svg width="24" height="24" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
          <path d="M12 9V14" stroke="#856404" stroke-width="2" stroke-linecap="round"/>
          <path d="M12 17.5V17" stroke="#856404" stroke-width="2" stroke-linecap="round"/>
          <path d="M12 22C17.5228 22 22 17.5228 22 12C22 6.47715 17.5228 2 12 2C6.47715 2 2 6.47715 2 12C2 17.5228 6.47715 22 12 22Z" stroke="#856404" stroke-width="2"/>
        </svg>
        <span>ML сервис недоступен. Убедитесь, что Python сервис запущен на порту 5000.</span>
      </div>

      <!-- Форма для прогноза -->
      <div class="prediction-form">
        <div class="form-row">
          <div class="form-group">
            <label class="form__label">Район</label>
            <select v-model="selectedDistrict" @change="onDistrictChange" class="form__select">
              <option value="">Выберите район</option>
              <option v-for="district in districts" :key="district.district" :value="district.district">
                {{ district.district }}
              </option>
            </select>
          </div>

          <div class="form-group">
            <label class="form__label">Тип недвижимости</label>
            <select v-model="selectedPropertyType" :disabled="!selectedDistrict" class="form__select">
              <option value="">Выберите тип</option>
              <option v-for="type in availablePropertyTypes" :key="type" :value="type">
                {{ type }}
              </option>
            </select>
          </div>
        </div>

        <div class="form-group">
          <label class="form__label">Текущая цена за кв.м (сом) - опционально</label>
          <input 
            v-model.number="currentPrice" 
            type="number" 
            class="form__input" 
            placeholder="Оставьте пустым для использования средней цены"
            min="0"
          />
          <small class="form-hint" v-if="selectedDistrictInfo">
            Средняя цена в районе: {{ formatPrice(selectedDistrictInfo.avgPrice) }} сом/кв.м
          </small>
        </div>

        <!-- Дополнительные факторы -->
        <div class="form-group factors-group">
          <label class="form__label">Дополнительные факторы (влияют на прогноз)</label>
          <div class="factors-grid">
            <label class="factor-item">
              <input type="checkbox" v-model="factors.school" class="factor-checkbox">
              <span class="factor-label">
                <span class="factor-icon">🏫</span>
                <span class="factor-text">Школа рядом (500м)</span>
                <span class="factor-impact">+5%</span>
              </span>
            </label>

            <label class="factor-item">
              <input type="checkbox" v-model="factors.busStop" class="factor-checkbox">
              <span class="factor-label">
                <span class="factor-icon">🚏</span>
                <span class="factor-text">Остановка рядом (300м)</span>
                <span class="factor-impact">+4%</span>
              </span>
            </label>

            <label class="factor-item">
              <input type="checkbox" v-model="factors.park" class="factor-checkbox">
              <span class="factor-label">
                <span class="factor-icon">🌳</span>
                <span class="factor-text">Парк рядом</span>
                <span class="factor-impact">+3%</span>
              </span>
            </label>

            <label class="factor-item">
              <input type="checkbox" v-model="factors.newRoad" class="factor-checkbox">
              <span class="factor-label">
                <span class="factor-icon">🛣️</span>
                <span class="factor-text">Новая дорога</span>
                <span class="factor-impact">+4%</span>
              </span>
            </label>

            <label class="factor-item">
              <input type="checkbox" v-model="factors.mall" class="factor-checkbox">
              <span class="factor-label">
                <span class="factor-icon">🏬</span>
                <span class="factor-text">ТЦ рядом</span>
                <span class="factor-impact">+6%</span>
              </span>
            </label>

            <label class="factor-item">
              <input type="checkbox" v-model="factors.newBuilding" class="factor-checkbox">
              <span class="factor-label">
                <span class="factor-icon">🏗️</span>
                <span class="factor-text">Новостройка рядом</span>
                <span class="factor-impact">-2%</span>
              </span>
            </label>
          </div>
        </div>

        <button 
          @click="getPrediction" 
          :disabled="!selectedDistrict || !selectedPropertyType || loading"
          class="button-29"
        >
          <span v-if="!loading">Получить прогноз</span>
          <span v-else>Загрузка...</span>
        </button>
      </div>

      <!-- Результаты прогноза -->
      <div v-if="prediction" class="prediction-results">
        <h2 class="results-title">Результаты прогноза</h2>
        
        <div class="results-header">
          <div class="result-info">
            <span class="info-label">Район:</span>
            <span class="info-value">{{ prediction.district }}</span>
          </div>
          <div class="result-info">
            <span class="info-label">Тип:</span>
            <span class="info-value">{{ prediction.propertyType }}</span>
          </div>
          <div class="result-info">
            <span class="info-label">Тренд:</span>
            <span class="info-value" :class="getTrendClass(prediction.trend)">
              {{ prediction.trend }}
            </span>
          </div>
        </div>

        <!-- График -->
        <PriceChart :predictions="prediction" />

        <!-- Влияние факторов -->
        <div v-if="prediction.factorsImpact && prediction.factorsImpact > 0" class="factors-impact-card">
          <h3 class="impact-title">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M12 2L15.09 8.26L22 9.27L17 14.14L18.18 21.02L12 17.77L5.82 21.02L7 14.14L2 9.27L8.91 8.26L12 2Z" fill="#f39c12" stroke="#f39c12" stroke-width="2"/>
            </svg>
            Влияние выбранных факторов
          </h3>
          <div class="impact-content">
            <div class="impact-summary">
              <span class="impact-label">Общее влияние:</span>
              <span class="impact-value">+{{ prediction.factorsImpact.toFixed(1) }}%</span>
            </div>
            <div class="applied-factors">
              <div v-for="(factor, index) in prediction.appliedFactors" :key="index" class="applied-factor">
                <span class="factor-name">{{ getFactorName(factor.name) }}</span>
                <span class="factor-value">{{ factor.impact > 0 ? '+' : '' }}{{ factor.impact }}%</span>
              </div>
            </div>
          </div>
        </div>

        <div class="price-cards">
          <!-- Текущая цена -->
          <div class="price-card">
            <div class="card-icon current">
              <svg width="32" height="32" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M12 22C17.5228 22 22 17.5228 22 12C22 6.47715 17.5228 2 12 2C6.47715 2 2 6.47715 2 12C2 17.5228 6.47715 22 12 22Z" stroke="currentColor" stroke-width="2"/>
                <path d="M12 6V12L16 14" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
              </svg>
            </div>
            <h3 class="card-title">Текущая цена</h3>
            <p class="card-price">{{ formatPrice(prediction.currentPricePerSqm) }}</p>
            <p class="card-unit">сом/кв.м</p>
          </div>

          <!-- Прогноз на 5 лет -->
          <div class="price-card">
            <div class="card-icon future-5">
              <svg width="32" height="32" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M22 12C22 17.5228 17.5228 22 12 22C6.47715 22 2 17.5228 2 12C2 6.47715 6.47715 2 12 2C17.5228 2 22 6.47715 22 12Z" stroke="currentColor" stroke-width="2"/>
                <path d="M12 8V12L15 15" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
              </svg>
            </div>
            <h3 class="card-title">Через 5 лет</h3>
            <p class="card-price">{{ formatPrice(prediction.predictedPrice5Years) }}</p>
            <p class="card-unit">сом/кв.м</p>
            <div class="card-growth" :class="getGrowthClass(prediction.growth5YearsPercent)">
              <span>{{ prediction.growth5YearsPercent > 0 ? '+' : '' }}{{ prediction.growth5YearsPercent.toFixed(1) }}%</span>
            </div>
            <p class="card-range">
              Диапазон: {{ formatPrice(prediction.confidenceInterval5y.lower) }} - 
              {{ formatPrice(prediction.confidenceInterval5y.upper) }}
            </p>
          </div>

          <!-- Прогноз на 10 лет -->
          <div class="price-card">
            <div class="card-icon future-10">
              <svg width="32" height="32" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M22 12C22 17.5228 17.5228 22 12 22C6.47715 22 2 17.5228 2 12C2 6.47715 6.47715 2 12 2C17.5228 2 22 6.47715 22 12Z" stroke="currentColor" stroke-width="2"/>
                <path d="M12 6V12L16 16" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
              </svg>
            </div>
            <h3 class="card-title">Через 10 лет</h3>
            <p class="card-price">{{ formatPrice(prediction.predictedPrice10Years) }}</p>
            <p class="card-unit">сом/кв.м</p>
            <div class="card-growth" :class="getGrowthClass(prediction.growth10YearsPercent)">
              <span>{{ prediction.growth10YearsPercent > 0 ? '+' : '' }}{{ prediction.growth10YearsPercent.toFixed(1) }}%</span>
            </div>
            <p class="card-range">
              Диапазон: {{ formatPrice(prediction.confidenceInterval10y.lower) }} - 
              {{ formatPrice(prediction.confidenceInterval10y.upper) }}
            </p>
          </div>
        </div>

        <!-- Дополнительная информация -->
        <div class="additional-info">
          <div class="info-card">
            <h4>Среднегодовой рост</h4>
            <p class="info-value-large">{{ prediction.annualGrowthRate.toFixed(2) }}%</p>
          </div>
        </div>

        <!-- Рекомендация -->
        <div class="recommendation">
          <h3 class="recommendation-title">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M12 22C17.5228 22 22 17.5228 22 12C22 6.47715 17.5228 2 12 2C6.47715 2 2 6.47715 2 12C2 17.5228 6.47715 22 12 22Z" stroke="currentColor" stroke-width="2"/>
              <path d="M12 16V12" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
              <path d="M12 8H12.01" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
            </svg>
            Рекомендация
          </h3>
          <p class="recommendation-text">{{ prediction.recommendation }}</p>
        </div>
      </div>

      <!-- Ошибка -->
      <div v-if="error" class="alert alert-error">
        <svg width="24" height="24" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
          <path d="M12 22C17.5228 22 22 17.5228 22 12C22 6.47715 17.5228 2 12 2C6.47715 2 2 6.47715 2 12C2 17.5228 6.47715 22 12 22Z" stroke="#721c24" stroke-width="2"/>
          <path d="M15 9L9 15" stroke="#721c24" stroke-width="2" stroke-linecap="round"/>
          <path d="M9 9L15 15" stroke="#721c24" stroke-width="2" stroke-linecap="round"/>
        </svg>
        <span>{{ error }}</span>
      </div>
    </div>
  </div>
</template>

<script>
import MLPredictionService from '@/services/MLPredictionService';
import PriceChart from '@/components/PriceChart.vue';

export default {
  name: 'PricePredictionView',
  components: {
    PriceChart
  },
  data() {
    return {
      districts: [],
      selectedDistrict: '',
      selectedPropertyType: '',
      currentPrice: null,
      prediction: null,
      loading: false,
      error: null,
      serviceAvailable: true,
      factors: {
        school: false,
        busStop: false,
        park: false,
        newRoad: false,
        mall: false,
        newBuilding: false
      }
    };
  },
  computed: {
    availablePropertyTypes() {
      if (!this.selectedDistrict) return [];
      const district = this.districts.find(d => d.district === this.selectedDistrict);
      return district ? district.propertyTypes : [];
    },
    selectedDistrictInfo() {
      return this.districts.find(d => d.district === this.selectedDistrict);
    }
  },
  async mounted() {
    await this.checkServiceHealth();
    if (this.serviceAvailable) {
      await this.loadDistricts();
    }
  },
  methods: {
    async checkServiceHealth() {
      try {
        const health = await MLPredictionService.checkHealth();
        this.serviceAvailable = health.ml_service_available;
      } catch (error) {
        this.serviceAvailable = false;
      }
    },
    async loadDistricts() {
      try {
        this.districts = await MLPredictionService.getAvailableDistricts();
      } catch (error) {
        this.error = 'Не удалось загрузить список районов: ' + error.message;
      }
    },
    onDistrictChange() {
      this.selectedPropertyType = '';
      this.currentPrice = null;
      this.prediction = null;
      this.error = null;
    },
    async getPrediction() {
      this.loading = true;
      this.error = null;
      this.prediction = null;

      try {
        const request = {
          district: this.selectedDistrict,
          propertyType: this.selectedPropertyType,
          currentPricePerSqm: this.currentPrice || null,
          factors: this.factors
        };

        this.prediction = await MLPredictionService.predictPrice(request);
      } catch (error) {
        this.error = error.message;
      } finally {
        this.loading = false;
      }
    },
    formatPrice(price) {
      return new Intl.NumberFormat('ru-RU').format(Math.round(price));
    },
    getTrendClass(trend) {
      if (trend === 'растущий') return 'trend-up';
      if (trend === 'падающий') return 'trend-down';
      return 'trend-stable';
    },
    getGrowthClass(growth) {
      if (growth > 0) return 'growth-positive';
      if (growth < 0) return 'growth-negative';
      return 'growth-neutral';
    },
    getFactorName(factorKey) {
      const names = {
        school: '🏫 Школа рядом',
        busStop: '🚏 Остановка рядом',
        park: '🌳 Парк рядом',
        newRoad: '🛣️ Новая дорога',
        mall: '🏬 ТЦ рядом',
        newBuilding: '🏗️ Новостройка рядом'
      };
      return names[factorKey] || factorKey;
    }
  }
};
</script>

<style scoped>
.price-prediction {
  min-height: calc(100vh - 80px);
  background: #fff;
  padding: 40px 20px;
}

.__container {
  max-width: 1200px;
  margin: 0 auto;
}

.page-title {
  font-size: 2rem;
  font-weight: 700;
  color: #2d3748;
  text-align: center;
  margin-bottom: 10px;
}

.page-subtitle {
  font-size: 1rem;
  color: #718096;
  text-align: center;
  margin-bottom: 40px;
}

.alert {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
  border-radius: 8px;
  margin-bottom: 30px;
  font-size: 0.95rem;
}

.alert-warning {
  background: #fff3cd;
  border: 1px solid #ffeaa7;
  color: #856404;
}

.alert-error {
  background: #f8d7da;
  border: 1px solid #f5c6cb;
  color: #721c24;
}

.prediction-form {
  background: #f7fafc;
  padding: 30px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  margin-bottom: 40px;
}

.form-row {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.form-group {
  margin-bottom: 20px;
}

.form__label {
  display: block;
  font-weight: 600;
  color: #2d3748;
  margin-bottom: 8px;
  font-size: 0.95rem;
}

.form__select,
.form__input {
  width: 100%;
  padding: 12px 16px;
  border: 2px solid #e2e8f0;
  border-radius: 8px;
  font-size: 1rem;
  transition: all 0.3s;
  background: white;
  color: #2d3748;
}

.form__select:focus,
.form__input:focus {
  outline: none;
  border-color: #4299e1;
  box-shadow: 0 0 0 3px rgba(66, 153, 225, 0.1);
}

.form__select:disabled {
  background: #edf2f7;
  cursor: not-allowed;
  opacity: 0.6;
}

.form-hint {
  display: block;
  margin-top: 6px;
  font-size: 0.85rem;
  color: #718096;
}

/* Факторы */
.factors-group {
  margin-top: 30px;
  padding-top: 20px;
  border-top: 2px solid #e2e8f0;
}

.factors-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 12px;
  margin-top: 12px;
}

.factor-item {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  background: white;
  border: 2px solid #e2e8f0;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.factor-item:hover {
  border-color: #5468ff;
  box-shadow: 0 2px 8px rgba(84, 104, 255, 0.1);
}

.factor-checkbox {
  margin-right: 12px;
  width: 18px;
  height: 18px;
  cursor: pointer;
}

.factor-label {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  font-size: 0.9rem;
}

.factor-icon {
  font-size: 1.2rem;
}

.factor-text {
  flex: 1;
  color: #2d3748;
  font-weight: 500;
}

.factor-impact {
  font-size: 0.85rem;
  font-weight: 600;
  color: #48bb78;
  background: #c6f6d5;
  padding: 2px 8px;
  border-radius: 12px;
}

.factor-item:has(.factor-checkbox:checked) {
  border-color: #5468ff;
  background: #f0f4ff;
}

.factor-item:has(.factor-checkbox:checked) .factor-impact {
  background: #5468ff;
  color: white;
}

/* Карточка влияния факторов */
.factors-impact-card {
  background: linear-gradient(135deg, #fef5e7 0%, #fdebd0 100%);
  padding: 20px;
  border-radius: 12px;
  border-left: 4px solid #f39c12;
  margin-bottom: 30px;
}

.impact-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 1.1rem;
  font-weight: 600;
  color: #2d3748;
  margin-bottom: 16px;
}

.impact-content {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.impact-summary {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: white;
  border-radius: 8px;
  font-size: 1rem;
}

.impact-label {
  font-weight: 600;
  color: #4a5568;
}

.impact-value {
  font-size: 1.3rem;
  font-weight: 700;
  color: #48bb78;
}

.applied-factors {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 8px;
}

.applied-factor {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  background: white;
  border-radius: 6px;
  font-size: 0.9rem;
}

.factor-name {
  color: #4a5568;
}

.factor-value {
  font-weight: 600;
  color: #48bb78;
}

/* Используем стиль кнопки из главной страницы */
.button-29 {
  align-items: center;
  appearance: none;
  background-image: radial-gradient(100% 100% at 100% 0, #5adaff 0, #5468ff 100%);
  border: 0;
  border-radius: 6px;
  box-shadow: rgba(45, 35, 66, .4) 0 2px 4px,rgba(45, 35, 66, .3) 0 7px 13px -3px,rgba(58, 65, 111, .5) 0 -3px 0 inset;
  box-sizing: border-box;
  color: #fff;
  cursor: pointer;
  display: inline-flex;
  font-family: "JetBrains Mono",monospace;
  height: 48px;
  justify-content: center;
  line-height: 1;
  list-style: none;
  overflow: hidden;
  padding-left: 16px;
  padding-right: 16px;
  position: relative;
  text-align: left;
  text-decoration: none;
  transition: box-shadow .15s,transform .15s;
  user-select: none;
  -webkit-user-select: none;
  touch-action: manipulation;
  white-space: nowrap;
  will-change: box-shadow,transform;
  font-size: 18px;
  width: 100%;
}

.button-29:focus {
  box-shadow: #3c4fe0 0 0 0 1.5px inset, rgba(45, 35, 66, .4) 0 2px 4px, rgba(45, 35, 66, .3) 0 7px 13px -3px, #3c4fe0 0 -3px 0 inset;
}

.button-29:hover {
  box-shadow: rgba(45, 35, 66, .4) 0 4px 8px, rgba(45, 35, 66, .3) 0 7px 13px -3px, #3c4fe0 0 -3px 0 inset;
  transform: translateY(-2px);
}

.button-29:active {
  box-shadow: #3c4fe0 0 3px 7px inset;
  transform: translateY(2px);
}

.button-29:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
}

.prediction-results {
  background: #f7fafc;
  padding: 40px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.results-title {
  font-size: 1.8rem;
  font-weight: 700;
  color: #2d3748;
  margin-bottom: 24px;
  text-align: center;
}

.results-header {
  display: flex;
  justify-content: center;
  gap: 40px;
  margin-bottom: 40px;
  flex-wrap: wrap;
}

.result-info {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.info-label {
  font-size: 0.85rem;
  color: #718096;
  margin-bottom: 4px;
}

.info-value {
  font-size: 1.1rem;
  font-weight: 600;
  color: #2d3748;
}

.trend-up {
  color: #48bb78 !important;
}

.trend-down {
  color: #f56565 !important;
}

.trend-stable {
  color: #4299e1 !important;
}

.price-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 24px;
  margin-bottom: 40px;
}

.price-card {
  background: white;
  padding: 30px;
  border-radius: 12px;
  text-align: center;
  transition: transform 0.3s, box-shadow 0.3s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.price-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
}

.card-icon {
  width: 64px;
  height: 64px;
  margin: 0 auto 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
}

.card-icon.current {
  background: linear-gradient(135deg, #4299e1 0%, #3182ce 100%);
  color: white;
}

.card-icon.future-5 {
  background: linear-gradient(135deg, #48bb78 0%, #38a169 100%);
  color: white;
}

.card-icon.future-10 {
  background: linear-gradient(135deg, #9f7aea 0%, #805ad5 100%);
  color: white;
}

.card-title {
  font-size: 1rem;
  font-weight: 600;
  color: #4a5568;
  margin-bottom: 12px;
}

.card-price {
  font-size: 2rem;
  font-weight: 700;
  color: #2d3748;
  margin-bottom: 4px;
}

.card-unit {
  font-size: 0.9rem;
  color: #718096;
  margin-bottom: 12px;
}

.card-growth {
  display: inline-block;
  padding: 6px 16px;
  border-radius: 20px;
  font-weight: 600;
  font-size: 0.95rem;
  margin-bottom: 12px;
}

.growth-positive {
  background: #c6f6d5;
  color: #22543d;
}

.growth-negative {
  background: #fed7d7;
  color: #742a2a;
}

.growth-neutral {
  background: #bee3f8;
  color: #2c5282;
}

.card-range {
  font-size: 0.85rem;
  color: #718096;
}

.additional-info {
  display: flex;
  justify-content: center;
  margin-bottom: 30px;
}

.info-card {
  background: linear-gradient(135deg, #5468ff 0%, #5adaff 100%);
  color: white;
  padding: 24px 48px;
  border-radius: 12px;
  text-align: center;
  box-shadow: 0 4px 12px rgba(84, 104, 255, 0.3);
}

.info-card h4 {
  font-size: 1rem;
  font-weight: 500;
  margin-bottom: 8px;
  opacity: 0.9;
}

.info-value-large {
  font-size: 2.5rem;
  font-weight: 700;
  margin: 0;
}

.recommendation {
  background: linear-gradient(135deg, #fef5e7 0%, #fdebd0 100%);
  padding: 24px;
  border-radius: 12px;
  border-left: 4px solid #f39c12;
}

.recommendation-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 1.2rem;
  font-weight: 600;
  color: #2d3748;
  margin-bottom: 12px;
}

.recommendation-title svg {
  color: #f39c12;
}

.recommendation-text {
  font-size: 1rem;
  color: #4a5568;
  line-height: 1.6;
  margin: 0;
}

@media (max-width: 768px) {
  .page-title {
    font-size: 1.5rem;
  }

  .prediction-form,
  .prediction-results {
    padding: 20px;
  }

  .price-cards {
    grid-template-columns: 1fr;
  }

  .results-header {
    gap: 20px;
  }

  .form-row {
    grid-template-columns: 1fr;
  }
}
</style>
