import request from '@/utils/request'

// F4 检测报告
export const reportApi = {
  page: params => request.get('/reports', { params }),
  get: id => request.get(`/reports/${id}`),
  register: data => request.post('/reports', data),
  bySamplingTask: samplingTaskId =>
    request.get(`/reports/by-sampling-task/${samplingTaskId}`)
}
