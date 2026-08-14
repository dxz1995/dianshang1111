import request from './request'

// 订单模块（文档 7.3）
export const createOrder = (data) => request({ url: '/api/orders', method: 'POST', data })
export const merchantOrders = (params) => request({ url: '/api/orders/merchant', method: 'GET', params })
export const shipOrder = (id, data) => request({ url: `/api/orders/${id}/ship`, method: 'PUT', data })
export const userOrders = () => request({ url: '/api/orders/user', method: 'GET' })
export const orderLogistics = (id) => request({ url: `/api/orders/${id}/logistics`, method: 'GET' })
