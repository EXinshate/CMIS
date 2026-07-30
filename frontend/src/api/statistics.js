import request from '@/utils/request'

// F8 质量统计
export const getOverview = params => request.get('/statistics/overview', { params })
export const getMaterialPassRate = params =>
  request.get('/statistics/material-pass-rate', { params })
export const getMonthlyTrend = params =>
  request.get('/statistics/monthly-trend', { params })
