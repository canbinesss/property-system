const app = getApp()

Page({
  data: { list: [], loading: false },

  statusMeta(item) {
    const eventType = item.eventType || ''
    const eventStatus = {
      WORK_ORDER_CREATED: '待接单',
      WORK_ORDER_ASSIGNED: '待接单',
      WORK_ORDER_REASSIGNED: '待接单',
      WORK_ORDER_ACCEPTED: '已接单',
      WORK_ORDER_STATUS_CHANGED_PROCESSING: '处理中',
      WORK_ORDER_REVIEWED_APPROVED: '已完成',
      WORK_ORDER_STATUS_CHANGED_CLOSED: '已完成',
      WORK_ORDER_STATUS_CHANGED_CANCELLED: '已取消',
      WORK_ORDER_REVIEWED_REJECTED: '已取消'
    }
    const content = item.content || ''
    const statusText = eventStatus[eventType] || (content.includes('等待维修人员接单') || content.includes('请等待维修人员接单')
      ? '待接单'
      : (content.includes('完成') ? '已完成' : (content.includes('接单') ? '已接单' : (content.includes('取消') ? '已取消' : '待接单'))))
    const statusClass = statusText === '已完成' ? 'done' : (statusText === '待接单' ? 'pending' : (statusText === '已接单' ? 'accepted' : (statusText === '已取消' ? 'cancelled' : 'processing')))
    return { statusText, statusClass }
  },

  onShow() { this.loadData() },

  loadData() {
    if (this.data.loading) return
    this.setData({ loading: true })
    app.request({ url: '/notifications/mine?limit=100', method: 'GET' }).then(res => {
      const rawList = res && (res.code === '200' || res.code === 200) && Array.isArray(res.data) ? res.data : []
      const list = rawList.map(item => {
        return { ...item, ...this.statusMeta(item) }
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
  goGuide() { wx.redirectTo({ url: '/pages/guide/index' }) },
  goNotices() { wx.navigateTo({ url: '/pages/notice/list/list' }) },
  goProfile() { wx.navigateTo({ url: '/pages/profile/index/index' }) }
})
