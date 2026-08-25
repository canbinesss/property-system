const app = getApp()
const request = (url, method, data) => app.request({ url, method, data })
module.exports = {
  login: (data) => request('/auth/unified/login', 'POST', data),
  createRepair: (data) => request('/work-orders/repair', 'POST', data),
  notifications: (limit = 20) => request('/notifications/mine?limit=' + limit, 'GET'),
  markNotificationRead: (id) => request('/notifications/' + id + '/read', 'POST')
}
