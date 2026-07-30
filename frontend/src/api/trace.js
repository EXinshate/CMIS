import request from '@/utils/request'

// F7 质量一码追溯
export const traceApi = {
  search: keyword => request.get('/trace/search', { params: { keyword } })
}
