import request from './request'

// 审核模块（文档 7.4）
export const pendingAudits = () => request({ url: '/api/audit/pending', method: 'GET' })
export const auditProduct = (id, data) => request({ url: `/api/audit/${id}`, method: 'PUT', data })
