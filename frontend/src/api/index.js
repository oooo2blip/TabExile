import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

export const contentApi = {
  create: (text) => api.post('/contents', { text }),
  getAll: () => api.get('/contents'),
  keep: (id) => api.post(`/contents/${id}/keep`),
  exile: (id) => api.post(`/contents/${id}/exile`)
}

export const exileRecordApi = {
  getAll: () => api.get('/exile-records')
}

export const userStateApi = {
  get: () => api.get('/user-state')
}

export default api
