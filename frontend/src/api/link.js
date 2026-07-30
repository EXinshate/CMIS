import request from '@/utils/request'

// F5 报告多维关联
export const linkApi = {
  page: params => request.get('/report-links', { params }),
  create: data => request.post('/report-links', data),
  remove: id => request.delete(`/report-links/${id}`),
  byReport: reportId => request.get(`/report-links/by-report/${reportId}`),
  byAcceptance: acceptanceOrderId =>
    request.get(`/report-links/by-acceptance/${acceptanceOrderId}`),
  bySamplingTask: samplingTaskId =>
    request.get(`/report-links/by-sampling-task/${samplingTaskId}`)
}
