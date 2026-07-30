import request from '@/utils/request'

// F9 系统用户管理
export const userApi = {
  // 分页查询 (后端 GET / 返回的就是 PageResult)
  page: params => request.get('/system/users', { params }),
  get: id => request.get(`/system/users/${id}`),
  create: data => request.post('/system/users', data),
  update: (id, data) => request.put(`/system/users/${id}`, data),
  remove: id => request.delete(`/system/users/${id}`)
}

// 个人中心
export const profileApi = {
  me: () => request.get('/auth/me'),
  changePassword: data => request.post('/auth/change-password', data)
}
