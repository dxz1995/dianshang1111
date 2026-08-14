import request from './request'

// 客服模块（文档 7.5）
export const createSession = (data) => request({ url: '/api/support/session', method: 'POST', data })
export const listSessions = () => request({ url: '/api/support/sessions', method: 'GET' })
export const sessionMessages = (id) => request({ url: `/api/support/sessions/${id}/messages`, method: 'GET' })
export const sendMessage = (id, data) => request({ url: `/api/support/sessions/${id}/messages`, method: 'POST', data })
