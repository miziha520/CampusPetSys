import request from './request'

export function listAnimals(params) {
  return request.get('/api/animal/list', { params })
}

export function getAnimal(id) {
  return request.get(`/api/animal/${id}`)
}

export function recognizeAnimal(formData) {
  return request.post('/api/animal/recognize', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function recognizeExistingAnimal(id, formData) {
  return request.post(`/api/animal/${id}/recognize`, formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function recognizeAnimalCover(id) {
  return request.post(`/api/animal/${id}/recognize-cover`)
}

export function addAnimal(data) {
  return request.post('/api/animal/add', data)
}

export function updateAnimal(data) {
  return request.put('/api/animal/update', data)
}

export function deleteAnimal(id) {
  return request.delete(`/api/animal/${id}`)
}
