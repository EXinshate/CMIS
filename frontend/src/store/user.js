import { defineStore } from 'pinia'
import request from '@/utils/request'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('cmis_token') || '',
    userInfo: null
  }),
  actions: {
    // 登录
    async login(loginForm) {
      const res = await request.post('/auth/login', loginForm)
      this.token = res.data.token
      localStorage.setItem('cmis_token', res.data.token)
      await this.getUserInfo()
      return res
    },
    // 获取当前登录用户信息
    async getUserInfo() {
      const res = await request.get('/auth/me')
      this.userInfo = res.data
      return res
    },
    // 退出登录
    logout() {
      this.token = ''
      this.userInfo = null
      localStorage.removeItem('cmis_token')
      window.location.href = '/login'
    }
  }
})