import request from './request'

export const fileApi = {
  upload: (file, noteId) => {
    const form = new FormData()
    form.append('file', file)
    if (noteId) form.append('noteId', noteId)
    return request.post('/files/upload', form)
  },
  previewUrl: (id) => `http://localhost:8080/files/${id}/preview`,
  delete: (id) => request.delete(`/files/${id}`),
}
