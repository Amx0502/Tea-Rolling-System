import request from './request'

export const authApi = {
  login: (data) => request.post('/auth/login', data),
  register: (data) => request.post('/auth/register', data)
}

export const categoryApi = {
  list: () => request.get('/category/list'),
  getById: (id) => request.get(`/category/${id}`),
  save: (data) => request.post('/category/save', data),
  delete: (id) => request.delete(`/category/${id}`),
  varieties: (categoryId) => request.get(`/category/varieties/${categoryId}`),
  allVarieties: () => request.get('/category/variety/all'),
  saveVariety: (data) => request.post('/category/variety/save', data),
  deleteVariety: (id) => request.delete(`/category/variety/${id}`)
}

export const equipmentApi = {
  list: () => request.get('/equipment/list'),
  save: (data) => request.post('/equipment/save', data),
  delete: (id) => request.delete(`/equipment/${id}`)
}

export const originApi = {
  list: () => request.get('/origin/list'),
  save: (data) => request.post('/origin/save', data),
  delete: (id) => request.delete(`/origin/${id}`)
}

export const processParamApi = {
  list: (data) => request.post('/process-param/list', data),
  getById: (id) => request.get(`/process-param/${id}`),
  save: (data) => request.post('/process-param/save', data),
  delete: (id) => request.delete(`/process-param/${id}`)
}

export const processRecordApi = {
  list: () => request.get('/process-record/list'),
  query: (data) => request.post('/process-record/query', data),
  getById: (id) => request.get(`/process-record/${id}`),
  save: (data) => request.post('/process-record/save', data),
  delete: (id) => request.delete(`/process-record/${id}`)
}

export const recommendApi = {
  query: (data) => request.post('/recommend/query', data),
  optimize: (data) => request.post('/recommend/optimize', data)
}
