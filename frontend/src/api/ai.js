import request from './request'

export const aiApi = {
  extractTags: (content) => request.post('/ai/tags', { content }),
  generateSummary: (content) => request.post('/ai/summary', { content }),
  suggestRelated: (noteId) => request.post(`/ai/related/${noteId}`),
  embedding: (text) => request.post('/ai/embedding', { text }),
  dailyQuestions: (noteId) => request.get(`/ai/daily-questions/${noteId}`),
}
