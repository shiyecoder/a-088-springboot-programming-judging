import { defineStore } from 'pinia'

/**
 * 用户状态管理
 */
export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    user: JSON.parse(localStorage.getItem('user') || '{}'),
    menus: []
  }),
  getters: {
    role: state => state.user.role,
    avatar: state => state.user.avatar
  },
  actions: {
    setLogin(data) {
      this.token = data.token
      this.user = data.user
      localStorage.setItem('token', data.token)
      localStorage.setItem('user', JSON.stringify(data.user))
    },
    setMenus(menus) {
      this.menus = menus
    },
    // 更新用户信息（如头像，要求14：上传头像同步右上角）
    updateUser(user) {
      this.user = { ...this.user, ...user }
      localStorage.setItem('user', JSON.stringify(this.user))
    },
    logout() {
      this.token = ''
      this.user = {}
      this.menus = []
      localStorage.clear()
    }
  }
})
