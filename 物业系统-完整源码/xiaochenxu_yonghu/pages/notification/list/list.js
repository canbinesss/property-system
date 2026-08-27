const app = getApp()

Page({
  data: { list: [], loading: false },

  onShow() { this.loadData() },

  loadData() {
    if (this.data.loading) return
    this.setData({ loading: true })
    app.request({ url: '/notifications/mine?limit=100', method: 'GET' }).then(res => {
      const rawList = res && (res.code === '200' || res.code === 200) && Array.isArray(res.data) ? res.data : []
      const list = rawList.map(item => {
        const content = item.content || ''
        const statusText = content.includes('完成') ? '已完成' : (content.includes('接单') ? '已接单' : (content.includes('取消') ? '已取消' : '待接单'))
        return { ...item, statusText, statusClass: statusText === '已完成' ? 'done' : (statusText === '待接单' ? 'pending' : (statusText === '已取消' ? 'cancelled' : 'processing')) }
      })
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
  openDetail(e) {
    const id = e.currentTarget.dataset.id
    const orderId = e.currentTarget.dataset.orderId
    const finish = () => orderId && wx.navigateTo({ url: `/pages/repair/detail/detail?id=${orderId}` })
    if (!id) return finish()
    app.request({ url: `/notifications/${id}/read`, method: 'POST' }).then(finish).catch(finish)
  },
  goHome() { wx.navigateTo({ url: '/pages/index/index' }) },
  goNotices() { wx.navigateTo({ url: '/pages/notice/list/list' }) },
  goProfile() { wx.navigateTo({ url: '/pages/profile/index/index' }) }
})
