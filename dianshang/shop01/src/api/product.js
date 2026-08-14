import request from './request'

// 商品模块（文档 7.2）
export const listProducts = (params) => request({ url: '/api/products', method: 'GET', params })
export const searchProducts = (params) => request({ url: '/api/products/search', method: 'GET', params })
export const getProduct = (id) => request({ url: `/api/products/${id}`, method: 'GET' })
export const createProduct = (data) => request({ url: '/api/products', method: 'POST', data })
export const updateProduct = (id, data) => request({ url: `/api/products/${id}`, method: 'PUT', data })
export const offlineProduct = (id) => request({ url: `/api/products/${id}/offline`, method: 'PUT' })

// 字典
export const getCategories = () => request({ url: '/api/categories', method: 'GET' })
export const getTags = () => request({ url: '/api/tags', method: 'GET' })
