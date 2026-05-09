<template>
  <div class="chart-wrapper">
    <!-- Кнопки выбора периода -->
    <div class="period-buttons">
      <button 
        v-for="period in periods" 
        :key="period.value"
        :class="['period-btn', { active: selectedPeriod === period.value }]"
        @click="selectedPeriod = period.value"
      >
        {{ period.label }}
      </button>
    </div>

    <!-- График -->
    <div class="chart-container">
      <canvas ref="chartCanvas"></canvas>
    </div>
  </div>
</template>

<script>
import { Chart, registerables } from 'chart.js';

Chart.register(...registerables);

export default {
  name: 'PriceChart',
  props: {
    predictions: {
      type: Object,
      required: true
    }
  },
  data() {
    return {
      chart: null,
      selectedPeriod: 5,
      periods: [
        { value: 1, label: '1 год' },
        { value: 2, label: '2 года' },
        { value: 5, label: '5 лет' },
        { value: 10, label: '10 лет' }
      ]
    };
  },
  mounted() {
    this.createChart();
  },
  beforeUnmount() {
    if (this.chart) {
      this.chart.destroy();
    }
  },
  watch: {
    predictions: {
      handler() {
        this.updateChart();
      },
      deep: true
    },
    selectedPeriod() {
      this.updateChart();
    }
  },
  methods: {
    generateMonthlyData() {
      const currentPrice = this.predictions.currentPricePerSqm;
      const price5y = this.predictions.predictedPrice5Years;
      const price10y = this.predictions.predictedPrice10Years;
      
      const monthsToShow = this.selectedPeriod * 12;
      const labels = [];
      const data = [];
      const lowerBounds = [];
      const upperBounds = [];
      
      const currentDate = new Date();
      
      for (let i = 0; i <= monthsToShow; i++) {
        const futureDate = new Date(currentDate);
        futureDate.setMonth(currentDate.getMonth() + i);
        
        // Форматируем дату
        const monthNames = ['янв', 'фев', 'мар', 'апр', 'май', 'июн', 'июл', 'авг', 'сен', 'окт', 'ноя', 'дек'];
        const label = `${monthNames[futureDate.getMonth()]} ${futureDate.getFullYear()}`;
        labels.push(label);
        
        // Интерполяция цены
        let price;
        let lowerBound;
        let upperBound;
        
        const yearsFraction = i / 12;
        
        if (yearsFraction <= 5) {
          // Интерполяция между текущей ценой и ценой через 5 лет
          const progress = yearsFraction / 5;
          price = currentPrice + (price5y - currentPrice) * progress;
          
          // Доверительные интервалы
          const margin = this.predictions.confidenceInterval5y;
          const marginRange = (margin.upper - margin.lower) / 2;
          lowerBound = price - (marginRange * progress);
          upperBound = price + (marginRange * progress);
        } else {
          // Интерполяция между ценой через 5 лет и ценой через 10 лет
          const progress = (yearsFraction - 5) / 5;
          price = price5y + (price10y - price5y) * progress;
          
          // Доверительные интервалы
          const margin5y = this.predictions.confidenceInterval5y;
          const margin10y = this.predictions.confidenceInterval10y;
          const marginRange5 = (margin5y.upper - margin5y.lower) / 2;
          const marginRange10 = (margin10y.upper - margin10y.lower) / 2;
          const marginRange = marginRange5 + (marginRange10 - marginRange5) * progress;
          
          lowerBound = price - marginRange;
          upperBound = price + marginRange;
        }
        
        data.push(Math.round(price));
        lowerBounds.push(Math.round(lowerBound));
        upperBounds.push(Math.round(upperBound));
      }
      
      return { labels, data, lowerBounds, upperBounds };
    },
    
    createChart() {
      const ctx = this.$refs.chartCanvas.getContext('2d');
      const chartData = this.generateMonthlyData();
      
      this.chart = new Chart(ctx, {
        type: 'line',
        data: {
          labels: chartData.labels,
          datasets: [
            {
              label: 'Прогноз цены',
              data: chartData.data,
              borderColor: '#5468ff',
              backgroundColor: 'rgba(84, 104, 255, 0.1)',
              borderWidth: 3,
              tension: 0.4,
              fill: false,
              pointRadius: 0,
              pointHoverRadius: 6,
              pointBackgroundColor: '#5468ff',
              pointBorderColor: '#fff',
              pointBorderWidth: 2
            },
            {
              label: 'Нижняя граница',
              data: chartData.lowerBounds,
              borderColor: 'rgba(84, 104, 255, 0.3)',
              backgroundColor: 'rgba(84, 104, 255, 0.05)',
              borderWidth: 2,
              borderDash: [5, 5],
              tension: 0.4,
              fill: '+1',
              pointRadius: 0,
              pointHoverRadius: 0
            },
            {
              label: 'Верхняя граница',
              data: chartData.upperBounds,
              borderColor: 'rgba(84, 104, 255, 0.3)',
              backgroundColor: 'rgba(84, 104, 255, 0.05)',
              borderWidth: 2,
              borderDash: [5, 5],
              tension: 0.4,
              fill: false,
              pointRadius: 0,
              pointHoverRadius: 0
            }
          ]
        },
        options: {
          responsive: true,
          maintainAspectRatio: true,
          aspectRatio: 2.5,
          plugins: {
            legend: {
              display: true,
              position: 'bottom',
              labels: {
                usePointStyle: true,
                padding: 15,
                font: {
                  size: 12,
                  family: "'Inter', sans-serif"
                }
              }
            },
            title: {
              display: true,
              text: 'Динамика стоимости недвижимости, сом/кв.м',
              font: {
                size: 16,
                weight: 'bold',
                family: "'Inter', sans-serif"
              },
              padding: {
                top: 10,
                bottom: 20
              }
            },
            tooltip: {
              backgroundColor: 'rgba(0, 0, 0, 0.8)',
              padding: 12,
              titleFont: {
                size: 14
              },
              bodyFont: {
                size: 13
              },
              callbacks: {
                label: function(context) {
                  let label = context.dataset.label || '';
                  if (label) {
                    label += ': ';
                  }
                  label += new Intl.NumberFormat('ru-RU').format(Math.round(context.parsed.y)) + ' сом/кв.м';
                  return label;
                }
              }
            }
          },
          scales: {
            y: {
              beginAtZero: false,
              ticks: {
                callback: function(value) {
                  return new Intl.NumberFormat('ru-RU', {
                    notation: 'compact',
                    compactDisplay: 'short'
                  }).format(value);
                },
                font: {
                  size: 11
                }
              },
              grid: {
                color: 'rgba(0, 0, 0, 0.05)'
              }
            },
            x: {
              grid: {
                display: false
              },
              ticks: {
                font: {
                  size: 10
                },
                maxRotation: 45,
                minRotation: 45,
                autoSkip: true,
                maxTicksLimit: 12
              }
            }
          },
          interaction: {
            intersect: false,
            mode: 'index'
          }
        }
      });
    },
    
    updateChart() {
      if (this.chart) {
        this.chart.destroy();
      }
      this.createChart();
    }
  }
};
</script>

<style scoped>
.chart-wrapper {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  margin-bottom: 30px;
  overflow: hidden;
}

.period-buttons {
  display: flex;
  justify-content: center;
  gap: 10px;
  padding: 20px 20px 10px 20px;
  background: #f7fafc;
  border-bottom: 1px solid #e2e8f0;
}

.period-btn {
  padding: 8px 20px;
  border: 2px solid #e2e8f0;
  background: white;
  border-radius: 20px;
  font-size: 0.9rem;
  font-weight: 600;
  color: #4a5568;
  cursor: pointer;
  transition: all 0.3s;
}

.period-btn:hover {
  border-color: #5468ff;
  color: #5468ff;
  transform: translateY(-1px);
}

.period-btn.active {
  background: linear-gradient(135deg, #5468ff 0%, #5adaff 100%);
  border-color: #5468ff;
  color: white;
  box-shadow: 0 4px 12px rgba(84, 104, 255, 0.3);
}

.chart-container {
  position: relative;
  width: 100%;
  padding: 20px;
}

canvas {
  max-height: 400px;
}

@media (max-width: 768px) {
  .period-buttons {
    flex-wrap: wrap;
    gap: 8px;
    padding: 15px;
  }
  
  .period-btn {
    padding: 6px 16px;
    font-size: 0.85rem;
  }
}
</style>
