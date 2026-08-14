import request from './request'

// 认证模块（文档 7.1）
export const userRegister = (data) => request({ url: '/api/auth/user/register', method: 'POST', data })
export const userLogin = (data) => request({ url: '/api/auth/user/login', method: 'POST', data })
export const merchantRegister = (data) => request({ url: '/api/auth/merchant/register', method: 'POST', data })
export const merchantLogin = (data) => request({ url: '/api/auth/merchant/login', method: 'POST', data })
export const adminLogin = (data) => request({ url: '/api/auth/admin/login', method: 'POST', data })
export const supportLogin = (data) => request({ url: '/api/auth/support/login', method: 'POST', data })
