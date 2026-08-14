import request from './request'

// 商家档案 / 工作台统计
export const getMerchantProfile = () => request({ url: '/api/merchant/profile', method: 'GET' })
export const updateMerchantProfile = (data) => request({ url: '/api/merchant/profile', method: 'PUT', data })
export const merchantStats = () => request({ url: '/api/merchant/stats', method: 'GET' })
