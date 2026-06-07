import request from './request'

export function applyAdoption(data) {
  return request.post('/api/adoption/apply', data)
}

export function myApplications() {
  return request.get('/api/adoption/my')
}

export function listApplications(params) {
  return request.get('/api/adoption/list', { params })
}

export function reviewApplication(params) {
  return request.put('/api/adoption/review', null, { params })
}
