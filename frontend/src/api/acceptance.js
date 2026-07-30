import request from '@/utils/request'

// F2 进场验收
export const acceptanceApi = {
  page: params => request.get('/acceptance/orders', { params }),
  get: id => request.get(`/acceptance/orders/${id}`),
  create: data => request.post('/acceptance/orders', data),
  audit: (id, data) => request.put(`/acceptance/orders/${id}/audit`, data)
}
