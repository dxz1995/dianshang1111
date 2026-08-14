import request from './request'

// 管理后台
export const adminStats = () => request({ url: '/api/admin/stats', method: 'GET' })
export const adminMerchants = () => request({ url: '/api/admin/merchants', method: 'GET' })
export const adminUsers = () => request({ url: '/api/admin/users', method: 'GET' })
export const adminLogistics = () => request({ url: '/api/admin/logistics', method: 'GET' })
export const banMerchant = (id) => request({ url: `/api/admin/merchants/${id}/ban`, method: 'POST' })
