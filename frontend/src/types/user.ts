export interface User {
  id: number
  username: string
  nickname: string
  role: string
  phone: string
  status: number
  createTime: string
  updateTime: string
}

export interface LoginParams {
  username: string
  password: string
}

export interface LoginResult {
  token: string
  user: User
}
