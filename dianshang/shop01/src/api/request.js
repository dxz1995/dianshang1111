/**
 * 统一请求层
 * ------------------------------------------------------------------
 * - 生产环境：通过 fetch 调用真实后端 REST API（文档第 7 章接口约定）。
 * - 开发/演示环境（默认）：走内置 mock 数据层，前端无需后端即可完整跑通。
 *
 * 统一响应体约定：{ code, message, data }（文档 7 章）。
 * request() 成功时直接返回 data；业务失败时抛出 Error(message)。
 */
import { getToken, clearAuth } from '../utils/auth'
import { handleMock } from '../mock'

// 默认开启 mock；仅在 .env 中设置 VUE_APP_USE_MOCK=false 时对接真实后端
const USE_MOCK = process.env.VUE_APP_USE_MOCK !== 'false'

function buildQuery(params) {
  if (!params) return ''
  const usp = new URLSearchParams()
  Object.keys(params).forEach((k) => {
    const v = params[k]
    if (v !== undefined && v !== null && v !== '') usp.append(k, v)
  })
  const s = usp.toString()
  return s ? '?' + s : ''
}

/**
 * 发起请求
 * @param {object} config { url, method, params, data }
 */
export function request(config) {
  const { url, method = 'GET', params, data } = config
  if (USE_MOCK) {
    return mockRequest(method.toUpperCase(), url, data || {}, params || {})
  }
  const fullUrl = url + buildQuery(params)
  return realRequest(method.toUpperCase(), fullUrl, data || {})
}

// ---- mock 模式 ----
function mockRequest(method, url, body, params) {
  return new Promise((resolve, reject) => {
    // 模拟网络往返，让 loading 态可见
    setTimeout(() => {
      try {
        const res = handleMock(method, url, body, params)
        if (res.code === 0) {
          resolve(res.data)
        } else {
          reject(new Error(res.message || '请求失败'))
        }
      } catch (e) {
        reject(e)
      }
    }, 180)
  })
}

// ---- 真实后端模式 ----
async function realRequest(method, fullUrl, body) {
  const headers = { 'Content-Type': 'application/json' }
  const token = getToken()
  if (token) headers['Authorization'] = 'Bearer ' + token

  const init = { method, headers }
  if (body && method !== 'GET') init.body = JSON.stringify(body)

  const resp = await fetch(fullUrl, init)
  let res
  try {
    res = await resp.json()
  } catch (e) {
    throw new Error('响应解析失败')
  }
  // 401 统一处理：清理登录态并提示
  if (resp.status === 401) {
    clearAuth()
    throw new Error('登录已失效，请重新登录')
  }
  if (res && res.code === 0) return res.data
  throw new Error((res && res.message) || '请求失败')
}

// 便捷方法
export const get = (url, params) => request({ url, method: 'GET', params })
export const post = (url, data) => request({ url, method: 'POST', data })
export const put = (url, data) => request({ url, method: 'PUT', data })

export default request
