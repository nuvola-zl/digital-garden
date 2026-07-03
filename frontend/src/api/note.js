import request from './request'

export const noteApi = {
  create: (data) => request.post('/notes', data),
  update: (id, data) => request.put(`/notes/${id}`, data),
  delete: (id) => request.delete(`/notes/${id}`),
  getById: (id) => request.get(`/notes/${id}`),
  list: (params) => request.get('/notes', { params }),
  semanticSearch: (data) => request.post('/notes/search/semantic', data),
  getLinks: (id) => request.get(`/notes/${id}/links`),
}
