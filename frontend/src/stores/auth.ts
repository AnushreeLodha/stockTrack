// auth pinia store
import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import api from '../services/api'
import type { AuthUser, Role } from '../types'

export const useAuthStore = defineStore('auth', () => {
  const user = ref<AuthUser | null>(null)
  const initialized = ref(false)

  const isAuthenticated = computed(() => user.value !== null)
  const isAdmin = computed(() => user.value?.role === 'ADMIN')

  const fetchCurrentUser = async () => {
    try {
      const response = await api.get<AuthUser>('/auth/me')
      user.value = response.data
    } catch {
      user.value = null
    } finally {
      initialized.value = true
    }
  }

  const login = async (email: string, password: string) => {
    const response = await api.post<AuthUser>('/auth/login', { email, password })
    user.value = response.data
    initialized.value = true
    return response.data
  }

  const register = async (fullName: string, email: string, password: string, role: Role) => {
    const response = await api.post<AuthUser>('/auth/register', { fullName, email, password, role })
    user.value = response.data
    initialized.value = true
    return response.data
  }

  const logout = async () => {
    try {
      await api.post('/auth/logout')
    } finally {
      user.value = null
    }
  }

  const clearUser = () => {
    user.value = null
  }

  return {
    user,
    initialized,
    isAuthenticated,
    isAdmin,
    fetchCurrentUser,
    login,
    register,
    logout,
    clearUser
  }
})
