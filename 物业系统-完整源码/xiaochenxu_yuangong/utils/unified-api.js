const app = getApp()
const request = (url, method, data) => app.request({ url, method, data })
module.exports = {
  login: (data) => request('/auth/unified/login', 'POST', data),
  tasks: () => request('/inspection/tasks/mine', 'GET'),
  submitTask: (id, data) => request('/inspection/tasks/' + id + '/submit', 'POST', data),
  withdrawTask: (id) => request('/inspection/tasks/' + id + '/withdraw', 'POST')
  ,transferTask: (id, data) => request('/inspection/tasks/' + id + '/transfer', 'POST', data)
}
