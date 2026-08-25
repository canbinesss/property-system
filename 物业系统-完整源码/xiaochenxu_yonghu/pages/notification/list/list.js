const app = getApp()

Page({
  data: { list: [], loading: false },

  onShow() { this.loadData() },

  loadData() {
    if (this.data.loading) return
    this.setData({ loading: true })
    app.request({ url: '/notifications/mine?limit=100', method: 'GET' }).then(res => {
      const list = res && (res.code === '200' || res.code === 200) && Array.isArray(res.data) ? res.data : []
      this.setData({ list, loading: false })
    }).catch(() => this.setData({ loading: false }))
  },

  markRead(e) {
    const id = e.currentTarget.dataset.id
    if (!id) return
    app.request({ url: `/notifications/${id}/read`, method: 'POST' }).then(() => this.loadData())
  },

  markAllRead() {
    app.request({ url: '/notifications/read-all', method: 'POST' }).then(() => this.loadData())
  },
  goHome() { wx.navigateTo({ url: '/pages/index/index' }) },
  goNotices() { wx.navigateTo({ url: '/pages/notice/list/list' }) },
  goProfile() { wx.navigateTo({ url: '/pages/profile/index/index' }) }
})
