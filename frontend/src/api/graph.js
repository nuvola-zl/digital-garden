import request from './request'

export const graphApi = {
  getNodes: () => request.get('/graph/nodes'),
  getRelations: () => request.get('/graph/relations'),
  getNeighbors: (noteId) => request.get(`/graph/neighbors/${noteId}`),
  getPath: (from, to) => request.get('/graph/path', { params: { from, to } }),
  getStats: () => request.get('/graph/stats'),
  getIsolated: () => request.get('/graph/isolated'),
}
