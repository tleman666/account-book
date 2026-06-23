import request from './request'

export function getAdminOverview() {
  return request.get('/admin/overview')
}

export function getAdminUsers({ pageNum, pageSize, keyword, role, status } = {}) {
  const params = {
    pageNum,
    pageSize
  }
  const kw = keyword?.trim()
  if (kw) params.keyword = kw
  if (role) params.role = role
  if (status === 0 || status === 1) params.status = status
  return request.get('/admin/users', { params })
}

export function getAdminUser(id) {
  return request.get(`/admin/users/${id}`)
}

export function createAdminUser(data) {
  return request.post('/admin/users', data)
}

export function updateAdminUser(id, data) {
  return request.put(`/admin/users/${id}`, data)
}

export function resetAdminUserPassword(id, data) {
  return request.put(`/admin/users/${id}/password`, data)
}

export function deleteAdminUser(id) {
  return request.delete(`/admin/users/${id}`)
}
