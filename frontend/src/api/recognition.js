import request from './request'

export function listRecognitionRecords(params) {
  return request.get('/api/recognition/list', { params })
}
