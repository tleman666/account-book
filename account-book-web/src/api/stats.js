import request from './request'

export function getMonthlyStats(params) {
  return request.get('/stats/monthly', { params })
}

export function getStatsByCategory(params) {
  return request.get('/stats/by-category', { params })
}

export function getStatsTrend(params) {
  return request.get('/stats/trend', { params })
}

export function getStatsDaily(params) {
  return request.get('/stats/daily', { params })
}
