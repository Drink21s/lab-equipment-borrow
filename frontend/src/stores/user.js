import { defineStore } from 'pinia'
import { login as loginApi, getInfo } from '../api'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('user') || 'null')
  }),
  getters: {
    role: (state) => state.userInfo?.role || '',
    realName: (state) => state.userInfo?.realName || state.userInfo?.username || ''
  },
  actions: {
    async login(username, password) {
      const data = await loginApi({ username, password })
      this.token = data.token
      localStorage.setItem('token', data.token)
      const user = {
        id: data.id,
        username: data.username,
        realName: data.realName,
        role: data.role
      }
      this.userInfo = user
      localStorage.setItem('user', JSON.stringify(user))
    },
    async fetchInfo() {
      const data = await getInfo()
      this.userInfo = {
        ...this.userInfo,
        ...data
      }
      localStorage.setItem('user', JSON.stringify(this.userInfo))
    },
    logout() {
      this.token = ''
      this.userInfo = null
      localStorage.removeItem('token')
      localStorage.removeItem('user')
    }
  }
})
