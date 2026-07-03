import request from './request'

export const reviewApi = {
  getToday: () => request.get('/reviews/today'),
  complete: (reviewId, answer) => request.post(`/reviews/${reviewId}/complete`, { answer }),
  skip: (reviewId) => request.post(`/reviews/${reviewId}/skip`),
  getStats: () => request.get('/reviews/stats'),
  generate: () => request.post('/reviews/generate'),
}
