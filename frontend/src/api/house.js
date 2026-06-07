import request from './request'

export function listHouses(params) {
  return request.get('/api/house/list', { params })
}

export function addHouse(data) {
  return request.post('/api/house/add', data)
}

export function updateHouse(data) {
  return request.put('/api/house/update', data)
}

export function deleteHouse(id) {
  return request.delete(`/api/house/${id}`)
}
