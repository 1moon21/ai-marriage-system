import axios from 'axios'

const instance = axios.create({
  baseURL: '/api',
  timeout: 10000,
  withCredentials: true
})

instance.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    console.error('API Error:', error)
    return Promise.reject(error)
  }
)

export const authAPI = {
  register(data) {
    return instance.post('/auth/register', data)
  },
  login(data) {
    return instance.post('/auth/login', data)
  },
  getCurrentUser() {
    return instance.get('/auth/me')
  },
  logout() {
    return instance.post('/auth/logout')
  }
}

export const userAPI = {
  updateProfile(data) {
    return instance.put('/users/me/profile', data)
  },
  getProfile(userId) {
    return instance.get(`/users/${userId}/profile`)
  },
  getMyProfile() {
    return instance.get('/users/me/profile')
  }
}

export const matchAPI = {
  updatePreferences(data) {
    return instance.put('/matches/preferences', data)
  },
  getPreferences() {
    return instance.get('/matches/preferences')
  },
  getCandidates() {
    return instance.get('/matches/candidates')
  },
  performAction(data) {
    return instance.post('/matches/action', data)
  },
  getMyMatches() {
    return instance.get('/matches/my')
  },
  getMutualMatches() {
    return instance.get('/matches/mutual')
  },
  getSuggestions() {
    return instance.get('/matches/suggestions')
  }
}