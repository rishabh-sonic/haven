import { defineStore } from 'pinia'

export interface User {
  id: number
  username: string
  email: string
  avatarUrl?: string
  createdAt: string
}

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: null as string | null,
    user: null as User | null,
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
  },

  actions: {
    setToken(token: string) {
      this.token = token
      if (import.meta.client) {
        localStorage.setItem('haven_token', token)
      }
    },

    async restore() {
      if (import.meta.client) {
        const stored = localStorage.getItem('haven_token')
        if (stored) {
          this.token = stored
          await this.fetchMe()
        }
      }
    },

    async fetchMe() {
      const config = useRuntimeConfig()
      try {
        const data = await $fetch<User>(`${config.public.apiBase}/api/auth/me`, {
          headers: { Authorization: `Bearer ${this.token}` },
        })
        this.user = data
      } catch {
        this.logout()
      }
    },

    logout() {
      this.token = null
      this.user = null
      if (import.meta.client) {
        localStorage.removeItem('haven_token')
      }
      navigateTo('/')
    },
  },
})
