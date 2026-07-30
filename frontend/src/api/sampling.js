import request from '@/utils/request'

// F3 取样送检
export const samplingApi = {
  page: params => request.get('/sampling/tasks', { params }),
  get: id => request.get(`/sampling/tasks/${id}`),
  create: data => request.post('/sampling/tasks', data),
  // 根据进场验收单自动生成取样任务
  autoGenerate: acceptanceOrderId =>
    request.post(`/sampling/tasks/auto-generate/${acceptanceOrderId}`),
  seal: (id, data) => request.put(`/sampling/tasks/${id}/seal`, data),
  send: (id, data) => request.put(`/sampling/tasks/${id}/send`, data),
  receive: (id, data) => request.put(`/sampling/tasks/${id}/receive`, data)
}
