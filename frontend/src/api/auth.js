import request from './request'

export const authApi = {
  register: (data) => request.post('/auth/register', data),
  login: (data) => request.post('/auth/login', data),
  me: () => request.get('/auth/me'),
  refresh: (token) =>
    request.post('/auth/refresh', null, { headers: { 'X-Refresh-Token': token } }),
}
