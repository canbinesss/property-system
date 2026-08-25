const app = getApp()
Page({
  data: { list: [], loading: false },
  onShow() { this.loadData() },
  loadData() {
    this.setData({ loading: true })
    app.request({ url: '/inspection/tasks/mine', method: 'GET' }).then(res => {
      const list = res && (res.code === '200' || res.code === 200) && Array.isArray(res.data) ? res.data : []
      this.setData({ list, loading: false })
    }).catch(() => this.setData({ loading: false }))
  },
  openDetail(e) { wx.navigateTo({ url: `/pages/inspection/detail/detail?id=${e.currentTarget.dataset.id}` }) }
})
