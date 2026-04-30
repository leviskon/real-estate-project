import { createStore } from 'vuex'

export default createStore({
  state() {
    return {
      credentials: {
        token: sessionStorage.getItem('token') || '',
        role: sessionStorage.getItem('role') || '',
        email: sessionStorage.getItem('email') || '',
        phone: sessionStorage.getItem('phone') || '',
        fullName: sessionStorage.getItem('fullName') || '',
        active_type: sessionStorage.getItem('active_type') || '',
        district: sessionStorage.getItem('district') || '',
        seria: sessionStorage.getItem('seria') || '',
        jk: sessionStorage.getItem('jk') || '',
        state: sessionStorage.getItem('state') || '',
        agent: sessionStorage.getItem('agent') || '',
        prices: sessionStorage.getItem('prices') || '',
        search: sessionStorage.getItem('search') || '',
        count_of_rooms: sessionStorage.getItem('count_of_rooms') || '',
        sotka: sessionStorage.getItem('sotka') || '',
        square: sessionStorage.getItem('square') || '',
        com_type: sessionStorage.getItem('com_type') || '',
        currentPage: sessionStorage.getItem('currentPage') || '',
        isDeleted: sessionStorage.getItem('isDeleted') || '',
      }
    }
  },
  mutations: {
    setCredentials(state, payload) {
      state.credentials.token = payload.token
      state.credentials.role = payload.role
      state.credentials.email = payload.email
      state.credentials.phone = payload.phone
      state.credentials.fullName = payload.fullName
      state.credentials.active_type = payload.active_type
      state.credentials.district = payload.district
      state.credentials.seria = payload.seria
      state.credentials.jk = payload.jk
      state.credentials.state = payload.state
      state.credentials.agent = payload.agent
      state.credentials.prices = payload.prices
      state.credentials.search = payload.search
      state.credentials.count_of_rooms = payload.count_of_rooms
      state.credentials.sotka = payload.sotka
      state.credentials.square = payload.square
      state.credentials.com_type = payload.com_type
      state.credentials.currentPage = payload.currentPage
      state.credentials.isDeleted = payload.isDeleted
    },
    setError(state, payload) {
      state.error = payload
    }
  },
  actions: {
  },
  modules: {
  },
  getters: {
    getToken: state => state.credentials.token,
    getRole: state => state.credentials.role,
    getEmail: state => state.credentials.email,
    getPhone: state => state.credentials.phone,
    getFullName: state => state.credentials.fullName,
    getActiveType: state => state.credentials.active_type,
    getDistricts: state => state.credentials.district,
    getSeria: state => state.credentials.seria,
    getJk: state => state.credentials.jk,
    getState: state => state.credentials.state,
    getAgent: state => state.credentials.agent,
    getPrices: state => state.credentials.prices,
    getSearch: state => state.credentials.search,
    getCountOfRooms: state => state.credentials.count_of_rooms,
    getSotka: state => state.credentials.sotka,
    getSquare: state => state.credentials.square,
    getComType: state => state.credentials.com_type,
    getCurrentPage: state => state.credentials.currentPage,
    getIsDeleted: state => state.credentials.isDeleted,
  }
})
