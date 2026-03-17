import request from '@/utils/request'

export function login(username: string, password: string) {
  return request.post<any>('/auth/login', { username, password })
}

export function register(data: { username: string; password: string; nickname?: string; role?: string }) {
  return request.post<any>('/auth/register', data)
}
