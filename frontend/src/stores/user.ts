import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userId = ref<number | null>(null)
  const username = ref('')
  const nickname = ref('')
  const role = ref('')

  function setUser(data: { token: string; userId: number; username: string; nickname?: string; role: string }) {
    token.value = data.token
    userId.value = data.userId
    username.value = data.username
    nickname.value = data.nickname || data.username
    role.value = data.role
    localStorage.setItem('token', data.token)
    localStorage.setItem('user', JSON.stringify({ userId: data.userId, username: data.username, nickname: data.nickname, role: data.role }))
  }

  function loadFromStorage() {
    const s = localStorage.getItem('user')
    if (s) {
      try {
        const o = JSON.parse(s)
        userId.value = o.userId
        username.value = o.username
        nickname.value = o.nickname || o.username
        role.value = o.role
      } catch (_) {}
    }
    if (localStorage.getItem('token')) token.value = localStorage.getItem('token')!
  }

  function logout() {
    token.value = ''
    userId.value = null
    username.value = ''
    nickname.value = ''
    role.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  const isAdmin = () => role.value === 'admin'
  const isMerchant = () => role.value === 'merchant'
  const isBuyer = () => role.value === 'buyer'

  return { token, userId, username, nickname, role, setUser, loadFromStorage, logout, isAdmin, isMerchant, isBuyer }
})
