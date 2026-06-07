import request from './request'

export function listUsers(params) {
  return request.get('/api/admin/users', { params })
}

export function updateUserStatus(id, status) {
  return request.put(`/api/admin/users/${id}/status`, null, { params: { status } })
}

export function resetUserPassword(id, newPassword) {
  return request.put(`/api/admin/users/${id}/password`, { newPassword })
}

export function reviewRealName(id, data) {
  return request.put(`/api/admin/users/${id}/real-name`, data)
}
