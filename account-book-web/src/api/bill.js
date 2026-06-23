import request from './request'

export function listBills(params) {
  return request.get('/bills', { params })
}

export function getBill(id) {
  return request.get(`/bills/${id}`)
}

export function createBill(data) {
  return request.post('/bills', data)
}

export function updateBill(id, data) {
  return request.put(`/bills/${id}`, data)
}

export function deleteBill(id) {
  return request.delete(`/bills/${id}`)
}
