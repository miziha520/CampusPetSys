import request from './request'

export function listMoments(animalId, params) {
  return request.get(`/api/moment/list/${animalId}`, { params })
}

export function getTrajectory(animalId) {
  return request.get(`/api/moment/trajectory/${animalId}`)
}

export function addMoment(data) {
  return request.post('/api/moment/add', data)
}
