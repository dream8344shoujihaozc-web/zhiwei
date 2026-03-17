import request from '@/utils/request'

export function getProfile() {
  return request.get<any>('/user/profile')
}

export function updateProfile(data: { nickname?: string; phone?: string; email?: string }) {
  return request.put('/user/profile', data)
}

export function updatePassword(oldPassword: string, newPassword: string) {
  return request.put('/user/password', { oldPassword, newPassword })
}
