import axios from 'axios'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

request.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

request.interceptors.response.use(
  (res) => {
    const d = res.data
    if (d.code !== 0 && d.code !== undefined) {
      return Promise.reject(new Error(d.msg || '请求失败'))
    }
    return d.data !== undefined ? d.data : d
  },
  (err) => {
    if (err.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.href = '/#/login'
    }
    return Promise.reject(err.response?.data?.msg || err.message)
  }
)

export default request
