import request from './request'

export const unifiedLogin = (data) => request.post('/auth/unified/login', data)
export const listNotifications = (limit = 20) => request.get('/notifications/mine', { params: { limit } })
export const markNotificationRead = (id) => request.post(`/notifications/${id}/read`)
export const createRepairWorkOrder = (data) => request.post('/work-orders/repair', data)
