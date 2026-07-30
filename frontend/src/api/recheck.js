import request from '@/utils/request'

// F6 加倍复检
export const recheckApi = {
  page: params => request.get('/recheck/tasks', { params }),
  get: id => request.get(`/recheck/tasks/${id}`),
  create: data => request.post('/recheck/tasks', data),
  byReport: reportId => request.get(`/recheck/tasks/by-report/${reportId}`),
  seal: (id, data) => request.put(`/recheck/tasks/${id}/seal`, data),
  send: (id, data) => request.put(`/recheck/tasks/${id}/send`, data),
  complete: (id, data) => request.put(`/recheck/tasks/${id}/complete`, data)
}
