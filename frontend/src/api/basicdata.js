import request from '@/utils/request'

// 基础路径
const BASE = '/basicdata'

export const materialApi = {
  page: params => request.get(`${BASE}/material/page`, { params }),
  list: () => request.get(`${BASE}/material`),
  get: id => request.get(`${BASE}/material/${id}`),
  create: data => request.post(`${BASE}/material`, data),
  update: (id, data) => request.put(`${BASE}/material/${id}`, data),
  remove: id => request.delete(`${BASE}/material/${id}`)
}

export const projectApi = {
  page: params => request.get(`${BASE}/project/page`, { params }),
  list: () => request.get(`${BASE}/project`),
  get: id => request.get(`${BASE}/project/${id}`),
  create: data => request.post(`${BASE}/project`, data),
  update: (id, data) => request.put(`${BASE}/project/${id}`, data),
  remove: id => request.delete(`${BASE}/project/${id}`)
}

export const supplierApi = {
  page: params => request.get(`${BASE}/supplier/page`, { params }),
  list: () => request.get(`${BASE}/supplier`),
  get: id => request.get(`${BASE}/supplier/${id}`),
  create: data => request.post(`${BASE}/supplier`, data),
  update: (id, data) => request.put(`${BASE}/supplier/${id}`, data),
  remove: id => request.delete(`${BASE}/supplier/${id}`)
}

export const labApi = {
  page: params => request.get(`${BASE}/lab/page`, { params }),
  list: () => request.get(`${BASE}/lab`),
  get: id => request.get(`${BASE}/lab/${id}`),
  create: data => request.post(`${BASE}/lab`, data),
  update: (id, data) => request.put(`${BASE}/lab/${id}`, data),
  remove: id => request.delete(`${BASE}/lab/${id}`)
}
