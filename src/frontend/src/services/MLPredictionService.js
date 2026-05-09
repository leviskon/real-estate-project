import axios from 'axios';

const API_BASE_URL = 'http://localhost:8082/api/ml';

class MLPredictionService {
  /**
   * Получить прогноз цен на недвижимость
   * @param {Object} request - Запрос на прогноз
   * @param {string} request.district - Район
   * @param {string} request.propertyType - Тип недвижимости
   * @param {number} request.currentPricePerSqm - Текущая цена за кв.м (опционально)
   * @returns {Promise<Object>} Прогноз цен
   */
  async predictPrice(request) {
    try {
      const response = await axios.post(`${API_BASE_URL}/predict`, request);
      return response.data;
    } catch (error) {
      console.error('Ошибка при получении прогноза:', error);
      throw this.handleError(error);
    }
  }

  /**
   * Получить список доступных районов
   * @returns {Promise<Array>} Список районов с информацией
   */
  async getAvailableDistricts() {
    try {
      const response = await axios.get(`${API_BASE_URL}/districts`);
      return response.data;
    } catch (error) {
      console.error('Ошибка при получении списка районов:', error);
      throw this.handleError(error);
    }
  }

  /**
   * Проверить доступность ML сервиса
   * @returns {Promise<Object>} Статус сервиса
   */
  async checkHealth() {
    try {
      const response = await axios.get(`${API_BASE_URL}/health`);
      return response.data;
    } catch (error) {
      console.error('Ошибка при проверке здоровья сервиса:', error);
      return { ml_service_available: false, status: 'unavailable' };
    }
  }

  /**
   * Обработка ошибок
   * @private
   */
  handleError(error) {
    if (error.response) {
      // Сервер вернул ошибку
      const message = error.response.data?.detail || error.response.data?.message || 'Ошибка сервера';
      return new Error(message);
    } else if (error.request) {
      // Запрос был отправлен, но ответа не получено
      return new Error('ML сервис недоступен. Убедитесь, что сервис запущен.');
    } else {
      // Ошибка при настройке запроса
      return new Error('Ошибка при отправке запроса: ' + error.message);
    }
  }
}

export default new MLPredictionService();
