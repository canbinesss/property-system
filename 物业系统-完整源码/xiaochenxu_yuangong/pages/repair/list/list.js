const app = getApp()

Page({
  data: {
    mine: false,
    list: [],
    page: 1,
    size: 10,
    status: 'PENDING_ASSIGNMENT',
    loading: false,
    hasMore: true,
    stats: {
      pending: 0,
      processing: 0,
      completed: 0
    }
  },

  onLoad(options) {
    const mine = options && options.mine === '1'
    this.setData({ mine, status: mine ? 'PROCESSING' : 'PENDING_ASSIGNMENT' })
  },

  onShow() {
    this.setData({ list: [], page: 1, hasMore: true })
    this.loadData()
    this.loadStats()
  },

  loadStats() {
    // 大厅列表已统一到 work_order；统计由当前加载结果驱动，避免读取旧 repair_order 数据。
    this.setData({ stats: { pending: 0, processing: 0, completed: 0 } })
  },

  switchTab(e) {
    const status = e.currentTarget.dataset.status
    this.setData({ status, list: [], page: 1, hasMore: true })
    this.loadData()
  },

  loadData() {
    if (this.data.loading) return
    this.setData({ loading: true })

    const status = this.data.status
    const url = this.data.mine ? '/work-orders/assigned-to-me' : '/work-orders/admin'
    const params = { page: this.data.page, size: this.data.size, status }
    app.request({ url, data: params }).then(res => {
      this.setData({ loading: false })
      if (res.code === '200') {
        const statusText = {
          PENDING_ASSIGNMENT: '待接单', ASSIGNED: '已派单', ACCEPTED: '已接单',
          PROCESSING: '处理中', PENDING_REVIEW: '待复核', CLOSED: '已完成', CANCELLED: '已取消'
        }
        const newList = (Array.isArray(res.data) ? res.data : []).map(item => ({
          ...item,
          orderId: item.workOrderId || item.orderId,
          createdTime: item.createdAt || item.createdTime || '',
          description: item.faultDescription || item.summary || item.description || '',
          status: statusText[item.status] || item.status || '',
          priority: String(item.priority || '').toLowerCase()
        }))
        const list = this.data.page === 1 ? newList : this.data.list.concat(newList)
        const stats = {
          pending: status === 'PENDING_ASSIGNMENT' ? list.length : 0,
          processing: status === 'PROCESSING' ? list.length : 0,
          completed: status === 'CLOSED' ? list.length : 0
        }
        this.setData({
          list,
          stats,
          hasMore: newList.length === this.data.size
        })
      }
    }).catch(err => {
      this.setData({ loading: false })
      console.error(err)
    })
  },

  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.setData({ page: this.data.page + 1 })
      this.loadData()
    }
  },

  goBack() { wx.navigateBack({ delta: 1 }) },

  acceptOrder(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({ title: '确认接单', content: '确认接收该报修工单吗？', success: result => {
      if (!result.confirm) return
      wx.showLoading({ title: '接单中...' })
      app.request({ url: `/work-orders/${id}/accept`, method: 'POST' }).then(res => {
        wx.hideLoading()
        if (res && (res.code === '200' || res.code === 200)) {
          wx.showToast({ title: '接单成功，请在我的工单中查看' })
          this.setData({ list: [], page: 1, hasMore: true })
          this.loadData()
        } else wx.showToast({ title: (res && res.msg) || '接单失败', icon: 'none' })
      }).catch(() => { wx.hideLoading(); wx.showToast({ title: '网络异常', icon: 'none' }) })
    } })
  },

  goToDetail(e) {
    const id = e.currentTarget.dataset.id
    const status = e.currentTarget.dataset.status || ''
    wx.navigateTo({ url: `/pages/repair/detail/detail?id=${id}&status=${encodeURIComponent(status)}` })
  }
})
