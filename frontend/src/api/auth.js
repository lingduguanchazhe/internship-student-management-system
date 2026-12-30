import http from './http'

export function login(data) {
  return http.post('/auth/login', data)
}

export function fetchMe() {
  return http.get('/auth/me')
}
