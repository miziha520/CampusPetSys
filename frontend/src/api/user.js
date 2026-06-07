import request from './request'

export function getProfile() {
  return request.get('/api/user/profile')
}

export function updateProfile(data) {
  return request.put('/api/user/profile', data)
}

export function changePassword(data) {
  return request.put('/api/user/password', data)
}
