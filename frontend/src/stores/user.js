import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    username: localStorage.getItem('username') || '',
    role: localStorage.getItem('role') || '',
    nickname: localStorage.getItem('nickname') || '',
    avatar: localStorage.getItem('avatar') || ''
  }),
  getters: {
    isLoggedIn: (state) => Boolean(state.token),
    isAdmin: (state) => state.role === 'admin'
  },
  actions: {
    setSession({ token, username, role, nickname, avatar }) {
      if (token) {
        this.token = token
        localStorage.setItem('token', token)
      }
      this.username = username || this.username
      this.role = role || this.role || ''
      this.nickname = nickname || this.nickname || ''
      this.avatar = avatar || this.avatar || ''
      localStorage.setItem('username', this.username)
      localStorage.setItem('role', this.role)
      localStorage.setItem('nickname', this.nickname)
      localStorage.setItem('avatar', this.avatar)
    },
    updateProfile({ username, nickname, avatar }) {
      this.username = username || ''
      this.nickname = nickname || ''
      this.avatar = avatar || ''
      localStorage.setItem('username', this.username)
      localStorage.setItem('nickname', this.nickname)
      localStorage.setItem('avatar', this.avatar)
    },
    logout() {
      this.token = ''
      this.username = ''
      this.role = ''
      this.nickname = ''
      this.avatar = ''
      localStorage.removeItem('token')
      localStorage.removeItem('username')
      localStorage.removeItem('role')
      localStorage.removeItem('nickname')
      localStorage.removeItem('avatar')
    }
  }
})
