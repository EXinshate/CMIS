import request from '@/utils/request'

export const authApi = {
  // 登录
  login: data => request.post('/auth/login', data),
  // 当前登录用户信息
  me: () => request.get('/auth/me')
}
