import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { authApi } from '@/api'
import {
  clearSession,
  getLoginInfo,
  getToken,
  setLoginInfo,
  setToken,
} from '@/utils/storage'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(getToken())
  const user = ref(getLoginInfo())
  const isAuthenticated = computed(() => Boolean(token.value))

  async function login(credentials) {
    const info = await authApi.login(credentials)
    if (!info?.token) throw new Error('登录响应中没有 JWT')

    token.value = info.token
    user.value = { id: info.id, username: info.username, name: info.name }
    setToken(info.token)
    setLoginInfo(user.value)
    return info
  }

  function logout() {
    token.value = ''
    user.value = null
    clearSession()
  }

  return { token, user, isAuthenticated, login, logout }
})
