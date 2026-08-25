import request from './request'

export const unifiedLogin = (data) => request.post('/auth/unified/login', data)
export const listNotifications = (limit = 20) => request.get('/notifications/mine', { params: { limit } })
export const markNotificationRead = (id) => request.post(`/notifications/${id}/read`)
export const createRepairWorkOrder = (data) => request.post('/work-orders/repair', data)
export const listAdminWorkOrders = (params = {}) => request.get('/work-orders/admin', { params })
export const transitionWorkOrder = (id, data) => request.post(`/work-orders/${id}/transition`, data)
export const assignWorkOrder = (id, data) => request.post(`/work-orders/${id}/assign`, data)
export const reassignWorkOrder = (id, data) => request.post(`/work-orders/${id}/reassign`, data)
export const reviewWorkOrder = (id, data) => request.post(`/work-orders/${id}/review`, data)
