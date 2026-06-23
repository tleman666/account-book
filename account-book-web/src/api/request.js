import axios from 'axios'
import { ElMessage } from 'element-plus'

const USER_KEY = 'user'

let routerInstance = null

export function attachRouter(router) {
  routerInstance = router
}

export function getStoredUser() {
  const raw = sessionStorage.getItem(USER_KEY)
  if (!raw) return null
  try {
    return JSON.parse(raw)
  } catch {
    return null
  }
}

export function setStoredUser(user) {
  if (user) {
    sessionStorage.setItem(USER_KEY, JSON.stringify(user))
  } else {
    sessionStorage.removeItem(USER_KEY)
  }
}

function redirectToLogin(message) {
  setStoredUser(null)
  if (message) {
    ElMessage.warning(message)
  }
  if (routerInstance && routerInstance.currentRoute.value.path !== '/login') {
    routerInstance.push('/login')
  } else if (!routerInstance) {
    window.location.href = '/login'
  }
}

const request = axios.create({
  baseURL: '/api',
  timeout: 15000,
  withCredentials: true
})

request.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body == null || typeof body.code !== 'number') {
      return body
    }
    if (body.code === 200) {
      return body.data
    }
    if (body.code === 401) {
      redirectToLogin(body.message || '请先登录')
      return Promise.reject(new Error(body.message || '未登录'))
    }
    if (body.code === 403) {
      ElMessage.error(body.message || '无权访问')
      return Promise.reject(new Error(body.message || '无权访问'))
    }
    ElMessage.error(body.message || '请求失败')
    return Promise.reject(new Error(body.message || '请求失败'))
  },
  (error) => {
    const msg =
      error.response?.data?.message || error.message || '网络请求失败'
    if (error.response?.status === 401) {
      redirectToLogin('请先登录')
    } else if (error.response?.status === 403) {
      ElMessage.error(error.response?.data?.message || '无权访问')
    } else {
      ElMessage.error(msg)
    }
    return Promise.reject(error)
  }
)

export default request
